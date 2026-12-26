package com.operation.hub.common.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

// 배치 작업 체크 (siemens_batch_job). SQL 은 mybatis/mapper/common/BatchJobMapper.xml
@Mapper
public interface BatchJobMapper {

    // 작업 등록 (진행전: processed = 0). startDate / endDate: 받은 데이터의 기간 yyyyMMdd, 없으면 null
    int insert(@Param("type") String type, @Param("startDate") String startDate, @Param("endDate") String endDate,
               @Param("createdBy") String createdBy);

    // 진행전(processed = 0) 작업 idx 목록 (오래된 순)
    List<Long> findIdxListByType(String type);

    // 작업 수행 시작 (start_dt 기록)
    int updateStartByIdx(@Param("idxList") List<Long> idxList);

    // 작업 진행완료 (end_dt 기록, processed = 1)
    int updateEndByIdx(@Param("idxList") List<Long> idxList);
}
