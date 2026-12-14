package com.operation.hub.dispatch724.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 724 CSE List 의 배정 엔지니어 (siemens_dispatch 한 행 = 한 사람). 저장 순서가 정렬 순번(sn)이 된다.
 * 이름으로 사용자를 찾는 조회(findHrListByName, findRotationList)도 이 모델로 받는다.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CseDispatch {

    // 배정 날짜 (yyyyMMdd)
    private String date;
    // HrType.REGION 의 code
    private String region;
    // HrType.SUB_REGION 의 code. 없으면 빈 문자열
    private String subRegion;
    // HrType.MODALITY 의 code
    private String mainModality;
    // 사번
    private String pernr;
    // 이름 (영문)
    private String name;
    // 이름 (한글)
    private String korName;
    // 등록자 사번 (스케줄러가 복사하면 system)
    private String createdBy;
    // 사용자 idx (siemens_hr_data.idx, 저장 응답용. siemens_dispatch 의 컬럼은 아니다)
    private Long hrIdx;
}
