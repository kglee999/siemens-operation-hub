package com.operation.hub.dispatch724.model.excel;

import com.operation.hub.annotation.ExcelRead;
import com.operation.hub.dispatch724.model.DutyRow;

import lombok.Data;

/**
 * 724 당직 관리 엑셀 업로드의 한 행 (CS Webtool 의 OpDutyUploadVO). 1행은 열 제목, 2행부터 값이다.
 * A: 당직날짜 (yyyyMMdd), B: Region (SG, RW), C: Modality (CT), D ~ M: 순번 1 ~ 10 의 엔지니어 (한글명 또는 영문명).
 * 업로드 양식(/dispatch724/duty/excel-upload-sample)은 src/main/resources/excel/guide/siemens_duty_sample.xlsx 로 D 열(순번 1)까지만 있고,
 * 순번 2 ~ 10 은 필요할 때 E 열부터 이어 적는다.
 */
@Data
public class DutyExcelUpload {

    @ExcelRead(order = 0, title = "당직날짜")
    private String dutyDate;
    @ExcelRead(order = 1, title = "Region")
    private String region;
    @ExcelRead(order = 2, title = "Modality")
    private String modality;
    @ExcelRead(order = 3, title = "이름(한글)")
    private String engineer1;
    @ExcelRead(order = 4, title = "엔지니어2")
    private String engineer2;
    @ExcelRead(order = 5, title = "엔지니어3")
    private String engineer3;
    @ExcelRead(order = 6, title = "엔지니어4")
    private String engineer4;
    @ExcelRead(order = 7, title = "엔지니어5")
    private String engineer5;
    @ExcelRead(order = 8, title = "엔지니어6")
    private String engineer6;
    @ExcelRead(order = 9, title = "엔지니어7")
    private String engineer7;
    @ExcelRead(order = 10, title = "엔지니어8")
    private String engineer8;
    @ExcelRead(order = 11, title = "엔지니어9")
    private String engineer9;
    @ExcelRead(order = 12, title = "엔지니어10")
    private String engineer10;

    // 그리드 저장과 같은 처리를 하도록 DutyRow 로 옮긴다
    public DutyRow toRow() {
        DutyRow row = new DutyRow(dutyDate, region, modality);
        row.setEngineer1(engineer1);
        row.setEngineer2(engineer2);
        row.setEngineer3(engineer3);
        row.setEngineer4(engineer4);
        row.setEngineer5(engineer5);
        row.setEngineer6(engineer6);
        row.setEngineer7(engineer7);
        row.setEngineer8(engineer8);
        row.setEngineer9(engineer9);
        row.setEngineer10(engineer10);
        return row;
    }
}
