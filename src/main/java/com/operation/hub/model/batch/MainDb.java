package com.operation.hub.model.batch;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 장비 정보 (siemens_main_db_source / siemens_main_db_cfrm / siemens_main_db_cfrm_del 공통 컬럼). CS Webtool 의 OpMainDbVO.
 * 필드는 컬럼의 camelCase, @JsonProperty 는 Snowflake 가 보내는 JSON 의 키(컬럼 표시명)다.
 * 키와 컬럼의 짝은 CS Webtool 과 같다: "Maint Start / End Date" → warr_start_date / warr_end_date,
 * "Warr Start / End Date" → maint_start_date / maint_end_date, "MC PM/QM Freq" ↔ "WARR PM/QM Freq" 도 서로 바뀌어 있다 (테이블 주석과 반대).
 */
@Getter
@Setter
@ToString
public class MainDb {

    // Equipment No (키)
    @NotEmpty(message = "Equipment No is required")
    @JsonProperty("Equipment No")
    private String equipmentNo;

    @NotEmpty(message = "Equipment Name is required")
    @JsonProperty("Equipment Name")
    private String equipmentName;

    @NotEmpty(message = "Serial No is required")
    @JsonProperty("Serial No")
    private String serialNo;

    @NotEmpty(message = "Material No is required")
    @JsonProperty("Material No")
    private String materialNo;

    @JsonProperty("Country")
    private String country;

    @JsonProperty("Maint Start Date")
    private String warrStartDate;

    @JsonProperty("Maint End Date")
    private String warrEndDate;

    @JsonProperty("MC PM/QM Freq")
    private String warrPmQmFreq;

    @JsonProperty("1st CSE")
    private String cse1;

    @JsonProperty("1st CSE No")
    private String cse1No;

    @JsonProperty("2nd CSE")
    private String cse2;

    @JsonProperty("2nd CSE No")
    private String cse2No;

    @JsonProperty("End User No")
    private String endUserNo;

    @JsonProperty("Active")
    private String active;

    @JsonProperty("Service by")
    private String serviceBy;

    @JsonProperty("Application By")
    private String applicationBy;

    @JsonProperty("Application Type")
    private String applicationType;

    @JsonProperty("Area")
    private String area;

    @JsonProperty("Functional Location")
    private String funcLoc;

    @JsonProperty("BL")
    private String bl;

    @JsonProperty("BL sub")
    private String blSub;

    @JsonProperty("CS Region")
    private String csRegion;

    @JsonProperty("Contract Status")
    private String contractStatus;

    @JsonProperty("Contract Type 1")
    private String contractType1;

    @JsonProperty("End User FLOC")
    private String endUserFloc;

    @JsonProperty("End User FLOC KR")
    private String endUserFlocKr;

    @JsonProperty("Eos Date")
    private String eosDate;

    @JsonProperty("ISO/In-House/Demo")
    private String isoInHouseDemo;

    @JsonProperty("Inst Noti_IHOT")
    private String instNotiIhot;

    @JsonProperty("Inst Noti_SINT")
    private String instNotiSint;

    @JsonProperty("WARR PM/QM Freq")
    private String mcPmQmFreq;

    @JsonProperty("Warr Start Date")
    private String maintStartDate;

    @JsonProperty("Warr End Date")
    private String maintEndDate;

    @JsonProperty("Project No")
    private String projectNo;

    @JsonProperty("SSM")
    private String ssm;

    @JsonProperty("VIP")
    private String vip;

    @JsonProperty("SRS Connection Level")
    private String srsConnectionLevel;

    // 등록일
    private LocalDateTime createdAt;
    // 등록자
    private String createdBy;
    // 수정일 (CFRM)
    private LocalDateTime updatedAt;
    // 수정자 (CFRM)
    private String updatedBy;
}
