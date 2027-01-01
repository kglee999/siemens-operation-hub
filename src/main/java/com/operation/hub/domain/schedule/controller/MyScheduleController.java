package com.operation.hub.domain.schedule.controller;

import com.operation.hub.enums.ScheduleType;
import com.operation.hub.model.Schedule;
import com.operation.hub.model.response.JsonResponse;
import com.operation.hub.model.table.DataTablesResponse;
import com.operation.hub.model.principal.LoginVO;
import com.operation.hub.model.ScheduleList;
import com.operation.hub.model.search.MyScheduleCondition;
import com.operation.hub.domain.schedule.service.ScheduleService;
import com.operation.hub.domain.snowflake.service.EquipmentService;
import com.operation.hub.validation.OnCreate;
import com.operation.hub.validation.OnUpdate;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import tools.jackson.databind.json.JsonMapper;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * My Schedule: 로그인 사용자 본인의 스케쥴 (siemens_schedule). 로그인한 사용자(Basic)는 모두 쓸 수 있다.
 * 등록은 CSE / RSC (CSE 화면) 와 APP 팀만 한다 (ScheduleType.formTeam).
 */
@Controller
@RequestMapping("/schedule/my")
@RequiredArgsConstructor
public class MyScheduleController {

    private final ScheduleService scheduleService;
    private final EquipmentService equipmentService;
    private final JsonMapper jsonMapper;

    // 목록 화면
    @GetMapping
    public String page(@AuthenticationPrincipal LoginVO loginVO, Model model) {
        // 스케쥴을 등록하는 팀인지 (아니면 New Schedule 을 숨긴다)
        model.addAttribute("registrable", ScheduleType.formTeam(loginVO.getTeam()) != null);
        return "schedule/my-schedule";
    }

    // 목록 데이터 조회 (DataTables 형식 { draw, recordsTotal, recordsFiltered, data }, 그 달 전체라 페이징 없음)
    @GetMapping("/list")
    @ResponseBody
    public ResponseEntity<DataTablesResponse<ScheduleList>> list(
            @Validated MyScheduleCondition search,
            @AuthenticationPrincipal LoginVO loginVO) {

        List<ScheduleList> list = scheduleService.findAllByMonth(search.getYear(), search.getMonth(), loginVO);
        return ResponseEntity.ok(DataTablesResponse.of(list));
    }

    // 등록 / 수정 팝업. idx 가 있으면 수정 (본인의 스케쥴만). Service 목록과 항목 표시 규칙은 그 스케쥴의 팀 것 (RSC 는 CSE)
    @GetMapping("/form")
    public String form(@RequestParam(required = false) Long idx, @RequestParam(required = false) String date, @AuthenticationPrincipal LoginVO loginVO, Model model) {
        Schedule schedule;
        if (idx == null) {
            schedule = scheduleService.newMy(date, loginVO);
        } else {
            schedule = scheduleService.findMyByIdx(idx, loginVO);
        }
        model.addAttribute("schedule", schedule);
        // 수정 화면의 스크립트가 시간, 장비, 노티를 채우는 값
        model.addAttribute("scheduleJson", jsonMapper.writeValueAsString(schedule));

        Map<String, Object> rules = new LinkedHashMap<>();
        rules.put("team", ScheduleType.formTeam(schedule.getTeam()).getCode());
        rules.put("workService", ScheduleType.WorkType.SERVICE.getCode());
        rules.put("workMobileWork", ScheduleType.WorkType.MOBILE_WORK.getCode());
        rules.put("services", ScheduleType.formRules(schedule.getTeam()));

        model.addAttribute("workTypeList", ScheduleType.WorkType.values());
        model.addAttribute("serviceList", ScheduleType.serviceList(schedule.getTeam()));
        model.addAttribute("rulesJson", jsonMapper.writeValueAsString(rules));

        // On-Call 장비의 CS Sales 담당자 선택 목록
        List<String> csSalesList = equipmentService.findSsmList();
        model.addAttribute("csSalesList", csSalesList);
        return "schedule/my-schedule-form";
    }

    // 등록 (JSON 본문). 담당자 / 팀은 로그인 사용자. 응답의 data 는 { idx: 새로 생긴 idx }
    @PostMapping("/insert")
    public ResponseEntity<JsonResponse<Object>> insert(@Validated(OnCreate.class) @RequestBody Schedule param, @AuthenticationPrincipal LoginVO loginVO) {

        scheduleService.insertMy(param, loginVO);
        return ResponseEntity.ok(new JsonResponse<>(new Schedule.ScheduleResponse(param.getIdx())));
    }

    // 수정 (JSON 본문, idx 필수). 본인의 것이고 잠금 처리되지 않은 것만. 응답의 data 는 { idx: 수정한 idx }
    @PostMapping("/update")
    public ResponseEntity<JsonResponse<Object>> update(@Validated(OnUpdate.class) @RequestBody Schedule param, @AuthenticationPrincipal LoginVO loginVO) {

        scheduleService.updateMy(param, loginVO);
        return ResponseEntity.ok(new JsonResponse<>(new Schedule.ScheduleResponse(param.getIdx())));
    }

    // 삭제 (JSON 본문 { "idx": 1 }). 본인의 것이고 잠금 처리되지 않은 것만
    @PostMapping("/delete")
    public ResponseEntity<JsonResponse<Object>> delete(@RequestBody Schedule param, @AuthenticationPrincipal LoginVO loginVO) {

        scheduleService.deleteMy(param.getIdx(), loginVO);
        return ResponseEntity.ok(new JsonResponse<>(null));
    }
}
