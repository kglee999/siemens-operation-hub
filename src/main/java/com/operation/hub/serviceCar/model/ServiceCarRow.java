package com.operation.hub.serviceCar.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.operation.hub.constants.Constant;

import lombok.Data;

/**
 * 차량관리 목록 한 줄 (ServiceCarManageMapper.findAll). 차량 하나가 배정된 사용자 수만큼 줄을 차지하고, 배정이 없으면 한 줄이다.
 * 날짜와 구분 값은 쿼리에서 화면에 보이는 글자로 바꿔 온다 (등록 / 수정 일시는 LocalDateTime 을 @JsonFormat 으로).
 */
@Data
public class ServiceCarRow {

    // 차량 idx
    private Long idx;
    // 배정 idx (배정이 없으면 null)
    private Long memberIdx;
    private String carNum;
    private String carType;
    // 회사 / 개인
    private String ownerNm;
    private String contractStartDate;
    private String contractEndDate;
    // 제한 / 미제한
    private String limitYnNm;
    private String pernr;
    private String korName;
    // 취득/개시일, 처분/종료일
    private String startDate;
    private String endDate;
    // 차량의 등록 / 수정 일시
    @JsonFormat(pattern = Constant.DATE_TIME_FORMAT)
    private LocalDateTime createdAt;
    @JsonFormat(pattern = Constant.DATE_TIME_FORMAT)
    private LocalDateTime updatedAt;
}
