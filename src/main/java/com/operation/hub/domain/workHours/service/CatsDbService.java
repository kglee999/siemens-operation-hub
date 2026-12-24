package com.operation.hub.domain.workHours.service;

import java.util.ArrayList;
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
import com.operation.hub.exception.BusinessException;
import com.operation.hub.model.batch.CatsDb;
import com.operation.hub.util.DateUtil;
import com.operation.hub.domain.workHours.mapper.CatsDbMapper;

import lombok.RequiredArgsConstructor;

/**
 * RPA 52시간 CATSDB 수신 (CS Webtool 의 TestRpaService.updateRPA2). 처리 순서는 장비 정보 수신(MainDbService)과 같다.
 * 받은 목록의 작업날짜 기간(가장 이른 날 ~ 가장 늦은 날)을 지우고 다시 넣은 뒤, 가공정보(siemens_catsdb_stats) 반영 작업을 등록한다.
 * 장비 정보와 달리 전체를 지우지 않는다: RPA 는 한 기간(주)씩 보내므로 받은 기간만 바꾼다.
 */
@Service
@RequiredArgsConstructor
public class CatsDbService {

    // 한 번에 받을 수 있는 최대 건수
    private static final int MAX_ROWS = 50000;
    // 여러 행 SQL 한 번의 최대 건수 (파라미터 수 / 패킷 크기 제한)
    static final int CHUNK = 500;

    private final CatsDbMapper catsDbMapper;
    private final BatchJobService batchJobService;

    // 받은 기간 교체 + 반영 작업 등록 (한 트랜잭션: 실패하면 삭제도 작업 등록도 롤백된다). 처리 건수 요약을 돌려준다
    @Transactional
    public String insert(List<CatsDb> list, String createdBy) {
        // 기간을 정할 수 없으므로 빈 목록은 받지 않는다
        if (CollectionUtils.isEmpty(list)) throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "Request body is empty");
        if (list.size() > MAX_ROWS) {
            throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "Too many rows (max " + MAX_ROWS + ", received " + list.size() + ")");
        }

        Set<String> counters = new HashSet<>();
        String startDate = null;
        String endDate = null;
        for (int i = 0; i < list.size(); i++) {
            CatsDb row = list.get(i);
            if (row == null) throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "[" + i + "] Row is empty");
            if (!StringUtils.hasText(row.getCounter())) throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "[" + i + "] COUNTER is required");
            if (!StringUtils.hasText(row.getPernr())) throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "[" + i + "] PERNR is required");
            if (!StringUtils.hasText(row.getWorkdate())) throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "[" + i + "] WORKDATE is required");

            row.setCounter(row.getCounter().trim());
            row.setPernr(row.getPernr().trim());
            row.setWorkdate(row.getWorkdate().trim());

            // 작업날짜로 지울 기간을 정하므로 날짜가 아닌 값은 받지 않는다 (잘못된 값 하나로 넓은 기간이 지워지지 않게)
            if (!DateUtil.isDate(row.getWorkdate())) {
                throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "[" + i + "] WORKDATE is invalid: " + row.getWorkdate());
            }
            // 고유번호가 키라 같은 값이 두 번 오면 등록할 수 없다
            if (!counters.add(row.getCounter())) {
                throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "[" + i + "] COUNTER is duplicated: " + row.getCounter());
            }

            if (startDate == null || row.getWorkdate().compareTo(startDate) < 0) startDate = row.getWorkdate();
            if (endDate == null || row.getWorkdate().compareTo(endDate) > 0) endDate = row.getWorkdate();
        }

        // 받은 기간 삭제. 작업날짜가 바뀌어 기간 밖에 남은 같은 고유번호도 지운다 (키 중복 방지)
        int deleted = catsDbMapper.deleteByWorkdate(startDate, endDate);
        List<String> counterList = new ArrayList<>(counters);
        for (int from = 0; from < counterList.size(); from += CHUNK) {
            deleted += catsDbMapper.deleteByCounter(counterList.subList(from, Math.min(from + CHUNK, counterList.size())));
        }

        int inserted = 0;
        for (int from = 0; from < list.size(); from += CHUNK) {
            inserted += catsDbMapper.insert(list.subList(from, Math.min(from + CHUNK, list.size())), createdBy);
        }

        // 저장 완료: 반영 작업 등록 (진행전). 가공정보 배치가 이 작업을 보고 siemens_catsdb_stats 에 반영한다
        batchJobService.insert(JobType.CATS_DB.getCode(), createdBy);

        return "수신: " + list.size() + "건 (" + startDate + " ~ " + endDate + "), 삭제: " + deleted + "건, 등록: " + inserted + "건";
    }
}
