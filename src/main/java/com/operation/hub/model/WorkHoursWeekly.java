package com.operation.hub.model;

import java.math.BigDecimal;

import com.operation.hub.enums.CatsDbType;

import lombok.Data;

// CSE/Apps 업무현황의 한 행: 한 사람의 한 주(토 ~ 금) 근무시간 합계, 또는 팀평균
@Data
public class WorkHoursWeekly {

    private static final String AVERAGE_NAME = "팀평균";

    private String team;
    private String region;
    private String korName;
    // 팀평균 행인지
    private boolean average;

    // 총근무시간 (근무 + 연장), 근무시간, 연장근무시간
    private BigDecimal whour;
    private BigDecimal bhour;
    private BigDecimal ehour;
    // 근무시간에 포함되는 구분
    private BigDecimal work;
    private BigDecimal trav;
    private BigDecimal training;
    private BigDecimal meeting;
    private BigDecimal office;
    private BigDecimal remote;
    // 근무시간에서 제외되는 구분
    private BigDecimal sbtrav;
    private BigDecimal breaktime;
    private BigDecimal comp;
    private BigDecimal nonprod;

    // 표시기준 단계 (EARLY_WARNING / WARNING). 해당하지 않거나 팀평균이면 null
    public CatsDbType.WARNING getWarning() {
        return average ? null : CatsDbType.WARNING.of(bhour, ehour);
    }

    // 이름. 팀평균 행이면 "팀평균"
    public String getKorName() {
        return average ? AVERAGE_NAME : korName;
    }
}
