package com.operation.hub.common.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.operation.hub.common.mapper.WorkingMapper;
import com.operation.hub.model.batch.WorkingOver;

import lombok.RequiredArgsConstructor;

// 근무시간 체크 (siemens_catsdb_stats)
@Service
@RequiredArgsConstructor
public class WorkingService {

    private final WorkingMapper workingMapper;

    // 한 주의 근무시간 / 연장근무시간이 주의 기준을 넘은 사람. startDate / endDate: 주의 토요일 / 금요일 yyyyMMdd (DateUtil.weekPeriod)
    @Transactional(readOnly = true)
    public List<WorkingOver> findWorkingSendList(String startDate, String endDate) {
        return workingMapper.findWorkingSendList(startDate, endDate);
    }

    // 한 주의 총근무시간이 52시간을 넘은 사람. startDate / endDate: 주의 토요일 / 금요일 yyyyMMdd (DateUtil.weekPeriod)
    @Transactional(readOnly = true)
    public List<WorkingOver> findWeeklyOverList(String startDate, String endDate) {
        return workingMapper.findWeeklyOverList(startDate, endDate);
    }
}
