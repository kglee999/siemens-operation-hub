package com.operation.hub.domain.serviceCar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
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
import java.util.List;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.operation.hub.common.mapper.LoginMapper;
import com.operation.hub.model.principal.LoginVO;
import com.operation.hub.domain.serviceCar.mapper.ServiceCarStatsMapper;
import com.operation.hub.model.ServiceCarStatsRow;
import com.operation.hub.model.excel.ServiceCarStatsExcelDownload;
import com.operation.hub.model.search.ServiceCarStatsCondition;
import com.operation.hub.util.DateUtil;

// 운행기록통계 (ServiceCarStatsController). DB 없이 돌도록 매퍼를 가짜로 바꾸고, 조회 조건은 매퍼에 넘어간 값으로 확인한다.
// 실제 SQL 은 ServiceCarManageDbTest 가 확인한다
@SpringBootTest
@AutoConfigureMockMvc
@WithUserDetails(value = "2025000", userDetailsServiceBeanName = "loginService", setupBefore = TestExecutionEvent.TEST_EXECUTION)
@DisplayName("운행기록통계")
class ServiceCarStatsControllerTest {

    private static final String URL = "/service-car/stats";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ServiceCarStatsMapper serviceCarStatsMapper;

    @MockitoBean
    private LoginMapper loginMapper;

    @BeforeEach
    void setUp() {
        given(loginMapper.findByPernr("2025000")).willReturn(user("2025000", "BAS", 1));
        given(loginMapper.findByPernr("2025001")).willReturn(user("2025001", "ADM", 0));
    }

    private static LoginVO user(String pernr, String accessLevel, int carAdminYn) {
        LoginVO u = new LoginVO();
        u.setPernr(pernr);
        u.setAccessLevel(accessLevel);
        u.setCarAdminYn(carAdminYn);
        return u;
    }

    private ServiceCarStatsCondition captured() {
        ArgumentCaptor<ServiceCarStatsCondition> captor = ArgumentCaptor.forClass(ServiceCarStatsCondition.class);
        verify(serviceCarStatsMapper).findAll(captor.capture());
        return captor.getValue();
    }

    // ---------------------------------------------------------------- 권한

