package com.operation.hub.model.batch;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// 기존에 생성된 노티 한 행 (siemens_p58_viqmel). @JsonProperty 는 API(POST /api/p58-viqmel)로 받는 JSON 의 키(SAP 필드명). 키는 QMNUM
// 여기에 없는 항목이 더 와도 무시하고 정의한 컬럼만 받는다
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
public class P58Viqmel {

    @NotEmpty(message = "QMNUM is required")
    @JsonProperty("QMNUM")
    private String notificationNo;

    @JsonProperty("EQUNR")
    private String equipmentNo;

    @JsonProperty("SERIALNR")
    private String serialNo;

    @JsonProperty("QMTXT")
    private String description;

    @JsonProperty("AUSVN")
    private String creationDate;
}