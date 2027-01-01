package com.operation.hub.model.batch;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// 한 주(토 ~ 금)의 근무시간이 기준을 넘은 사람 (근무시간 체크 메일의 발송 대상)
@Getter
@Setter
@ToString
public class WorkingOver {

    // siemens_hr_data.idx
    private Long hrIdx;
    // 사번
    private String pernr;
    private String korName;
    private String email;
    private String team;
    private String region;
    private String mainModality;
    // 근무시간, 연장근무시간
    private BigDecimal bhour;
    private BigDecimal ehour;
    // 넘은 기준. W1: 근무 38시간, W2: 연장 9시간, EW1: 근무 30시간, EW2: 연장 6시간 (52시간 초과 대상은 null)
    private String status;
}
