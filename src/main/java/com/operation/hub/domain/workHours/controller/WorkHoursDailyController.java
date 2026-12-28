package com.operation.hub.domain.workHours.controller;

import java.time.LocalDate;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.operation.hub.domain.workHours.service.WorkHoursDailyService;
import com.operation.hub.enums.HrType;
import com.operation.hub.model.WorkHoursDaily;
import com.operation.hub.model.excel.WorkHoursDailyExcelDownload;
import com.operation.hub.model.response.JsonResponse;
import com.operation.hub.model.search.WorkHoursDailyCondition;
import com.operation.hub.util.DateUtil;
import com.operation.hub.util.ExcelHelper;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * CSE/Apps 일별현황 (CS Webtool EgnDailyController): 사람 / 날짜별 정상, 연장 근무시간. 로그인한 사용자(Basic)는 모두 볼 수 있다.
 */
@Controller
@RequestMapping("/work-hours/daily")
@RequiredArgsConstructor
public class WorkHoursDailyController {

    private final WorkHoursDailyService workHoursDailyService;
    private final ExcelHelper excelHelper;

    // 화면. 기간은 이번 달 1일 ~ 말일로 연다
    @GetMapping
    public String page(Model model) {
        WorkHoursDailyCondition search = new WorkHoursDailyCondition();
        prepare(search);
        model.addAttribute("firstDate", DateUtil.toInputDate(search.getFirstDate()));
        model.addAttribute("lastDate", DateUtil.toInputDate(search.getLastDate()));
        model.addAttribute("teamList", HrType.TEAM.values());
        model.addAttribute("regionList", HrType.REGION.values());
        model.addAttribute("mainModalityList", HrType.MODALITY.mainList());
        return "work-hours/daily";
    }

    // 목록. 열로 보여 줄 날짜와 사람별 근무시간
    @GetMapping("/list")
    public ResponseEntity<JsonResponse<WorkHoursDaily.ListResponse>> list(
            @Validated WorkHoursDailyCondition search) {

        prepare(search);
        WorkHoursDaily.ListResponse listResponse = workHoursDailyService.findAll(search);
        return ResponseEntity.ok(new JsonResponse<>(listResponse));
    }

    // 엑셀 다운로드: 화면 목록과 같은 열과 행
    @GetMapping("/excel")
    public void excel(
            @Validated WorkHoursDailyCondition search,
            HttpServletResponse response) {

        prepare(search);
        WorkHoursDaily.ListResponse listResponse = workHoursDailyService.findAll(search);
        WorkHoursDailyExcelDownload excel = new WorkHoursDailyExcelDownload(listResponse);
        excelHelper.export(response, WorkHoursDailyExcelDownload.SHEET_NAME, WorkHoursDailyExcelDownload.TITLE, excel.getHeaderList(), excel.getRowList());
    }

    // 기간이 비었으면 이번 달 1일 / 말일
    private static void prepare(WorkHoursDailyCondition search) {

        LocalDate today = LocalDate.now();
        if (!StringUtils.hasText(search.getFirstDate())) search.setFirstDate(DateUtil.toYmd(today.withDayOfMonth(1)));
        if (!StringUtils.hasText(search.getLastDate())) search.setLastDate(DateUtil.toYmd(today.withDayOfMonth(today.lengthOfMonth())));
    }
}
