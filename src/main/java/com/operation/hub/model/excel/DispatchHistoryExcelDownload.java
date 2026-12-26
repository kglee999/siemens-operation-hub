package com.operation.hub.model.excel;

import java.time.LocalDateTime;

import org.apache.poi.ss.usermodel.CellType;

import com.operation.hub.annotation.ExcelColumn;
import com.operation.hub.annotation.ExcelExport;

import lombok.Data;

// 724 CSE Dispatch History 엑셀 다운로드의 한 행 (Dispatch724HistoryMapper.findExcelList). 열은 화면 목록과 같다
@Data
@ExcelExport(sheetName = "Dispatch History", title = "724 CSE Dispatch History")
public class DispatchHistoryExcelDownload {

    @ExcelColumn(order = 1, title = "Dispatch Date")
    private String date;
    @ExcelColumn(order = 2, title = "BL")
    private String bl;
    @ExcelColumn(order = 3, title = "Hospital Name")
    private String hospitalName;
    @ExcelColumn(order = 4, title = "Equipment Name")
    private String equipmentName;
    @ExcelColumn(order = 5, title = "Functional Location")
    private String funcLoc;
    @ExcelColumn(order = 6, title = "Serial No")
    private String serialNo;
    @ExcelColumn(order = 7, title = "Service(Noti)")
    private String serviceNoti;
    @ExcelColumn(order = 8, title = "순번", cellType = CellType.NUMERIC)
    private Integer seq;
    @ExcelColumn(order = 9, title = "CSE Name")
    private String cseName;
    @ExcelColumn(order = 10, title = "Personnel No")
    private String pernr;
    @ExcelColumn(order = 11, title = "근무시간")
    private String workHour;
    @ExcelColumn(order = 12, title = "연장근무시간")
    private String extraHour;
    @ExcelColumn(order = 13, title = "Dispatch")
    private String dispatch;
    @ExcelColumn(order = 14, title = "불가사유")
    private String reason;
    @ExcelColumn(order = 15, title = "Remark")
    private String remark;
    @ExcelColumn(order = 16, title = "Create Date")
    private LocalDateTime createdAt;
    @ExcelColumn(order = 17, title = "Create by")
    private String createdByNm;
    @ExcelColumn(order = 18, title = "Update by")
    private String updatedByNm;
}
