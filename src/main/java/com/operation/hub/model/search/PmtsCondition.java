package com.operation.hub.model.search;

import java.time.Year;
import com.operation.hub.enums.HrType;
import com.operation.hub.enums.PmtsType;
import com.operation.hub.annotation.ValidEnum;
import com.operation.hub.annotation.XssUnescape;
import com.operation.hub.model.request.ListSearchRequest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * PM/TS 그룹 관리 목록의 검색 조건. 필드 이름은 검색 폼의 input name 과 같다. 비어 있는 조건은 쿼리에서 쓰지 않는다.
 * 검색 조건이라 ListSearchRequest 를 물려받지만, 그리드(Handsontable)에 대상 전체를 한 번에 보여 주므로 쿼리는 offset / limit 을 쓰지 않는다.
 */
@Getter
@Setter
@ToString(callSuper = true)
public class PmtsCondition extends ListSearchRequest {

    // 연도. 없으면 올해
    @NotBlank(message = "연도를 선택하세요.")
    @Pattern(regexp = "^\\d{4}$", message = "연도가 올바르지 않습니다.")
    private String year = String.valueOf(Year.now().getValue());
    // Modality (siemens_hr_data.main_modality)
    @ValidEnum(enumClass = HrType.MODALITY.class, message = "Modality 값이 올바르지 않습니다.")
    @XssUnescape
    private String mainModality;
    // 지역 (siemens_hr_data.region)
    @ValidEnum(enumClass = HrType.REGION.class, message = "지역 값이 올바르지 않습니다.")
    private String region;
    // 그룹: 이번 달이 이 값(PM / TS)인 사람만
    @ValidEnum(enumClass = PmtsType.class, message = "그룹 값이 올바르지 않습니다.")
    private String pmts;
}
