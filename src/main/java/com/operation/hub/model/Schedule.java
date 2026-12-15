package com.operation.hub.model;

import com.operation.hub.annotation.ValidEnum;
import com.operation.hub.enums.ScheduleType;
import com.operation.hub.util.DateUtil;
import com.operation.hub.validation.OnUpdate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 스케쥴 관리 (siemens_schedule) 한 건. My Schedule / Team Schedule 이 같이 쓴다.
 * 날짜는 yyyyMMdd, 시간은 HHmm 문자열로 저장한다. One Day(dateType 0)도 endDate 에 startDate 와 같은 값을 넣는다 (기간 겹침 조회가 인덱스를 타도록).
 * <p>
 * 값 하나의 필수 여부 / 길이는 여기의 검증 애너테이션이, 기간 / 소유자 / 잠금 확인은 ScheduleService 가 한다.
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
    // 0: One Day, 1: Long-term
    @NotNull(message = "기간 구분을 선택하세요.")
    @Min(value = 0, message = "기간 구분 값이 올바르지 않습니다.")
    @Max(value = 1, message = "기간 구분 값이 올바르지 않습니다.")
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
    // SERVICE (ScheduleType.CseService / AppService 의 code)
    @NotBlank(message = "Service 를 선택하세요.")
    @Size(max = 3, message = "Service 값이 올바르지 않습니다.")
    private String service;
    // 0: 미선택, 1: Standby, 2: Non-Standby
    private Integer standBy;
    // 0: 미선택, 1: 통화 가능, 2: 통화 불가
    private Integer callAvailable;

    // 장비정보: 검색 키 (FUNC_LOC / SERIAL_NO / DUMMY) 와 검색 값
    @Size(max = 20, message = "장비 검색 구분은 20자까지 입력할 수 있습니다.")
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
    // 설치 위치
    @Size(max = 200, message = "설치 위치는 200자까지 입력할 수 있습니다.")
    private String location;
    // 계약정보
    @Size(max = 20, message = "계약정보는 20자까지 입력할 수 있습니다.")
    private String contractStatus;

    // CS Sales 승인 (On call 장비일 경우): 0: 미선택, 1: 승인, 2: 미승인
    private Integer csSalesApprovalYn;
    // CS Sales 승인 담당자 (siemens_hr_data.idx) 와 이름
    private Long csSales;
    @Size(max = 50, message = "CS Sales 이름은 50자까지 입력할 수 있습니다.")
    private String csSalesName;
    // CS Sales 에 메일 발송할 때 장비정보에서 가져와 매핑
    @Size(max = 10, message = "SSM 은 10자까지 입력할 수 있습니다.")
    private String ssm;
    // 메일 전달여부 0: 미발송, 1: 발송
    private Integer emailSentYn;

    // 노티: 0: 미선택, 1: 네 ( 노티있음 ), 2: 아니오(노티요청)
    private Integer notiRelease;
    // 0: 미선택, 1: 신규노티, 2: 기존노티, 3: 확인불가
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

    // 등록, 숨김, 취소
    @NotBlank(message = "상태를 선택하세요.")
    @Pattern(regexp = "^(등록|숨김|취소)?$", message = "상태 값이 올바르지 않습니다.")
    private String status;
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
    private String region;
    private String mainModality;


    // 시작일 / 종료일을 날짜 입력 칸(input type=date)에 넣는 yyyy-MM-dd 로
    public String getStartDateInput() {
        return DateUtil.toInputDate(startDate);
    }

    public String getEndDateInput() {
        return DateUtil.toInputDate(endDate);
    }

    // 잠금 처리된 스케쥴인지 (잠금이면 담당자가 수정 / 삭제할 수 없다)
    public boolean isLocked() {
        return adminCheckYn != null && adminCheckYn == 1;
    }

    // 등록 / 수정 응답 (JsonResponse 의 data): 저장한 스케쥴의 idx
    public record ScheduleResponse(long idx) {}
}
