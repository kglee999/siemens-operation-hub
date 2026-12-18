package com.operation.hub.serviceCar.model;

import org.springframework.util.StringUtils;

import com.operation.hub.util.DateUtil;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 차량 사용자 배정 (siemens_service_car_member) 한 건. 한 차량에 사용자를 배정할 때마다 한 건씩 쌓인다.
 * 처분/종료 팝업이 idx, startDate, endDate 를 보내 기간을 고친다.
 */
@Data
public class ServiceCarMember {

    @NotNull(message = "수정할 차량 사용자가 없습니다.")
    private Long idx;
    private Long carIdx;
    // 배정순번 (전체에서 유일)
    private Integer assgnNo;
    // 사번 (Personnel No)
    private String pernr;
    // 취득/개시일, 처분/종료일 (yyyyMMdd)
    @NotBlank(message = "취득/개시일을 선택하세요.")
    private String startDate;
    @NotBlank(message = "처분/종료일을 선택하세요.")
    private String endDate;
    private String createdBy;
    private String updatedBy;

    // 조회에서만 채워지는 값 (사용자 이름, 차량 조인)
    private String korName;
    private String carNum;
    private String contractStartDate;
    private String contractEndDate;
    // 차량의 입력제한(1개월) 여부 (1: 제한, 0: 미제한), 사용자의 부서(Team Region), 차량의 첫 배정인지 (운행기록부)
    private Integer limitYn;
    private String deptName;
    private Boolean firstAssgn;

    // 날짜 입력 칸(input type=date)에 넣는 yyyy-MM-dd
    public String getStartDateInput() {
        return DateUtil.toInputDate(startDate);
    }

    // 아직 종료하지 않은 배정이면 오늘을 보여 준다 (CS Webtool 과 같음)
    public String getEndDateInput() {
        return DateUtil.toInputDate(StringUtils.hasText(endDate) ? endDate : DateUtil.today());
    }

    // 수정 응답 (JsonResponse 의 data): 저장한 배정의 idx
    public record ServiceCarMemberResponse(long idx) {}
}
