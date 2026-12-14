package com.operation.hub.dispatch724.controller;

import java.util.List;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import com.operation.hub.admin.model.HrType;
import com.operation.hub.constants.Constant;
import com.operation.hub.dispatch724.model.search.DutyCondition;
import com.operation.hub.dispatch724.model.DutyRow;
import com.operation.hub.dispatch724.model.DutySaveRequest;
import com.operation.hub.dispatch724.model.excel.DutyExcelUpload;
import com.operation.hub.dispatch724.service.DutyService;
import com.operation.hub.model.JsonResponse;
import com.operation.hub.model.LoginVO;
import com.operation.hub.util.DateUtil;
import com.operation.hub.util.ExcelHelper;
import com.operation.hub.util.FileHelper;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/dispatch724/duty")
@RequiredArgsConstructor
public class DutyController {

    private final DutyService dutyService;
    private final ExcelHelper excelHelper;
    private final FileHelper fileHelper;

    // 당직 관리 화면. Basic 은 자기 Main Modality / Region 의 화면만 (LoginVO.canManageDuty)
    @GetMapping("/{modality}/{region}")
    @PreAuthorize("principal.canManageDuty(#modality, #region)")
    public String page(
            @PathVariable String modality,
            @PathVariable String region, Model model) {

        HrType.MODALITY modalityType = HrType.MODALITY.of(modality);
        HrType.REGION regionType = HrType.REGION.of(region);

        if (modalityType == null || regionType == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);

        model.addAttribute("modality", modalityType.getCode());
        model.addAttribute("region", regionType.getCode());
        model.addAttribute("today", DateUtil.toInputDate(DateUtil.today()));
        return "dispatch724/duty";
    }

    // 저장된 그리드 데이터 조회
    @GetMapping("/list")
    @PreAuthorize("principal.canManageDuty(#search.modality, #search.region)")
    public ResponseEntity<JsonResponse<DutyRow>> list(@Validated DutyCondition search) {

        DutyRow dutyRow = dutyService.findRow(search);
        return ResponseEntity.ok(new JsonResponse<>(dutyRow));
    }

    // 그리드 저장. 응답 data: { idxList } (순번표에 넣은 사람들의 idx)
    @PostMapping("/save")
    public ResponseEntity<JsonResponse<DutySaveRequest.Response>> save(
            @Validated @RequestBody DutySaveRequest param,
            @AuthenticationPrincipal LoginVO loginVO) {

        List<Long> idxList = dutyService.save(param.getList(), loginVO);
        return ResponseEntity.ok(new JsonResponse<>(new DutySaveRequest.Response(idxList)));
    }

    // 엑셀 업로드 팝업 조각
    @GetMapping("/excel-upload-form")
    public String excelUploadForm() {
        return "dispatch724/duty-excel-upload-form";
    }

    // 엑셀 업로드 양식 다운로드
    @GetMapping("/excel-upload-sample")
    public ResponseEntity<Resource> excelUploadSample() {
        return fileHelper.download(Constant.DUTY_EXCEL_SAMPLE);
    }

    // 엑셀 업로드 (multipart, 파일 이름 excelFile). 1행은 열 제목, 2행부터 값. 응답 data: { idxList } (순번표에 넣은 사람들의 idx)
    @PostMapping("/excel-upload")
    public ResponseEntity<JsonResponse<DutySaveRequest.Response>> excelUpload(@RequestParam(required = false) MultipartFile excelFile, @AuthenticationPrincipal LoginVO loginVO) {

        List<DutyExcelUpload> list = excelHelper.read(excelFile, 1, DutyExcelUpload.class);
        List<Long> idxList = dutyService.save(list.stream().map(DutyExcelUpload::toRow).toList(), loginVO);
        return ResponseEntity.ok(new JsonResponse<>(new DutySaveRequest.Response(idxList)));
    }
}
