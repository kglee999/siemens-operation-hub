package com.operation.hub.serviceCar.model;

import java.math.BigDecimal;
import java.util.List;

import lombok.Data;

// 운행기록부 목록 한 줄: 배정 기간의 하루. 기록이 없는 날도 한 줄이고, 그때 출/퇴근용 / 일반 / 개인업무용은 비어 있다
@Data
public class ServiceCarRecordRow {

    // 사용일자 (yyyyMMdd)
    private String useDate;
    // 화면에 보이는 사용일자: 2026.12.18 (금)
    private String useDateNm;
    private String deptName;
    private String korName;
    // 주행 전 / 후 계기판 거리 (누적 계산)
    private BigDecimal beforePanelKm;
    private BigDecimal afterPanelKm;
    private BigDecimal drivingKm;
    private BigDecimal workKm;
    private BigDecimal companyWorkKm;
    private BigDecimal personalWorkKm;
    private String remark;
    // 입력할 수 있는 날인지 (입력제한 차량은 오늘 기준 1개월 전 ~ 1개월 후)
    private boolean editable;

    // 목록 응답. drivingSum: 총 주행거리, workSum: 업무용 사용거리 (출/퇴근용 + 일반업무용), workRate: 업무사용비율(%)
    public record ListResponse(List<ServiceCarRecordRow> list, BigDecimal drivingSum, BigDecimal workSum, BigDecimal workRate) {}
}
