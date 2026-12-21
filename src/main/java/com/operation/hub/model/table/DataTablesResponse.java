package com.operation.hub.model.table;

import java.util.List;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * DataTables 응답 형식 { draw, recordsTotal, recordsFiltered, data }. JsonResponse 로 감싸지 않고 그대로 돌려준다.
 * siemens.dataTable 도 응답의 data 를 목록으로 쓰므로 그대로 받는다.
 * 실패는 다른 API 와 같이 GlobalExceptionHandler 의 JsonResponse (HTTP 400) 로 간다.
 * 예) return ResponseEntity.ok(DataTablesResponse.of(list));                       // 전체 목록 (페이징 없음)
 *     return ResponseEntity.ok(new DataTablesResponse<>(draw, totalCount, list));  // 서버 페이징
 */
@Getter
@Setter
@ToString
public class DataTablesResponse<T> {

    // 요청의 draw 를 그대로 돌려준다 (DataTables 서버 처리 모드에서 응답 순서 확인용, 아니면 0)
    private int draw;
    // 전체 건수
    private long recordsTotal;
    // 검색 조건에 맞는 건수
    private long recordsFiltered;
    // 목록
    private List<T> data;

    public DataTablesResponse(int draw, long totalCount, List<T> data) {
        this.draw = draw;
        this.recordsTotal = totalCount;
        this.recordsFiltered = totalCount;
        this.data = data;
    }

    // 전체 목록을 한 번에 돌려줄 때 (건수 = 목록 크기)
    public static <T> DataTablesResponse<T> of(List<T> data) {
        return new DataTablesResponse<>(0, data.size(), data);
    }
}
