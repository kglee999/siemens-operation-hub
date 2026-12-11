package com.operation.hub.dispatch.model;

import com.operation.hub.admin.model.HrType;
import com.operation.hub.annotation.ValidEnum;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class DutyCondition {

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
