package com.operation.hub.api.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.operation.hub.model.batch.UiMaster;

// RUH 관련 UI 정보 수신 (siemens_ui_master). SQL 은 mybatis/mapper/api/UiMasterMapper.xml
@Mapper
public interface UiMasterMapper {

    // 전체 삭제 (수신 전)
    int deleteAll();

    // 여러 행 등록
    int insert(@Param("list") List<UiMaster> list);
}
