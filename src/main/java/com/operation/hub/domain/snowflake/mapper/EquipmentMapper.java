package com.operation.hub.domain.snowflake.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;

import com.operation.hub.model.Equipment;
import com.operation.hub.model.search.EquipmentCondition;
import com.operation.hub.model.search.EquipmentSearchCondition;
import com.operation.hub.model.excel.EquipmentExcelDownload;

// Main DB 화면 매퍼: siemens_main_db_cfrm 조회 (SQL: mybatis/mapper/snowflake/EquipmentMapper.xml)
@Mapper
public interface EquipmentMapper {

    // 검색 조건에 맞는 전체 건수 (페이징)
    int countAll(EquipmentCondition search);

    // 목록 (한 페이지)
    List<Equipment> findAll(EquipmentCondition search);

    // 장비 검색 공통: searchType (FUNC_LOC / SERIAL_NO) 의 번호에 searchKey 가 들어 있는 장비 (최대 limit 건)
    List<Equipment> findSearchList(EquipmentSearchCondition search);

    // 장비번호로 한 건 (스케쥴에 저장할 장비 정보). 없으면 null
    Equipment findByEquipmentNo(String equipmentNo);

    // 엑셀 다운로드: 검색 조건에 맞는 전체 목록 (페이징 없음)
    List<EquipmentExcelDownload> findExcelList(EquipmentCondition search);

    // CS Sales 담당자 이름: 전체 장비의 SSM 을 중복 없이
    List<String> findSsmList();

    // 검색 폼의 CS Region 선택값 (화면에 보이는 장비의 값 목록)
    List<String> findCsRegionList();

    // 검색 폼의 Contract Status 선택값 (화면에 보이는 장비의 값 목록)
    List<String> findContractStatusList();
}
