package com.operation.hub.common.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.operation.hub.common.mapper.BatchLogMapper;
import com.operation.hub.model.BatchLog;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

// 배치 실행 로그 (siemens_batch_log). CS Webtool 의 OpBatchLogService
@Slf4j
@Service
@RequiredArgsConstructor
public class BatchLogService {

    // 처리 요약 / 실패 사유 컬럼 길이
    private static final int RESULT_SUMMARY_MAX = 1000;
    private static final int ERROR_MESSAGE_MAX = 500;

    private final BatchLogMapper batchLogMapper;

    // 로그 저장 (종료시간 / 소요시간도 여기서 채운다).
    // 작업의 트랜잭션과 따로 저장해서 작업이 롤백돼도 로그는 남고, 로그 저장이 실패해도 작업 결과에 영향이 없도록 예외는 서버 로그로만 남긴다
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void insert(BatchLog batchLog) {
        try {
            batchLog.end();
            batchLog.setResultSummary(cut(batchLog.getResultSummary(), RESULT_SUMMARY_MAX));
            batchLog.setErrorMessage(cut(batchLog.getErrorMessage(), ERROR_MESSAGE_MAX));
            batchLogMapper.insert(batchLog);
        } catch (Exception e) {
            log.error("batch log save failed. {}", e.getMessage());
        }
    }

    private static String cut(String text, int max) {
        return text != null && text.length() > max ? text.substring(0, max) : text;
    }
}
