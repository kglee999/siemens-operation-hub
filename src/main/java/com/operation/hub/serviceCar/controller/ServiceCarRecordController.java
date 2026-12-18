package com.operation.hub.serviceCar.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.core.io.Resource;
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
import org.springframework.web.multipart.MultipartFile;

import com.operation.hub.config.device.Device;
import com.operation.hub.config.xss.XssEscaper;
import com.operation.hub.constants.Constant;
import com.operation.hub.model.JsonResponse;
import com.operation.hub.model.LoginVO;
import com.operation.hub.serviceCar.model.ServiceCarMember;
import com.operation.hub.serviceCar.model.ServiceCarRecord;
import com.operation.hub.serviceCar.model.ServiceCarRecordRow;
import com.operation.hub.serviceCar.model.excel.ServiceCarRecordExcelDownload;
import com.operation.hub.serviceCar.model.excel.ServiceCarRecordExcelUpload;
import com.operation.hub.serviceCar.model.search.ServiceCarRecordCondition;
import com.operation.hub.serviceCar.service.ServiceCarRecordService;
import com.operation.hub.util.DateUtil;
import com.operation.hub.util.ExcelHelper;
import com.operation.hub.util.FileHelper;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;

/**
 * 운행기록부 (CS Webtool ServiceCarRecordController). 로그인한 사람은 누구나 열 수 있고, 자신에게 배정된 차량의 기록만 다룬다
 * (다른 사람의 배정이면 서비스가 SERVICE_CAR_NOT_AUTH 로 막는다).
 */
@Controller
@RequestMapping("/service-car/record")
@RequiredArgsConstructor
public class ServiceCarRecordController {

    private final ServiceCarRecordService serviceCarRecordService;
    private final ExcelHelper excelHelper;
    private final FileHelper fileHelper;

    // 화면. 기간의 기본값은 이번 달 1일 ~ 오늘. 모바일 / 태블릿은 열을 줄인 목록 (CS Webtool 의 isMobile)
    @GetMapping
    public String page(Device device, Model model, @AuthenticationPrincipal LoginVO loginVO) {

        LocalDate today = LocalDate.now();
        List<ServiceCarMember> memberList = serviceCarRecordService.findMemberList(loginVO.getPernr());
        boolean mobile = device.isMobile() || device.isTablet();

        model.addAttribute("mobile", mobile);
        model.addAttribute("memberList", XssEscaper.unescapeAll(memberList));
        model.addAttribute("firstDate", today.withDayOfMonth(1).toString());
        model.addAttribute("lastDate", today.toString());
        return "service-car/record";
    }

    // 목록 (페이징 없음) 과 합계. 응답 data: { list, drivingSum, workSum, workRate }
    @GetMapping("/list")
    public ResponseEntity<JsonResponse<ServiceCarRecordRow.ListResponse>> list(@Validated ServiceCarRecordCondition search, @AuthenticationPrincipal LoginVO loginVO) {

        ServiceCarRecordRow.ListResponse listResponse = serviceCarRecordService.findAll(search, loginVO.getPernr());
        return ResponseEntity.ok(new JsonResponse<>(listResponse));
    }

    // 엑셀 다운로드: 화면과 같은 목록과 합계
    @GetMapping("/excel")
    public void excel(ServiceCarRecordCondition search, @AuthenticationPrincipal LoginVO loginVO, HttpServletResponse response) {

        List<ServiceCarRecordExcelDownload> excelDownloadList = serviceCarRecordService.findExcelList(search, loginVO.getPernr());
        excelHelper.export(response, ServiceCarRecordExcelDownload.class, excelDownloadList);
    }

    // 입력 팝업 조각. memberIdx: 배정 idx, useDate: 사용일자 (yyyyMMdd)
    @GetMapping("/form")
    public String form(@RequestParam Long memberIdx, @RequestParam String useDate, Model model, @AuthenticationPrincipal LoginVO loginVO) {

        ServiceCarMember member = serviceCarRecordService.findMemberByIdx(memberIdx, loginVO.getPernr());
        ServiceCarRecord record = serviceCarRecordService.findByUseDate(member, useDate);
        boolean isFirstDay = serviceCarRecordService.isFirstDay(member, useDate);

        model.addAttribute("record", XssEscaper.unescapeAll(record));
        model.addAttribute("member", XssEscaper.unescapeAll(member));
        model.addAttribute("useDateNm", DateUtil.format(useDate, "yyyy년 MM월 dd일 EEEE"));
        model.addAttribute("firstDay", isFirstDay);
        return "service-car/record-form";
    }

    // 하루치 기록 저장 (JSON 본문). 그 날의 기록이 있으면 고친다
    @PostMapping("/save")
    public ResponseEntity<JsonResponse<Object>> save(@Validated @RequestBody ServiceCarRecord param, @AuthenticationPrincipal LoginVO loginVO) {
        serviceCarRecordService.save(param, loginVO.getPernr());

        ServiceCarRecord.ServiceCarRecordResponse response = new ServiceCarRecord.ServiceCarRecordResponse(param.getIdx());
        return ResponseEntity.ok(new JsonResponse<>(response));
    }

    // 엑셀 업로드 팝업 조각
    @GetMapping("/excel-upload-form")
    public String excelUploadForm() {
        return "service-car/record-excel-upload-form";
    }

    // 엑셀 업로드 양식: src/main/resources/excel/guide/ 의 실제 파일 (열 순서는 ServiceCarRecordExcelUpload 의 @ExcelRead order 와 맞춘다)
    @GetMapping("/excel-upload-sample")
    public ResponseEntity<Resource> excelUploadSample() {
        return fileHelper.download(Constant.SERVICE_CAR_RECORD_EXCEL_SAMPLE);
    }

    // 엑셀 업로드 (multipart, 파일 이름 excelFile). 3행부터 값. 맞는 행은 저장하고, 응답 data 는 저장하지 못한 행의 안내 문구 목록
    @PostMapping("/excel-upload")
    public ResponseEntity<JsonResponse<List<String>>> excelUpload(@RequestParam(required = false) MultipartFile excelFile, @AuthenticationPrincipal LoginVO loginVO) {

        List<ServiceCarRecordExcelUpload> list = excelHelper.read(excelFile, 2, ServiceCarRecordExcelUpload.class);
        List<String> result = serviceCarRecordService.excelUpload(list, loginVO.getPernr());
        return ResponseEntity.ok(new JsonResponse<>(result));
    }
}
