package com.operation.hub.dispatch.model;

import lombok.Data;

// 724 CSE List 목록 조회 조건 (쿼리 date=yyyyMMdd). 비었거나 형식이 다르면 오늘 (운영일, CseListService.normalizeDate)
@Data
public class CseListCondition {

    private String date;
}
