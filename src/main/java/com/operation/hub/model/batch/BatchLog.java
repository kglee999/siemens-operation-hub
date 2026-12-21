package com.operation.hub.model.batch;

import java.time.Duration;
import java.time.LocalDateTime;

import com.operation.hub.enums.BatchType;
import com.operation.hub.enums.ServiceResult;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

/**
 * 배치(수신 작업) 실행 로그 (siemens_batch_log). CS Webtool 의 OpBatchLogVO.
 * 작업을 시작할 때 start 로 만들고, 끝나면 success / fail 로 결과를 넣어 BatchLogService.insert 로 남긴다.
 */
@Getter
@Setter
@ToString
@NoArgsConstructor
public class BatchLog {

    private Long idx;
    // 배치 구분 (BatchType 의 code)
    private String batchType;
    // 결과 (SUCCESS / FAIL)
    private String status;
    // 작업 시작시간
    private LocalDateTime startedAt;
    // 작업 종료시간
    private LocalDateTime endedAt;
    // 소요시간(ms)
    private Long elapsedMs;
    // 처리 결과 요약 (수신 / 등록 / 수정 / 삭제 건수 등)
    private String resultSummary;
    // 실패 사유
    private String errorMessage;
    // 등록자 (수신 주체: SNOWFLAKE, BATCH)
    private String createdBy;

    // 지금 시작하는 배치의 로그
    public static BatchLog start(BatchType batchType, String createdBy) {
        BatchLog log = new BatchLog();
        log.setBatchType(batchType.getCode());
        log.setStartedAt(LocalDateTime.now());
        log.setCreatedBy(createdBy);
        return log;
    }

    // 성공: 처리 요약을 넣는다
    public void success(String resultSummary) {
        this.status = ServiceResult.SUCCESS.name();
        this.resultSummary = resultSummary;
    }

    // 실패: 실패 사유를 넣는다
    public void fail(String errorMessage) {
        this.status = ServiceResult.FAIL.name();
        this.errorMessage = errorMessage;
    }

    // 종료시간과 소요시간을 채운다
    public void end() {
        endedAt = LocalDateTime.now();
        if (startedAt != null) elapsedMs = Duration.between(startedAt, endedAt).toMillis();
    }
}
