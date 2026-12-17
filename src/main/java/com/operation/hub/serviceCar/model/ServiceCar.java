package com.operation.hub.serviceCar.model;

import com.operation.hub.annotation.ValidEnum;
import com.operation.hub.enums.ServiceCarType.Owner;
import com.operation.hub.util.DateUtil;
import com.operation.hub.validation.OnUpdate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 차량 (siemens_service_car) 한 건. 등록 / 수정할 때 pernr 을 함께 보내면 그 사용자를 새로 배정한다 (siemens_service_car_member).
 * 값 하나의 필수 여부 / 길이 / 허용 값은 여기의 검증 애너테이션이, 날짜와 기간처럼 여러 항목이 얽힌 확인은 ServiceCarManageService 가 한다.
 */
@Data
public class ServiceCar {

    @NotNull(groups = OnUpdate.class, message = "수정할 차량이 없습니다.")
    private Long idx;
    @NotBlank(message = "차량번호를 입력하세요.")
    @Size(max = 20, message = "차량번호는 20자까지 입력할 수 있습니다.")
    private String carNum;
    @NotBlank(message = "차종을 입력하세요.")
    @Size(max = 50, message = "차종은 50자까지 입력할 수 있습니다.")
    private String carType;
    // 차량 소유 구분 (Owner 의 code)
    @NotBlank(message = "차량구분을 선택하세요.")
    @ValidEnum(enumClass = Owner.class, message = "차량구분 값이 올바르지 않습니다.")
    private String owner;
    // 계약 기간 (yyyyMMdd)
    @NotBlank(message = "계약 시작일을 선택하세요.")
    private String contractStartDate;
    @NotBlank(message = "계약 종료일을 선택하세요.")
    private String contractEndDate;
    // 입력제한(1개월) 여부. 1: 제한, 0: 미제한 (전체 날짜 등록 가능)
    @NotNull(message = "입력제한 여부를 선택하세요.")
    @Min(value = 0, message = "입력제한 값이 올바르지 않습니다.")
    @Max(value = 1, message = "입력제한 값이 올바르지 않습니다.")
    private Integer limitYn;

    // 새로 배정할 사용자의 사번과 취득/개시일 (yyyyMMdd). 배정하지 않으면 사번을 비운다
    private String pernr;
    private String startDate;

    private String createdBy;
    private String updatedBy;

    // 날짜 입력 칸(input type=date)에 넣는 yyyy-MM-dd
    public String getContractStartDateInput() {
        return DateUtil.toInputDate(contractStartDate);
    }

    public String getContractEndDateInput() {
        return DateUtil.toInputDate(contractEndDate);
    }

    // 등록 / 수정 응답 (JsonResponse 의 data): 저장한 차량의 idx
    public record ServiceCarResponse(long idx) {}
}
