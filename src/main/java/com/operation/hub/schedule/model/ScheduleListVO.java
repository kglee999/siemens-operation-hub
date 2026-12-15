package com.operation.hub.schedule.model;

import com.operation.hub.enums.ScheduleType;
import com.operation.hub.util.DateUtil;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * My Schedule 목록(달력 + 표) 한 줄 (siemens_schedule, ScheduleMapper.findAllByMonth).
 * 등록 / 수정에 쓰는 Schedule 과 따로 두고, 목록에 필요한 값과 코드 이름(…Nm)만 가진다.
 * 날짜는 yyyyMMdd, 시간은 HHmm 문자열 그대로 내려주고 화면이 표시 형식으로 바꾼다.
 */
@Getter
@Setter
@ToString
public class ScheduleListVO {

    private Long idx;
    private Long hrIdx;
    private String team;
    // 0: One Day, 1: Long-term
    private Integer dateType;
    private String startDate;
    private String endDate;
    private String startTime;
    private String endTime;
    private String travelTo;
    private String arrivalTo;
    // WORK TYPE (ScheduleType.WorkType 의 code)
    private String workType;
    // SERVICE (ScheduleType.CseService / AppService 의 code)
    private String service;

    // 장비: 검색 구분 (FUNC_LOC / SERIAL_NO / DUMMY) 과 검색 값
    private String searchType;
    private String searchKey;
    private String equipmentNo;
    private String equipmentName;
    private String hospitalName;
    private String location;
    private String contractStatus;

    // 노티: 0 미선택, 1 네(노티있음), 2 아니오(노티요청)
    private Integer notiRelease;
    private String notiNo;
    private String description;

    // 0 등록, 1 숨김, 2 취소
    private Integer status;
    // 잠금 여부 0 활성화, 1 잠금
    private Integer adminCheckYn;
    // 1 my schedule, 2 team schedule
    private Integer createType;

    // 시작일 / 종료일 yyyy-MM-dd (달력 일정, 목록 날짜 표시)
    public String getStartDateInput() {
        return DateUtil.toInputDate(startDate);
    }

    public String getEndDateInput() {
        return DateUtil.toInputDate(endDate);
    }

    // 코드 → 이름 (ScheduleType 의 enum 이름, 없는 코드면 null)
    public String getWorkTypeNm() {
        return ScheduleType.workTypeName(workType);
    }

    public String getServiceNm() {
        return ScheduleType.serviceName(service);
    }

    public String getStatusNm() {
        return ScheduleType.statusName(status);
    }

    public String getNotiReleaseNm() {
        return ScheduleType.notiReleaseName(notiRelease);
    }

    // 잠금 처리된 스케쥴인지
    public boolean isLocked() {
        return adminCheckYn != null && adminCheckYn == 1;
    }
}
