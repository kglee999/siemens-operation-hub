package com.operation.hub.domain.snowflake.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import com.operation.hub.common.service.BatchJobService;
import com.operation.hub.enums.ErrorCode;
import com.operation.hub.enums.JobType;
import com.operation.hub.domain.snowflake.mapper.MainDbMapper;
import com.operation.hub.model.batch.MainDb;
import com.operation.hub.exception.BusinessException;

import lombok.RequiredArgsConstructor;

/**
 * Snowflake 장비 정보 수신 (CS Webtool 의 OpMainDbService.mainDbSave).
 * 전체 목록을 받아 SOURCE 를 모두 지우고 다시 넣은 뒤, CFRM 반영 작업을 등록한다 (반영은 MainDbScheduler 가 한다).
 */
@Service
@RequiredArgsConstructor
public class MainDbService {

    // 한 번에 받을 수 있는 최대 건수
    private static final int MAX_ROWS = 10000;
    // 여러 행 등록 SQL 한 번의 최대 건수 (파라미터 수 / 패킷 크기 제한)
    static final int CHUNK = 500;

    private final MainDbMapper mainDbMapper;
    private final BatchJobService batchJobService;

    // SOURCE 전체 교체 + 반영 작업 등록 (한 트랜잭션: 실패하면 삭제도 작업 등록도 롤백된다). 처리 건수 요약을 돌려준다
    @Transactional
    public String insertSource(List<MainDb> list, String createdBy) {
        // 빈 목록으로 기존 데이터가 모두 지워지지 않도록 막는다
        if (CollectionUtils.isEmpty(list)) throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "Request body is empty");
        if (list.size() > MAX_ROWS) {
            throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "Too many rows (max " + MAX_ROWS + ", received " + list.size() + ")");
        }

        Set<String> equipmentNos = new HashSet<>();
        for (int i = 0; i < list.size(); i++) {
            MainDb row = list.get(i);
            if (row == null) throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "[" + i + "] Row is empty");
            if (!StringUtils.hasText(row.getEquipmentNo())) throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "[" + i + "] Equipment No is required");

            row.setEquipmentNo(row.getEquipmentNo().trim());
            // 같은 장비가 두 번 오면 반영 배치가 장비를 구분하지 못해 매번 실패하므로 받을 때 막는다 (CS Webtool 에는 없는 검사)
            if (!equipmentNos.add(row.getEquipmentNo())) {
                throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "[" + i + "] Equipment No is duplicated: " + row.getEquipmentNo());
            }
            row.setCreatedBy(createdBy);
        }

        int deleted = mainDbMapper.deleteSourceAll();

        int inserted = 0;
        for (int from = 0; from < list.size(); from += CHUNK) {
            inserted += mainDbMapper.insertSource(list.subList(from, Math.min(from + CHUNK, list.size())));
        }

        // 저장 완료: 반영 작업 등록 (진행전). MainDbScheduler 가 이 작업을 보고 CFRM 에 반영한다
        batchJobService.insert(JobType.SNOW_FLAKE.getCode(), createdBy);

        return "수신: " + list.size() + "건, 삭제: " + deleted + "건, 등록: " + inserted + "건";
    }
}
