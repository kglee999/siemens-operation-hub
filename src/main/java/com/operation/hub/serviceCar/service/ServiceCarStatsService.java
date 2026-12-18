package com.operation.hub.serviceCar.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.operation.hub.enums.ErrorCode;
import com.operation.hub.exception.BusinessException;
import com.operation.hub.serviceCar.mapper.ServiceCarStatsMapper;
import com.operation.hub.serviceCar.model.ServiceCarStatsRow;
import com.operation.hub.serviceCar.model.excel.ServiceCarStatsExcelDownload;
import com.operation.hub.serviceCar.model.search.ServiceCarStatsCondition;
import com.operation.hub.util.DateUtil;
import com.operation.hub.util.StringUtil;

import lombok.RequiredArgsConstructor;

/**
 * 운행기록통계 (CS Webtool ServiceCarStatsService). 배정(차량 + 사용자)마다 기간 안 운행기록의 총 주행거리,
 * 업무용 사용거리, 업무사용비율을 보여 준다. 조회만 한다.
 */
@Service
@RequiredArgsConstructor
public class ServiceCarStatsService {

    // 한 번에 조회할 수 있는 기간 (년)
    private static final int MAX_SEARCH_YEARS = 1;

    private final ServiceCarStatsMapper serviceCarStatsMapper;

    @Transactional(readOnly = true)
    public int countAll(ServiceCarStatsCondition search) {
        prepare(search);
        return serviceCarStatsMapper.countAll(search);
    }

    @Transactional(readOnly = true)
    public List<ServiceCarStatsRow> findAll(ServiceCarStatsCondition search) {
        prepare(search);
        return serviceCarStatsMapper.findAll(search);
    }

    @Transactional(readOnly = true)
    public List<ServiceCarStatsExcelDownload> findExcelList(ServiceCarStatsCondition search) {
        prepare(search);
        return serviceCarStatsMapper.findExcelList(search);
    }

    // 기간이 비어 있으면 이번 과세기간으로 채우고, 날짜와 기간(최대 1년)을 확인한다
    private static void prepare(ServiceCarStatsCondition search) {
        if (StringUtil.blankToNull(search.getFirstDate()) == null) search.setFirstDate(DateUtil.serviceCarFirstDay());
        if (StringUtil.blankToNull(search.getLastDate()) == null) search.setLastDate(DateUtil.serviceCarLastDay());

        String firstDate = search.getFirstDate();
        String lastDate = search.getLastDate();

        if (!DateUtil.isDate(firstDate) || !DateUtil.isDate(lastDate)) throw new BusinessException(ErrorCode.SERVICE_CAR_DATE_INVALID);
        if (firstDate.compareTo(lastDate) > 0 || DateUtil.toDate(firstDate).plusYears(MAX_SEARCH_YEARS).isBefore(DateUtil.toDate(lastDate))) {
            throw new BusinessException(ErrorCode.SERVICE_CAR_STATS_SEARCH_PERIOD_INVALID);
        }
    }
}
