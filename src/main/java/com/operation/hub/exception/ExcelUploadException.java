package com.operation.hub.exception;

/**
 * 업로드한 엑셀을 읽을 수 없을 때 던진다 (showcle 프로젝트의 ExcelUploadException). message 는 화면에 보여 줄 안내 문구다.
 * GlobalExceptionHandler 가 HTTP 400 의 JsonResponse (message: EXCEL_UPLOAD_ERROR, data: 안내 문구) 로 바꾼다.
 */
public class ExcelUploadException extends RuntimeException {

    public ExcelUploadException(String message) {
        super(message);
    }

    public ExcelUploadException(String message, Throwable cause) {
        super(message, cause);
    }
}
