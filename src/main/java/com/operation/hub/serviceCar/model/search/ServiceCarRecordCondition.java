package com.operation.hub.serviceCar.model.search;

import com.operation.hub.model.ListSearchRequest;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// 운행기록부 목록의 검색 조건. 필드 이름은 검색 폼의 input name 과 같다. 기간이 비어 있으면 이번 달 1일 ~ 오늘
@Getter
@Setter
@ToString(callSuper = true)
public class ServiceCarRecordCondition extends ListSearchRequest {

    // 선택한 차량의 배정 idx
    private Long memberIdx;
    // 기간 (yyyyMMdd)
    private String firstDate;
    private String lastDate;

    // 날짜 입력 칸이 보내는 yyyy-MM-dd 도 받는다
    public void setFirstDate(String firstDate) {
        this.firstDate = firstDate == null ? null : firstDate.replace("-", "");
    }

    public void setLastDate(String lastDate) {
        this.lastDate = lastDate == null ? null : lastDate.replace("-", "");
    }
}
