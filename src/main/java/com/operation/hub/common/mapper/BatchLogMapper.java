package com.operation.hub.common.mapper;

import org.apache.ibatis.annotations.Mapper;

import com.operation.hub.model.batch.BatchLog;

// 배치 실행 로그 (siemens_batch_log). SQL 은 mybatis/mapper/common/BatchLogMapper.xml
@Mapper
public interface BatchLogMapper {

    // 로그 등록
    int insert(BatchLog log);
}
