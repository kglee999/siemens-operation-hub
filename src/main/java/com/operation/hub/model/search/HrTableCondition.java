package com.operation.hub.model.search;

import com.operation.hub.model.request.ListSearchRequest;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * HR Table 목록의 검색 조건. 필드 이름은 검색 폼의 input name 과 같다. 비어 있는 조건은 쿼리에서 쓰지 않는다.
 * 페이징 값(offset, limit)은 ListSearchRequest 에서 물려받는다.
 */
@Getter
@Setter
@ToString(callSuper = true)
public class HrTableCondition extends ListSearchRequest {

    // 포함 검색 (like)
    private String pernr;
    private String gid;
    private String korName;
    private String mobile;
    private String email;
    // 매니저 이름 (한글 / 영문)
    private String managerNm;

    // 일치 검색
    private String company;
    private String team;
    private String region;
    private String mainModality;
    private String role;
    private String accessLevel;
    private Integer standbyYn;
    private Integer status;
}
