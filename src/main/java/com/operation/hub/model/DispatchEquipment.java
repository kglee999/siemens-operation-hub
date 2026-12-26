package com.operation.hub.model;

import lombok.Data;

/**
 * 724 CSE Dispatch 에서 조회한 장비 (siemens_main_db_cfrm).
 */
@Data
public class DispatchEquipment {

    private String equipmentNo;
    // Functional Location
    private String funcLoc;
    private String serialNo;
    // 병원명: End User FLOC KR, 없으면 End User FLOC
    private String hospitalName;
    private String equipmentName;
    // 장비 BL 원문 (AT AX, CT, VAR CTH, MI PET ...)
    private String bl;
    // SG / RE / RW
    private String csRegion;
    // 지역번호 (MainDbType.AREA)
    private String area;
}
