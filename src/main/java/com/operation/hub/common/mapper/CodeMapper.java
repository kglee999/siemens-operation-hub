package com.operation.hub.common.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.operation.hub.model.CodeVO;

// 공통 코드 (siemens_code). SQL 은 mybatis/mapper/common/CodeMapper.xml
@Mapper
public interface CodeMapper {

    // 한 타입의 사용 중인 코드 목록 (정렬순서대로)
    List<CodeVO> findCodeList(String type);
}
