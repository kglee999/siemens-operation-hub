package com.operation.hub.model.search;

import com.operation.hub.annotation.XssUnescape;
import com.operation.hub.model.request.ListSearchRequest;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// CSE/Apps 업무현황 검색 조건. 페이징은 없다 (offset / limit 은 쓰지 않는다)
@Getter
@Setter
@ToString(callSuper = true)
public class WorkHoursWeeklyCondition extends ListSearchRequest {

    // 한 주의 토요일 (yyyyMMdd). 다른 요일이면 그 날짜가 속한 주로 맞춘다
    private String startDate;
    // 한 주의 금요일. startDate 로 컨트롤러가 정한다
    private String endDate;
    private String team;
    private String region;
    @XssUnescape
    private String mainModality;
}
