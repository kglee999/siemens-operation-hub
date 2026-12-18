package com.operation.hub.snowflake.model.excel;

import java.time.LocalDateTime;

import com.operation.hub.annotation.ExcelColumn;
import com.operation.hub.annotation.ExcelExport;

import lombok.Data;

/**
 * Main DB 엑셀 다운로드의 한 행 (EquipmentMapper.findExcelList). siemens_main_db_cfrm 의 모든 컬럼을 내보낸다.
 * 열 제목은 Snowflake 표시명 (warr_* 컬럼 = "Maint ...", maint_* 컬럼 = "Warr ...").
 * @ExcelColumn 의 order 순서대로 열이 된다. 파일은 util/ExcelHelper 가 만든다.
 */
@Data
@ExcelExport(sheetName = "Main DB", title = "Main DB")
public class EquipmentExcelDownload {

    @ExcelColumn(order = 1, title = "Equipment No")
    private String equipmentNo;

    @ExcelColumn(order = 2, title = "Equipment Name")
    private String equipmentName;

    @ExcelColumn(order = 3, title = "Serial No")
    private String serialNo;

    @ExcelColumn(order = 4, title = "Material No")
    private String materialNo;

    @ExcelColumn(order = 5, title = "Functional Location")
    private String funcLoc;

    @ExcelColumn(order = 6, title = "BL")
    private String bl;

    @ExcelColumn(order = 7, title = "BL sub")
    private String blSub;

    @ExcelColumn(order = 8, title = "CS Region")
    private String csRegion;

    @ExcelColumn(order = 9, title = "Area")
    private String area;

    @ExcelColumn(order = 10, title = "Country")
    private String country;

    @ExcelColumn(order = 11, title = "End User No")
    private String endUserNo;

    @ExcelColumn(order = 12, title = "End User FLOC")
    private String endUserFloc;

    @ExcelColumn(order = 13, title = "End User FLOC KR")
    private String endUserFlocKr;

    @ExcelColumn(order = 14, title = "1st CSE")
    private String cse1;

    @ExcelColumn(order = 15, title = "1st CSE No")
    private String cse1No;

    @ExcelColumn(order = 16, title = "2nd CSE")
    private String cse2;

    @ExcelColumn(order = 17, title = "2nd CSE No")
    private String cse2No;

    @ExcelColumn(order = 18, title = "Active")
    private String active;

    @ExcelColumn(order = 19, title = "Service by")
    private String serviceBy;

    @ExcelColumn(order = 20, title = "Application By")
    private String applicationBy;

    @ExcelColumn(order = 21, title = "Application Type")
    private String applicationType;

    @ExcelColumn(order = 22, title = "Contract Status")
    private String contractStatus;

    @ExcelColumn(order = 23, title = "Contract Type 1")
    private String contractType1;

    @ExcelColumn(order = 24, title = "Warr Start Date")
    private String maintStartDate;

    @ExcelColumn(order = 25, title = "Warr End Date")
    private String maintEndDate;

    @ExcelColumn(order = 26, title = "WARR PM/QM Freq")
    private String mcPmQmFreq;

    @ExcelColumn(order = 27, title = "Maint Start Date")
    private String warrStartDate;

    @ExcelColumn(order = 28, title = "Maint End Date")
    private String warrEndDate;

    @ExcelColumn(order = 29, title = "MC PM/QM Freq")
    private String warrPmQmFreq;

    @ExcelColumn(order = 30, title = "Eos Date")
    private String eosDate;

    @ExcelColumn(order = 31, title = "ISO/In-House/Demo")
    private String isoInHouseDemo;

    @ExcelColumn(order = 32, title = "Inst Noti_IHOT")
    private String instNotiIhot;

    @ExcelColumn(order = 33, title = "Inst Noti_SINT")
    private String instNotiSint;

    @ExcelColumn(order = 34, title = "Project No")
    private String projectNo;

    @ExcelColumn(order = 35, title = "SSM")
    private String ssm;

    @ExcelColumn(order = 36, title = "VIP")
    private String vip;

    @ExcelColumn(order = 37, title = "등록일")
    private LocalDateTime createdAt;

    @ExcelColumn(order = 38, title = "수정일")
    private LocalDateTime updatedAt;
}
