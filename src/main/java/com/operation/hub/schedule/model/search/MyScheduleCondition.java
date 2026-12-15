package com.operation.hub.schedule.model.search;

import com.operation.hub.model.ListSearchRequest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

// My Schedule 목록 조회 조건 (쿼리 year=yyyy&month=MM, 예: year=2026&month=04). 기간이 그 달에 걸치는 로그인 사용자 본인의 스케쥴. 페이징은 없다
@Getter
@Setter
@ToString(callSuper = true)
public class MyScheduleCondition extends ListSearchRequest {

    // 연도 4자리 (yyyy)
    @NotBlank
    @Pattern(regexp = "^\\d{4}$")
    private String year;

    // 월 2자리 (01~12)
    @NotBlank
    @Pattern(regexp = "^(0[1-9]|1[0-2])$")
    private String month;
}
