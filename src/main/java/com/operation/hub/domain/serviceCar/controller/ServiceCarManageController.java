package com.operation.hub.domain.serviceCar.controller;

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

import com.operation.hub.config.xss.XssEscaper;
import com.operation.hub.enums.ServiceCarType.Owner;
import com.operation.hub.model.response.JsonResponse;
import com.operation.hub.model.response.ListResponse;
import com.operation.hub.model.principal.LoginVO;
import com.operation.hub.model.ServiceCar;
import com.operation.hub.model.ServiceCarMember;
import com.operation.hub.model.ServiceCarRow;
import com.operation.hub.model.ServiceCarUser;
import com.operation.hub.model.excel.ServiceCarExcelDownload;
import com.operation.hub.model.search.ServiceCarCondition;
import com.operation.hub.domain.serviceCar.service.ServiceCarManageService;
import com.operation.hub.util.DateUtil;
import com.operation.hub.util.ExcelHelper;
import com.operation.hub.validation.OnCreate;
import com.operation.hub.validation.OnUpdate;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * 운행기록부 차량관리 (CS Webtool ServiceCarManageController). 모두 운행기록부 관리자(car_admin_yn = 1)만 쓸 수 있다.
 * 차량의 등록 / 수정 / 삭제와 차량 사용자의 배정, 처분/종료, 삭제.
 */
@Controller
@RequestMapping("/service-car/manage")
@RequiredArgsConstructor
public class ServiceCarManageController {

    private final ServiceCarManageService serviceCarManageService;
    private final ExcelHelper excelHelper;

    // 화면
    @GetMapping
    @PreAuthorize("principal.isCarAdmin()")
    public String page() {
        return "service-car/manage";
    }

    // 목록 (페이징)
    @GetMapping("/list")
    @PreAuthorize("principal.isCarAdmin()")
    public ResponseEntity<JsonResponse<ListResponse<ServiceCarRow>>> list(@Validated ServiceCarCondition search) {

        List<ServiceCarRow> list = serviceCarManageService.findAll(search);
        int totalCount = serviceCarManageService.countAll(search);

        return ResponseEntity.ok(new JsonResponse<>(new ListResponse<>(list, totalCount, search.getOffset(), search.getLimit())));
    }

    // 엑셀 다운로드: 검색 조건에 맞는 전체 목록
    @GetMapping("/excel")
    @PreAuthorize("principal.isCarAdmin()")
    public void excel(ServiceCarCondition search, HttpServletResponse response) {

        List<ServiceCarExcelDownload> list = serviceCarManageService.findExcelList(search);
        excelHelper.export(response, ServiceCarExcelDownload.class, list);
    }

    // 차량 등록 / 수정 팝업 조각. idx 가 있으면 수정
    @GetMapping("/form")
    @PreAuthorize("principal.isCarAdmin()")
    public String form(@RequestParam(required = false) Long idx, Model model) {

        if (idx != null) {
            model.addAttribute("car", XssEscaper.unescapeAll(serviceCarManageService.findByIdx(idx)));
        }

        model.addAttribute("ownerList", Owner.values());
        model.addAttribute("today", DateUtil.toInputDate(DateUtil.today()));
        return "service-car/manage-form";
    }

    // 배정할 사용자 확인 (이름 또는 사번). 응답의 data 는 { pernr, korName }
    @GetMapping("/user")
    @PreAuthorize("principal.isCarAdmin()")
    public ResponseEntity<JsonResponse<ServiceCarUser>> user(@RequestParam String keyword) {

        ServiceCarUser user = serviceCarManageService.findUser(keyword);
        return ResponseEntity.ok(new JsonResponse<>(user));
    }

    // 차량 등록 (JSON 본문)
    @PostMapping("/insert")
    @PreAuthorize("principal.isCarAdmin()")
    public ResponseEntity<JsonResponse<Object>> insert(@Validated(OnCreate.class) @RequestBody ServiceCar param, @AuthenticationPrincipal LoginVO loginVO) {
        serviceCarManageService.insert(param, loginVO.getPernr());
        return ResponseEntity.ok(new JsonResponse<>(new ServiceCar.ServiceCarResponse(param.getIdx())));
    }

    // 차량 수정 (JSON 본문, idx 필수)
    @PostMapping("/update")
    @PreAuthorize("principal.isCarAdmin()")
    public ResponseEntity<JsonResponse<Object>> update(@Validated(OnUpdate.class) @RequestBody ServiceCar param, @AuthenticationPrincipal LoginVO loginVO) {
        serviceCarManageService.update(param, loginVO.getPernr());
        return ResponseEntity.ok(new JsonResponse<>(new ServiceCar.ServiceCarResponse(param.getIdx())));
    }

    // 차량 삭제 (JSON 본문 { "idx": 1 })
    @PostMapping("/delete")
    @PreAuthorize("principal.isCarAdmin()")
    public ResponseEntity<JsonResponse<Object>> delete(@RequestBody ServiceCar param, @AuthenticationPrincipal LoginVO loginVO) {
        serviceCarManageService.delete(param.getIdx(), loginVO.getPernr());
        return ResponseEntity.ok(new JsonResponse<>(null));
    }

    // 차량 사용자 처분/종료 팝업 조각. idx: 배정 idx
    @GetMapping("/member/form")
    @PreAuthorize("principal.isCarAdmin()")
    public String memberForm(@RequestParam Long idx, Model model) {
        model.addAttribute("member", XssEscaper.unescapeAll(serviceCarManageService.findMemberByIdx(idx)));
        return "service-car/manage-member-form";
    }

    // 차량 사용자의 취득/개시일, 처분/종료일 수정 (JSON 본문 { idx, startDate, endDate })
    @PostMapping("/member/update")
    @PreAuthorize("principal.isCarAdmin()")
    public ResponseEntity<JsonResponse<Object>> updateMember(@Validated @RequestBody ServiceCarMember param, @AuthenticationPrincipal LoginVO loginVO) {
        serviceCarManageService.updateMember(param, loginVO.getPernr());
        return ResponseEntity.ok(new JsonResponse<>(new ServiceCarMember.ServiceCarMemberResponse(param.getIdx())));
    }

    // 차량 사용자 삭제 (JSON 본문 { "idx": 1 })
    @PostMapping("/member/delete")
    @PreAuthorize("principal.isCarAdmin()")
    public ResponseEntity<JsonResponse<Object>> deleteMember(@RequestBody ServiceCarMember param, @AuthenticationPrincipal LoginVO loginVO) {
        serviceCarManageService.deleteMember(param.getIdx(), loginVO.getPernr());
        return ResponseEntity.ok(new JsonResponse<>(null));
    }
}
