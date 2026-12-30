package com.operation.hub.model.batch;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class UiMaster {

    @JsonProperty("UI Number / Project Info")
    private String uiNumber;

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