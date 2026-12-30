package com.operation.hub.api.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import com.operation.hub.api.mapper.P58ViqmelMapper;
import com.operation.hub.enums.ErrorCode;
import com.operation.hub.exception.BusinessException;
import com.operation.hub.model.batch.P58Viqmel;
import com.operation.hub.util.StringUtil;

import lombok.RequiredArgsConstructor;

/**
 * 기존 노티 정보(P58 VIQMEL) 수신. 처리 순서는 장비 정보 수신(MainDbService)과 같다.
 * 전체 목록을 받아 siemens_p58_viqmel 을 모두 지우고 다시 넣는다. 뒤이어 도는 배치가 없어 작업(siemens_batch_job)은 등록하지 않는다.
 */
@Service
@RequiredArgsConstructor
public class P58ViqmelService {

    // 한 번에 받을 수 있는 최대 건수
    private static final int MAX_ROWS = 50000;
    // 여러 행 등록 SQL 한 번의 최대 건수 (파라미터 수 / 패킷 크기 제한)
    private static final int CHUNK = 500;

    private final P58ViqmelMapper p58ViqmelMapper;

    // 전체 교체 (한 트랜잭션: 실패하면 삭제도 롤백된다). 처리 건수 요약을 돌려준다
    @Transactional
    public String insert(List<P58Viqmel> list) {
        // 빈 목록으로 기존 데이터가 모두 지워지지 않도록 막는다
        if (CollectionUtils.isEmpty(list)) throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "Request body is empty");
        if (list.size() > MAX_ROWS) {
            throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "Too many rows (max " + MAX_ROWS + ", received " + list.size() + ")");
        }

        Set<String> keys = new HashSet<>();
        for (int i = 0; i < list.size(); i++) {
            P58Viqmel row = list.get(i);
            if (row == null) throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "[" + i + "] Row is empty");
            if (!StringUtils.hasText(row.getNotificationNo())) throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "[" + i + "] QMNUM is required");

            row.setNotificationNo(row.getNotificationNo().trim());
            // SAP 가 앞을 0 으로 채워 보내는 장비 번호 / 시리얼 번호는 0 을 떼고 저장한다
            row.setEquipmentNo(StringUtil.removeLeadingZeros(row.getEquipmentNo()));
            row.setSerialNo(StringUtil.removeLeadingZeros(row.getSerialNo()));

            // 노티 번호가 키라 같은 값이 두 번 오면 등록할 수 없다
            if (!keys.add(row.getNotificationNo())) {
                throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "[" + i + "] QMNUM is duplicated: " + row.getNotificationNo());
            }
        }

        int deleted = p58ViqmelMapper.deleteAll();

        int inserted = 0;
        for (int from = 0; from < list.size(); from += CHUNK) {
            int to = Math.min(from + CHUNK, list.size());
            inserted += p58ViqmelMapper.insert(list.subList(from, to));
        }

        return "수신: " + list.size() + "건, 삭제: " + deleted + "건, 등록: " + inserted + "건";
    }
}
