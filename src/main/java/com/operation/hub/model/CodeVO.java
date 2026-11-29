package com.operation.hub.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// 공통 코드 (siemens_code) 한 건. CS Webtool 의 OpCodeVO 와 같은 항목이다 (type: COMPANY / ROLE / AUTH ...)
@Getter
@Setter
@ToString
public class CodeVO {

    private long idx;
    // 코드 타입
    private String type;
    // 코드 타입명
    private String typeNm;
    private String code;
    // 코드명
    private String name;
    // 정렬순서
    private int sn;
}
