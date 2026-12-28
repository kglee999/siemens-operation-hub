package com.operation.hub.domain.workHours.service;

import com.operation.hub.domain.workHours.mapper.WorkHoursWeeklyMapper;
import com.operation.hub.model.WorkHoursWeekly;
import com.operation.hub.model.excel.WorkHoursWeeklyExcelDownload;
import com.operation.hub.model.search.WorkHoursWeeklyCondition;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * CSE/Apps 업무현황 (CS Webtool EgnWeeklyService). 가공정보(siemens_catsdb_stats)의 한 주(토 ~ 금) 합계를 보여 준다. 조회만 한다.
 * 근무시간 데이터가 없는 사람도 0 으로 나오고 팀평균에 들어간다 (CS Webtool 과 같다).
 */
@Service
@RequiredArgsConstructor
public class WorkHoursWeeklyService {

    private final WorkHoursWeeklyMapper workHoursWeeklyMapper;

    // CSE/Apps 업무현황
    @Transactional(readOnly = true)
    public List<WorkHoursWeekly> findAll(WorkHoursWeeklyCondition search) {
        return workHoursWeeklyMapper.findAll(search);
    }

    // CSE/Apps 업무현황 엑셀 출력
    @Transactional(readOnly = true)
    public List<WorkHoursWeeklyExcelDownload> findExcelList(WorkHoursWeeklyCondition search) {

        List<WorkHoursWeekly> weeklyList = findAll(search);
        return weeklyList.stream().map(WorkHoursWeeklyExcelDownload::new).toList();
    }
}
