package com.operation.hub.domain.schedule.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import com.operation.hub.enums.HrType;
import com.operation.hub.model.response.JsonResponse;
import com.operation.hub.model.principal.LoginVO;
import com.operation.hub.model.RealTimeEvent;
import com.operation.hub.model.search.RealTimeCondition;
import com.operation.hub.domain.schedule.service.RealTimeService;
import com.operation.hub.util.DateUtil;

import lombok.RequiredArgsConstructor;

/**
 * Real-time Monitor: 엔지니어 실시간 일정 현황 (CS Webtool EgnRTimeController). 로그인한 사용자(Basic)는 모두 볼 수 있다.
 * 사람마다 한 줄에 그 날의 스케쥴 (siemens_schedule) 을 시간 막대로 보여 준다.
 */
@Controller
@RequestMapping("/schedule/real-time")
@RequiredArgsConstructor
public class RealTimeController {

    private final RealTimeService realTimeService;

    // 화면. 날짜의 기본값은 오늘
    @GetMapping
    public String page(Model model) {
        model.addAttribute("teamList", HrType.TEAM.values());
        model.addAttribute("regionList", HrType.REGION.values());
        model.addAttribute("mainModalityList", HrType.MODALITY.mainList());
        model.addAttribute("today", DateUtil.toInputDate(DateUtil.today()));
        return "schedule/real-time";
    }

    // 팝업창 (724 CSE Dispatch 의 Real-time Monitor). 메뉴와 검색 조건 없이 date(yyyyMMdd) 의 pernrList(쉼표로 구분한 사번) 만 보여 준다
    @GetMapping("/popup")
    public String popup(@RequestParam(required = false) String date, @RequestParam String pernrList, Model model) {
        model.addAttribute("popup", true);
        model.addAttribute("pernrList", pernrList);
        model.addAttribute("today", DateUtil.toInputDate(DateUtil.isDate(date) ? date : DateUtil.today()));
        return "schedule/real-time";
    }

    // 그 날의 사람과 일정. 응답 data: { now, date, resources, events }. 최종 수정 시각은 Admin 에게만 내려준다
    @GetMapping("/list")
    public ResponseEntity<JsonResponse<RealTimeEvent.ListResponse>> list(@Validated RealTimeCondition search, @AuthenticationPrincipal LoginVO loginVO) {

        RealTimeEvent.ListResponse listResponse = realTimeService.findAll(search, loginVO.isAdmin());
        return ResponseEntity.ok(new JsonResponse<>(listResponse));
    }
}
