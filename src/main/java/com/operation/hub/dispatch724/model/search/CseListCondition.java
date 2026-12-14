package com.operation.hub.dispatch724.model.search;

import com.operation.hub.model.ListSearchRequest;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// 724 CSE List 목록 조회 조건 (쿼리 date=yyyyMMdd). 비었거나 형식이 다르면 오늘 (운영일, CseListService.normalizeDate). 페이징은 없다
@Getter
@Setter
@ToString(callSuper = true)
public class CseListCondition extends ListSearchRequest {

    private String date;
}
