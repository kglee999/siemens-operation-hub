package com.operation.hub.serviceCar.model.search;

import com.operation.hub.model.ListSearchRequest;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// 운행기록통계 목록의 검색 조건. 필드 이름은 검색 폼의 input name 과 같다. 기간이 비어 있으면 이번 과세기간 (10월 1일 ~ 9월 30일)
@Getter
@Setter
@ToString(callSuper = true)
public class ServiceCarStatsCondition extends ListSearchRequest {

    // 기간 (yyyyMMdd). 이 기간의 운행기록을 더한다
    private String firstDate;
    private String lastDate;
    // 차량 소유 구분 (C: 회사, P: 개인)
    private String owner;
    // 차량번호 (포함 검색)
    private String carNum;
    // 차량사용자 이름 또는 사번 (포함 검색)
    private String userNm;

    // 날짜 입력 칸이 보내는 yyyy-MM-dd 도 받는다
    public void setFirstDate(String firstDate) {
        this.firstDate = firstDate == null ? null : firstDate.replace("-", "");
    }

    public void setLastDate(String lastDate) {
        this.lastDate = lastDate == null ? null : lastDate.replace("-", "");
    }
}
