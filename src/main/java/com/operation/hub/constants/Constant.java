package com.operation.hub.constants;

/**
 * 여러 곳에서 쓰는 고정 값 (showcle 의 global/constants/Constant 와 같은 방식).
 * 화면 하나의 규칙에만 쓰는 값은 그 화면의 클래스에 둔다
 */
public final class Constant {

    private Constant() {
    }

    // PM/TS 엑셀 업로드 양식 파일 (클래스패스, src/main/resources/excel/guide/). 열 순서는 PmtsExcelUpload 의 @ExcelRead order 와 맞춘다
    public static final String PMTS_EXCEL_SAMPLE = "excel/guide/siemens_pmts_sample.xlsx";

    // 724 당직 관리 엑셀 업로드 양식 파일. 열 순서는 DutyExcelUpload 의 @ExcelRead order 와 맞춘다
    public static final String DUTY_EXCEL_SAMPLE = "excel/guide/siemens_duty_sample.xlsx";}