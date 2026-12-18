package com.operation.hub.serviceCar.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.operation.hub.model.JsonResponse;
import com.operation.hub.model.ListResponse;
import com.operation.hub.serviceCar.model.ServiceCarStatsRow;
import com.operation.hub.serviceCar.model.excel.ServiceCarStatsExcelDownload;
import com.operation.hub.serviceCar.model.search.ServiceCarStatsCondition;
import com.operation.hub.serviceCar.service.ServiceCarStatsService;
import com.operation.hub.util.DateUtil;
import com.operation.hub.util.ExcelHelper;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * 운행기록통계 (CS Webtool ServiceCarStatsController). 모두 운행기록부 관리자(car_admin_yn = 1)만 쓸 수 있다.
 * 배정(차량 + 사용자)별 기간 안 운행기록 합계의 조회와 엑셀 다운로드.
 */
@Controller
@RequestMapping("/service-car/stats")
@RequiredArgsConstructor
public class ServiceCarStatsController {

    private final ServiceCarStatsService serviceCarStatsService;
    private final ExcelHelper excelHelper;

    // 화면. 기간의 기본값은 이번 과세기간 (10월 1일 ~ 9월 30일)
    @GetMapping
    @PreAuthorize("principal.isCarAdmin()")
    public String page(Model model) {

        model.addAttribute("firstDate", DateUtil.toInputDate(DateUtil.serviceCarFirstDay()));
        model.addAttribute("lastDate", DateUtil.toInputDate(DateUtil.serviceCarLastDay()));
        return "service-car/stats";
    }

    // 목록 (페이징)
    @GetMapping("/list")
    @PreAuthorize("principal.isCarAdmin()")
    public ResponseEntity<JsonResponse<ListResponse<ServiceCarStatsRow>>> list(@Validated ServiceCarStatsCondition search) {

        List<ServiceCarStatsRow> list = serviceCarStatsService.findAll(search);
        int totalCount = serviceCarStatsService.countAll(search);

        return ResponseEntity.ok(new JsonResponse<>(new ListResponse<>(list, totalCount, search.getOffset(), search.getLimit())));
    }

    // 엑셀 다운로드: 검색 조건에 맞는 전체 목록
    @GetMapping("/excel")
    @PreAuthorize("principal.isCarAdmin()")
    public void excel(ServiceCarStatsCondition search, HttpServletResponse response) {

        List<ServiceCarStatsExcelDownload> excelList = serviceCarStatsService.findExcelList(search);
        excelHelper.export(response, ServiceCarStatsExcelDownload.class, excelList);
    }
}
