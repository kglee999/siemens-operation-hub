package com.operation.hub.model.excel;

import java.math.BigDecimal;

import org.apache.poi.ss.usermodel.CellType;

import com.operation.hub.annotation.ExcelColumn;
import com.operation.hub.annotation.ExcelExport;
import com.operation.hub.model.WorkHoursWeekly;

import lombok.Data;

// CSE/Apps 업무현황 엑셀 다운로드의 한 행. 열과 행은 화면 목록과 같다 (팀평균 포함)
@Data
@ExcelExport(sheetName = "CSE,Apps 업무현황", title = "CSE/Apps 업무현황")
public class WorkHoursWeeklyExcelDownload {

    @ExcelColumn(order = 1, title = "Team")
    private String team;
    @ExcelColumn(order = 2, title = "Region")
    private String region;
    @ExcelColumn(order = 3, title = "엔지니어")
    private String korName;
    @ExcelColumn(order = 4, title = "총근무시간", cellType = CellType.NUMERIC)
    private BigDecimal whour;
    @ExcelColumn(order = 5, title = "근무시간", cellType = CellType.NUMERIC)
    private BigDecimal bhour;
    @ExcelColumn(order = 6, title = "연장근무시간", cellType = CellType.NUMERIC)
    private BigDecimal ehour;
    @ExcelColumn(order = 7, title = "Work (포함)", cellType = CellType.NUMERIC)
    private BigDecimal work;
    @ExcelColumn(order = 8, title = "TRAV (포함)", cellType = CellType.NUMERIC)
    private BigDecimal trav;
    @ExcelColumn(order = 9, title = "Training (포함)", cellType = CellType.NUMERIC)
    private BigDecimal training;
    @ExcelColumn(order = 10, title = "Meeting (포함)", cellType = CellType.NUMERIC)
    private BigDecimal meeting;
    @ExcelColumn(order = 11, title = "Office (포함)", cellType = CellType.NUMERIC)
    private BigDecimal office;
    @ExcelColumn(order = 12, title = "Remote (포함)", cellType = CellType.NUMERIC)
    private BigDecimal remote;
    @ExcelColumn(order = 13, title = "SBTRAV (제외)", cellType = CellType.NUMERIC)
    private BigDecimal sbtrav;
    @ExcelColumn(order = 14, title = "Break (제외)", cellType = CellType.NUMERIC)
    private BigDecimal breaktime;
    @ExcelColumn(order = 15, title = "Comp (제외)", cellType = CellType.NUMERIC)
    private BigDecimal comp;
    @ExcelColumn(order = 16, title = "Non Prod (제외)", cellType = CellType.NUMERIC)
    private BigDecimal nonprod;

    public WorkHoursWeeklyExcelDownload(WorkHoursWeekly row) {
        team = row.getTeam();
        region = row.getRegion();
        korName = row.getKorName();
        whour = row.getWhour();
        bhour = row.getBhour();
        ehour = row.getEhour();
        work = row.getWork();
        trav = row.getTrav();
        training = row.getTraining();
        meeting = row.getMeeting();
        office = row.getOffice();
        remote = row.getRemote();
        sbtrav = row.getSbtrav();
        breaktime = row.getBreaktime();
        comp = row.getComp();
        nonprod = row.getNonprod();
    }
}
