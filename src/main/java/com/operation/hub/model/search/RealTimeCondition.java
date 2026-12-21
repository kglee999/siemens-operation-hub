package com.operation.hub.model.search;

import com.operation.hub.model.request.ListSearchRequest;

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