    @ParameterizedTest
    @ValueSource(strings = {"", "/list", "/excel"})
    @WithUserDetails(value = "2025001", userDetailsServiceBeanName = "loginService", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @DisplayName("권한: 운행기록부 관리자가 아니면 Admin 도 조회할 수 없다")
    void onlyCarAdminCanRead(String path) throws Exception {
        mockMvc.perform(get(URL + path).header("x-ajax-call", "true")).andExpect(status().isForbidden());
        verify(serviceCarStatsMapper, never()).findAll(any());
        verify(serviceCarStatsMapper, never()).findExcelList(any());
    }

    // ---------------------------------------------------------------- 조회

    @Test
    @DisplayName("화면: 기간의 기본값은 이번 과세기간")
    void page() throws Exception {
        mockMvc.perform(get(URL)).andExpect(status().isOk()).andExpect(view().name("service-car/stats"))
                .andExpect(model().attribute("firstDate", DateUtil.toInputDate(DateUtil.serviceCarFirstDay())))
                .andExpect(model().attribute("lastDate", DateUtil.toInputDate(DateUtil.serviceCarLastDay())));

        assertThat(DateUtil.serviceCarFirstDay()).endsWith("1001");
        assertThat(DateUtil.serviceCarLastDay()).endsWith("0930");
        assertThat(DateUtil.today()).isBetween(DateUtil.serviceCarFirstDay(), DateUtil.serviceCarLastDay());
    }

    @Test
    @DisplayName("목록: 검색 조건과 페이징 값을 넘기고 전체 건수를 돌려준다")
    void list() throws Exception {
        ServiceCarStatsRow row = new ServiceCarStatsRow();
        row.setCarNum("12가 3456");
        row.setDrivingSum(new BigDecimal("40"));
        row.setWorkRate(new BigDecimal("87.50"));
        row.setChargeSum(new BigDecimal("32.55"));
        given(serviceCarStatsMapper.findAll(any())).willReturn(List.of(row));
        given(serviceCarStatsMapper.countAll(any())).willReturn(101);

        mockMvc.perform(get(URL + "/list").param("firstDate", "2026-01-01").param("lastDate", "2026-12-31")
                        .param("owner", "C").param("carNum", "3456").param("userNm", "홍").param("offset", "100").param("limit", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalCount").value(101))
                .andExpect(jsonPath("$.data.list[0].carNum").value("12가 3456"))
                .andExpect(jsonPath("$.data.list[0].workRate").value(87.5))
                .andExpect(jsonPath("$.data.list[0].chargeSum").value(32.55));

        ServiceCarStatsCondition search = captured();
        assertThat(search.getFirstDate()).isEqualTo("20260101");
        assertThat(search.getLastDate()).isEqualTo("20261231");
        assertThat(search.getOwner()).isEqualTo("C");
        assertThat(search.getCarNum()).isEqualTo("3456");
        assertThat(search.getUserNm()).isEqualTo("홍");
        assertThat(search.getOffset()).isEqualTo(100);
    }

    @Test
    @DisplayName("목록: 기간이 없으면 이번 과세기간으로 조회한다")
    void listDefaultPeriod() throws Exception {
        mockMvc.perform(get(URL + "/list")).andExpect(status().isOk()).andExpect(jsonPath("$.data.totalCount").value(0));

        ServiceCarStatsCondition search = captured();
        assertThat(search.getFirstDate()).isEqualTo(DateUtil.serviceCarFirstDay());
        assertThat(search.getLastDate()).isEqualTo(DateUtil.serviceCarLastDay());
    }

    @ParameterizedTest
    @CsvSource({
            "20260231, 20261231, SERVICE_CAR_DATE_INVALID",
            "2026, 20261231, SERVICE_CAR_DATE_INVALID",
            "20261231, 20260101, SERVICE_CAR_STATS_SEARCH_PERIOD_INVALID",
            "20260101, 20270102, SERVICE_CAR_STATS_SEARCH_PERIOD_INVALID"
    })
    @DisplayName("목록: 날짜가 아니거나 기간이 거꾸로이거나 1년을 넘으면 조회하지 않는다")
    void listInvalidPeriod(String firstDate, String lastDate, String message) throws Exception {
        mockMvc.perform(get(URL + "/list").param("firstDate", firstDate).param("lastDate", lastDate))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value(message));
        verify(serviceCarStatsMapper, never()).findAll(any());
    }

    @Test
    @DisplayName("목록: 꼭 1년인 기간은 조회한다")
    void listOneYear() throws Exception {
        mockMvc.perform(get(URL + "/list").param("firstDate", "20260101").param("lastDate", "20270101")).andExpect(status().isOk());
    }

    @Test
    @DisplayName("엑셀 다운로드")
    void excel() throws Exception {
        ServiceCarStatsExcelDownload row = new ServiceCarStatsExcelDownload();
        row.setCarNum("12가 3456");
        row.setKorName("홍길동");
        row.setDrivingSum(new BigDecimal("40"));
        given(serviceCarStatsMapper.findExcelList(any())).willReturn(List.of(row));

        byte[] file = mockMvc.perform(get(URL + "/excel").param("firstDate", "2026-01-01").param("lastDate", "2026-12-31"))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();
        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(file))) {
            Sheet sheet = workbook.getSheetAt(0);
            assertThat(sheet.getSheetName()).isEqualTo("운행기록부 통계 현황");
            assertThat(sheet.getRow(2).getLastCellNum()).isEqualTo((short) 11);
            assertThat(sheet.getRow(3).getCell(0).getStringCellValue()).isEqualTo("12가 3456");
            assertThat(sheet.getRow(3).getCell(4).getStringCellValue()).isEqualTo("홍길동");
            assertThat(sheet.getRow(3).getCell(5).getNumericCellValue()).isEqualTo(40);
        }
    }
}
