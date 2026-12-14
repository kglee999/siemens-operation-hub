package com.operation.hub.dispatch724.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 724 CSE List 의 Dispatch 타입 (siemens_dispatch_type 한 행): 날짜 / Region / Sub Region / Modality 마다 하나.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CseDispatchType {

    // 배정 날짜 (yyyyMMdd)
    private String date;
    // HrType.REGION 의 code
    private String region;
    // HrType.SUB_REGION 의 code. 없으면 빈 문자열 (PK 라서 null 대신 '')
    private String subRegion;
    // HrType.MODALITY 의 code
    private String mainModality;
    // DispatchType.TYPE 의 code (ROT / RSP / CSE)
    private String dispatchType;
    // 등록자 / 수정자 사번
    private String createdBy;
}
