package com.operation.hub.model.response;

import java.util.List;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 페이징 목록 응답. JsonResponse 의 data 로 돌려준다.
 * 예) return ResponseEntity.ok(new JsonResponse<>(new ListResponse<>(list, totalCount, search.getOffset(), search.getLimit())));
 */
@Getter
@Setter
@ToString
public class ListResponse<T> {

    // 이번 페이지의 목록
    private List<T> list;
    // 검색 조건에 맞는 전체 건수
    private int totalCount;
    private int offset;
    private int limit;

    public ListResponse(List<T> list, int totalCount, int offset, int limit) {
        this.list = list;
        this.totalCount = totalCount;
        this.offset = offset;
        this.limit = limit;
    }
}
