package com.operation.hub.scheduler;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.operation.hub.common.service.BatchJobService;
import com.operation.hub.common.service.BatchLogService;
import com.operation.hub.enums.BatchType;
import com.operation.hub.enums.JobType;
import com.operation.hub.domain.snowflake.service.MainDbSyncService;
import com.operation.hub.model.batch.BatchJob;
import com.operation.hub.model.batch.BatchLog;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 장비(Main DB) 반영 배치 (CS Webtool 의 OpMainDbScheduler).
 * 0. Snowflake API(SnowflakeApiController)가 SOURCE 를 바꾸고 siemens_batch_job 에 진행전(processed = 0) 작업을 등록한다.
 * 1. 2시간마다 30분에(00:30, 02:30 ... 22:30) 진행전 작업이 있으면 MainDbSyncService.sync 로 SOURCE 를 CFRM 에 반영한다 (추가 / 수정 + 변경 이력 / 삭제).
 * 2. 성공하면 작업을 진행완료(processed = 1)로 바꾼다. 실패하면 그대로 두어 다음 실행에서 다시 한다.
 * 결과는 배치 로그(siemens_batch_log, MAIN_DB_CFRM)에 남긴다.
 * siemens.operation.maindb.yn 이 Y 인 서버에서만 돈다. 서버가 여러 대면 대마다 돌므로 한 대만 Y 로 둔다.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MainDbScheduler {

    // 등록 / 수정 / 삭제자 (배치 로그, 장비 정보)
    private static final String CREATED_BY = "BATCH";

    private final BatchJobService batchJobService;
    private final MainDbSyncService mainDbSyncService;
    private final BatchLogService batchLogService;

    @Value("${siemens.operation.maindb.yn:N}")
    private String mainDbYn;

    // 2시간마다 30분에 (00:30, 02:30 ... 22:30), CS Webtool 과 같은 주기
    @Scheduled(cron = "0 30 0/2 * * *")
    public void run() {
        if (!"Y".equals(mainDbYn)) return;

        try {
            // 진행전 작업 확인 (없으면 끝)
            List<BatchJob> jobList = batchJobService.findJobListByType(JobType.SNOW_FLAKE.getCode());
            if (jobList.isEmpty()) return;

            List<Long> idxList = jobList.stream().map(BatchJob::getIdx).toList();
            log.info("MainDbScheduler: 장비 반영 시작 (작업 {}건: {})", idxList.size(), idxList);

            // 수신이 여러 번 있었어도 SOURCE 는 마지막 전체 목록이므로 한 번만 반영하고 모두 완료 처리한다
            BatchLog batchLog = BatchLog.start(BatchType.MAIN_DB_CFRM, CREATED_BY);
            try {
                String summary = mainDbSyncService.sync(CREATED_BY);
                batchLog.success(summary);
                batchJobService.updateEndByIdx(idxList);
                log.info("MainDbScheduler: {}", summary);
            } catch (Exception e) {
                batchLog.fail(e.getClass().getSimpleName() + ": " + e.getMessage());
                log.error("MainDbScheduler: 장비 반영 실패 {}", e.getMessage(), e);
            }
            batchLogService.insert(batchLog);

        } catch (Exception e) {
            // 예외를 삼켜 다음 실행에 영향이 없게 한다
            log.error("MainDbScheduler: {}", e.getMessage(), e);
        }
    }
}
