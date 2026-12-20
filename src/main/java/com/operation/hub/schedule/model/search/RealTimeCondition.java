package com.operation.hub.schedule.model.search;

import com.operation.hub.model.ListSearchRequest;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString(callSuper = true)
public class RealTimeCondition extends ListSearchRequest {

    private String date;
    private String team;
    private String region;
    private String mainModality;
}
