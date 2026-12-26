package com.operation.hub.domain.dispatch724.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import com.operation.hub.domain.dispatch724.service.Dispatch724HistoryService;
import com.operation.hub.enums.DispatchType;
import com.operation.hub.enums.HrType;
import com.operation.hub.enums.MainDbType;
import com.operation.hub.model.DispatchHistory;
import com.operation.hub.model.excel.DispatchHistoryExcelDownload;
import com.operation.hub.model.principal.LoginVO;
import com.operation.hub.model.response.JsonResponse;
import com.operation.hub.model.response.ListResponse;
import com.operation.hub.model.search.DispatchHistoryCondition;
import com.operation.hub.util.ExcelHelper;
import com.operation.hub.validation.OnUpdate;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * 724 CSE Dispatch History: 724 CSE Dispatch 에서 저장한 연락 이력 (CS Webtool CseDispatchHistoryController).
 * 검색 / 엑셀은 로그인한 사용자(Basic) 모두, 수정은 Admin 만.
 */
@Controller
@RequestMapping("/dispatch724/history")
@RequiredArgsConstructor
public class Dispatch724HistoryController {

    private final Dispatch724HistoryService dispatch724HistoryService;
    private final ExcelHelper excelHelper;

    // 화면. 조회 기간의 기본값은 이번 달
    @GetMapping
    public String page(Model model) {
        LocalDate today = LocalDate.now();
        model.addAttribute("firstDate", today.withDayOfMonth(1));
        model.addAttribute("lastDate", today.withDayOfMonth(today.lengthOfMonth()));
        model.addAttribute("blList", MainDbType.BL.values());
        model.addAttribute("regionList", HrType.REGION.values());
        model.addAttribute("reasonList", DispatchType.REASON.values());
        model.addAttribute("resultList", DispatchType.RESULT.values());
        model.addAttribute("managerResultList", DispatchType.MANAGER_RESULT.values());
        return "dispatch724/history";
    }

    @GetMapping("/list")
    public ResponseEntity<JsonResponse<ListResponse<DispatchHistory>>> list(@Validated DispatchHistoryCondition search) {

        List<DispatchHistory> list = dispatch724HistoryService.findAll(search);
        int totalCount = dispatch724HistoryService.countAll(search);

        return ResponseEntity.ok(new JsonResponse<>(new ListResponse<>(list, totalCount, search.getOffset(), search.getLimit())));
    }

    // 엑셀 다운로드: 검색 조건에 맞는 전체 목록
    @GetMapping("/excel")
    public void excel(DispatchHistoryCondition search, HttpServletResponse response) {

        List<DispatchHistoryExcelDownload> list = dispatch724HistoryService.findExcelList(search);
        excelHelper.export(response, DispatchHistoryExcelDownload.class, list);
    }

    // 한 행 수정
    @PostMapping("/update")
    @PreAuthorize("principal.isAdmin()")
    public ResponseEntity<JsonResponse<DispatchHistory.Response>> update(@Validated(OnUpdate.class) @RequestBody DispatchHistory param, @AuthenticationPrincipal LoginVO loginVO) {
        dispatch724HistoryService.update(param, loginVO.getPernr());
        return ResponseEntity.ok(new JsonResponse<>(new DispatchHistory.Response(param.getIdx())));
    }
}
