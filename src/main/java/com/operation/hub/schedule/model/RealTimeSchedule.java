package com.operation.hub.schedule.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import java.time.LocalDateTime;

@Getter
@Setter
@ToString
public class RealTimeSchedule {

    private Long idx;
    private Long hrIdx;
    private String team;
    private String startDate;
    private String endDate;
    private String startTime;
    private String endTime;
    private String travelTo;
    private String arrivalTo;
    private String workType;
    private String service;
    private Integer standBy;
    private String equipmentName;
    private String hospitalName;
    private String description;
    private String adminName;
    private LocalDateTime updatedAt;
}
