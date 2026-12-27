package com.operation.hub.common.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.operation.hub.model.batch.BatchJob;

// 배치 작업 체크 (siemens_batch_job). SQL 은 mybatis/mapper/common/BatchJobMapper.xml
@Mapper
public interface BatchJobMapper {

    // 작업 등록 (진행전: processed = 0). startDate / endDate: 받은 데이터의 기간 yyyyMMdd, 없으면 null
    int insert(@Param("type") String type, @Param("startDate") String startDate, @Param("endDate") String endDate,
               @Param("createdBy") String createdBy);

    // 진행전(processed = 0) 작업 목록 (오래된 순). 받은 데이터의 기간은 CATS_DB 만 있다
    List<BatchJob> findJobListByType(String type);

    // 작업 진행완료 (processed = 1). 실행 시작 / 종료 시각은 배치 로그(siemens_batch_log)에 남는다
    int updateEndByIdx(@Param("idxList") List<Long> idxList);
}
