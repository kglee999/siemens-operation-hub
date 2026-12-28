package com.operation.hub.model.excel;

import java.math.BigDecimal;

import org.apache.poi.ss.usermodel.CellType;

import com.operation.hub.annotation.ExcelColumn;
import com.operation.hub.annotation.ExcelExport;

import lombok.Data;

// 운행기록통계 엑셀 다운로드의 한 행 (ServiceCarStatsMapper.findExcelList). 열은 화면 목록과 같다
@Data
@ExcelExport(sheetName = "운행기록부 통계 현황", title = "운행기록부 통계 현황")
public class ServiceCarStatsExcelDownload {

    @ExcelColumn(order = 1, title = "차량번호")
    private String carNum;
    @ExcelColumn(order = 2, title = "차종")
    private String carType;
    @ExcelColumn(order = 3, title = "차량구분")
    private String ownerNm;
    @ExcelColumn(order = 4, title = "사번")
    private String pernr;
    @ExcelColumn(order = 5, title = "성명")
    private String korName;
    @ExcelColumn(order = 6, title = "총 주행거리 (km)", cellType = CellType.NUMERIC)
    private BigDecimal drivingSum;
    @ExcelColumn(order = 7, title = "업무용 사용거리(km)", cellType = CellType.NUMERIC)
    private BigDecimal workSum;
    @ExcelColumn(order = 8, title = "업무사용비율(%)", cellType = CellType.NUMERIC)
    private BigDecimal workRate;
    @ExcelColumn(order = 9, title = "전기차 충전량(kWh)", cellType = CellType.NUMERIC)
    private BigDecimal chargeSum;
    @ExcelColumn(order = 10, title = "취득/개시일")
    private String startDate;
    @ExcelColumn(order = 11, title = "처분/종료일")
    private String endDate;
}
