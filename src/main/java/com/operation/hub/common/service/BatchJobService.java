package com.operation.hub.common.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import com.operation.hub.common.mapper.BatchJobMapper;

import lombok.RequiredArgsConstructor;

/**
 * 배치 작업 체크 (siemens_batch_job). CS Webtool 의 OpBatchJobService.
 * 수신 쪽이 작업을 등록하고 (진행전), 스케줄러가 진행전 작업을 찾아 처리한 뒤 진행완료로 바꾼다.
 */
@Service
@RequiredArgsConstructor
public class BatchJobService {

    private final BatchJobMapper batchJobMapper;

    // 작업 등록 (진행전). 수신 저장과 같은 트랜잭션에서 불러서, 저장이 롤백되면 작업도 등록되지 않게 한다
    @Transactional
    public int insert(String type, String createdBy) {
        return insert(type, null, null, createdBy);
    }

    // 받은 데이터의 기간(yyyyMMdd)이 있는 작업 등록 (진행전). 기간이 없는 작업(장비 정보)은 위의 insert 를 쓴다
    @Transactional
    public int insert(String type, String startDate, String endDate, String createdBy) {
        return batchJobMapper.insert(type, startDate, endDate, createdBy);
    }

    // 진행전 작업 idx 목록
    @Transactional(readOnly = true)
    public List<Long> findIdxListByType(String type) {
        return batchJobMapper.findIdxListByType(type);
    }

    // 작업 수행 시작 기록
    @Transactional
    public int updateStartByIdx(List<Long> idxList) {
        if (CollectionUtils.isEmpty(idxList)) return 0;
        return batchJobMapper.updateStartByIdx(idxList);
    }

    // 작업 진행완료 기록
    @Transactional
    public int updateEndByIdx(List<Long> idxList) {
        if (CollectionUtils.isEmpty(idxList)) return 0;
        return batchJobMapper.updateEndByIdx(idxList);
    }
}
