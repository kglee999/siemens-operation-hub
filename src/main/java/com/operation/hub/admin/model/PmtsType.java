package com.operation.hub.admin.model;

import org.springframework.util.StringUtils;
import com.operation.hub.interfaces.ValidCodeEnum;
import lombok.Getter;

/**
 * PM/TS 그룹 관리에서 고르는 월별 그룹 (siemens_pmts.pmts). CS Webtool AdmPmTsController 의 PM_TS 값과 같다.
 * 입력 값은 @ValidEnum(enumClass = PmtsType.class, ignoreCase = true) 로 확인하고, 저장할 때는 of(값) 의 code 로 바꾼다 (pm → PM).
 */
@Getter
public enum PmtsType implements ValidCodeEnum {
    PM("PM"),
    TS("TS");

    private final String code;

    PmtsType(String code) {
        this.code = code;
    }

    // 텍스트 -> PmtsType (빈 값이나 없는 값이면 null)
    public static PmtsType of(String code) {
        if (!StringUtils.hasText(code)) return null;

        for (PmtsType v : values()) {
            if (v.code.equalsIgnoreCase(code.trim())) return v;
        }
        return null;
    }
}
