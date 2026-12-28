package com.operation.hub.domain.serviceCar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.operation.hub.annotation.ExcelRead;
import com.operation.hub.common.mapper.LoginMapper;
import com.operation.hub.constants.Constant;
import com.operation.hub.model.principal.LoginVO;
import com.operation.hub.domain.serviceCar.mapper.ServiceCarRecordMapper;
import com.operation.hub.model.ServiceCarMember;
import com.operation.hub.model.ServiceCarRecord;
import com.operation.hub.model.ServiceCarRecordSum;
import com.operation.hub.model.excel.ServiceCarRecordExcelUpload;
import com.operation.hub.util.DateUtil;

// 운행기록부 (ServiceCarRecordController). DB 없이 돌도록 매퍼를 가짜로 바꾼다. 실제 SQL 은 ServiceCarManageDbTest 가 확인한다.
// 입력제한이 오늘 기준이라 날짜는 오늘에서 계산한다
@SpringBootTest
@AutoConfigureMockMvc
@WithUserDetails(value = "2025000", userDetailsServiceBeanName = "loginService", setupBefore = TestExecutionEvent.TEST_EXECUTION)
@DisplayName("운행기록부")
class ServiceCarRecordControllerTest {

    private static final String URL = "/service-car/record";
    private static final LocalDate TODAY = LocalDate.now();

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ServiceCarRecordMapper serviceCarRecordMapper;

    @MockitoBean
    private LoginMapper loginMapper;

    // 입력제한 차량. 열흘 전에 처음 배정됐다
    private ServiceCarMember limited;

    @BeforeEach
    void setUp() {
        LoginVO user = new LoginVO();
        user.setPernr("2025000");
        user.setAccessLevel("BAS");
        given(loginMapper.findByPernr("2025000")).willReturn(user);

        limited = member(7L, 3L, 12, "12가 3456", 1, true, day(-10), null);
        // 미제한 차량. 두 번째 배정이고 어제 끝났다
        ServiceCarMember free = member(8L, 4L, 13, "34나 7890", 0, false, day(-400), day(-1));
        given(serviceCarRecordMapper.findMemberList("2025000")).willReturn(List.of(limited, free));
        given(serviceCarRecordMapper.findSum(any(), any(), any())).willReturn(new ServiceCarRecordSum());
        given(serviceCarRecordMapper.insert(any())).willAnswer(inv -> {
            inv.<ServiceCarRecord>getArgument(0).setIdx(55L);
            return 1;
        });
    }

    private static ServiceCarMember member(long idx, long carIdx, int assgnNo, String carNum, int limitYn, boolean first, String start, String end) {
        ServiceCarMember m = new ServiceCarMember();
        m.setIdx(idx);
        m.setCarIdx(carIdx);
        m.setAssgnNo(assgnNo);
        m.setPernr("2025000");
        m.setCarNum(carNum);
        m.setLimitYn(limitYn);
        m.setFirstAssgn(first);
        m.setStartDate(start);
        m.setEndDate(end);
        m.setKorName("홍길동");
        m.setDeptName("CSE SG");
        return m;
    }

    private static String day(int offset) {
        return DateUtil.toYmd(TODAY.plusDays(offset));
    }

    private static ServiceCarRecord saved(String useDate, int work, int company, int personal) {
        ServiceCarRecord r = new ServiceCarRecord();
        r.setUseDate(useDate);
        r.setWorkKm(BigDecimal.valueOf(work));
        r.setCompanyWorkKm(BigDecimal.valueOf(company));
        r.setPersonalWorkKm(BigDecimal.valueOf(personal));
        r.setDrivingKm(BigDecimal.valueOf(work + company + personal));
        return r;
    }

