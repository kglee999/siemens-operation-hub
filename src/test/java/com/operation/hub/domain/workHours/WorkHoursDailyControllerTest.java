package com.operation.hub.domain.workHours;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.ss.util.CellRangeAddress;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.operation.hub.domain.workHours.mapper.WorkHoursDailyMapper;
import com.operation.hub.model.WorkHoursDaily;
import com.operation.hub.model.search.WorkHoursDailyCondition;
import com.operation.hub.util.DateUtil;

// CSE/Apps 일별현황 (WorkHoursDailyController). DB 없이 돌도록 매퍼를 가짜로 바꾼다. SQL 은 WorkHoursDailyDbTest
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "BASIC")
@DisplayName("CSE/Apps 일별현황")
class WorkHoursDailyControllerTest {

    private static final String URL = "/work-hours/daily";

    @Autowired private MockMvc mockMvc;
    @MockitoBean private WorkHoursDailyMapper mapper;

    private static WorkHoursDaily row(long hrIdx, String korName, String workdate, String bhour, String ehour) {
        WorkHoursDaily row = new WorkHoursDaily();
        row.setHrIdx(hrIdx);
        row.setPernr("P" + hrIdx);
        row.setKorName(korName);
        row.setWorkdate(workdate);
        row.setBhour(new BigDecimal(bhour));
        row.setEhour(new BigDecimal(ehour));
        return row;
    }

    // 매퍼가 받은 날짜 목록
    @SuppressWarnings("unchecked")
    private List<String> capturedDateList() {
        ArgumentCaptor<List<String>> captor = ArgumentCaptor.forClass(List.class);
        verify(mapper).findAll(any(), captor.capture());
        return captor.getValue();
    }

    private void givenTwoPeople() {
        given(mapper.findAll(any(), anyList())).willReturn(List.of(
            row(1, "가", "20261130", "8.00", "1.50"), row(1, "가", "20261201", "0.00", "0.00"),
            row(2, "A&amp;B", "20261130", "7.00", "0.00"), row(2, "A&amp;B", "20261201", "8.00", "3.00")));
    }

    @Test
    @DisplayName("화면: 기간은 이번 달 1일 ~ 말일")
    void page() throws Exception {
        LocalDate today = LocalDate.now();
        mockMvc.perform(get(URL)).andExpect(status().isOk()).andExpect(view().name("work-hours/daily"))
            .andExpect(model().attributeExists("teamList", "regionList", "mainModalityList"))
            .andExpect(model().attribute("firstDate", today.withDayOfMonth(1).toString()))
            .andExpect(model().attribute("lastDate", today.withDayOfMonth(today.lengthOfMonth()).toString()));
    }

    @Test
    @DisplayName("목록: 사람별로 묶고 근무시간은 날짜 순서")
    void list() throws Exception {
        givenTwoPeople();

        mockMvc.perform(get(URL + "/list").param("firstDate", "2026-11-30").param("lastDate", "2026-12-01")).andExpect(status().isOk())
            .andExpect(jsonPath("$.data.dateList[0]").value("20261130"))
            .andExpect(jsonPath("$.data.dateList[1]").value("20261201"))
            .andExpect(jsonPath("$.data.list", hasSize(2)))
            .andExpect(jsonPath("$.data.list[0].pernr").value("P1"))
            .andExpect(jsonPath("$.data.list[0].hourList", hasSize(2)))
            .andExpect(jsonPath("$.data.list[0].hourList[0].bhour").value(8.0))
            .andExpect(jsonPath("$.data.list[0].hourList[0].ehour").value(1.5))
            .andExpect(jsonPath("$.data.list[1].hourList[1].ehour").value(3.0));
    }

    @Test
    @DisplayName("목록: 한 사람의 모든 날짜가 빠짐없이 날짜 순서로 들어간다")
    void listAllDays() throws Exception {
        given(mapper.findAll(any(), anyList())).willReturn(List.of(
            row(1, "가", "20261201", "1.00", "0.10"), row(1, "가", "20261202", "2.00", "0.20"), row(1, "가", "20261203", "3.00", "0.30")));

        mockMvc.perform(get(URL + "/list").param("firstDate", "2026-12-01").param("lastDate", "2026-12-03")).andExpect(status().isOk())
            .andExpect(jsonPath("$.data.dateList").value(contains("20261201", "20261202", "20261203")))
            .andExpect(jsonPath("$.data.list", hasSize(1)))
            .andExpect(jsonPath("$.data.list[0].hourList[*].bhour").value(contains(1.0, 2.0, 3.0)))
            .andExpect(jsonPath("$.data.list[0].hourList[*].ehour").value(contains(0.1, 0.2, 0.3)));
        assertThat(capturedDateList()).containsExactly("20261201", "20261202", "20261203");
    }

