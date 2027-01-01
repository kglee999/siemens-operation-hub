package com.operation.hub.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.operation.hub.annotation.ValidEnum;
import com.operation.hub.enums.ErrorCode;
import com.operation.hub.enums.HrType.TEAM;
import com.operation.hub.enums.ScheduleType;
import com.operation.hub.enums.ScheduleType.*;
import com.operation.hub.exception.BusinessException;
import com.operation.hub.util.DateUtil;
import com.operation.hub.validation.OnUpdate;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static org.springframework.util.StringUtils.hasText;

/**
 * 스케쥴 관리 (siemens_schedule) 한 건. My Schedule / Team Schedule 이 같이 쓴다.
 * 날짜는 yyyyMMdd, 시간은 HHmm 문자열로 저장한다. One Day(dateType 0)도 endDate 에 startDate 와 같은 값을 넣는다 (기간 겹침 조회가 인덱스를 타도록).
 * <p>
 * 값 하나의 필수 여부 / 길이는 여기의 검증 애너테이션이, 여러 항목이 얽힌 것은 validate() 가 꼭 필요한 것만 확인한다.
 * 나머지 필수 항목은 화면이 확인하고, 받지 않은 항목은 applyDefaults() 가 기본값으로 채운다.
 */
@Data
public class Schedule {

    // 수정할 때만 필수
    @NotNull(groups = OnUpdate.class, message = "수정할 스케쥴이 없습니다.")
    private Long idx;
    // 스케쥴 담당자 (siemens_hr_data.idx). My Schedule 은 로그인 사용자로 서버가 채운다
    private Long hrIdx;
    // admin 이 올렸을 경우 admin 의 idx
    private Long adminHrIdx;
    // SIEMENS_TEAM (등록할 때 담당자의 team)
    private String team;
    // 등록할 때 담당자의 Region / Modality. 서버가 채운다
    private String region;
    private String mainModality;
    // 0: One Day, 1: Long-term
    @NotNull(message = "기간 구분을 선택하세요.")
    @ValidEnum(enumClass = ScheduleType.DateType.class, message = "기간 구분 값이 올바르지 않습니다.")
    private Integer dateType;
    // First Day (yyyyMMdd)
    @NotBlank(message = "시작일을 입력하세요.")
    @Pattern(regexp = "^\\d{8}$", message = "시작일이 올바르지 않습니다.")
    private String startDate;
    // Last Day (yyyyMMdd). One Day 는 서버가 startDate 로 채운다
    @Pattern(regexp = "^(\\d{8})?$", message = "종료일이 올바르지 않습니다.")
    private String endDate;
    // 시간 (HHmm)
    @Pattern(regexp = "^(\\d{4})?$", message = "시작시간이 올바르지 않습니다.")
    private String startTime;
    @Pattern(regexp = "^(\\d{4})?$", message = "종료시간이 올바르지 않습니다.")
    private String endTime;
    @Pattern(regexp = "^(\\d{4})?$", message = "Travel to 시간이 올바르지 않습니다.")
    private String travelTo;
    @Pattern(regexp = "^(\\d{4})?$", message = "Arrival to 시간이 올바르지 않습니다.")
    private String arrivalTo;
    // WORK TYPE (ScheduleType.WorkType 의 code)
    @NotBlank(message = "Work Type 을 선택하세요.")
    @ValidEnum(enumClass = ScheduleType.WorkType.class, message = "Work Type 값이 올바르지 않습니다.")
    private String workType;
    // SERVICE (ScheduleType.CseService / AppService 의 code). Work Type 이 Service 일 때만 있다 (ScheduleService 가 확인)
    @Size(max = 3, message = "Service 값이 올바르지 않습니다.")
    private String service;
    // 0: 미선택, 1: Standby, 2: Non-Standby
    @ValidEnum(enumClass = ScheduleType.StandBy.class, message = "Standby 값이 올바르지 않습니다.")
    private Integer standBy;
    // 0: 미선택, 1: 통화 가능, 2: 통화 불가
    @ValidEnum(enumClass = ScheduleType.CallAvailable.class, message = "통화연결 값이 올바르지 않습니다.")
    private Integer callAvailable;

