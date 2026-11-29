package com.operation.hub.admin.model;

import com.operation.hub.annotation.ExcelColumn;
import com.operation.hub.annotation.ExcelExport;
import com.operation.hub.annotation.ValidEnum;
import com.operation.hub.validation.OnCreate;
import com.operation.hub.validation.OnUpdate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 사용자 관리 (siemens_hr_data) 한 건.
 * 컬럼 kor_name 은 필드 korName 으로 자동 매핑된다 (application.yml 의 map-underscore-to-camel-case).
 * 패스워드(passwd)는 화면으로 내보내지 않으므로 여기에 두지 않는다.
 * <p>
 * 저장할 때 값 하나하나의 필수 여부 / 길이 / 허용 값은 여기의 검증 애너테이션이 확인한다 (컨트롤러의 @Validated).
 * 등록할 때만 / 수정할 때만 검사하는 항목은 groups = OnCreate.class / OnUpdate.class 로 구분한다.
 * 여러 항목이 얽힌 확인은 HrTableService 가 한다.
 * <p>
 * 엑셀로 내려받는 항목은 @ExcelColumn 으로 표시한다 (order 순서대로 열이 된다). 파일은 util/ExcelHelper 가 만든다.
 */
@Data
@ExcelExport(sheetName = "HR Table", title = "HR Table")
public class HrData {

    // 수정할 때만 필수
    @NotNull(groups = OnUpdate.class, message = "수정할 사용자가 없습니다.")
    private Long idx;
    // 사번 (Personnel No)
    @NotBlank(message = "사번을 입력하세요.")
    @Size(max = 8, message = "사번은 8자까지 입력할 수 있습니다.")
    @ExcelColumn(order = 1, title = "사번")
    private String pernr;
    @Size(max = 10, message = "GID 는 10자까지 입력할 수 있습니다.")
    @ExcelColumn(order = 2, title = "GID")
    private String gid;
    // 이름 (영문)
    @Size(max = 50, message = "이름(영문)은 50자까지 입력할 수 있습니다.")
    @ExcelColumn(order = 3, title = "이름(영문)")
    private String name;
    // 이름 (한글)
    @NotBlank(message = "이름(한글)을 입력하세요.")
    @Size(max = 50, message = "이름(한글)은 50자까지 입력할 수 있습니다.")
    @ExcelColumn(order = 4, title = "이름(한글)")
    private String korName;
    // 공통 코드 COMPANY. Company, Team 은 등록할 때만 필수다 (수정에서는 바꾸지 않는 값이라 보내지 않는다)
    @NotBlank(groups = OnCreate.class, message = "Company 를 선택하세요.")
    private String company;
    @NotBlank(groups = OnCreate.class, message = "Team 을 선택하세요.")
    @ValidEnum(enumClass = HrType.TEAM.class, message = "Team 값이 올바르지 않습니다.")
    @ExcelColumn(order = 6, title = "Team")
    private String team;
    @ValidEnum(enumClass = HrType.REGION.class, message = "Region 값이 올바르지 않습니다.")
    @ExcelColumn(order = 7, title = "Region")
    private String region;
    @ValidEnum(enumClass = HrType.SUB_REGION.class, message = "Sub Region 값이 올바르지 않습니다.")
    @ExcelColumn(order = 8, title = "Sub Region")
    private String subRegion;
    @ValidEnum(enumClass = HrType.MODALITY.class, message = "Main Modality 값이 올바르지 않습니다.")
    @ExcelColumn(order = 9, title = "Main Modality")
    private String mainModality;
    @ValidEnum(enumClass = HrType.MODALITY.class, message = "Sub Modality 값이 올바르지 않습니다.")
    @ExcelColumn(order = 10, title = "Sub Modality")
    private String subModality;
    // 공통 코드 ROLE
    @NotBlank(message = "Role 을 선택하세요.")
    private String role;
    @Size(max = 50, message = "Mobile 은 50자까지 입력할 수 있습니다.")
    @ExcelColumn(order = 12, title = "Mobile")
    private String mobile;
    @Size(max = 100, message = "E-mail 은 100자까지 입력할 수 있습니다.")
    @ExcelColumn(order = 13, title = "Email")
    private String email;
    // 매니저의 idx (siemens_hr_data.idx)
    private Long manager;
    // 접근 권한: 공통 코드 AUTH
    private String accessLevel;
    // 0: off, 1: on
    private Integer standbyYn;
    // standby off 기간 (yyyyMMdd)
    @Pattern(regexp = "^(\\d{8})?$", message = "724 Off 설정 기간의 날짜가 올바르지 않습니다.")
    private String standbyOffStartDt;
    @Pattern(regexp = "^(\\d{8})?$", message = "724 Off 설정 기간의 날짜가 올바르지 않습니다.")
    private String standbyOffEndDt;
    // 0: Hold, 1: On
    private Integer status;
    private String createdBy;
    private String updatedBy;

    // 목록 조회에서만 채워지는 이름 (공통 코드 / 매니저 조인)
    @ExcelColumn(order = 5, title = "Company")
    private String companyNm;
    @ExcelColumn(order = 11, title = "Role")
    private String roleNm;
    @ExcelColumn(order = 15, title = "Access Level")
    private String accessLevelNm;
    @ExcelColumn(order = 14, title = "Manager")
    private String managerNm;

    // 엑셀 조회(findExcelList)에서만 채워지는 글자 값: Standby (ON / OFF), Standby Off 기간 (yyyyMMdd~yyyyMMdd), Status (On / Hold)
    @ExcelColumn(order = 16, title = "Standby")
    private String standbyYnNm;
    @ExcelColumn(order = 17, title = "Standby Off")
    private String standbyOffDt;
    @ExcelColumn(order = 18, title = "Status")
    private String statusNm;

    // standby off 시작일 / 종료일을 날짜 입력 칸(input type=date)에 넣는 yyyy-MM-dd 로 (화면: hrData.standbyOffStartDate)
    public String getStandbyOffStartDate() {
        return toDate(standbyOffStartDt);
    }

    public String getStandbyOffEndDate() {
        return toDate(standbyOffEndDt);
    }

    // yyyyMMdd → yyyy-MM-dd. 여덟 자리가 아니면 그대로 돌려준다
    private static String toDate(String yyyyMMdd) {
        if (yyyyMMdd == null || yyyyMMdd.length() != 8) return yyyyMMdd;
        return yyyyMMdd.substring(0, 4) + "-" + yyyyMMdd.substring(4, 6) + "-" + yyyyMMdd.substring(6);
    }

    // 등록 / 수정 응답 (JsonResponse 의 data): 저장한 사용자의 idx. 등록이면 새로 생긴 idx 다 (showcle 의 TodoRequest.TodoResponse 와 같은 방식)
    public record HrDataResponse(long idx) {}
}