    @Test
    @DisplayName("목록: 이름이 같아도 다른 사람이면 따로 나온다")
    void listSameName() throws Exception {
        given(mapper.findAll(any(), anyList())).willReturn(List.of(row(1, "가", "20261201", "8.00", "0.00"), row(2, "가", "20261201", "7.00", "0.00")));

        mockMvc.perform(get(URL + "/list").param("firstDate", "2026-12-01").param("lastDate", "2026-12-01")).andExpect(status().isOk())
            .andExpect(jsonPath("$.data.list[*].pernr").value(contains("P1", "P2")))
            .andExpect(jsonPath("$.data.list[*].hourList[0].bhour").value(contains(8.0, 7.0)));
    }

    @Test
    @DisplayName("목록: 검색 결과가 없어도 날짜는 내려준다 (열 제목을 그린다)")
    void listEmpty() throws Exception {
        mockMvc.perform(get(URL + "/list").param("firstDate", "2026-12-01").param("lastDate", "2026-12-02")).andExpect(status().isOk())
            .andExpect(jsonPath("$.data.dateList", hasSize(2))).andExpect(jsonPath("$.data.list", hasSize(0)));
    }

    @Test
    @DisplayName("검색 조건: Modality 는 원래 글자로, 이름은 저장된 모양(이스케이프)대로 찾는다")
    void condition() throws Exception {
        mockMvc.perform(get(URL + "/list").param("firstDate", "2026-12-01").param("lastDate", "2026-12-02")
            .param("team", "APP").param("region", "SG").param("mainModality", "D&A").param("korName", "A&B")).andExpect(status().isOk());

        ArgumentCaptor<WorkHoursDailyCondition> captor = ArgumentCaptor.forClass(WorkHoursDailyCondition.class);
        verify(mapper).findAll(captor.capture(), anyList());
        WorkHoursDailyCondition search = captor.getValue();
        assertThat(List.of(search.getFirstDate(), search.getLastDate(), search.getTeam(), search.getRegion(), search.getMainModality(), search.getKorName()))
            .containsExactly("20261201", "20261202", "APP", "SG", "D&A", "A&amp;B");
    }

    @Test
    @DisplayName("기간이 비었으면 이번 달 1일부터 오늘까지 (오지 않은 날짜는 없다)")
    void defaultPeriod() throws Exception {
        mockMvc.perform(get(URL + "/list").param("firstDate", "").param("lastDate", "")).andExpect(status().isOk());

        LocalDate today = LocalDate.now();
        assertThat(capturedDateList()).hasSize(today.getDayOfMonth())
            .startsWith(DateUtil.toYmd(today.withDayOfMonth(1))).endsWith(DateUtil.toYmd(today));
    }

    @Test
    @DisplayName("시작일만 비었으면 시작일만, 종료일만 비었으면 종료일만 이번 달로 채운다")
    void defaultOneSide() throws Exception {
        String today = LocalDate.now().toString();
        String first = LocalDate.now().withDayOfMonth(1).toString();
        String ymd = DateUtil.today();

        mockMvc.perform(get(URL + "/list").param("lastDate", today)).andExpect(status().isOk())
            .andExpect(jsonPath("$.data.dateList[0]").value(first.replace("-", ""))).andExpect(jsonPath("$.data.dateList[-1]").value(ymd));
        mockMvc.perform(get(URL + "/list").param("firstDate", today)).andExpect(status().isOk())
            .andExpect(jsonPath("$.data.dateList").value(contains(ymd)));
    }

    @Test
    @DisplayName("날짜는 yyyyMMdd 로도 받고, 종료일이 오늘 뒤면 오늘까지만 나온다")
    void untilToday() throws Exception {
        LocalDate today = LocalDate.now();
        mockMvc.perform(get(URL + "/list").param("firstDate", DateUtil.toYmd(today.minusDays(2))).param("lastDate", DateUtil.toYmd(today.plusDays(5))))
            .andExpect(status().isOk());
        assertThat(capturedDateList()).containsExactly(DateUtil.toYmd(today.minusDays(2)), DateUtil.toYmd(today.minusDays(1)), DateUtil.toYmd(today));
    }

