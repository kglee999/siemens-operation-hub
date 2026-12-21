package com.operation.hub.model.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 목록 조회 요청의 페이징 값. 화면별 검색 조건 클래스(HrTableCondition 등)가 물려받는다.
 * 쿼리에서는 limit #{limit} offset #{offset} 으로 쓰고, 응답은 ListResponse 로 돌려준다.
 * 화면의 siemens.dataTable (serverPaging: true) 이 페이지를 옮길 때마다 offset / limit 을 보낸다.
 */
@Getter
@Setter
@ToString
public class ListSearchRequest {

    // 한 페이지 건수 기본값 (CS Webtool 의 siemens.admin.pageSize 와 같은 값)
    public static final int DEFAULT_PAGING_SIZE = 100;

    // 조회 시작 위치 (0 부터)
    @Min(0)
    private int offset = 0;

    // 조회 건수
    @Positive
    @Max(1000)
    private int limit = DEFAULT_PAGING_SIZE;
}