    // 장비정보: 검색 키 (FUNC_LOC / SERIAL_NO / DUMMY) 와 검색 값
    @ValidEnum(enumClass = ScheduleType.SearchType.class, message = "장비 검색 구분 값이 올바르지 않습니다.")
    private String searchType;
    @Size(max = 20, message = "장비 검색 값은 20자까지 입력할 수 있습니다.")
    private String searchKey;
    @Size(max = 20, message = "Equipment No 는 20자까지 입력할 수 있습니다.")
    private String equipmentNo;
    @Size(max = 200, message = "장비명은 200자까지 입력할 수 있습니다.")
    private String equipmentName;
    // 병원명 (end_user_floc_kr)
    @Size(max = 200, message = "병원명은 200자까지 입력할 수 있습니다.")
    private String hospitalName;
    // Mobile Work 의 일하는 장소 (장비 정보가 아니다)
    @Size(max = 200, message = "Location 은 200자까지 입력할 수 있습니다.")
    private String location;
    // 계약정보
    @Size(max = 20, message = "계약정보는 20자까지 입력할 수 있습니다.")
    private String contractStatus;

    // CS Sales 승인 (On call 장비일 경우): 0: 미선택, 1: 승인, 2: 미승인
    @ValidEnum(enumClass = ScheduleType.SalesApproval.class, message = "CS Sales 승인 값이 올바르지 않습니다.")
    private Integer csSalesApprovalYn;
    // CS Sales 승인 담당자 (siemens_hr_data.idx) 와 이름
    private Long csSales;
    @Size(max = 50, message = "CS Sales 이름은 50자까지 입력할 수 있습니다.")
    private String csSalesName;
    // CS Sales 에 메일 발송할 때 장비정보에서 가져와 매핑
    @Size(max = 10, message = "SSM 은 10자까지 입력할 수 있습니다.")
    private String ssm;
    // 메일 전달여부 0: 미발송, 1: 발송
    @ValidEnum(enumClass = ScheduleType.EmailSent.class, message = "메일 전달 여부 값이 올바르지 않습니다.")
    private Integer emailSentYn;

    // 노티: 0: 미선택, 1: 네 ( 노티있음 ), 2: 아니오(노티요청)
    @ValidEnum(enumClass = ScheduleType.NotiRelease.class, message = "노티 보유 여부 값이 올바르지 않습니다.")
    private Integer notiRelease;
    // 0: 미선택, 1: 신규노티, 2: 기존노티, 3: 확인불가
    @ValidEnum(enumClass = ScheduleType.NotiCheckType.class, message = "노티 구분 값이 올바르지 않습니다.")
    private Integer notiCheckType;
    @Size(max = 12, message = "Notification No 는 12자까지 입력할 수 있습니다.")
    private String notiNo;
    @Size(max = 200, message = "Description 은 200자까지 입력할 수 있습니다.")
    private String description;
    // Creation Date (yyyyMMdd)
    @Pattern(regexp = "^(\\d{8})?$", message = "노티 Creation Date 가 올바르지 않습니다.")
    private String notiCreationDate;
    @Size(max = 200, message = "노티 제목은 200자까지 입력할 수 있습니다.")
    private String notiTitle;
    @Size(max = 10, message = "노티 Priority 는 10자까지 입력할 수 있습니다.")
    private String notiPriority;
    @Size(max = 10, message = "노티 Type 은 10자까지 입력할 수 있습니다.")
    private String notiType;
    @Size(max = 20, message = "노티 Code 는 20자까지 입력할 수 있습니다.")
    private String code;
    // PROJECT_NO (필수값 아님)
    @Size(max = 50, message = "Project No 는 50자까지 입력할 수 있습니다.")
    private String projectNo;
    // APP_Service_UI 서비스 넘버
    @Size(max = 50, message = "UI Number 는 50자까지 입력할 수 있습니다.")
    private String uiNumber;

    // 고객정보
    @Size(max = 50, message = "Customer Name 은 50자까지 입력할 수 있습니다.")
    private String customerName;
    @Size(max = 100, message = "Customer Email 은 100자까지 입력할 수 있습니다.")
    private String customerEmail;

