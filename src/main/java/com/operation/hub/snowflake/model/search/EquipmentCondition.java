package com.operation.hub.snowflake.model.search;

import com.operation.hub.enums.MainDbType;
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
    private String endUserFlocKr;
    private String equipmentName;
    // Functional Location
    private String funcLoc;
    private String serialNo;
    private String equipmentNo;
    private String serviceBy;

    // 검색 BL: MainDbType.MAIN_DB_BL 의 이름 (ATAX, CT, DA, MI ...). 장비의 BL 원문을 묶어서 비교한다
    private String bl;

    // 일치 검색
    private String csRegion;
    private String contractStatus;

    // 선택한 검색 BL (선택 안 했거나 잘못된 값이면 null)
    public MainDbType.MAIN_DB_BL getBlSearch() {
        return MainDbType.MAIN_DB_BL.of(bl);
    }
}
