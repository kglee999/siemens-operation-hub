package com.operation.hub.domain.schedule.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import com.operation.hub.model.Schedule;
import com.operation.hub.model.ScheduleList;

// 스케쥴 관리 (siemens_schedule). My Schedule / Team Schedule 이 같이 쓴다. SQL 은 mybatis/mapper/schedule/ScheduleMapper.xml
@Mapper
public interface ScheduleMapper {

    // 스케쥴 월별 조회
    List<ScheduleList> findAllByMonth(@Param("hrIdx") Long hrIdx, @Param("year") String year, @Param("month") String month);

    // 등록. 새로 생긴 idx 는 param.idx 에 채워진다
    int insert(Schedule param);
}
