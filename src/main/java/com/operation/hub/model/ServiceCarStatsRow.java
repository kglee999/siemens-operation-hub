package com.operation.hub.model;

import java.math.BigDecimal;

import lombok.Data;

/**
 * 운행기록통계 목록 한 줄 (ServiceCarStatsMapper.findAll): 배정 하나(차량 + 사용자)의 기간 안 운행기록 합계.
 * 기간 안에 운행기록이 없는 배정은 나오지 않는다. 날짜와 구분 값은 쿼리에서 화면에 보이는 글자로 바꿔 온다.
 */
@Data
public class ServiceCarStatsRow {

    private String carNum;
    private String carType;
    // 회사 / 개인
    private String ownerNm;
    private String pernr;
    private String korName;
    // 총 주행거리
    private BigDecimal drivingSum;
    // 업무용 사용거리 (출/퇴근용 + 일반업무용)
    private BigDecimal workSum;
    // 업무사용비율(%). 총 주행거리가 0 이면 null
    private BigDecimal workRate;
    // 전기차 충전량 합계 (kWh). 기간 안에 입력한 충전량이 없으면 null
    private BigDecimal chargeSum;
    // 취득/개시일, 처분/종료일
    private String startDate;
    private String endDate;
}
