package com.operation.hub.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.operation.hub.constants.Constant;
import com.operation.hub.validation.OnUpdate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import lombok.Data;

/**
 * 724 CSE Dispatch 이력 (siemens_dispatch_history 한 행 = 한 사람에게 연락한 결과).
 * 수정 요청의 본문으로도 쓴다: CSE Name, Personnel No, Service (Noti), Dispatch, 불가사유, Remark 만 바뀐다.
 */
@Data
public class DispatchHistory {

    @NotNull(groups = OnUpdate.class, message = "수정할 이력이 없습니다.")
    private Long idx;
    // Dispatch Date (yyyyMMdd, 운영일)
    private String date;
    // 장비 정보는 저장 시점의 값
    private String equipmentNo;
    private String bl;
    private String hospitalName;
    private String equipmentName;
    private String funcLoc;
    private String serialNo;
    // 순번 (같은 Service (Noti) 안에서 연락한 순서, 1 부터)
    private Integer seq;
    @Size(max = 8, message = "Personnel No 는 8자까지 입력할 수 있습니다.")
    private String pernr;
    @Size(max = 50, message = "CSE Name 은 50자까지 입력할 수 있습니다.")
    private String cseName;
    // 근무시간 / 연장근무시간 (w_hour / e_hour, 저장 시점의 값)
    private String workHour;
    private String extraHour;
    @Pattern(regexp = "^(\\d{1,20})?$", message = "Service (Noti) 는 숫자만 입력할 수 있습니다. (최대 20자)")
    private String serviceNoti;
    // DispatchType.RESULT / MANAGER_RESULT 의 이름
    @NotBlank(groups = OnUpdate.class, message = "Dispatch 를 선택하세요.")
    private String dispatch;
    // DispatchType.REASON 의 이름
    private String reason;
    @Size(max = 1000, message = "Remark 는 1000자까지 입력할 수 있습니다.")
    private String remark;
    @JsonFormat(pattern = Constant.DATE_TIME_FORMAT)
    private LocalDateTime createdAt;
    // 등록자 / 수정자 사번
    private String createdBy;
    private String updatedBy;
    // 등록자 / 수정자 한글 이름
    private String createdByNm;
    private String updatedByNm;

    // 수정 응답 (JsonResponse 의 data)
    public record Response(long idx) {}
}
