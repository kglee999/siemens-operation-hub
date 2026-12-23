package com.operation.hub.model.batch;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 52시간 CATSDB 원천 데이터 한 행 (siemens_catsdb). CS Webtool 의 CatsDbVO 중 RPA 가 보내는 값이다.
 * 필드는 컬럼의 camelCase, @JsonProperty 는 RPA 가 보내는 입력 파라미터 이름(#COLUMNS)이다:
 * COUNTER, PERNR, WORKDATE, RAUFNR, AWART, LAEDA, ERSDA, CATSHOURS, BEGUZ, ENDUZ, CreateType, CreateDate, UpdateDate
 */
@Getter
@Setter
@ToString
public class CatsDb {

    // 고유번호 (키)
    @NotEmpty(message = "COUNTER is required")
    @JsonProperty("COUNTER")
    private String counter;

    // 사번
    @NotEmpty(message = "PERNR is required")
    @JsonProperty("PERNR")
    private String pernr;

    // 작업날짜 yyyyMMdd
    @NotEmpty(message = "WORKDATE is required")
    @JsonProperty("WORKDATE")
    private String workdate;

    // Notification 번호 (없을 수 있다)
    @JsonProperty("RAUFNR")
    private String raufnr;

    // 작업자의 타입 (800, 850, 431 ...)
    @JsonProperty("AWART")
    private String awart;

    // 생성날짜 yyyyMMdd
    @JsonProperty("LAEDA")
    private String laeda;

    // 수정날짜 yyyyMMdd
    @JsonProperty("ERSDA")
    private String ersda;

    // 총 일한 시간 (2, 1.5, 1.83 ...)
    @JsonProperty("CATSHOURS")
    private String catshours;

    // 작업 시작시간 HHmmss
    @JsonProperty("BEGUZ")
    private String beguz;

    // 작업 종료시간 HHmmss
    @JsonProperty("ENDUZ")
    private String enduz;

    // 생성타입 (R = RPA, M = MANUAL)
    @JsonProperty("CreateType")
    private String createType;

    // 생성일 yyyyMMdd
    @JsonProperty("CreateDate")
    private String createDate;

    // 수정일 yyyyMMdd
    @JsonProperty("UpdateDate")
    private String updateDate;
}
