package com.operation.hub.snowflake.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.operation.hub.config.xss.XssEscaper;
import com.operation.hub.enums.ErrorCode;
import com.operation.hub.snowflake.mapper.EquipmentMapper;
import com.operation.hub.snowflake.model.Equipment;
import com.operation.hub.snowflake.model.search.EquipmentCondition;
import com.operation.hub.snowflake.model.excel.EquipmentExcelDownload;
import com.operation.hub.exception.BusinessException;

import lombok.RequiredArgsConstructor;

// Main DB 화면 서비스: siemens_main_db_cfrm 조회 (목록 / 엑셀 / 상세 / 검색 선택값)
@Service
@RequiredArgsConstructor
public class EquipmentService {

    private final EquipmentMapper equipmentMapper;

    @Transactional(readOnly = true)
    public int countAll(EquipmentCondition search) {
        return equipmentMapper.countAll(XssEscaper.unescapeAll(search));
    }

    @Transactional(readOnly = true)
    public List<Equipment> findAll(EquipmentCondition search) {
        return equipmentMapper.findAll(XssEscaper.unescapeAll(search));
    }

    @Transactional(readOnly = true)
    public List<EquipmentExcelDownload> findExcelList(EquipmentCondition search) {
        return equipmentMapper.findExcelList(XssEscaper.unescapeAll(search));
    }

    @Transactional(readOnly = true)
    public Equipment findByEquipmentNo(String equipmentNo) {
        Equipment equipment = equipmentMapper.findByEquipmentNo(XssEscaper.unescape(equipmentNo));

        if (equipment == null) throw new BusinessException(ErrorCode.DATA_NOT_FOUND);
        return equipment;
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
