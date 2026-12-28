package com.operation.hub.model.search;

import com.operation.hub.annotation.XssUnescape;
import com.operation.hub.model.request.ListSearchRequest;

import java.util.List;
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
    @XssUnescape
    private String mainModality;
    // 볼 사람의 사번 (쉼표로 구분. 724 CSE Dispatch 가 여는 팝업). 있으면 이 순서대로 보여 준다
    private List<String> pernrList;
}
