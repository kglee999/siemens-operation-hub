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
import com.operation.hub.model.batch.CatsDbSaveRequest;
import com.operation.hub.util.DateUtil;
import com.operation.hub.domain.workHours.mapper.CatsDbMapper;

import lombok.RequiredArgsConstructor;

/**
 * RPA 52시간 CATSDB 수신 (CS Webtool 의 TestRpaService.updateRPA2). 처리 순서는 장비 정보 수신(MainDbService)과 같다.
 * 요청의 기간(start ~ end)을 지우고 받은 목록을 다시 넣은 뒤, 가공정보(siemens_catsdb_stats) 반영 작업을 등록한다.
 * 장비 정보와 달리 전체를 지우지 않는다: RPA 는 한 기간(주)씩 보내므로 받은 기간만 바꾼다.
 */
@Service
@RequiredArgsConstructor
public class CatsDbService {

    // 한 번에 받을 수 있는 최대 건수
    private static final int MAX_ROWS = 50000;
    // 한 번에 받을 수 있는 최대 기간 (개월). 기간을 잘못 보내 넓은 기간이 지워지지 않게
    private static final int MAX_MONTHS = 2;
    // 여러 행 SQL 한 번의 최대 건수 (파라미터 수 / 패킷 크기 제한)
    static final int CHUNK = 500;

    private final CatsDbMapper catsDbMapper;
    private final BatchJobService batchJobService;

    // 받은 기간 교체 + 반영 작업 등록 (한 트랜잭션: 실패하면 삭제도 작업 등록도 롤백된다). 처리 건수 요약을 돌려준다
    @Transactional
    public String insert(CatsDbSaveRequest param, String createdBy) {
        List<CatsDb> list = param == null ? null : param.getList();
        // 빈 목록은 받지 않는다 (RPA 조회 실패로 한 기간이 통째로 지워지지 않게)
        if (CollectionUtils.isEmpty(list)) throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "Request body is empty");
        if (list.size() > MAX_ROWS) {
            throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "Too many rows (max " + MAX_ROWS + ", received " + list.size() + ")");
        }

        String startDate = StringUtils.trimWhitespace(param.getStart());
        String endDate = StringUtils.trimWhitespace(param.getEnd());
        validatePeriod(startDate, endDate);

        Set<String> counters = new HashSet<>();
        for (int i = 0; i < list.size(); i++) {
            CatsDb row = list.get(i);
            if (row == null) throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "[" + i + "] Row is empty");
            if (!StringUtils.hasText(row.getCounter())) throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "[" + i + "] COUNTER is required");
            if (!StringUtils.hasText(row.getPernr())) throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "[" + i + "] PERNR is required");
            if (!StringUtils.hasText(row.getWorkdate())) throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "[" + i + "] WORKDATE is required");

            row.setCounter(row.getCounter().trim());
            row.setPernr(row.getPernr().trim());
            row.setWorkdate(row.getWorkdate().trim());

            if (!DateUtil.isDate(row.getWorkdate())) {
                throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "[" + i + "] WORKDATE is invalid: " + row.getWorkdate());
            }
            // 기간 밖의 행은 다음에 그 기간을 받을 때까지 지워지지 않으므로 받지 않는다
            if (row.getWorkdate().compareTo(startDate) < 0 || row.getWorkdate().compareTo(endDate) > 0) {
                throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID,
                        "[" + i + "] WORKDATE is out of period: " + row.getWorkdate() + " (" + startDate + " ~ " + endDate + ")");
            }
            // 고유번호가 키라 같은 값이 두 번 오면 등록할 수 없다
            if (!counters.add(row.getCounter())) {
                throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "[" + i + "] COUNTER is duplicated: " + row.getCounter());
            }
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

        // 저장 완료: 받은 기간으로 반영 작업 등록 (진행전). 가공정보 배치가 이 작업을 보고 siemens_catsdb_stats 에 반영한다
        batchJobService.insert(JobType.CATS_DB.getCode(), startDate, endDate, createdBy);

        return "수신: " + list.size() + "건 (" + startDate + " ~ " + endDate + "), 삭제: " + deleted + "건, 등록: " + inserted + "건";
    }

    // 지울 기간 확인: 실제 있는 날짜, 시작일 <= 종료일, 최대 MAX_MONTHS 개월 (예: 20261027 ~ 20261226)
    private static void validatePeriod(String startDate, String endDate) {
        if (!DateUtil.isDate(startDate)) throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "start is invalid: " + startDate);
        if (!DateUtil.isDate(endDate)) throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "end is invalid: " + endDate);
        if (startDate.compareTo(endDate) > 0) {
            throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "start is after end: " + startDate + " ~ " + endDate);
        }
        if (!DateUtil.toDate(endDate).isBefore(DateUtil.toDate(startDate).plusMonths(MAX_MONTHS))) {
            throw new BusinessException(ErrorCode.BATCH_PARAM_INVALID, "Period is too long (max " + MAX_MONTHS + " months): " + startDate + " ~ " + endDate);
        }
    }
}
