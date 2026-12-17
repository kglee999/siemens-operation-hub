package com.operation.hub.serviceCar.model.search;

import com.operation.hub.model.ListSearchRequest;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// 차량관리 목록의 검색 조건. 필드 이름은 검색 폼의 input name 과 같다. 비어 있는 조건은 쿼리에서 쓰지 않는다
@Getter
@Setter
@ToString(callSuper = true)
public class ServiceCarCondition extends ListSearchRequest {

    // 차량 소유 구분 (C: 회사, P: 개인)
    private String owner;
    // 차량번호 (포함 검색)
    private String carNum;
    // 차량사용자 이름 또는 사번 (포함 검색)
    private String userNm;
    // 입력제한(1개월). 1: 제한, 0: 미제한
    private Integer limitYn;
}