    private ResultActions save(String body) throws Exception {
        return mockMvc.perform(post(URL + "/save").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static ServiceCarRecordSum sum(String driving, String work, String rate, String charge) {
        ServiceCarRecordSum s = new ServiceCarRecordSum();
        s.setDrivingSum(new BigDecimal(driving));
        s.setWorkSum(new BigDecimal(work));
        s.setWorkRate(new BigDecimal(rate));
        s.setChargeSum(charge == null ? null : new BigDecimal(charge));
        return s;
    }

    private ResultActions upload(Object[]... rows) throws Exception {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet();
            sheet.createRow(0).createCell(0).setCellValue("제목");
            sheet.createRow(1).createCell(0).setCellValue("사용일자");
            for (int i = 0; i < rows.length; i++) {
                Row row = sheet.createRow(i + 2);
                for (int j = 0; j < rows[i].length; j++) {
                    if (rows[i][j] instanceof Number n) row.createCell(j).setCellValue(n.doubleValue());
                    else if (rows[i][j] != null) row.createCell(j).setCellValue(rows[i][j].toString());
                }
            }
            workbook.write(out);
        }
        return mockMvc.perform(multipart(URL + "/excel-upload").file(new MockMultipartFile("excelFile", "a.xlsx", null, out.toByteArray())).with(csrf()));
    }

    private ServiceCarRecord inserted() {
        ArgumentCaptor<ServiceCarRecord> captor = ArgumentCaptor.forClass(ServiceCarRecord.class);
        verify(serviceCarRecordMapper).insert(captor.capture());
        return captor.getValue();
    }

    // ---------------------------------------------------------------- 조회

    @Test
    @DisplayName("화면: 내 차량 목록과 이번 달 기간")
    void page() throws Exception {
        mockMvc.perform(get(URL)).andExpect(status().isOk()).andExpect(view().name("service-car/record"))
                .andExpect(model().attribute("memberList", hasSize(2)))
                .andExpect(model().attribute("firstDate", TODAY.withDayOfMonth(1).toString()))
                .andExpect(model().attribute("lastDate", TODAY.toString()))
                .andExpect(model().attribute("mobile", false));
    }

    @Test
    @DisplayName("화면: 모바일 / 태블릿이면 열을 줄인 목록")
    void pageMobile() throws Exception {
        mockMvc.perform(get(URL).header("User-Agent", "Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X) Mobile/15E148"))
                .andExpect(status().isOk()).andExpect(model().attribute("mobile", true));
    }

    @Test
    @DisplayName("목록: 배정 기간의 하루마다 한 줄이고 계기판 거리를 누적한다")
    void list() throws Exception {
        // 시작일(-10) 전은 빠지므로 -10 ~ -8 의 세 줄. 첫날까지의 누적 거리는 1000 + 30
        ServiceCarRecord charged = saved(day(-10), 10, 15, 5);
        charged.setChargeKwh(new BigDecimal("32.50"));
        given(serviceCarRecordMapper.findAll(limited, day(-10), day(-8))).willReturn(List.of(charged, saved(day(-8), 0, 20, 10)));
        given(serviceCarRecordMapper.findPanelKm(3L, day(-10))).willReturn(new BigDecimal("1030"));
        // 합계는 목록과 같은 기간(배정 기간 안)으로 조회한 값 그대로다
        given(serviceCarRecordMapper.findSum(limited, day(-10), day(-8))).willReturn(sum("60", "45", "75.00", null));

        mockMvc.perform(get(URL + "/list").param("memberIdx", "7").param("firstDate", TODAY.minusDays(20).toString()).param("lastDate", TODAY.minusDays(8).toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.list", hasSize(3)))
                .andExpect(jsonPath("$.data.list[0].useDateNm").value(DateUtil.format(day(-10), "yyyy.MM.dd (E)")))
                .andExpect(jsonPath("$.data.list[0].beforePanelKm").value(1000))
                .andExpect(jsonPath("$.data.list[0].afterPanelKm").value(1030))
                .andExpect(jsonPath("$.data.list[0].chargeKwh").value(32.5))
                .andExpect(jsonPath("$.data.list[2].chargeKwh").isEmpty())
                .andExpect(jsonPath("$.data.list[1].beforePanelKm").value(1030))
                .andExpect(jsonPath("$.data.list[1].drivingKm").value(0))
                .andExpect(jsonPath("$.data.list[1].workKm").isEmpty())
                .andExpect(jsonPath("$.data.list[2].afterPanelKm").value(1060))
                .andExpect(jsonPath("$.data.list[2].editable").value(true))
                .andExpect(jsonPath("$.data.sum.drivingSum").value(60))
                .andExpect(jsonPath("$.data.sum.workSum").value(45))
                .andExpect(jsonPath("$.data.sum.workRate").value(75.0));
    }

    @Test
    @DisplayName("목록: 차량을 고르지 않으면 빈 목록, 배정이 끝난 뒤의 날은 나오지 않는다, 기록이 없으면 비율 0")
    void listEmpty() throws Exception {
        mockMvc.perform(get(URL + "/list").param("memberIdx", "")).andExpect(jsonPath("$.data.list", hasSize(0))).andExpect(jsonPath("$.data.sum.workRate").value(0));
        mockMvc.perform(get(URL + "/list").param("memberIdx", "8").param("firstDate", day(-3)).param("lastDate", day(0)))
                .andExpect(jsonPath("$.data.list", hasSize(3))).andExpect(jsonPath("$.data.sum.workRate").value(0));
        mockMvc.perform(get(URL + "/list").param("memberIdx", "8").param("firstDate", day(0)).param("lastDate", day(1))).andExpect(jsonPath("$.data.list", hasSize(0)));
    }

    @Test
    @DisplayName("목록: 입력제한 차량은 1개월 전까지만, 미제한 차량은 모든 날을 입력할 수 있다")
    void listEditable() throws Exception {
        limited.setStartDate(day(-400));
        String border = DateUtil.toYmd(TODAY.minusMonths(1));
        String before = DateUtil.toYmd(TODAY.minusMonths(1).minusDays(1));

        mockMvc.perform(get(URL + "/list").param("memberIdx", "7").param("firstDate", before).param("lastDate", border))
                .andExpect(jsonPath("$.data.list[0].editable").value(false)).andExpect(jsonPath("$.data.list[1].editable").value(true));
        mockMvc.perform(get(URL + "/list").param("memberIdx", "8").param("firstDate", before).param("lastDate", border))
                .andExpect(jsonPath("$.data.list[0].editable").value(true));
    }

    @Test
    @DisplayName("목록: 다른 사람의 배정과 잘못된 기간은 오류")
    void listInvalid() throws Exception {
        mockMvc.perform(get(URL + "/list").param("memberIdx", "99")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("SERVICE_CAR_NOT_AUTH"));
        mockMvc.perform(get(URL + "/list").param("memberIdx", "7").param("firstDate", "20260231")).andExpect(jsonPath("$.message").value("SERVICE_CAR_DATE_INVALID"));
        mockMvc.perform(get(URL + "/list").param("memberIdx", "7").param("firstDate", day(0)).param("lastDate", day(-1)))
                .andExpect(jsonPath("$.message").value("SERVICE_CAR_RECORD_SEARCH_PERIOD_INVALID"));
        mockMvc.perform(get(URL + "/list").param("memberIdx", "7").param("firstDate", "20240101").param("lastDate", "20260102"))
                .andExpect(jsonPath("$.message").value("SERVICE_CAR_RECORD_SEARCH_PERIOD_INVALID"));
    }

    @Test
    @DisplayName("엑셀 다운로드: 목록과 합계 한 줄")
    void excel() throws Exception {
        ServiceCarRecord charged = saved(day(-10), 10, 15, 5);
        charged.setChargeKwh(new BigDecimal("32.50"));
        given(serviceCarRecordMapper.findAll(limited, day(-10), day(-9))).willReturn(List.of(charged));
        given(serviceCarRecordMapper.findPanelKm(3L, day(-10))).willReturn(new BigDecimal("1030"));
        given(serviceCarRecordMapper.findSum(limited, day(-10), day(-9))).willReturn(sum("30", "25", "83.33", "32.50"));

        byte[] file = mockMvc.perform(get(URL + "/excel").param("memberIdx", "7").param("firstDate", day(-10)).param("lastDate", day(-9)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();
        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(file))) {
            Sheet sheet = workbook.getSheetAt(0);
            assertThat(sheet.getRow(2).getLastCellNum()).isEqualTo((short) 11);
            assertThat(sheet.getRow(3).getCell(3).getNumericCellValue()).isEqualTo(1000);
            assertThat(sheet.getRow(5).getCell(0).getStringCellValue()).isEqualTo("합계");
            assertThat(sheet.getRow(5).getCell(5).getNumericCellValue()).isEqualTo(30);
            assertThat(sheet.getRow(3).getCell(9).getNumericCellValue()).isEqualTo(32.5);
            assertThat(sheet.getRow(5).getCell(9).getNumericCellValue()).isEqualTo(32.5);
            assertThat(sheet.getRow(5).getCell(10).getStringCellValue()).contains("83.33%");
        }
    }

    // ---------------------------------------------------------------- 입력

    @Test
    @DisplayName("입력 팝업: 첫 배정의 첫날에만 주행 전 계기판 거리를 입력한다")
    void form() throws Exception {
        mockMvc.perform(get(URL + "/form").param("memberIdx", "7").param("useDate", day(-10)))
                .andExpect(view().name("service-car/record-form")).andExpect(model().attribute("firstDay", true));
        mockMvc.perform(get(URL + "/form").param("memberIdx", "7").param("useDate", day(-9))).andExpect(model().attribute("firstDay", false));
        mockMvc.perform(get(URL + "/form").param("memberIdx", "8").param("useDate", day(-400))).andExpect(model().attribute("firstDay", false));
        mockMvc.perform(get(URL + "/form").param("memberIdx", "99").param("useDate", day(0))).andExpect(jsonPath("$.message").value("SERVICE_CAR_NOT_AUTH"));
        mockMvc.perform(get(URL + "/form").param("memberIdx", "7").param("useDate", day(-11))).andExpect(jsonPath("$.message").value("SERVICE_CAR_RECORD_NOT_PERIOD"));
    }

    @Test
    @DisplayName("저장: 주행거리는 세 거리의 합이고, 비운 거리는 0 이다")
    void saveRecord() throws Exception {
        save("{\"memberIdx\":7,\"useDate\":\"" + day(-10) + "\",\"beforePanelKm\":\"1000\",\"workKm\":\"10\",\"companyWorkKm\":\"25\",\"personalWorkKm\":null,\"remark\":\"A&B\"}")
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.idx").value(55));

        ServiceCarRecord r = inserted();
        assertThat(r.getDrivingKm()).isEqualByComparingTo("35");
        assertThat(r.getPersonalWorkKm()).isEqualByComparingTo("0");
        assertThat(r.getBeforePanelKm()).isEqualByComparingTo("1000");
        assertThat(r.getCarIdx()).isEqualTo(3L);
        assertThat(r.getAssgnNo()).isEqualTo(12);
        assertThat(r.getPernr()).isEqualTo("2025000");
        assertThat(r.getRemark()).isEqualTo("A&amp;B");
        // 전기차가 아니면 충전량을 비워 보내고, 0 이 아니라 빈 값으로 저장한다
        assertThat(r.getChargeKwh()).isNull();
    }

    @Test
    @DisplayName("저장: 전기차 충전량은 소수까지 저장하고 주행거리에 더하지 않는다")
    void saveCharge() throws Exception {
        save("{\"memberIdx\":7,\"useDate\":\"" + day(0) + "\",\"workKm\":\"10\",\"chargeKwh\":\"32.55\"}").andExpect(status().isOk());

        ServiceCarRecord r = inserted();
        assertThat(r.getChargeKwh()).isEqualByComparingTo("32.55");
        assertThat(r.getDrivingKm()).isEqualByComparingTo("10");
    }

    @Test
    @DisplayName("엑셀 업로드: 충전량은 적힌 값으로, 비어 있으면 null 로 저장하고 주행거리에 더하지 않는다. 잘못된 충전량은 저장하지 않는다")
    void excelUploadCharge() throws Exception {
        upload(new Object[]{day(0), "12가 3456", null, 7, null, null, 32.55, "충전"}, new Object[]{day(-1), "12가 3456", null, 3},
                new Object[]{day(-2), "12가 3456", null, 1, null, null, 0}, new Object[]{day(-3), "12가 3456", null, 1, null, null, 99999999.99},
                new Object[]{day(-4), "12가 3456", null, 1, null, null, -1}, new Object[]{day(-5), "12가 3456", null, 1, null, null, 1.234},
                new Object[]{day(-6), "12가 3456", null, 1, null, null, 100000000})
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(3)))
                .andExpect(jsonPath("$.data[0]").value(day(-4) + " 12가 3456 전기차 충전량은 0 이상, 정수 8자리, 소수 2자리까지의 숫자로 입력하세요."));

        List<ServiceCarRecord> list = insertedList(4);
        assertThat(list.get(0).getChargeKwh()).isEqualByComparingTo("32.55");
        assertThat(list.get(0).getDrivingKm()).isEqualByComparingTo("7");
        assertThat(list.get(0).getRemark()).isEqualTo("충전");
        assertThat(list.get(1).getChargeKwh()).isNull();
        assertThat(list.get(2).getChargeKwh()).isEqualByComparingTo("0");
        assertThat(list.get(3).getChargeKwh()).isEqualByComparingTo("99999999.99");
    }

    @Test
    @DisplayName("저장: 주행 전 계기판 거리는 받은 값 그대로, 요청에 든 주행거리 / 차량 / 사번은 쓰지 않는다")
    void saveIgnoresOthers() throws Exception {
        save("{\"memberIdx\":7,\"useDate\":\"" + day(0) + "\",\"beforePanelKm\":5000,\"workKm\":1.5,\"drivingKm\":999,\"carIdx\":4,\"pernr\":\"9999999\"}").andExpect(status().isOk());

        ServiceCarRecord r = inserted();
        assertThat(r.getBeforePanelKm()).isEqualByComparingTo("5000");
        assertThat(r.getDrivingKm()).isEqualByComparingTo("1.5");
        assertThat(r.getCarIdx()).isEqualTo(3L);
        assertThat(r.getPernr()).isEqualTo("2025000");
    }

    @ParameterizedTest
    @ValueSource(strings = {"\"workKm\":-1", "\"companyWorkKm\":100000000", "\"workKm\":\"abc\"", "\"memberIdx\":null", "\"useDate\":\"\"",
            "\"chargeKwh\":-0.5", "\"chargeKwh\":1.234", "\"chargeKwh\":100000000"})
    @DisplayName("저장: 잘못된 값은 저장하지 않는다")
    void saveInvalid(String override) throws Exception {
        // 같은 이름이 두 번 나오면 뒤의 값이 쓰인다
        save("{\"memberIdx\":7,\"useDate\":\"" + day(0) + "\"," + override + "}").andExpect(status().isBadRequest());
        verify(serviceCarRecordMapper, never()).insert(any());
    }

    @Test
    @DisplayName("저장: 다른 사람의 배정, 배정 기간 밖, 1개월이 지난 날은 저장하지 않는다")
    void saveNotAllowed() throws Exception {
        save("{\"memberIdx\":99,\"useDate\":\"" + day(0) + "\"}").andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("SERVICE_CAR_NOT_AUTH"));
        save("{\"memberIdx\":7,\"useDate\":\"" + day(-11) + "\"}").andExpect(jsonPath("$.message").value("SERVICE_CAR_RECORD_NOT_PERIOD"));
        save("{\"memberIdx\":8,\"useDate\":\"" + day(0) + "\"}").andExpect(jsonPath("$.message").value("SERVICE_CAR_RECORD_NOT_PERIOD"));
        limited.setStartDate(day(-400));
        save("{\"memberIdx\":7,\"useDate\":\"" + DateUtil.toYmd(TODAY.minusMonths(1).minusDays(1)) + "\"}").andExpect(jsonPath("$.message").value("SERVICE_CAR_RECORD_NOT_PERIOD"));
        save("{\"memberIdx\":7,\"useDate\":\"" + DateUtil.toYmd(TODAY.plusMonths(1).plusDays(1)) + "\"}").andExpect(jsonPath("$.message").value("SERVICE_CAR_RECORD_NOT_PERIOD"));
        verify(serviceCarRecordMapper, never()).insert(any());
    }

