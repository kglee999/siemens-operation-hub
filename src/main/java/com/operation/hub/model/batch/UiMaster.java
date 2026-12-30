package com.operation.hub.model.batch;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotEmpty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// RUH 관련 UI 정보 한 행 (siemens_ui_master). @JsonProperty 는 API(POST /api/ui-master)로 받는 JSON 의 키. 키는 UI Number + Serial Number
// 여기에 없는 항목이 더 와도 무시하고 정의한 컬럼만 받는다
@JsonIgnoreProperties(ignoreUnknown = true)
@Getter
@Setter
@ToString
public class UiMaster {

    @NotEmpty(message = "UI Number / Project Info is required")
    @JsonProperty("UI Number / Project Info")
    private String uiNumber;

    @NotEmpty(message = "Serial Number is required")
    @JsonProperty("Serial Number")
    private String serialNo;

    @JsonProperty("CI Number")
    private String equipmentNo;

    @JsonProperty("Descr of UI/CI Status")
    private String uiStatus;

    @JsonProperty("Notification")
    private String notificationNo;

    @JsonProperty("Project Title")
    private String uiTitle;
}