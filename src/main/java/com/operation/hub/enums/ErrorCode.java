package com.operation.hub.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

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

    // HR Table (사용자 관리)
    HR_PERNR_ALREADY_EXISTS("이미 등록된 사번입니다."),
    HR_MANAGER_SELF("본인을 Manager 로 지정할 수 없습니다."),
    HR_STANDBY_OFF_PERIOD_REQUIRED("724 Off 설정 기간의 시작일과 종료일을 모두 선택하세요."),
    HR_STANDBY_OFF_PERIOD_INVALID("724 Off 설정 기간의 종료일이 시작일보다 빠릅니다.");

    private final String text;

    ErrorCode(String text) {
        this.text = text;
    }
}