    // ---------------------------------------------------------------- 엑셀 업로드

    private List<ServiceCarRecord> insertedList(int count) {
        ArgumentCaptor<ServiceCarRecord> captor = ArgumentCaptor.forClass(ServiceCarRecord.class);
        verify(serviceCarRecordMapper, times(count)).insert(captor.capture());
        return captor.getAllValues();
    }

    @Test
    @DisplayName("엑셀 업로드: 차량번호로 내 배정을 찾아 저장하고, 주행 전 계기판 거리는 적힌 값 그대로 저장한다")
    void excelUpload() throws Exception {
        upload(new Object[]{day(-10), "12가 3456", 1000, 10, 20, null, null, "첫날"}, new Object[]{day(-9), " 12가 3456 ", 1030, 5},
                new Object[]{day(-200), "34나 7890", null, null, 7.5}).andExpect(status().isOk()).andExpect(jsonPath("$.data", hasSize(0)));

        List<ServiceCarRecord> list = insertedList(3);
        assertThat(list).extracting(ServiceCarRecord::getCarIdx).containsExactly(3L, 3L, 4L);
        assertThat(list).extracting(r -> r.getBeforePanelKm().intValue()).containsExactly(1000, 1030, 0);
        assertThat(list).extracting(r -> r.getDrivingKm().doubleValue()).containsExactly(30.0, 5.0, 7.5);
    }

