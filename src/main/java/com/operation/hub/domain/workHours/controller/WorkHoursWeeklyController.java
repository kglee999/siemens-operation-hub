package com.operation.hub.domain.workHours.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.operation.hub.domain.workHours.service.WorkHoursWeeklyService;
import com.operation.hub.enums.CatsDbType;
import com.operation.hub.enums.HrType;
import com.operation.hub.model.WorkHoursWeekly;
import com.operation.hub.model.excel.WorkHoursWeeklyExcelDownload;
import com.operation.hub.model.response.JsonResponse;
import com.operation.hub.model.search.WorkHoursWeeklyCondition;
import com.operation.hub.util.DateUtil;
import com.operation.hub.util.ExcelHelper;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * CSE/Apps 업무현황 (CS Webtool EgnWeeklyController): 한 주(토 ~ 금)의 사람별 근무시간과 팀평균. 로그인한 사용자(Basic)는 모두 볼 수 있다.
 */
@Controller
@RequestMapping("/work-hours/weekly")
@RequiredArgsConstructor
public class WorkHoursWeeklyController {

    private final WorkHoursWeeklyService workHoursWeeklyService;
    private final ExcelHelper excelHelper;

    // 화면
    @GetMapping
    public String page(Model model) {
        model.addAttribute("teamList", HrType.TEAM.values());
        model.addAttribute("regionList", HrType.REGION.values());
        model.addAttribute("mainModalityList", HrType.MODALITY.mainList());
        model.addAttribute("earlyWarning", CatsDbType.WARNING.EARLY_WARNING);
        model.addAttribute("warning", CatsDbType.WARNING.WARNING);
        return "work-hours/weekly";
    }

    // 목록. 팀마다 마지막 행은 팀평균 (average = true)
    @GetMapping("/list")
    public ResponseEntity<JsonResponse<List<WorkHoursWeekly>>> list(
            @Validated WorkHoursWeeklyCondition search) {

        prepare(search);
        List<WorkHoursWeekly> list = workHoursWeeklyService.findAll(search);
        return ResponseEntity.ok(new JsonResponse<>(list));
    }

    // 엑셀 다운로드: 화면 목록과 같은 행 (팀평균 포함)
    @GetMapping("/excel")
    public void excel(
            @Validated WorkHoursWeeklyCondition search,
            HttpServletResponse response) {

        prepare(search);
        List<WorkHoursWeeklyExcelDownload> list = workHoursWeeklyService.findExcelList(search);
        excelHelper.export(response, WorkHoursWeeklyExcelDownload.class, list);
    }

    // 고른 날짜가 속한 한 주(토 ~ 금)로 맞춘다. 비었거나 날짜가 아니면 이번 주
    private static void prepare(WorkHoursWeeklyCondition search) {

        String[] week = DateUtil.weekPeriod(DateUtil.isDate(search.getStartDate()) ? search.getStartDate() : DateUtil.today());
        search.setStartDate(week[0]);
        search.setEndDate(week[1]);
    }
}
