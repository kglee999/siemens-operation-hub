package com.operation.hub.domain.snowflake.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.operation.hub.enums.MainDbType;
import com.operation.hub.model.Equipment;
import com.operation.hub.model.search.EquipmentCondition;
import com.operation.hub.model.search.EquipmentSearchCondition;
import com.operation.hub.model.excel.EquipmentExcelDownload;
import com.operation.hub.domain.snowflake.service.EquipmentService;
import com.operation.hub.model.response.JsonResponse;
import com.operation.hub.model.response.ListResponse;
import com.operation.hub.util.ExcelHelper;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

// Main DB 화면 컨트롤러 (/snowflake/mainDb): 장비 목록 / 엑셀 다운로드
@Controller
@RequestMapping("/snowflake/mainDb")
@RequiredArgsConstructor
public class MainDbController {

    private final EquipmentService equipmentService;
    private final ExcelHelper excelHelper;

    // 화면. 검색 폼의 BL 은 묶은 값(MainDbType.MAIN_DB_BL), CS Region / Contract Status 선택값은 저장된 값에서 가져온다
    @GetMapping
    public String page(Model model) {
        model.addAttribute("blList", MainDbType.MAIN_DB_BL.values());
        model.addAttribute("csRegionList", equipmentService.findCsRegionList());
        model.addAttribute("contractStatusList", equipmentService.findContractStatusList());
        return "snowflake/main-db";
    }

    // 목록 (페이징). 화면의 siemens.dataTable 이 검색 폼 값과 offset / limit 을 쿼리로 보내 한 페이지씩 조회한다
    @GetMapping("/list")
    public ResponseEntity<JsonResponse<ListResponse<Equipment>>> list(@Validated EquipmentCondition search) {

        List<Equipment> list = equipmentService.findAll(search);
        int totalCount = equipmentService.countAll(search);

        ListResponse<Equipment> listResponse = new ListResponse<>(list, totalCount, search.getOffset(), search.getLimit());
        return ResponseEntity.ok(new JsonResponse<>(listResponse));
    }

    // 장비 검색 공통 (assets/js/siemens-equipment.js): Functional Location 또는 Serial No 에 검색어가 들어 있는 장비. 여러 메뉴의 입력 화면이 같이 쓴다
    @GetMapping("/search")
    public ResponseEntity<JsonResponse<List<Equipment>>> search(@Validated EquipmentSearchCondition search) {

        List<Equipment> list = equipmentService.findSearchList(search);
        return ResponseEntity.ok(new JsonResponse<>(list));
    }

    // 엑셀 다운로드: 검색 조건에 맞는 전체 목록, 모든 컬럼 (페이징 없음). 화면에서 siemens.excel.download 로 부른다
    @GetMapping("/excel")
    public void excel(EquipmentCondition search, HttpServletResponse response) {

        List<EquipmentExcelDownload> excelData = equipmentService.findExcelList(search);
        excelHelper.export(response, EquipmentExcelDownload.class, excelData);
    }
}