    @Test
    @DisplayName("모두 오지 않은 날짜면 빈 목록")
    void futurePeriod() throws Exception {
        LocalDate today = LocalDate.now();
        mockMvc.perform(get(URL + "/list").param("firstDate", today.plusDays(1).toString()).param("lastDate", today.plusDays(3).toString()))
            .andExpect(status().isOk()).andExpect(jsonPath("$.data.dateList", hasSize(0))).andExpect(jsonPath("$.data.list", hasSize(0)));
        verify(mapper, never()).findAll(any(), anyList());
    }

    // 두 달 뒤에 같은 날이 없으면 그 달의 말일까지다 (12/31 → 2/28)
    @ParameterizedTest(name = "{0} ~ {1} = {2}일")
    @CsvSource({ "2026-09-15, 2026-11-15, 62", "2025-12-31, 2026-02-28, 60", "2026-10-05, 2026-10-05, 1" })
    @DisplayName("2개월까지 조회할 수 있다")
    void maxPeriod(String firstDate, String lastDate, int days) throws Exception {
        mockMvc.perform(get(URL + "/list").param("firstDate", firstDate).param("lastDate", lastDate)).andExpect(status().isOk());
        assertThat(capturedDateList()).hasSize(days).startsWith(firstDate.replace("-", "")).endsWith(lastDate.replace("-", ""));
    }

    @ParameterizedTest(name = "{0} ~ {1}")
    @CsvSource({ "2026-09-15, 2026-11-16", "2025-12-31, 2026-03-01", "2026-11-02, 2026-11-01", "2026-11-31, 2026-12-01", "abc, 2026-12-01" })
    @DisplayName("기간 오류")
    void wrongPeriod(String firstDate, String lastDate) throws Exception {
        for (String path : List.of("/list", "/excel")) {
            mockMvc.perform(get(URL + path).param("firstDate", firstDate).param("lastDate", lastDate)).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("WORK_HOURS_DAILY_SEARCH_PERIOD_INVALID"));
        }
        verify(mapper, never()).findAll(any(), anyList());
    }

    @Test
    @DisplayName("엑셀: 날짜마다 정상 / 연장 두 열, 시간은 숫자")
    void excel() throws Exception {
        givenTwoPeople();

        byte[] file = mockMvc.perform(get(URL + "/excel").param("firstDate", "2026-11-30").param("lastDate", "2026-12-01")).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsByteArray();

        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(file))) {
            Sheet sheet = workbook.getSheetAt(0);
            assertThat(sheet.getRow(0).getCell(0).getStringCellValue()).isEqualTo("CSE/Apps 일별현황");
            assertThat(sheet.getRow(2).getCell(0).getStringCellValue()).isEqualTo("사번(이름)");
            assertThat(sheet.getRow(2).getCell(1).getStringCellValue()).isEqualTo("2026-11-30 (월)");
            assertThat(sheet.getRow(2).getCell(3).getStringCellValue()).isEqualTo("2026-12-01 (화)");
            assertThat(sheet.getRow(3).getCell(1).getStringCellValue()).isEqualTo("정상");
            assertThat(sheet.getRow(3).getCell(4).getStringCellValue()).isEqualTo("연장");
            assertThat(sheet.getMergedRegions()).extracting(CellRangeAddress::formatAsString).containsExactlyInAnyOrder("A3:A4", "B3:C3", "D3:E3");
            assertThat(sheet.getRow(4).getCell(0).getStringCellValue()).isEqualTo("P1 (가)");
            assertThat(sheet.getRow(4).getCell(2).getNumericCellValue()).isEqualTo(1.5);
            // 모든 사람의 행은 열 제목과 칸 수가 같다 (사번 + 날짜 2일 x 2)
            assertThat(sheet.getRow(4).getLastCellNum()).isEqualTo((short) 5);
            assertThat(sheet.getRow(5).getLastCellNum()).isEqualTo((short) 5);
            assertThat(sheet.getRow(5).getCell(0).getStringCellValue()).isEqualTo("P2 (A&B)");
            assertThat(sheet.getRow(5).getCell(4).getNumericCellValue()).isEqualTo(3.0);
            assertThat(sheet.getLastRowNum()).isEqualTo(5);
        }
    }

    @Test
    @DisplayName("엑셀: 검색 결과가 없으면 열 제목만 있다")
    void excelEmpty() throws Exception {
        byte[] file = mockMvc.perform(get(URL + "/excel").param("firstDate", "2026-12-01").param("lastDate", "2026-12-01")).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsByteArray();

        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(file))) {
            Sheet sheet = workbook.getSheetAt(0);
            assertThat(sheet.getRow(2).getCell(1).getStringCellValue()).isEqualTo("2026-12-01 (화)");
            assertThat(sheet.getLastRowNum()).isEqualTo(3);
        }
    }
}
