package com.operation.hub.admin.controller;

import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.time.Year;
import java.util.List;
import java.util.stream.IntStream;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import com.operation.hub.admin.model.HrType;
import com.operation.hub.admin.model.PmtsCondition;
import com.operation.hub.admin.model.PmtsData;
import com.operation.hub.admin.model.PmtsSaveRequest;
import com.operation.hub.admin.model.PmtsType;
import com.operation.hub.admin.model.excel.PmtsExcelUpload;
import com.operation.hub.admin.service.PmtsService;
import com.operation.hub.model.JsonResponse;
import com.operation.hub.util.ExcelHelper;
import lombok.RequiredArgsConstructor;

/**
 * PM/TS 그룹 관리 (CS Webtool 의 AdmPmTsController, /adm/pmts).
 * 대상 CSE 의 월별 PM / TS 그룹을 그리드(Handsontable)에서 고쳐 저장하거나 엑셀로 한꺼번에 올린다.
 * 처리할 수 없는 요청은 서비스가 BusinessException 을 던지고 GlobalExceptionHandler 가 HTTP 400 응답으로 바꾼다.
 */
@Controller
@RequestMapping("/admin/pmts")
@RequiredArgsConstructor
public class PmtsController {

    // 연도 선택의 첫 해 (CS Webtool 과 같다). 마지막 해는 올해 + 5
    private static final int MIN_YEAR = 2025;

    // 엑셀 업로드 양식 파일 (클래스패스, src/main/resources/excel/guide/)
    private static final String EXCEL_SAMPLE = "excel/guide/siemens_pmts_sample.xlsx";

    private final PmtsService pmtsService;
    private final ExcelHelper excelHelper;

    // 화면
    @GetMapping
    public String page(Model model) {
        int thisYear = Year.now().getValue();

        model.addAttribute("years", IntStream.rangeClosed(MIN_YEAR, thisYear + 5).boxed().toList());
        model.addAttribute("thisYear", thisYear);
        model.addAttribute("modalityList", HrType.MODALITY.subList());
        model.addAttribute("regionList", HrType.REGION.values());
        model.addAttribute("pmtsList", PmtsType.values());
        return "admin/pmts";
    }

    // 목록 (대상 전체, 페이징 없음). 화면이 검색 폼 값을 쿼리로 보낸다
    @GetMapping("/list")
    public ResponseEntity<JsonResponse<List<PmtsData>>> list(@Validated PmtsCondition search) {

        List<PmtsData> list = pmtsService.findAll(search);
        return ResponseEntity.ok(new JsonResponse<>(list));
    }

    // 그리드 저장 (JSON 본문 { year, list: [{ hrIdx, month1 ~ month12 }] }). 응답 data: { idxList } (저장한 사람들의 idx)
    @PostMapping("/save")
    public ResponseEntity<JsonResponse<PmtsSaveRequest.Response>> save(@Validated @RequestBody PmtsSaveRequest param, Principal principal) {

        List<Long> idxList = pmtsService.save(param.getYear(), param.getList(), userId(principal));
        return ResponseEntity.ok(new JsonResponse<>(new PmtsSaveRequest.Response(idxList)));
    }

    // 엑셀 업로드 팝업 조각
    @GetMapping("/excel-upload-form")
    public String excelUploadForm() {
        return "admin/pmts-excel-upload-form";
    }

    // 엑셀 업로드 양식: src/main/resources/excel/guide/ 의 실제 파일을 그대로 내려보낸다.
    // 양식을 바꿀 때는 그 파일을 고친다 (열 순서는 PmtsExcelUpload 의 @ExcelRead order 와 맞춘다)
    @GetMapping("/excel-upload-sample")
    public ResponseEntity<Resource> excelUploadSample() {
        Resource file = new ClassPathResource(EXCEL_SAMPLE);
        if (!file.exists()) throw new IllegalStateException("샘플 파일이 없습니다: " + EXCEL_SAMPLE);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(file.getFilename(), StandardCharsets.UTF_8).build().toString())
                .body(file);
    }

    // 엑셀 업로드 (multipart, 파일 이름 excelFile). 1행은 열 제목, 2행부터 값
    @PostMapping("/excel-upload")
    public ResponseEntity<JsonResponse<Object>> excelUpload(@RequestParam(required = false) MultipartFile excelFile, Principal principal) {
        
        List<PmtsExcelUpload> list = excelHelper.read(excelFile, 1, PmtsExcelUpload.class);
        pmtsService.excelUpload(list, userId(principal));
        return ResponseEntity.ok(new JsonResponse<>(null));
    }

    // 등록자로 남길 로그인 사용자. 로그인을 붙이기 전에는 null
    private static String userId(Principal principal) {
        return principal == null ? null : principal.getName();
    }
}
