package com.operation.hub.scheduler;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.operation.hub.common.service.BatchJobService;
import com.operation.hub.common.service.BatchLogService;
import com.operation.hub.domain.workHours.service.CatsDbStatsService;
import com.operation.hub.enums.BatchType;
import com.operation.hub.enums.JobType;
import com.operation.hub.model.batch.BatchJob;
import com.operation.hub.model.batch.BatchLog;
import com.operation.hub.util.DateUtil;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 52시간 근무시간 계산 배치 (CS Webtool 의 WorkingScheduler.calc). 구조는 MainDbScheduler 와 같다.
 * 0. CATSDB API(CatsDbApiController)가 siemens_catsdb 의 기간을 바꾸고 siemens_batch_job 에 진행전(processed = 0) 작업을 등록한다.
 * 1. 10분마다 진행전 작업마다 받은 기간을 토 ~ 금으로 맞춰, 한 주씩 CatsDbStatsService.sync 로 근무시간을 계산해 siemens_catsdb_stats 에 반영한다.
 * 2. 성공하면 작업을 진행완료(processed = 1)로 바꾼다. 실패하면 그대로 두어 다음 실행에서 다시 한다.
 * 결과는 실행 한 번에 한 줄씩 배치 로그(siemens_batch_log, CATS_DB_STATS)에 주간별 등록 건수로 남긴다.
 * siemens.operation.catsdb.yn 이 Y 인 서버에서만 돈다. 서버가 여러 대면 대마다 돌므로 한 대만 Y 로 둔다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CatsDbScheduler {

    // 등록자 (배치 로그, 가공정보)
    private static final String CREATED_BY = "BATCH";

    private final BatchJobService batchJobService;
    private final CatsDbStatsService catsDbStatsService;
    private final BatchLogService batchLogService;

    @Value("${siemens.operation.catsdb.yn:N}")
    private String catsDbYn;

    // 10분마다 15초에, CS Webtool 과 같은 주기
    @Scheduled(cron = "15 0/10 * * * *")
    public void run() {
        if (!"Y".equals(catsDbYn)) return;

        try {
            // 진행전 작업 확인 (없으면 끝)
            List<BatchJob> jobList = batchJobService.findJobListByType(JobType.CATS_DB.getCode());
            if (jobList.isEmpty()) return;

            log.info("CatsDbScheduler: 근무시간 계산 시작 (작업 {}건)", jobList.size());

            // 배치 로그는 실행 한 번에 한 줄: 계산한 주간별 등록 건수와, 실패한 작업의 사유
            BatchLog batchLog = BatchLog.start(BatchType.CATS_DB_STATS, CREATED_BY);
            Map<String, Integer> weekCount = new LinkedHashMap<>();
            List<String> errorList = new ArrayList<>();

            for (BatchJob job : jobList) {
                String weekly = job.getStartDate() + " ~ " + job.getEndDate();
                try {
                    // 받은 기간을 토 ~ 금 으로 맞춘다
                    List<String[]> weekList = DateUtil.weekPeriodList(job.getStartDate(), job.getEndDate());

                    // 주간별로 계산 (이번 실행에서 앞 작업이 이미 계산한 주는 건너뛴다)
                    for (String[] week : weekList) {
                        weekly = week[0] + " ~ " + week[1];
                        if (weekCount.containsKey(weekly)) continue;

                        int count = catsDbStatsService.sync(week[0], week[1], CREATED_BY);
                        weekCount.put(weekly, count);
                        log.info("CatsDbScheduler: {} 등록 {}건", weekly, count);
                    }
                    batchJobService.updateEndByIdx(List.of(job.getIdx()));

                } catch (Exception e) {
                    // 실패한 작업은 진행전으로 남아 다음 실행에서 다시 하고, 다음 작업은 계속한다
                    errorList.add("작업 " + job.getIdx() + " (" + weekly + ") " + e.getClass().getSimpleName() + ": " + e.getMessage());
                    log.error("CatsDbScheduler: 근무시간 계산 실패 (작업 {}, {}) {}", job.getIdx(), weekly, e.getMessage(), e);
                }
            }

            // 예) 20261212 ~ 20261218: 52건, 20261219 ~ 20261225: 40건
            batchLog.success(weekCount.entrySet().stream().map(v -> v.getKey() + ": " + v.getValue() + "건").collect(Collectors.joining(", ")));
            if (!errorList.isEmpty()) batchLog.fail(String.join(" / ", errorList));
            batchLogService.insert(batchLog);
            log.info("CatsDbScheduler: 근무시간 계산 끝 (작업 {}건, 실패 {}건, {}주)", jobList.size(), errorList.size(), weekCount.size());

        } catch (Exception e) {
            // 예외를 삼켜 다음 실행에 영향이 없게 한다
            log.error("CatsDbScheduler: {}", e.getMessage(), e);
        }
    }
}
