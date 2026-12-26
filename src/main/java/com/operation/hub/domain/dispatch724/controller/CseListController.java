package com.operation.hub.domain.dispatch724.controller;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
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
import com.operation.hub.enums.HrType;
import com.operation.hub.model.search.CseEngineerCondition;
import com.operation.hub.model.search.CseListCondition;
import com.operation.hub.model.CseListRow;
import com.operation.hub.model.CseListSaveRequest;
import com.operation.hub.domain.dispatch724.service.CseListService;
import com.operation.hub.enums.DispatchType;
import com.operation.hub.model.response.JsonResponse;
import com.operation.hub.model.principal.LoginVO;
import com.operation.hub.util.DateUtil;
import lombok.RequiredArgsConstructor;
import tools.jackson.databind.json.JsonMapper;

/**
 * 724 CSE List (CS Webtool 의 CseListController, /operation/cseList).
 * 조회는 Basic 이상, 저장은 Admin 이 운영일 당일만 할 수 있다. CS Webtool 은 당직 관리 / 관리자 권한(isDutyAdmin)에 열었다.
 */
@Controller
@RequestMapping("/dispatch724/cse-list")
@RequiredArgsConstructor
public class CseListController {

    private final CseListService cseListService;
    private final JsonMapper jsonMapper;

    // 화면. 그리드의 선택 값(Region, Sub Region, Modality, Dispatch)을 넣는다
    @GetMapping
    public String page(Model model) {
        Map<String, Object> options = new LinkedHashMap<>();
        options.put("regionList", HrType.REGION.codeList());
        options.put("subRegionMap", HrType.SUB_REGION.codeMap());
        options.put("modalityList", HrType.MODALITY.mainCodeList(HrType.TEAM.CSE));
        options.put("dispatchTypeList", DispatchType.TYPE.getList());

        // 화면 스크립트가 data-options 속성에서 읽는다 (JSP 가 <c:out> 으로 이스케이프해 넣는다)
        model.addAttribute("optionsJson", jsonMapper.writeValueAsString(options));
        // 날짜 입력칸의 처음 값: 오늘 (운영일, yyyy-MM-dd)
        model.addAttribute("today", DateUtil.toInputDate(DateUtil.operationDay()));
        return "dispatch724/cse-list";
    }

    // 한 날짜의 배정표 (쿼리 date=yyyyMMdd, 없으면 오늘). data: { date, editable, list }. editable 은 운영일 당일이고 Admin 일 때만 true
    @GetMapping("/list")
    public ResponseEntity<JsonResponse<CseListRow.ListResponse>> list(@Validated CseListCondition search, @AuthenticationPrincipal LoginVO loginVO) {
        String date = CseListService.normalizeDate(search.getDate());

        List<CseListRow> list = cseListService.findRows(date);
        boolean editable = CseListService.isEditableDate(date) && loginVO.isAdmin();

        return ResponseEntity.ok(new JsonResponse<>(new CseListRow.ListResponse(date, editable, list)));
    }

    // Dispatch 를 Rotation 으로 고를 때 1 ~ 8 칸에 채울 이름 (JSON 본문 { region, subRegion, modality })
    @PostMapping("/rotation-cse")
    public ResponseEntity<JsonResponse<List<String>>> rotationCse(@Validated @RequestBody CseEngineerCondition param) {

        List<String> names = cseListService.findRotationNames(param.getRegion(), param.getSubRegion(), param.getModality());
        return ResponseEntity.ok(new JsonResponse<>(names));
    }

    // Dispatch 를 Responsible CSE 로 고를 때 1 칸에 채울 이름: 그 날짜의 724 당직 관리 순번 1 (JSON 본문 { date, region, modality })
    @PostMapping("/responsible-cse")
    public ResponseEntity<JsonResponse<List<String>>> responsibleCse(@Validated @RequestBody CseEngineerCondition param) {

        List<String> names = cseListService.findResponsibleNames(CseListService.normalizeDate(param.getDate()), param.getRegion(), param.getModality());
        return ResponseEntity.ok(new JsonResponse<>(names));
    }

    // 저장 (JSON 본문 { date, list: [{ region, subRegion, modality, dispatchType, engineer1 ~ engineer8 }] }). 응답 data: { idxList }
    @PostMapping("/save")
    @PreAuthorize("principal.isAdmin()")
    public ResponseEntity<JsonResponse<CseListSaveRequest.Response>> save(@Validated @RequestBody CseListSaveRequest param, @AuthenticationPrincipal LoginVO loginVO) {

        List<Long> idxList = cseListService.save(param.getDate(), param.getList(), loginVO.getPernr());
        return ResponseEntity.ok(new JsonResponse<>(new CseListSaveRequest.Response(idxList)));
    }
}
