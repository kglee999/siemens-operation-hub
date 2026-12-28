package com.operation.hub.domain.workHours.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.operation.hub.model.WorkHoursDaily;
import com.operation.hub.model.search.WorkHoursDailyCondition;

// CSE/Apps 일별현황. SQL 은 mybatis/mapper/workHours/WorkHoursDailyMapper.xml
@Mapper
public interface WorkHoursDailyMapper {

    // 사람마다 dateList 의 모든 날짜의 근무시간 (사번, 날짜 순서). dateList: yyyyMMdd, 한 건 이상
    List<WorkHoursDaily> findAll(@Param("search") WorkHoursDailyCondition search, @Param("dateList") List<String> dateList);
}
