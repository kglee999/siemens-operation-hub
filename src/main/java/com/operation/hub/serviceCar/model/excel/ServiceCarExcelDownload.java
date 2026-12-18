package com.operation.hub.serviceCar.model.excel;

import java.time.LocalDateTime;

import com.operation.hub.annotation.ExcelColumn;
import com.operation.hub.annotation.ExcelExport;

import lombok.Data;

// 차량관리 엑셀 다운로드의 한 행 (ServiceCarManageMapper.findExcelList). 열은 화면 목록과 같다
@Data
@ExcelExport(sheetName = "차량관리 현황", title = "차량관리 현황")
public class ServiceCarExcelDownload {

    @ExcelColumn(order = 1, title = "차량번호")
    private String carNum;
    @ExcelColumn(order = 2, title = "차종")
    private String carType;
    @ExcelColumn(order = 3, title = "차량구분")
    private String ownerNm;
    @ExcelColumn(order = 4, title = "계약시작일")
    private String contractStartDate;
    @ExcelColumn(order = 5, title = "계약종료일")
    private String contractEndDate;
    @ExcelColumn(order = 6, title = "입력제한(1개월)")
    private String limitYnNm;
    @ExcelColumn(order = 7, title = "차량사용자")
    private String korName;
    @ExcelColumn(order = 8, title = "취득/개시일")
    private String startDate;
    @ExcelColumn(order = 9, title = "처분/종료일")
    private String endDate;
    @ExcelColumn(order = 10, title = "등록일")
    private LocalDateTime createdAt;
    @ExcelColumn(order = 11, title = "수정일")
    private LocalDateTime updatedAt;
}
