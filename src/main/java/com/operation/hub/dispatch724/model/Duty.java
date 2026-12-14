package com.operation.hub.dispatch724.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Duty {

    // 당직 날짜 (yyyyMMdd)
    private String dutyDate;
    // HrType.REGION 의 code (SG, RW)
    private String region;
    // HrType.MODALITY 의 code (CT)
    private String mainModality;
    // 당직 순번 (1 ~ 10)
    private Integer dutySeq;
    // 사번
    private String pernr;
    // 이름 (영문)
    private String name;
    // 이름 (한글)
    private String korName;
    // 등록자 사번
    private String createdBy;
    // 사용자 idx (siemens_hr_data.idx, 저장 응답용. siemens_duty 의 컬럼은 아니다)
    private Long hrIdx;
}
