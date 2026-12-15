package com.operation.hub.schedule.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.operation.hub.model.Schedule;
import com.operation.hub.schedule.model.ScheduleListVO;

// 스케쥴 관리 (siemens_schedule). My Schedule / Team Schedule 이 같이 쓴다. SQL 은 mybatis/mapper/schedule/ScheduleMapper.xml
@Mapper
public interface ScheduleMapper {

    // 스케쥴 월별 조회
    List<ScheduleListVO> findAllByMonth(@Param("hrIdx") Long hrIdx, @Param("year") String year, @Param("month") String month);
}
