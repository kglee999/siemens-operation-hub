package com.operation.hub.model.search;

import com.operation.hub.annotation.XssUnescape;
import com.operation.hub.model.request.ListSearchRequest;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// CSE/Apps 일별현황 검색 조건. 기간이 비어 있으면 이번 달 1일 ~ 말일. 페이징은 없다 (offset / limit 은 쓰지 않는다)
@Getter
@Setter
@ToString(callSuper = true)
public class WorkHoursDailyCondition extends ListSearchRequest {

    // 기간 (yyyyMMdd). 최대 2개월
    private String firstDate;
    private String lastDate;
    private String team;
    private String region;
    @XssUnescape
    private String mainModality;
    // 엔지니어명 (한글 / 영문, 포함 검색)
    private String korName;

    // 날짜 입력 칸이 보내는 yyyy-MM-dd 도 받는다
    public void setFirstDate(String firstDate) {
        this.firstDate = firstDate == null ? null : firstDate.replace("-", "");
    }

    public void setLastDate(String lastDate) {
        this.lastDate = lastDate == null ? null : lastDate.replace("-", "");
    }
}
