package com.operation.hub.snowflake.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.operation.hub.constants.Constant;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * Main DB 화면의 한 행: siemens_main_db_cfrm 한 장비. 필드는 컬럼의 camelCase 다.
 * Snowflake 수신용 MainDb 는 JSON 키가 Snowflake 표시명(@JsonProperty)이라 화면에는 이 VO 를 쓴다.
 * 컬럼과 표시명의 짝은 수신 때와 같다: warr_* 컬럼에는 "Maint ..." 값이, maint_* 컬럼에는 "Warr ..." 값이 들어 있다 (MainDb 참고).
 * 값은 Snowflake 가 보낸 그대로 저장되어 있다 (XSS 필터 제외 경로). 화면은 <c:out> / DataTables 가 출력할 때 이스케이프한다.
 */
@Getter
@Setter
@ToString
public class Equipment {

    // Equipment No (키)
    private String equipmentNo;
    private String equipmentName;
    private String serialNo;
    private String materialNo;
    private String country;
    // "Maint Start / End Date", "MC PM/QM Freq" 값
    private String warrStartDate;
    private String warrEndDate;
    private String warrPmQmFreq;
    // 1st / 2nd CSE 이름과 번호
    private String cse1;
    private String cse1No;
    private String cse2;
    private String cse2No;
    private String endUserNo;
    private String active;
    private String serviceBy;
    private String applicationBy;
    private String applicationType;
    private String area;
    // Functional Location
    private String funcLoc;
    private String bl;
    private String blSub;
    private String csRegion;
    private String contractStatus;
    private String contractType1;
    private String endUserFloc;
    private String endUserFlocKr;
    private String eosDate;
    private String isoInHouseDemo;
    private String instNotiIhot;
    private String instNotiSint;
    // "WARR PM/QM Freq", "Warr Start / End Date" 값
    private String mcPmQmFreq;
    private String maintStartDate;
    private String maintEndDate;
    private String projectNo;
    private String ssm;
    private String vip;
    // 등록 / 수정 일시
    @JsonFormat(pattern = Constant.DATE_TIME_FORMAT)
    private LocalDateTime createdAt;
    @JsonFormat(pattern = Constant.DATE_TIME_FORMAT)
    private LocalDateTime updatedAt;
}
