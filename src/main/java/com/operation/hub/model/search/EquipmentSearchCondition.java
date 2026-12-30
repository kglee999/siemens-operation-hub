package com.operation.hub.model.search;

import com.operation.hub.model.request.ListSearchRequest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 장비 검색 공통 조건 (assets/js/siemens-equipment.js 가 보낸다). 번호에 검색어가 들어 있는 장비를 찾는다.
 * 페이징은 없고, limit(기본 100)은 최대 건수로만 쓴다.
 */
@Getter
@Setter
@ToString(callSuper = true)
public class EquipmentSearchCondition extends ListSearchRequest {

    // 검색 구분 (ScheduleType.SearchType 의 이름. DUMMY 는 직접 입력이라 검색하지 않는다)
    @NotBlank(message = "검색 구분을 선택하세요.")
    @Pattern(regexp = "^(FUNC_LOC|SERIAL_NO)?$", message = "검색 구분이 올바르지 않습니다.")
    private String searchType;

    // 검색 값. Functional Location 은 앞의 728- 이 없어도 된다
    @NotBlank(message = "검색할 번호를 입력하세요.")
    @Size(max = 20, message = "검색할 번호는 20자까지 입력할 수 있습니다.")
    private String searchKey;
}
