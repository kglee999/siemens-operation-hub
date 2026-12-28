package com.operation.hub.model;

import java.math.BigDecimal;

import lombok.Data;

// 운행기록부 합계: 배정 하나의 조회 기간 합계 (ServiceCarRecordMapper.findSum). 기록이 없으면 0
@Data
public class ServiceCarRecordSum {

    // 총 주행거리
    private BigDecimal drivingSum = BigDecimal.ZERO;
    // 업무용 사용거리 (출/퇴근용 + 일반업무용)
    private BigDecimal workSum = BigDecimal.ZERO;
    // 업무사용비율(%)
    private BigDecimal workRate = BigDecimal.ZERO;
    // 아래는 엑셀의 합계 줄에만 쓴다: 출/퇴근용, 일반업무용, 개인업무용
    private BigDecimal workKmSum = BigDecimal.ZERO;
    private BigDecimal companyWorkKmSum = BigDecimal.ZERO;
    private BigDecimal personalWorkKmSum = BigDecimal.ZERO;
    // 전기차 충전량 (kWh). 입력한 날이 없으면 null
    private BigDecimal chargeSum;
}
