package com.operation.hub.domain.dispatch724.controller;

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
import org.springframework.web.bind.annotation.RequestParam;

import com.operation.hub.domain.dispatch724.service.Dispatch724CseService;
import com.operation.hub.enums.DispatchType;
import com.operation.hub.model.DispatchEngineer;
import com.operation.hub.model.DispatchEquipment;
import com.operation.hub.model.DispatchSaveRequest;
import com.operation.hub.model.principal.LoginVO;
import com.operation.hub.model.response.JsonResponse;
import com.operation.hub.util.DateUtil;

import lombok.RequiredArgsConstructor;

/**
 * 724 CSE Dispatch: 장비를 조회해 연락할 CSE 를 정하고 연락 결과를 이력으로 저장한다 (CS Webtool CseDispatchController).
 * 장비 / Available CSE List 조회는 로그인한 사용자(Basic) 모두, 저장은 Admin 만.
 */
@Controller
@RequestMapping("/dispatch724/cse")
@RequiredArgsConstructor
public class Dispatch724CseController {

    private final Dispatch724CseService dispatch724CseService;

    // 화면. today: Dispatch Date (운영일). 저장할 때 서버의 운영일과 비교한다
    @GetMapping
    public String page(Model model) {
        model.addAttribute("today", DateUtil.operationDay());
        model.addAttribute("reasonList", DispatchType.REASON.values());
        model.addAttribute("resultList", DispatchType.RESULT.values());
        model.addAttribute("managerResultList", DispatchType.MANAGER_RESULT.values());
        return "dispatch724/cse";
    }

    // 장비 조회. 한 건이면 화면이 바로 쓰고, 여러 건이면 고르게 한다
    @GetMapping("/equipment")
    public ResponseEntity<JsonResponse<List<DispatchEquipment>>> equipment(@RequestParam(required = false) String funcLoc, @RequestParam(required = false) String serialNo) {

        List<DispatchEquipment> list = dispatch724CseService.findEquipmentList(funcLoc, serialNo);
        return ResponseEntity.ok(new JsonResponse<>(list));
    }

    // 장비의 Dispatch 방법과 Available CSE List
    @GetMapping("/engineer")
    public ResponseEntity<JsonResponse<DispatchEngineer.ListResponse>> engineer(@RequestParam String equipmentNo) {

        DispatchEngineer.ListResponse listResponse = dispatch724CseService.findEngineerList(equipmentNo);
        return ResponseEntity.ok(new JsonResponse<>(listResponse));
    }

    // 저장 전 확인: 어제 ~ 오늘 같은 Service (Noti) 의 이력이 있으면 true
    @GetMapping("/noti-check")
    @PreAuthorize("principal.isAdmin()")
    public ResponseEntity<JsonResponse<Boolean>> notiCheck(@RequestParam String serviceNoti) {

        boolean exists = dispatch724CseService.existsRecentNoti(serviceNoti);
        return ResponseEntity.ok(new JsonResponse<>(exists));
    }

    // 저장 (이력 등록). 등록한 이력들의 idx 를 돌려준다
    @PostMapping("/save")
    @PreAuthorize("principal.isAdmin()")
    public ResponseEntity<JsonResponse<DispatchSaveRequest.Response>> save(@Validated @RequestBody DispatchSaveRequest param, @AuthenticationPrincipal LoginVO loginVO) {

        List<Long> idxList = dispatch724CseService.save(param, loginVO.getPernr());
        return ResponseEntity.ok(new JsonResponse<>(new DispatchSaveRequest.Response(idxList)));
    }
}