    // 0: 등록, 1: 숨김, 2: 취소 (ScheduleType.Status)
    @NotNull(message = "상태를 선택하세요.")
    @ValidEnum(enumClass = ScheduleType.Status.class, message = "상태 값이 올바르지 않습니다.")
    private Integer status;
    // 잠금 여부 0: 활성화 1: 잠금처리. 잠금은 화면 입력으로 바꾸지 않는다
    private Integer adminCheckYn;
    // 잠금 처리자 (siemens_hr_data.idx)
    private Long adminCheckIdx;
    // 등록 타입 1: my schedule, 2: team schedule (ScheduleType.CreateType). 서버가 채운다
    private Integer createType;
    private String createdBy;
    private String updatedBy;

    // 목록 / 상세 조회에서만 채워지는 담당자 정보 (siemens_hr_data 조인, 이름은 한글명만)
    private String korName;
    // 수정 팝업의 장비 목록에 보여 줄 지금의 Main DB 값 (siemens_main_db_cfrm 조인)
    private String serialNo;
    private String applicationType;
    // 조회한 장비의 Functional Location. 노티 발행 메일에 쓴다 (테이블에는 없다)
    private String funcLoc;

    // 시작일 / 종료일을 날짜 입력 칸(input type=date)에 넣는 yyyy-MM-dd 로
    public String getStartDateInput() {
        return DateUtil.toInputDate(startDate);
    }

    public String getEndDateInput() {
        return DateUtil.toInputDate(endDate);
    }

    // 메일에 보여 줄 기간 (yyyy-MM-dd, 여러 날이면 시작일 ~ 종료일)
    @JsonIgnore
    public String getPeriodText() {
        if (startDate.equals(endDate)) return getStartDateInput();
        return getStartDateInput() + " ~ " + getEndDateInput();
    }

    // 메일에 보여 줄 Description: 노티의 Description, 노티 제목, Priority, Project No, UI Number 중 있는 것
    @JsonIgnore
    public String getMailDescription() {
        return Stream.of(description, notiTitle, notiPriority, projectNo, uiNumber)
                .filter(text -> hasText(text))
                .collect(Collectors.joining(" / "));
    }

    // 잠금 처리된 스케쥴인지 (잠금이면 담당자가 수정 / 삭제할 수 없다)
    public boolean isLocked() {
        return adminCheckYn != null && adminCheckYn == 1;
    }

    // 꼭 필요한 것만 확인한다: 기간, 시간, 팀의 Service, 장비, 노티 번호. 서버가 team(담당자의 팀)을 채운 뒤에 부른다
    public void validate() {
        boolean isOneDay = DateType.ONE_DAY.is(dateType);

        if (ScheduleType.formTeam(team) == null) throw new BusinessException(ErrorCode.SCHEDULE_TEAM_NOT_ALLOWED);
        if (!DateUtil.isDate(startDate)) throw new BusinessException(ErrorCode.SCHEDULE_DATE_INVALID);
        if (!isOneDay && !DateUtil.isDate(endDate)) throw new BusinessException(ErrorCode.SCHEDULE_DATE_INVALID);
        if (!isOneDay && startDate.compareTo(endDate) > 0) throw new BusinessException(ErrorCode.SCHEDULE_PERIOD_INVALID);
        if (!DateUtil.isTime(startTime) || !DateUtil.isTime(endTime)) throw new BusinessException(ErrorCode.SCHEDULE_TIME_INVALID);
        if (isOneDay && startTime.compareTo(endTime) >= 0) throw new BusinessException(ErrorCode.SCHEDULE_TIME_PERIOD_INVALID);
        if (WorkType.of(workType) != WorkType.SERVICE) return;

        ScheduleType.ServiceItem serviceItem = ScheduleType.findService(team, service);
        if (serviceItem == null) throw new BusinessException(ErrorCode.SCHEDULE_SERVICE_INVALID);

        ScheduleFormOption option = serviceItem.getFormOption();
        if (option.getContractRule() != null && !isDummyEquipment() && !hasText(equipmentNo)) {
            throw new BusinessException(ErrorCode.SCHEDULE_EQUIPMENT_REQUIRED);
        }
        if (option.isNoti() && NotiRelease.YES.is(notiRelease)) {
            boolean isNotiNo = hasText(notiNo) && notiNo.matches(option.getNotiPrefix() + "\\d{11}");
            if (!isNotiNo) throw new BusinessException(ErrorCode.SCHEDULE_NOTI_NO_INVALID);
        }
    }

