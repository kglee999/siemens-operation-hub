package com.operation.hub.admin.model.excel;

import com.operation.hub.annotation.ExcelColumn;
import com.operation.hub.annotation.ExcelExport;

import lombok.Data;

/**
 * HR Table 엑셀 다운로드의 한 행 (HrTableMapper.findExcelList).
 * 코드 값은 쿼리에서 글자로 바꿔 온다 (Company / Role / Access Level 은 공통 코드 이름, Standby / Status 는 ON·OFF / On·Hold).
 * @ExcelColumn 의 order 순서대로 열이 된다. 파일은 util/ExcelHelper 가 만든다.
 */
@Data
@ExcelExport(sheetName = "HR Table", title = "HR Table")
public class HrTableExcelDownload {

    // 사번 (Personnel No)
    @ExcelColumn(order = 1, title = "사번")
    private String pernr;
    @ExcelColumn(order = 2, title = "GID")
    private String gid;
    // 이름 (영문)
    @ExcelColumn(order = 3, title = "이름(영문)")
    private String name;
    // 이름 (한글)
    @ExcelColumn(order = 4, title = "이름(한글)")
    private String korName;
    // 공통 코드 COMPANY 의 이름
    @ExcelColumn(order = 5, title = "Company")
    private String companyNm;
    @ExcelColumn(order = 6, title = "Team")
    private String team;
    @ExcelColumn(order = 7, title = "Region")
    private String region;
    @ExcelColumn(order = 8, title = "Sub Region")
    private String subRegion;
    @ExcelColumn(order = 9, title = "Main Modality")
    private String mainModality;
    @ExcelColumn(order = 10, title = "Sub Modality")
    private String subModality;
    // 공통 코드 ROLE 의 이름
    @ExcelColumn(order = 11, title = "Role")
    private String roleNm;
    @ExcelColumn(order = 12, title = "Mobile")
    private String mobile;
    @ExcelColumn(order = 13, title = "Email")
    private String email;
    // 매니저 이름 (한글, 없으면 영문)
    @ExcelColumn(order = 14, title = "Manager")
    private String managerNm;
    // 공통 코드 AUTH 의 이름
    @ExcelColumn(order = 15, title = "Access Level")
    private String accessLevelNm;
    // ON / OFF
    @ExcelColumn(order = 16, title = "Standby")
    private String standbyYnNm;
    // Standby Off 기간 (yyyyMMdd~yyyyMMdd)
    @ExcelColumn(order = 17, title = "Standby Off")
    private String standbyOffDt;
    // On / Hold
    @ExcelColumn(order = 18, title = "Status")
    private String statusNm;
}
