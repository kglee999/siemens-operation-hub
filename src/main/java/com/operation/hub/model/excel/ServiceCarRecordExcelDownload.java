package com.operation.hub.model.excel;

import java.math.BigDecimal;

import org.apache.poi.ss.usermodel.CellType;

import com.operation.hub.annotation.ExcelColumn;
import com.operation.hub.annotation.ExcelExport;

import lombok.Data;

// 운행기록부 엑셀 다운로드의 한 행. 열은 화면 목록과 같고, 마지막 행은 합계다
@Data
@ExcelExport(sheetName = "운행기록부", title = "운행기록부")
public class ServiceCarRecordExcelDownload {

    @ExcelColumn(order = 1, title = "사용일자")
    private String useDateNm;
    @ExcelColumn(order = 2, title = "부서")
    private String deptName;
    @ExcelColumn(order = 3, title = "성명")
    private String korName;
    @ExcelColumn(order = 4, title = "주행 전 계기판 거리(km)", cellType = CellType.NUMERIC)
    private BigDecimal beforePanelKm;
    @ExcelColumn(order = 5, title = "주행 후 계기판 거리(km)", cellType = CellType.NUMERIC)
    private BigDecimal afterPanelKm;
    @ExcelColumn(order = 6, title = "주행거리(km)", cellType = CellType.NUMERIC)
    private BigDecimal drivingKm;
    @ExcelColumn(order = 7, title = "출/퇴근용(km)", cellType = CellType.NUMERIC)
    private BigDecimal workKm;
    @ExcelColumn(order = 8, title = "일반업무용(km)", cellType = CellType.NUMERIC)
    private BigDecimal companyWorkKm;
    @ExcelColumn(order = 9, title = "개인업무용(km)", cellType = CellType.NUMERIC)
    private BigDecimal personalWorkKm;
    @ExcelColumn(order = 10, title = "전기차 충전량(kWh)", cellType = CellType.NUMERIC)
    private BigDecimal chargeKwh;
    @ExcelColumn(order = 11, title = "비고")
    private String remark;
}
