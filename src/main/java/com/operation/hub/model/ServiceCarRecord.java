package com.operation.hub.model;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 운행기록 (siemens_service_car_record) 한 건: 배정 하나의 하루치 기록. 입력 팝업이 memberIdx, useDate 와 거리, 비고를 보낸다.
 * 거리(km)는 비어 있으면 0 이고, 소수는 DB 가 정수로 반올림해 저장한다. 주행거리(drivingKm)는 서버가 세 거리의 합으로 채운다.
 */
@Data
public class ServiceCarRecord {

    private Long idx;
    // 배정 idx (siemens_service_car_member.idx). 저장할 때 차량 / 배정순번 / 사번을 여기서 찾는다
    @NotNull(message = "차량을 선택해주세요.")
    private Long memberIdx;
    // 사용일자 (yyyyMMdd)
    @NotBlank(message = "사용일자가 없습니다.")
    private String useDate;
    private Long carIdx;
    private Integer assgnNo;
    private String pernr;
    // 주행 전 계기판 거리 (b_panel_km). 입력 팝업은 차량의 첫 배정 첫날에만 보낸다 (화면의 계기판 거리는 누적해서 계산한다)
    @Min(value = 0, message = "주행 전 계기판 거리는 0 이상이어야 합니다.")
    @Digits(integer = 8, fraction = 10, message = "주행 전 계기판 거리는 8자리까지의 숫자로 입력하세요.")
    private BigDecimal beforePanelKm;
    // 주행거리 (driving_km) = 출/퇴근용 + 일반업무용 + 개인업무용
    private BigDecimal drivingKm;
    // 출/퇴근용 (work_km)
    @Min(value = 0, message = "출/퇴근용은 0 이상이어야 합니다.")
    @Digits(integer = 8, fraction = 10, message = "출/퇴근용은 8자리까지의 숫자로 입력하세요.")
    private BigDecimal workKm;
    // 일반업무용 (c_work_km)
    @Min(value = 0, message = "일반업무용은 0 이상이어야 합니다.")
    @Digits(integer = 8, fraction = 10, message = "일반업무용은 8자리까지의 숫자로 입력하세요.")
    private BigDecimal companyWorkKm;
    // 개인업무용 (p_work_km)
    @Min(value = 0, message = "개인업무용은 0 이상이어야 합니다.")
    @Digits(integer = 8, fraction = 10, message = "개인업무용은 8자리까지의 숫자로 입력하세요.")
    private BigDecimal personalWorkKm;
    // 전기차 충전량 (charge_kwh, kWh). 전기차만 입력하고, 입력하지 않으면 null 로 저장한다
    @Min(value = 0, message = "전기차 충전량은 0 이상이어야 합니다.")
    @Digits(integer = 8, fraction = 2, message = "전기차 충전량은 정수 8자리, 소수 2자리까지의 숫자로 입력하세요.")
    private BigDecimal chargeKwh;
    @Size(max = 200, message = "비고는 200자까지 입력할 수 있습니다.")
    private String remark;
    private String createdBy;

    // 저장 응답 (JsonResponse 의 data): 저장한 기록의 idx
    public record ServiceCarRecordResponse(long idx) {}
}
