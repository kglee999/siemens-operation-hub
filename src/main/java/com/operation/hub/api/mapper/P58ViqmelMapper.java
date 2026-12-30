package com.operation.hub.api.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.operation.hub.model.batch.P58Viqmel;

// 기존 노티 정보(P58 VIQMEL) 수신 (siemens_p58_viqmel). SQL 은 mybatis/mapper/api/P58ViqmelMapper.xml
@Mapper
public interface P58ViqmelMapper {

    // 전체 삭제 (수신 전)
    int deleteAll();

    // 여러 행 등록
    int insert(@Param("list") List<P58Viqmel> list);
}
