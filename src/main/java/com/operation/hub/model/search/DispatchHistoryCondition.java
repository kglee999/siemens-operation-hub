package com.operation.hub.model.search;

import com.operation.hub.annotation.XssUnescape;
import com.operation.hub.enums.MainDbType;
import com.operation.hub.model.request.ListSearchRequest;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 724 CSE Dispatch History 의 검색 조건. 필드 이름은 검색 폼의 input name 과 같다. 비어 있는 조건은 쿼리에서 쓰지 않는다.
 */
@Getter
@Setter
@ToString(callSuper = true)
public class DispatchHistoryCondition extends ListSearchRequest {

    // 조회 기간 (yyyy-MM-dd 또는 yyyyMMdd). 비었거나 날짜가 아니면 이번 달 1일 / 말일 (Dispatch724HistoryService)
    private String firstDate;
    private String lastDate;

    // 검색 BL: MainDbType.BL 의 이름 (ATAX, CT, MI ...). 이력의 BL 원문을 묶어서 비교한다
    private String bl;
    // 장비의 CS Region (SG / RE / RW). 이력의 Serial No 로 장비를 찾아 비교한다
    private String region;

    // 포함 검색 (like)
    @XssUnescape
    private String funcLoc;
    @XssUnescape
    private String serialNo;
    private String serviceNoti;
    private String cseName;
    private String pernr;

    // 일치 검색
    private String dispatch;

    // 선택한 검색 BL (선택 안 했거나 잘못된 값이면 null)
    public MainDbType.BL getBlSearch() {
        return MainDbType.BL.of(bl);
    }
}
