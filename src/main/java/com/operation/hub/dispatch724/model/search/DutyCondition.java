package com.operation.hub.dispatch724.model.search;

import com.operation.hub.admin.model.HrType;
import com.operation.hub.annotation.ValidEnum;
import com.operation.hub.model.ListSearchRequest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// 724 당직관리 목록 조회 조건 (그 날짜 / Region / Modality). 페이징은 없다
@Getter
@Setter
@ToString(callSuper = true)
public class DutyCondition extends ListSearchRequest {

    // 당직 날짜 (yyyyMMdd). 없으면 오늘
    @Pattern(regexp = "^\\d{8}$", message = "날짜 형식이 올바르지 않습니다.")
    private String dutyDate;

    @NotBlank(message = "Region 이 없습니다.")
    @ValidEnum(enumClass = HrType.REGION.class, ignoreCase = true, message = "Region 이 잘못되었습니다.")
    private String region;

    @NotBlank(message = "Modality 가 없습니다.")
    @ValidEnum(enumClass = HrType.MODALITY.class, ignoreCase = true, message = "Modality 가 잘못되었습니다.")
    private String modality;
}
