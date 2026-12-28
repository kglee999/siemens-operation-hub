package com.operation.hub.model.excel;

import com.operation.hub.annotation.ExcelRead;

import lombok.Data;

/**
 * 운행기록부 엑셀 업로드의 한 행 (CS Webtool 의 ServiceCarUploadVO). 1행은 제목, 2행은 열 제목, 3행부터 값이다 (CS Webtool 과 같다).
 * 업로드 양식(/service-car/record/excel-upload-sample)은 src/main/resources/excel/guide/siemens_service_car_record_sample.xlsx 다.
 */
@Data
public class ServiceCarRecordExcelUpload {

    @ExcelRead(order = 0, title = "사용일자")
    private String useDate;
    @ExcelRead(order = 1, title = "차량번호")
    private String carNum;
    @ExcelRead(order = 2, title = "주행 전 계기판 거리(km)")
    private Double beforePanelKm;
    @ExcelRead(order = 3, title = "출/퇴근용(km)")
    private Double workKm;
    @ExcelRead(order = 4, title = "일반업무용(km)")
    private Double companyWorkKm;
    @ExcelRead(order = 5, title = "개인업무용(km)")
    private Double personalWorkKm;
    // 전기차만 입력한다. 비어 있으면 입력하지 않은 것(null)으로 저장한다
    @ExcelRead(order = 6, title = "전기차 충전량(kWh)")
    private Double chargeKwh;
    @ExcelRead(order = 7, title = "비고")
    private String remark;
}
