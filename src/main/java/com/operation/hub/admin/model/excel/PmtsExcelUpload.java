package com.operation.hub.admin.model.excel;

import com.operation.hub.admin.model.PmtsData;
import com.operation.hub.annotation.ExcelRead;

import lombok.Data;

/**
 * PM/TS 그룹 관리 엑셀 업로드의 한 행 (CS Webtool 의 AdmPmtsUploadVO). 1행은 열 제목, 2행부터 값이다.
 * A: 연도, B: 이름(한글), C ~ N: 1 ~ 12월 (빈 값, PM, TS).
 * 업로드 양식(/admin/pmts/excel-upload-sample)은 src/main/resources/excel/guide/siemens_pmts_sample.xlsx 이며, 열 순서를 아래 order 와 맞춘다.
 */
@Data
public class PmtsExcelUpload {

    @ExcelRead(order = 0, title = "연도")
    private String year;
    @ExcelRead(order = 1, title = "이름")
    private String korName;
    @ExcelRead(order = 2, title = "1월")
    private String month1;
    @ExcelRead(order = 3, title = "2월")
    private String month2;
    @ExcelRead(order = 4, title = "3월")
    private String month3;
    @ExcelRead(order = 5, title = "4월")
    private String month4;
    @ExcelRead(order = 6, title = "5월")
    private String month5;
    @ExcelRead(order = 7, title = "6월")
    private String month6;
    @ExcelRead(order = 8, title = "7월")
    private String month7;
    @ExcelRead(order = 9, title = "8월")
    private String month8;
    @ExcelRead(order = 10, title = "9월")
    private String month9;
    @ExcelRead(order = 11, title = "10월")
    private String month10;
    @ExcelRead(order = 12, title = "11월")
    private String month11;
    @ExcelRead(order = 13, title = "12월")
    private String month12;

    // 그리드 저장과 같은 처리를 하도록 PmtsData 로 옮긴다 (이름과 월 값)
    public PmtsData toData() {
        PmtsData data = new PmtsData();
        data.setKorName(korName);
        data.setMonth1(month1);
        data.setMonth2(month2);
        data.setMonth3(month3);
        data.setMonth4(month4);
        data.setMonth5(month5);
        data.setMonth6(month6);
        data.setMonth7(month7);
        data.setMonth8(month8);
        data.setMonth9(month9);
        data.setMonth10(month10);
        data.setMonth11(month11);
        data.setMonth12(month12);
        return data;
    }
}
