package com.operation.hub.snowflake.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.operation.hub.snowflake.model.Equipment;
import com.operation.hub.snowflake.model.search.EquipmentCondition;
import com.operation.hub.snowflake.model.excel.EquipmentExcelDownload;

// Main DB 화면 매퍼: siemens_main_db_cfrm 조회 (SQL: mybatis/mapper/snowflake/EquipmentMapper.xml)
@Mapper
public interface EquipmentMapper {

    // 검색 조건에 맞는 전체 건수 (페이징)
    int countAll(EquipmentCondition search);

    // 목록 (한 페이지)
    List<Equipment> findAll(EquipmentCondition search);

    // 엑셀 다운로드: 검색 조건에 맞는 전체 목록 (페이징 없음)
    List<EquipmentExcelDownload> findExcelList(EquipmentCondition search);

    // 장비 한 건 (상세 팝업)
    Equipment findByEquipmentNo(String equipmentNo);

    // 검색 폼의 CS Region 선택값 (화면에 보이는 장비의 값 목록)
    List<String> findCsRegionList();

    // 검색 폼의 Contract Status 선택값 (화면에 보이는 장비의 값 목록)
    List<String> findContractStatusList();
}