    // Work Type / Service 에 맞춰 기본값을 한 번에 채운다: 그 Service 가 받지 않는 항목은 비우고, 고르지 않은 구분 값은 0 (미선택).
    // serviceItem 은 Work Type 이 Service 가 아니면 쓰지 않는다 (null 가능)
    public void applyDefaults(WorkType workType, ScheduleType.ServiceItem serviceItem) {
        boolean isService = workType == WorkType.SERVICE;
        // Service 가 아니면 받는 항목이 하나도 없는 규칙
        ScheduleFormOption option = isService ? serviceItem.getFormOption() : ScheduleFormOption.builder().build();

        // 노티 타입 / 코드는 Service 로 정해진다. service 는 NOT NULL 이라 없으면 빈 문자열
        service = isService ? serviceItem.getCode() : "";
        notiType = isService ? serviceItem.getNotiType().name() : null;
        code = isService && serviceItem.getNotiCode() != null ? serviceItem.getNotiCode().name() : null;

        if (DateType.ONE_DAY.is(dateType)) endDate = startDate;
        if (workType != WorkType.MOBILE_WORK) location = null;
        // Escalation 은 Real-time Monitor 를 묻지 않고 숨긴다 (이미 취소한 것은 취소 그대로)
        if (option.isEscalation() && !Status.CANCELED.is(status)) status = Status.HIDDEN.getCode();

        if (ScheduleType.formTeam(team) != TEAM.CSE || !option.isTravel()) {
            travelTo = null;
            arrivalTo = null;
        }
        if (option.getContractRule() == null) {
            searchType = null;
            searchKey = null;
            equipmentNo = null;
            equipmentName = null;
            hospitalName = null;
            contractStatus = null;
            ssm = null;
        }
        // CS Sales 승인은 검색해서 고른 장비가 On-Call 일 때만
        if (!option.isCsSales() || isDummyEquipment() || !"On-Call".equals(contractStatus)) {
            csSalesApprovalYn = null;
            csSalesName = null;
        }
        if (option.getMail() == null) emailSentYn = null;
        if (!option.isNoti()) {
            notiRelease = null;
            notiNo = null;
            description = null;
            notiCreationDate = null;
        }
        // 신규 / 기존 구분은 노티요청일 때만
        if (!NotiRelease.NO.is(notiRelease)) notiCheckType = null;
        // 노티 제목 / Priority 는 Escalation 이거나 신규노티를 요청할 때만
        if (!option.isEscalation() && !(option.isNotiTitle() && NotiCheckType.NEW.is(notiCheckType))) {
            notiTitle = null;
            notiPriority = null;
        }
        if (!option.isUiNumber()) uiNumber = null;
        if (!option.isProjectNo()) projectNo = null;
        if (!option.isCustomer()) {
            customerName = null;
            customerEmail = null;
        }

        // 비어 있는 값의 기본값. equipment_name 은 NOT NULL 이라 빈 문자열
        equipmentName = Optional.ofNullable(equipmentName).orElse("");
        standBy = Optional.ofNullable(standBy).orElse(StandBy.NONE.getCode());
        callAvailable = Optional.ofNullable(callAvailable).orElse(CallAvailable.NONE.getCode());
        csSalesApprovalYn = Optional.ofNullable(csSalesApprovalYn).orElse(SalesApproval.NONE.getCode());
        notiRelease = Optional.ofNullable(notiRelease).orElse(NotiRelease.NONE.getCode());
        notiCheckType = Optional.ofNullable(notiCheckType).orElse(NotiCheckType.NONE.getCode());
    }

    private boolean isDummyEquipment() {
        return SearchType.DUMMY.name().equals(searchType);
    }

    // 등록 / 수정 응답 (JsonResponse 의 data): 저장한 스케쥴의 idx
    public record ScheduleResponse(long idx) {}
}
