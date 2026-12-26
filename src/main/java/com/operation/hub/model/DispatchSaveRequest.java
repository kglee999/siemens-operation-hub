package com.operation.hub.model;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Data;

/**
 * 724 CSE Dispatch 저장 요청 (JSON 본문). Dispatch 를 고른 행만 화면 순서대로 보낸다.
 * 병원명 / 장비명 등 장비 정보는 서버가 equipmentNo 로 다시 조회한다.
 */
@Data
public class DispatchSaveRequest {

    @NotBlank(message = "장비를 먼저 조회하세요.")
    private String equipmentNo;

    // Dispatch Date (yyyyMMdd). 운영일(08시 기준) 당일만 저장할 수 있다
    @NotBlank(message = "Dispatch Date 가 올바르지 않습니다.")
    private String date;

    // Service (Noti): 모든 행에 같은 값
    @NotBlank(message = "Service (Noti) 를 입력하세요.")
    @Pattern(regexp = "^(\\d{1,20})?$", message = "Service (Noti) 는 숫자만 입력할 수 있습니다. (최대 20자)")
    private String serviceNoti;

    @Valid
    @NotEmpty(message = "Dispatch 를 선택한 행이 없습니다.")
    private List<Row> list;

    @Data
    public static class Row {

        @NotBlank(message = "사번이 없는 행이 있습니다.")
        @Size(max = 8, message = "사번이 올바르지 않습니다.")
        private String pernr;
        @Size(max = 50, message = "이름은 50자까지 입력할 수 있습니다.")
        private String korName;
        // Manager 행인지 (Dispatch 로 고르는 값이 다르다)
        private boolean manager;
        // 화면에 보이던 근무시간 / 연장근무시간 (저장 시점의 값으로 남긴다)
        @DecimalMin("0")
        private double workHour;
        @DecimalMin("0")
        private double extraHour;
        // DispatchType.RESULT (완료 / 불가), Manager 행은 DispatchType.MANAGER_RESULT
        @NotBlank(message = "Dispatch 를 선택하세요.")
        private String dispatch;
        // DispatchType.REASON
        private String reason;
        @Size(max = 1000, message = "Remark 는 1000자까지 입력할 수 있습니다.")
        private String remark;
    }

    // 저장 응답 (JsonResponse 의 data): 등록한 이력들의 idx (siemens_dispatch_history.idx)
    public record Response(List<Long> idxList) {}
}
