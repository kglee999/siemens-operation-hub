package com.operation.hub.model.excel;

import java.util.ArrayList;
import java.util.List;

import com.operation.hub.model.WorkHoursDaily;
import com.operation.hub.util.DateUtil;

import lombok.Getter;

// CSE/Apps 일별현황 엑셀 다운로드. 날짜마다 두 열(정상 / 연장)이라 열이 기간에 따라 바뀌므로 @ExcelColumn 대신 제목과 행을 직접 만든다
@Getter
public class WorkHoursDailyExcelDownload {

    public static final String SHEET_NAME = "CSE,Apps 일별현황";
    public static final String TITLE = "CSE/Apps 일별현황";

    private final List<ExcelHeader> headerList = new ArrayList<>();
    private final List<List<Object>> rowList = new ArrayList<>();

    public WorkHoursDailyExcelDownload(WorkHoursDaily.ListResponse listResponse) {

        headerList.add(new ExcelHeader("사번(이름)"));

        for (String date : listResponse.dateList()) {
            headerList.add(new ExcelHeader(DateUtil.format(date, "yyyy-MM-dd (E)"), List.of("정상", "연장")));
        }

        for (WorkHoursDaily.Person person : listResponse.list()) {
            List<Object> row = new ArrayList<>();
            row.add(person.pernr() + " (" + person.korName() + ")");

            for (WorkHoursDaily.Hour hour : person.hourList()) {
                row.add(hour.bhour());
                row.add(hour.ehour());
            }
            rowList.add(row);
        }
    }
}
