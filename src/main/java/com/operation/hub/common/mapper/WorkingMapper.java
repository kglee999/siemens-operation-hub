package com.operation.hub.common.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.operation.hub.model.batch.WorkingOver;

// 근무시간 체크 (siemens_catsdb_stats). SQL 은 mybatis/mapper/common/WorkingMapper.xml
@Mapper
public interface WorkingMapper {

    // 한 주의 근무시간 / 연장근무시간이 주의 기준을 넘은 사람과 그 기준(status). CS Webtool 의 getWorkingSendSmsList. 날짜: yyyyMMdd
    List<WorkingOver> findWorkingSendList(@Param("startDate") String startDate, @Param("endDate") String endDate);

    // 한 주의 총근무시간(근무 + 연장)이 52시간을 넘은 사람. CS Webtool 의 selectWeeklyDataOverEmplNum. 날짜: yyyyMMdd
    List<WorkingOver> findWeeklyOverList(@Param("startDate") String startDate, @Param("endDate") String endDate);
}
