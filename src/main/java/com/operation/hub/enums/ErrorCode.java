package com.operation.hub.enums;

import lombok.Getter;

/**
 * 업무 오류 코드. BusinessException 으로 던지면 이름이 응답의 message, 문구(text)가 data 로 나간다.
 * 예) throw new BusinessException(ErrorCode.HR_PERNR_ALREADY_EXISTS);
 */
@Getter
public enum ErrorCode {

    // 공통 (어느 화면에서나 쓴다)
    SERVER_DB_UPDATE_ERROR("디비 업데이트가 실패하였습니다."),
    // 조회 / 수정 / 삭제하려는 데이터가 없다 (이미 삭제된 경우 포함)
    DATA_NOT_FOUND("존재하지 않는 데이터입니다."),
    // 업로드한 엑셀을 읽을 수 없다. 문구는 ExcelUploadException 이 정한다
    EXCEL_UPLOAD_ERROR("엑셀 파일을 읽을 수 없습니다."),
    // 로그인: 없는 사번이거나 비밀번호가 틀렸다 (어느 쪽인지 알리지 않는다, CS Webtool 과 같은 문구)
    LOGIN_NOT_MATCH("입력하신 사번 혹은 비밀번호를 다시 확인해주세요."),
    // HR Table (사용자 관리)
    HR_PERNR_ALREADY_EXISTS("이미 등록된 사번입니다."),
    HR_MANAGER_SELF("본인을 Manager 로 지정할 수 없습니다."),
    HR_STANDBY_OFF_PERIOD_REQUIRED("724 Off 설정 기간의 시작일과 종료일을 모두 선택하세요."),
    HR_STANDBY_OFF_PERIOD_INVALID("724 Off 설정 기간의 종료일이 시작일보다 빠릅니다."),

    // PM/TS 그룹 관리: 그리드 저장 대상 중 삭제(discarded = 1)되었거나 CSE 팀이 아닌 사람이 있다 (화면을 띄운 사이 바뀐 경우)
    PMTS_HR_NOT_FOUND("삭제되었거나 대상(CSE)이 아닌 사용자가 있습니다. 다시 조회한 뒤 저장하세요."),
    // PM/TS 그룹 관리: 업로드한 엑셀의 내용이 잘못됐다. 문구는 잘못된 행마다 한 줄씩 서비스가 정한다
    PMTS_EXCEL_UPLOAD_INVALID("엑셀 내용을 확인해 주세요."),

    // 724 당직 관리: 저장(그리드 / 엑셀)할 내용이 잘못됐다. 문구는 잘못된 행마다 한 줄씩 서비스가 정한다 (하나라도 있으면 아무것도 저장하지 않는다)
    DUTY_INVALID("당직 내용을 확인해 주세요."),

    // 724 CSE List: 저장할 내용이 잘못됐다. 문구는 잘못된 행마다 한 줄씩 서비스가 정한다 (하나라도 있으면 아무것도 저장하지 않는다)
    CSE_LIST_INVALID("CSE List 내용을 확인해 주세요."),
    // 724 CSE List: 운영일(08시 ~ 익일 08시) 기준 당일이 아닌 날짜는 저장할 수 없다
    CSE_LIST_NOT_EDITABLE_DATE("당일(08시 기준) 날짜만 수정할 수 있습니다."),

    // 724 CSE Dispatch / History: 조회하거나 저장할 내용이 잘못됐다. 문구는 서비스가 정한다
    DISPATCH_INVALID("Dispatch 내용을 확인해 주세요."),

    // 운행기록부 차량관리
    SERVICE_CAR_NUM_ALREADY_EXISTS("이미 등록된 차량번호입니다."),
    SERVICE_CAR_DATE_INVALID("날짜가 올바르지 않습니다."),
    SERVICE_CAR_CONTRACT_PERIOD_INVALID("계약 종료일이 계약 시작일보다 빠릅니다."),
    SERVICE_CAR_NOT_CONTRACT_DATE("취득개시일과 처분종료일은 [계약시작일과 계약종료일 사이]에 존재하는 날짜이어야 합니다."),
    SERVICE_CAR_USER_PERIOD_INVALID("처분/종료일은 취득/개시일 이후여야 합니다."),
    SERVICE_CAR_USER_NOT_FOUND("사용자가 확인되지 않습니다."),
    SERVICE_CAR_USER_DUPLICATED("같은 이름의 사용자가 여러 명입니다. 사번으로 검색하세요."),

    // 운행기록부
    SERVICE_CAR_NOT_AUTH("차량의 권한이 없습니다."),
    SERVICE_CAR_RECORD_NOT_PERIOD("취득기간 이전이거나 1개월전, 1개월 후 데이터는 수정하실 수 없습니다."),
    SERVICE_CAR_RECORD_SEARCH_PERIOD_INVALID("조회 기간을 확인하세요. 최대 2년까지 조회할 수 있습니다."),

    // 운행기록통계
    SERVICE_CAR_STATS_SEARCH_PERIOD_INVALID("조회 기간을 확인하세요. 최대 1년까지 조회할 수 있습니다."),

    // CSE/Apps 일별현황
    WORK_HOURS_DAILY_SEARCH_PERIOD_INVALID("조회 기간을 확인하세요. 최대 2개월까지 조회할 수 있습니다."),

    // 스케쥴 관리 (My Schedule)
    SCHEDULE_TEAM_NOT_ALLOWED("스케쥴은 CSE / RSC / APP 팀만 등록할 수 있습니다."),
    SCHEDULE_LOCKED("관리자가 잠근 스케쥴은 수정하거나 삭제할 수 없습니다."),
    SCHEDULE_DATE_INVALID("날짜가 올바르지 않습니다."),
    SCHEDULE_PERIOD_INVALID("End Date 는 Start Date 보다 빠를 수 없습니다."),
    SCHEDULE_TIME_INVALID("시작 / 종료 시간이 없거나 올바르지 않습니다."),
    SCHEDULE_TIME_PERIOD_INVALID("End Time 은 Start Time 보다 늦어야 합니다."),
    SCHEDULE_SERVICE_INVALID("선택할 수 없는 Service 입니다."),
    SCHEDULE_EQUIPMENT_REQUIRED("장비를 검색해서 선택하세요."),
    SCHEDULE_NOTI_NO_INVALID("노티 번호가 올바르지 않습니다. 6(UI 는 9)으로 시작하는 12자리 숫자여야 합니다."),

    // 수신 API (Snowflake 장비 / RPA CATSDB) 공통: 받은 목록이 잘못됐다. 문구(영문)는 서비스 / 컨트롤러가 정한다
    // ("[2] Serial No is required", "[2] WORKDATE is invalid: 2026121")
    BATCH_PARAM_INVALID("Parameter Error");

    private final String text;

    ErrorCode(String text) {
        this.text = text;
    }
}
