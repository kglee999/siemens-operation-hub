package com.operation.hub.domain.workHours;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.util.List;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.operation.hub.domain.workHours.mapper.WorkHoursWeeklyMapper;
import com.operation.hub.enums.CatsDbType.WARNING;
import com.operation.hub.model.WorkHoursWeekly;
import com.operation.hub.model.search.WorkHoursWeeklyCondition;
import com.operation.hub.util.DateUtil;

// CSE/Apps 업무현황 (WorkHoursWeeklyController). DB 없이 돌도록 매퍼를 가짜로 바꾼다. SQL 은 WorkHoursWeeklyDbTest
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "BASIC")
@DisplayName("CSE/Apps 업무현황")
class WorkHoursWeeklyControllerTest {

    private static final String URL = "/work-hours/weekly";

    @Autowired private MockMvc mockMvc;
    @MockitoBean private WorkHoursWeeklyMapper mapper;

    private static WorkHoursWeekly row(String team, String korName, String bhour, String ehour) {
        WorkHoursWeekly row = new WorkHoursWeekly();
        BigDecimal zero = BigDecimal.ZERO;
        row.setTeam(team);
        row.setRegion("SG");
        row.setKorName(korName);
        row.setBhour(new BigDecimal(bhour));
        row.setEhour(new BigDecimal(ehour));
        row.setWhour(row.getBhour().add(row.getEhour()));
        row.setWork(row.getWhour());
        row.setTrav(zero);
        row.setTraining(zero);
        row.setMeeting(zero);
        row.setOffice(zero);
        row.setRemote(zero);
        row.setSbtrav(zero);
        row.setBreaktime(zero);
        row.setComp(zero);
        row.setNonprod(zero);
        return row;
    }

    private static WorkHoursWeekly average(String team, String bhour, String ehour) {
        WorkHoursWeekly row = row(team, null, bhour, ehour);
        row.setRegion(null);
        row.setAverage(true);
        return row;
    }

    private WorkHoursWeeklyCondition captured() {
        ArgumentCaptor<WorkHoursWeeklyCondition> captor = ArgumentCaptor.forClass(WorkHoursWeeklyCondition.class);
        verify(mapper).findAll(captor.capture());
        return captor.getValue();
    }

    @Test
    @DisplayName("화면: 조직설정 목록과 표시기준")
    void page() throws Exception {
        mockMvc.perform(get(URL)).andExpect(status().isOk()).andExpect(view().name("work-hours/weekly"))
            .andExpect(model().attributeExists("teamList", "regionList", "mainModalityList", "earlyWarning", "warning"));
        assertThat(WARNING.EARLY_WARNING.getDisplay()).isEqualTo("36~37 / 6~8");
        assertThat(WARNING.WARNING.getDisplay()).isEqualTo("38 / 9");
    }

    @Test
    @DisplayName("목록: 팀평균 행은 이름이 팀평균이고 표시기준을 쓰지 않는다 (평균 계산은 쿼리: WorkHoursWeeklyDbTest)")
    void list() throws Exception {
        given(mapper.findAll(any())).willReturn(List.of(row("CSE", "가", "40", "10"), row("CSE", "나", "36", "0"), row("CSE", "다", "0", "0"), average("CSE", "38", "3.33")));

        mockMvc.perform(get(URL + "/list")).andExpect(status().isOk())
            .andExpect(jsonPath("$.data", hasSize(4)))
            .andExpect(jsonPath("$.data[0].korName").value("가"))
            .andExpect(jsonPath("$.data[0].whour").value(50))
            .andExpect(jsonPath("$.data[0].warning").value("WARNING"))
            .andExpect(jsonPath("$.data[1].warning").value("EARLY_WARNING"))
            .andExpect(jsonPath("$.data[2].warning").value(nullValue()))
            .andExpect(jsonPath("$.data[3].korName").value("팀평균"))
            .andExpect(jsonPath("$.data[3].average").value(true))
            .andExpect(jsonPath("$.data[3].warning").value(nullValue()));
    }

    @ParameterizedTest(name = "근무 {0} / 연장 {1} → {2}")
    @CsvSource({ "35.99, 5.99,", "36, 0, EARLY_WARNING", "0, 6, EARLY_WARNING", "37.99, 8.99, EARLY_WARNING", "38, 0, WARNING", "0, 9, WARNING" })
    @DisplayName("표시기준")
    void warning(BigDecimal bhour, BigDecimal ehour, WARNING expected) {
        assertThat(WARNING.of(bhour, ehour)).isEqualTo(expected);
    }

    @Test
    @DisplayName("검색 조건: 고른 날짜가 속한 토 ~ 금으로 맞추고 (받은 endDate 는 쓰지 않는다), Modality 는 원래 글자로 찾는다")
    void condition() throws Exception {
        mockMvc.perform(get(URL + "/list").param("startDate", "20261224").param("endDate", "20991231")
            .param("team", "CSE").param("region", "SG").param("mainModality", "D&A")).andExpect(status().isOk()).andExpect(jsonPath("$.data", hasSize(0)));

        WorkHoursWeeklyCondition search = captured();
        assertThat(List.of(search.getStartDate(), search.getEndDate(), search.getTeam(), search.getRegion(), search.getMainModality()))
            .containsExactly("20261219", "20261225", "CSE", "SG", "D&A");
    }

    @ParameterizedTest
    @ValueSource(strings = { "", "20261340", "abc" })
    @DisplayName("날짜가 비었거나 잘못되면 이번 주")
    void wrongDate(String startDate) throws Exception {
        mockMvc.perform(get(URL + "/list").param("startDate", startDate)).andExpect(status().isOk());

        assertThat(captured().getStartDate()).isEqualTo(DateUtil.weekPeriod(DateUtil.today())[0]);
    }

    @Test
    @DisplayName("엑셀: 화면과 같은 행 (팀평균 포함), 시간은 숫자")
    void excel() throws Exception {
        given(mapper.findAll(any())).willReturn(List.of(row("D&amp;A", "가", "38", "1.5"), average("D&amp;A", "38", "1.5")));

        byte[] file = mockMvc.perform(get(URL + "/excel").param("startDate", "20261219")).andExpect(status().isOk())
            .andReturn().getResponse().getContentAsByteArray();

        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(file))) {
            Sheet sheet = workbook.getSheetAt(0);
            assertThat(sheet.getRow(2).getLastCellNum()).isEqualTo((short) 16);
            assertThat(sheet.getRow(2).getCell(12).getStringCellValue()).isEqualTo("SBTRAV (제외)");
            assertThat(sheet.getRow(3).getCell(0).getStringCellValue()).isEqualTo("D&A");
            assertThat(sheet.getRow(3).getCell(3).getNumericCellValue()).isEqualTo(39.5);
            assertThat(sheet.getRow(4).getCell(2).getStringCellValue()).isEqualTo("팀평균");
            assertThat(sheet.getLastRowNum()).isEqualTo(4);
        }
    }
}
