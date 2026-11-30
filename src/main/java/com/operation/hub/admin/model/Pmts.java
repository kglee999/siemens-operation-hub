package com.operation.hub.admin.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * siemens_pmts 한 행: 한 사람의 한 달 PM / TS 그룹. 저장(PmtsMapper.insert)에만 쓴다.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Pmts {

    // 연도 (yyyy)
    private String year;
    // 월 (01 ~ 12)
    private String month;
    // 대상 사용자 (siemens_hr_data.idx)
    private Long hrIdx;
    // 저장할 때의 CSE 정보 (PmtsData.getCse)
    private String cse;
    // PM, TS 구분
    private String pmts;
    private String createdBy;
}
