package com.operation.hub.dispatch724.model.search;

import com.operation.hub.admin.model.HrType;
import com.operation.hub.annotation.ValidEnum;
import com.operation.hub.model.ListSearchRequest;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * 724 CSE List 에서 Dispatch 를 고를 때 채울 엔지니어 조회 조건 (JSON 본문). 페이징은 없다.
 * Rotation: Region / Sub Region / Modality 가 같은 724 Standby CSE. Responsible CSE: 그 날짜의 724 당직 관리 순번 1.
 */
@Getter
@Setter
@ToString(callSuper = true)
public class CseEngineerCondition extends ListSearchRequest {

    // 배정 날짜 (yyyyMMdd). Responsible CSE 만 쓴다. 비었거나 형식이 다르면 오늘 (운영일)
    private String date;

    @NotBlank(message = "Region 을 선택하세요.")
    @ValidEnum(enumClass = HrType.REGION.class, ignoreCase = true, message = "Region 이 잘못되었습니다.")
    private String region;

    // 없으면 Sub Region 이 없는 사람만
    private String subRegion;

    @NotBlank(message = "Main Modality 를 선택하세요.")
    @ValidEnum(enumClass = HrType.MODALITY.class, ignoreCase = true, message = "Main Modality 가 잘못되었습니다.")
    private String modality;
}
