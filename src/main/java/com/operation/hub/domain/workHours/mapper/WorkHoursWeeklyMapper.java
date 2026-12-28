package com.operation.hub.domain.workHours.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import com.operation.hub.model.WorkHoursWeekly;
import com.operation.hub.model.search.WorkHoursWeeklyCondition;

// CSE/Apps 업무현황. SQL 은 mybatis/mapper/workHours/WorkHoursWeeklyMapper.xml
@Mapper
public interface WorkHoursWeeklyMapper {

    // 한 주의 사람별 근무시간 합계 (팀, Region, 이름 순서). 팀마다 마지막 행은 팀평균 (average)
    List<WorkHoursWeekly> findAll(WorkHoursWeeklyCondition search);
}
