package com.operation.hub.snowflake.model.search;

import com.operation.hub.model.ListSearchRequest;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * Main DB 목록의 검색 조건. 필드 이름은 검색 폼의 input name 과 같다. 비어 있는 조건은 쿼리에서 쓰지 않는다.
 * 페이징 값(offset, limit)은 ListSearchRequest 에서 물려받는다.
 */
@Getter
@Setter
@ToString(callSuper = true)
public class EquipmentCondition extends ListSearchRequest {

    // 포함 검색 (like)
    private String equipmentNo;
    private String equipmentName;
    private String serialNo;
    // Functional Location
    private String funcLoc;
    // End User FLOC / End User FLOC KR
    private String endUser;
    // 1st CSE / 2nd CSE 이름
    private String cse;

    // 일치 검색
    private String bl;
    private String csRegion;
}