    @Test
    @DisplayName("엑셀 업로드: 맞는 행은 저장하고 잘못된 행만 알려 준다. 같은 날이 두 번 있으면 차례로 저장한다")
    void excelUploadInvalid() throws Exception {
        upload(new Object[]{day(0), "12가 3456", null, 1}, new Object[]{day(0), "99다 9999"}, new Object[]{day(-11), "12가 3456"},
                new Object[]{"20260231", "34나 7890"}, new Object[]{day(-1), "12가 3456", null, -1}, new Object[]{day(0), "12가 3456", null, 2})
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(4)))
                .andExpect(jsonPath("$.data[0]").value(day(0) + " 99다 9999 차량의 권한이 없습니다."));
        assertThat(insertedList(2)).extracting(r -> r.getWorkKm().intValue()).containsExactly(1, 2);
    }

    @Test
    @DisplayName("엑셀 업로드: 같은 차량을 두 번 배정받았으면 가장 최근 배정에 저장한다")
    void excelUploadLatestMember() throws Exception {
        ServiceCarMember before = member(6L, 3L, 11, "12가 3456", 1, true, day(-20), day(-15));
        given(serviceCarRecordMapper.findMemberList("2025000")).willReturn(List.of(before, limited));

        upload(new Object[]{day(-16), "12가 3456", null, 1}, new Object[]{day(0), "12가 3456", null, 2}).andExpect(jsonPath("$.data", hasSize(1)));
        assertThat(insertedList(1)).extracting(ServiceCarRecord::getAssgnNo).containsExactly(12);
    }

    @Test
    @DisplayName("엑셀 업로드: 숫자가 아닌 거리가 있으면 파일 오류")
    void excelUploadNotNumber() throws Exception {
        upload(new Object[]{day(0), "12가 3456", null, "abc"}).andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("EXCEL_UPLOAD_ERROR"));
        verify(serviceCarRecordMapper, never()).insert(any());
    }

    @Test
    @DisplayName("엑셀 업로드 양식: 열 제목이 @ExcelRead 와 같다")
    void excelUploadSample() throws Exception {
        mockMvc.perform(get(URL + "/excel-upload-form")).andExpect(view().name("service-car/record-excel-upload-form"));
        mockMvc.perform(get(URL + "/excel-upload-sample")).andExpect(status().isOk());
        try (Workbook workbook = new XSSFWorkbook(new ClassPathResource(Constant.SERVICE_CAR_RECORD_EXCEL_SAMPLE).getInputStream())) {
            Row title = workbook.getSheetAt(0).getRow(1);
            for (Field field : ServiceCarRecordExcelUpload.class.getDeclaredFields()) {
                ExcelRead read = field.getAnnotation(ExcelRead.class);
                assertThat(title.getCell(read.order()).getStringCellValue()).isEqualTo(read.title());
            }
        }
    }
}
