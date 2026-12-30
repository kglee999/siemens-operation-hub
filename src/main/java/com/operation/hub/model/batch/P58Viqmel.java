package com.operation.hub.model.batch;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class P58Viqmel {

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