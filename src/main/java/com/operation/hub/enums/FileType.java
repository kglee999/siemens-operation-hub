package com.operation.hub.enums;

/**
 * 파일 형식(Content-Type) 공통 값 (showcle global/enums/FileType 과 같은 방식).
 * 파일을 만들거나 내려보낼 때 형식 문자열을 직접 쓰지 않고 여기 값을 쓴다 (ExcelHelper.export, FileHelper.download).
 */
public final class FileType {

    public static final String APPLICATION_XLSX = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
}
