package com.operation.hub.domain.admin.controller;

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
import com.operation.hub.model.HrData;
import com.operation.hub.model.search.HrTableCondition;
import com.operation.hub.model.excel.HrTableExcelDownload;
import com.operation.hub.enums.HrType;
import com.operation.hub.domain.admin.service.HrTableService;
import com.operation.hub.model.response.JsonResponse;
import com.operation.hub.model.principal.LoginVO;
import com.operation.hub.model.response.ListResponse;
import com.operation.hub.common.service.CodeService;
import com.operation.hub.util.ExcelHelper;
import com.operation.hub.validation.OnCreate;
import com.operation.hub.validation.OnUpdate;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * HR Table (사용자 관리). 조회는 Advanced 이상, 추가 / 수정 / 삭제는 Admin.
 * 데이터를 주고받는 주소는 공통 응답 JsonResponse 로 답한다. 처리할 수 없는 요청은 서비스가 BusinessException 을 던지고
 * GlobalExceptionHandler 가 HTTP 400 응답으로 바꾸므로, 여기서는 성공한 경우만 다룬다.
 */
@Controller
@RequestMapping("/admin/hr-table")
@RequiredArgsConstructor
public class HrTableController {

    private final HrTableService hrTableService;
    private final CodeService codeService;
    private final ExcelHelper excelHelper;

    // 화면
    @GetMapping
    @PreAuthorize("principal.isAdvanced()")
    public String page(Model model) {
        model.addAttribute("teamList", HrType.TEAM.values());
        model.addAttribute("regionList", HrType.REGION.values());
        model.addAttribute("mainModalityList", HrType.MODALITY.mainList());
        return "admin/hr-table";
    }

    // 목록 (페이징). 화면의 siemens.dataTable 이 검색 폼 값과 offset / limit 을 쿼리로 보내 한 페이지씩 조회한다
    @GetMapping("/list")
    @PreAuthorize("principal.isAdvanced()")
    public ResponseEntity<JsonResponse<ListResponse<HrData>>> list(@Validated HrTableCondition search) {

        List<HrData> list = hrTableService.findAll(search);
        int totalCount = hrTableService.countAll(search);

        ListResponse<HrData> listResponse = new ListResponse<>(list, totalCount, search.getOffset(), search.getLimit());
        return ResponseEntity.ok(new JsonResponse<>(listResponse));
    }

    // 엑셀 다운로드: 검색 조건에 맞는 전체 목록 (페이징 없음). 화면에서 siemens.excel.download 로 부른다
    @GetMapping("/excel")
    @PreAuthorize("principal.isAdvanced()")
    public void excel(HrTableCondition search, HttpServletResponse response) {

        List<HrTableExcelDownload> excelData = hrTableService.findExcelList(search);
        excelHelper.export(response, HrTableExcelDownload.class, excelData);
    }

    // 등록 / 수정 팝업 조각. idx 가 있으면 수정
    @GetMapping("/form")
    @PreAuthorize("principal.isAdvanced()")
    public String form(@RequestParam(required = false) Long idx, Model model) {

        if (idx != null) {
            HrData hrData = hrTableService.findByIdx(idx);
            model.addAttribute("hrData", hrData);
        }

        List<HrData> managerList = hrTableService.findManagerList();

        model.addAttribute("companyCodes", codeService.findCodeList("COMPANY"));
        model.addAttribute("roleCodes", codeService.findCodeList("ROLE"));
        model.addAttribute("authCodes", codeService.findCodeList("AUTH"));
        model.addAttribute("teamList", HrType.TEAM.values());
        model.addAttribute("regionList", HrType.REGION.values());
        model.addAttribute("subRegionList", HrType.SUB_REGION.values());
        model.addAttribute("mainModalityList", HrType.MODALITY.mainList());
        model.addAttribute("subModalityList", HrType.MODALITY.subList());
        model.addAttribute("managers", managerList);
        return "admin/hr-table-form";
    }

    // 등록 (JSON 본문). 등록할 때만 필수인 항목(OnCreate)까지 검사한다. 응답의 data 는 { idx: 새로 생긴 idx }
    @PostMapping("/insert")
    @PreAuthorize("principal.isAdmin()")
    public ResponseEntity<JsonResponse<Object>> insert(@Validated(OnCreate.class) @RequestBody HrData param, @AuthenticationPrincipal LoginVO loginVO) {
        hrTableService.insert(param, loginVO.getPernr());
        return ResponseEntity.ok(new JsonResponse<>(new HrData.HrDataResponse(param.getIdx())));
    }

    // 수정 (JSON 본문, idx 필수). 수정할 때만 필수인 항목(OnUpdate)까지 검사한다. 응답의 data 는 { idx: 수정한 idx }
    @PostMapping("/update")
    @PreAuthorize("principal.isAdmin()")
    public ResponseEntity<JsonResponse<Object>> update(@Validated(OnUpdate.class) @RequestBody HrData param, @AuthenticationPrincipal LoginVO loginVO) {
        hrTableService.update(param, loginVO.getPernr());
        return ResponseEntity.ok(new JsonResponse<>(new HrData.HrDataResponse(param.getIdx())));
    }

    // 삭제 (JSON 본문 { "idx": 1 })
    @PostMapping("/delete")
    @PreAuthorize("principal.isAdmin()")
    public ResponseEntity<JsonResponse<Object>> delete(@RequestBody HrData param, @AuthenticationPrincipal LoginVO loginVO) {
        hrTableService.delete(param.getIdx(), loginVO.getPernr());
        return ResponseEntity.ok(new JsonResponse<>(null));
    }
}
