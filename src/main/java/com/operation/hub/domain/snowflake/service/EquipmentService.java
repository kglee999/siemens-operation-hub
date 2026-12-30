package com.operation.hub.domain.snowflake.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.operation.hub.domain.snowflake.mapper.EquipmentMapper;
import com.operation.hub.model.Equipment;
import com.operation.hub.model.search.EquipmentCondition;
import com.operation.hub.model.search.EquipmentSearchCondition;
import com.operation.hub.model.excel.EquipmentExcelDownload;
import com.operation.hub.util.StringUtil;

import lombok.RequiredArgsConstructor;

// Main DB 화면 서비스: siemens_main_db_cfrm 조회 (목록 / 엑셀 / 검색 선택값)
@Service
@RequiredArgsConstructor
public class EquipmentService {

    private final EquipmentMapper equipmentMapper;

    @Transactional(readOnly = true)
    public int countAll(EquipmentCondition search) {
        return equipmentMapper.countAll(search);
    }

    @Transactional(readOnly = true)
    public List<Equipment> findAll(EquipmentCondition search) {
        return equipmentMapper.findAll(search);
    }

    // 장비 검색 공통: 번호에 검색어가 들어 있는 장비
    @Transactional(readOnly = true)
    public List<Equipment> findSearchList(EquipmentSearchCondition search) {
        search.setSearchKey(StringUtil.trim(search.getSearchKey()));
        return equipmentMapper.findSearchList(search);
    }

    // CS Sales 담당자 이름: 전체 장비의 SSM 을 중복 없이
    @Transactional(readOnly = true)
    public List<String> findSsmList() {
        return equipmentMapper.findSsmList();
    }

    @Transactional(readOnly = true)
    public List<EquipmentExcelDownload> findExcelList(EquipmentCondition search) {
        return equipmentMapper.findExcelList(search);
    }

    @Transactional(readOnly = true)
    public List<String> findCsRegionList() {
        return equipmentMapper.findCsRegionList();
    }

    @Transactional(readOnly = true)
    public List<String> findContractStatusList() {
        return equipmentMapper.findContractStatusList();
    }
}
