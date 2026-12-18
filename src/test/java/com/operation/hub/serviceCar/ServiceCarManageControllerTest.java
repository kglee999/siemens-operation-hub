package com.operation.hub.serviceCar;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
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
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import com.operation.hub.common.mapper.LoginMapper;
import com.operation.hub.model.LoginVO;
import com.operation.hub.serviceCar.mapper.ServiceCarManageMapper;
import com.operation.hub.serviceCar.mapper.ServiceCarRecordMapper;
import com.operation.hub.serviceCar.model.ServiceCar;
import com.operation.hub.serviceCar.model.ServiceCarMember;
import com.operation.hub.serviceCar.model.ServiceCarRow;
import com.operation.hub.serviceCar.model.ServiceCarUser;
import com.operation.hub.serviceCar.model.excel.ServiceCarExcelDownload;
import com.operation.hub.serviceCar.model.search.ServiceCarCondition;

// 운행기록부 차량관리 (ServiceCarManageController). DB 없이 돌도록 매퍼를 가짜로 바꾸고, 저장은 매퍼에 넘어간 값으로 확인한다.
// 실제 SQL 은 ServiceCarManageDbTest 가 확인한다
@SpringBootTest
@AutoConfigureMockMvc
@WithUserDetails(value = "2025000", userDetailsServiceBeanName = "loginService", setupBefore = TestExecutionEvent.TEST_EXECUTION)
@DisplayName("차량관리")
class ServiceCarManageControllerTest {

    private static final String URL = "/service-car/manage";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ServiceCarManageMapper serviceCarManageMapper;

    @MockitoBean
    private ServiceCarRecordMapper serviceCarRecordMapper;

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

    // 저장된 배정 (계약 기간 2026-01-01 ~ 2026-12-31)
    private static ServiceCarMember savedMember() {
        ServiceCarMember m = new ServiceCarMember();
        m.setIdx(7L);
        m.setCarIdx(3L);
        m.setAssgnNo(12);
        m.setPernr("2025001");
        m.setStartDate("20260201");
        m.setContractStartDate("20260101");
        m.setContractEndDate("20261231");
        return m;
    }

    private static String car(String extra) {
        return "{\"carNum\":\" 12가 3456 \",\"carType\":\"쏘나타\",\"owner\":\"C\",\"limitYn\":1,"
                + "\"contractStartDate\":\"20260101\",\"contractEndDate\":\"20261231\"" + extra + "}";
    }

    private ResultActions post(String path, String body) throws Exception {
        return mockMvc.perform(MockMvcRequestBuilders.post(URL + path).with(csrf())
                .header("x-ajax-call", "true").contentType(MediaType.APPLICATION_JSON).content(body));
    }

    // ---------------------------------------------------------------- 권한

    @ParameterizedTest
    @ValueSource(strings = {"", "/list", "/excel", "/form", "/user?keyword=a", "/member/form?idx=7"})
    @WithUserDetails(value = "2025001", userDetailsServiceBeanName = "loginService", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @DisplayName("권한: 운행기록부 관리자가 아니면 Admin 도 조회할 수 없다")
    void onlyCarAdminCanRead(String path) throws Exception {
        mockMvc.perform(get(URL + path).header("x-ajax-call", "true")).andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails(value = "2025001", userDetailsServiceBeanName = "loginService", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @DisplayName("권한: 운행기록부 관리자가 아니면 Admin 도 저장할 수 없다")
    void onlyCarAdminCanSave() throws Exception {
        post("/insert", car("")).andExpect(status().isForbidden());
        post("/update", car(",\"idx\":3")).andExpect(status().isForbidden());
        post("/delete", "{\"idx\":3}").andExpect(status().isForbidden());
        post("/member/update", "{\"idx\":7,\"startDate\":\"20260201\",\"endDate\":\"20260301\"}").andExpect(status().isForbidden());
        post("/member/delete", "{\"idx\":7}").andExpect(status().isForbidden());
        verify(serviceCarManageMapper, never()).insert(any());
        verify(serviceCarManageMapper, never()).delete(any(), any());
    }

    // ---------------------------------------------------------------- 조회

    @Test
    @DisplayName("화면과 목록: 검색 조건과 페이징 값을 넘기고 전체 건수를 돌려준다")
    void list() throws Exception {
        ServiceCarRow row = new ServiceCarRow();
        row.setIdx(3L);
        row.setCarNum("12가 3456");
        row.setCreatedAt(LocalDateTime.of(2026, 12, 17, 9, 30, 5));
        given(serviceCarManageMapper.findAll(any())).willReturn(List.of(row));
        given(serviceCarManageMapper.countAll(any())).willReturn(101);

        mockMvc.perform(get(URL)).andExpect(status().isOk()).andExpect(view().name("service-car/manage"));
        mockMvc.perform(get(URL + "/list").param("owner", "C").param("carNum", "3456").param("userNm", "홍").param("limitYn", "0")
                        .param("offset", "100").param("limit", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalCount").value(101))
                .andExpect(jsonPath("$.data.list[0].carNum").value("12가 3456"))
                // 일시는 yyyy-MM-dd HH:mm:ss 글자로 내려간다
                .andExpect(jsonPath("$.data.list[0].createdAt").value("2026-12-17 09:30:05"));

        ArgumentCaptor<ServiceCarCondition> captor = ArgumentCaptor.forClass(ServiceCarCondition.class);
        verify(serviceCarManageMapper).findAll(captor.capture());
        ServiceCarCondition search = captor.getValue();
        assertThat(search.getOwner()).isEqualTo("C");
        assertThat(search.getCarNum()).isEqualTo("3456");
        assertThat(search.getUserNm()).isEqualTo("홍");
        assertThat(search.getLimitYn()).isZero();
        assertThat(search.getOffset()).isEqualTo(100);
    }

    @Test
    @DisplayName("엑셀 다운로드")
    void excel() throws Exception {
        ServiceCarExcelDownload row = new ServiceCarExcelDownload();
        row.setCarNum("12가 3456");
        row.setKorName("홍길동");
        row.setCreatedAt(LocalDateTime.of(2026, 12, 17, 9, 30, 5));
        given(serviceCarManageMapper.findExcelList(any())).willReturn(List.of(row));

        byte[] file = mockMvc.perform(get(URL + "/excel")).andExpect(status().isOk()).andReturn().getResponse().getContentAsByteArray();
        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(file))) {
            Sheet sheet = workbook.getSheetAt(0);
            assertThat(sheet.getSheetName()).isEqualTo("차량관리 현황");
            assertThat(sheet.getRow(2).getLastCellNum()).isEqualTo((short) 11);
            assertThat(sheet.getRow(3).getCell(0).getStringCellValue()).isEqualTo("12가 3456");
            assertThat(sheet.getRow(3).getCell(6).getStringCellValue()).isEqualTo("홍길동");
            assertThat(sheet.getRow(3).getCell(9).getStringCellValue()).isEqualTo("2026-12-17 09:30:05");
        }
    }

    @Test
    @DisplayName("팝업: 등록, 수정, 처분/종료. 없는 차량 / 배정은 DATA_NOT_FOUND")
    void forms() throws Exception {
        given(serviceCarManageMapper.findByIdx(3L)).willReturn(new ServiceCar());
        given(serviceCarManageMapper.findMemberByIdx(7L)).willReturn(savedMember());

        mockMvc.perform(get(URL + "/form")).andExpect(view().name("service-car/manage-form")).andExpect(model().attributeDoesNotExist("car"));
        mockMvc.perform(get(URL + "/form").param("idx", "3")).andExpect(model().attributeExists("car"));
        mockMvc.perform(get(URL + "/member/form").param("idx", "7")).andExpect(view().name("service-car/manage-member-form"));
        mockMvc.perform(get(URL + "/form").param("idx", "99")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("DATA_NOT_FOUND"));
        mockMvc.perform(get(URL + "/member/form").param("idx", "99")).andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("DATA_NOT_FOUND"));
    }

    @Test
    @DisplayName("사용자 검색: 한 명이면 사번을 돌려주고, 없거나 동명이인이면 오류")
    void user() throws Exception {
        ServiceCarUser u = new ServiceCarUser();
        u.setPernr("2025001");
        given(serviceCarManageMapper.findUserList("홍길동")).willReturn(List.of(u));
        given(serviceCarManageMapper.findUserList("김민준")).willReturn(List.of(u, new ServiceCarUser()));

        mockMvc.perform(get(URL + "/user").param("keyword", " 홍길동 ")).andExpect(status().isOk()).andExpect(jsonPath("$.data.pernr").value("2025001"));
        mockMvc.perform(get(URL + "/user").param("keyword", "김민준")).andExpect(jsonPath("$.message").value("SERVICE_CAR_USER_DUPLICATED"));
        mockMvc.perform(get(URL + "/user").param("keyword", "없음")).andExpect(jsonPath("$.message").value("SERVICE_CAR_USER_NOT_FOUND"));
        mockMvc.perform(get(URL + "/user").param("keyword", " ")).andExpect(jsonPath("$.message").value("SERVICE_CAR_USER_NOT_FOUND"));
    }

    // ---------------------------------------------------------------- 차량 저장

    @Test
    @DisplayName("등록: 사용자를 고르면 생성된 차량에 배정한다")
    void insertWithUser() throws Exception {
        given(serviceCarManageMapper.countUserByPernr("2025001")).willReturn(1);
        given(serviceCarManageMapper.insertMember(any())).willReturn(1);
        given(serviceCarManageMapper.insert(any())).willAnswer(inv -> {
            inv.<ServiceCar>getArgument(0).setIdx(3L);
            return 1;
        });

        post("/insert", car(",\"pernr\":\"2025001\",\"startDate\":\"20260201\"")).andExpect(status().isOk()).andExpect(jsonPath("$.data.idx").value(3));

        ArgumentCaptor<ServiceCar> saved = ArgumentCaptor.forClass(ServiceCar.class);
        verify(serviceCarManageMapper).insert(saved.capture());
        assertThat(saved.getValue().getCarNum()).isEqualTo("12가 3456");
        assertThat(saved.getValue().getCreatedBy()).isEqualTo("2025000");
        ArgumentCaptor<ServiceCarMember> member = ArgumentCaptor.forClass(ServiceCarMember.class);
        verify(serviceCarManageMapper).insertMember(member.capture());
        assertThat(member.getValue().getCarIdx()).isEqualTo(3L);
        assertThat(member.getValue().getPernr()).isEqualTo("2025001");
        assertThat(member.getValue().getStartDate()).isEqualTo("20260201");
    }

    @Test
    @DisplayName("수정: 사용자를 고르지 않으면 차량만 고친다 (취득/개시일은 확인하지 않는다)")
    void updateWithoutUser() throws Exception {
        given(serviceCarManageMapper.findByIdx(3L)).willReturn(new ServiceCar());
        given(serviceCarManageMapper.update(any())).willReturn(1);

        post("/update", car(",\"idx\":3,\"pernr\":null,\"startDate\":\"20990101\"")).andExpect(status().isOk());

        verify(serviceCarManageMapper).countByCarNum("12가 3456", 3L);
        verify(serviceCarManageMapper).update(any());
        verify(serviceCarManageMapper, never()).insertMember(any());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "\"carNum\":\" \"|INVALID_PARAM",
            "\"carType\":null|INVALID_PARAM",
            "\"owner\":\"X\"|INVALID_PARAM",
            "\"limitYn\":2|INVALID_PARAM",
            "\"contractEndDate\":null|INVALID_PARAM",
            "\"contractEndDate\":\"20260231\"|SERVICE_CAR_DATE_INVALID",
            "\"contractEndDate\":\"20251231\"|SERVICE_CAR_CONTRACT_PERIOD_INVALID",
            "\"pernr\":\"2025001\"|SERVICE_CAR_DATE_INVALID",
            "\"pernr\":\"2025001\",\"startDate\":\"20251231\"|SERVICE_CAR_NOT_CONTRACT_DATE",
            "\"pernr\":\"2025001\",\"startDate\":\"20270101\"|SERVICE_CAR_NOT_CONTRACT_DATE",
            "\"pernr\":\"9999999\",\"startDate\":\"20260201\"|SERVICE_CAR_USER_NOT_FOUND"
    })
    @DisplayName("등록: 잘못된 값은 저장하지 않는다")
    void insertInvalid(String override, String message) throws Exception {
        // 같은 이름이 두 번 나오면 뒤의 값이 쓰인다
        post("/insert", car("," + override)).andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value(message));
        verify(serviceCarManageMapper, never()).insert(any());
    }

    @Test
    @DisplayName("등록: 이미 있는 차량번호")
    void insertDuplicated() throws Exception {
        given(serviceCarManageMapper.countByCarNum("12가 3456", null)).willReturn(1);

        post("/insert", car("")).andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("SERVICE_CAR_NUM_ALREADY_EXISTS"));
        verify(serviceCarManageMapper, never()).insert(any());
    }

    @Test
    @DisplayName("차량 삭제. 없는 차량은 DATA_NOT_FOUND")
    void delete() throws Exception {
        given(serviceCarManageMapper.delete(3L, "2025000")).willReturn(1);

        post("/delete", "{\"idx\":3}").andExpect(status().isOk());
        post("/delete", "{\"idx\":99}").andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("DATA_NOT_FOUND"));
    }

    // ---------------------------------------------------------------- 차량 사용자

    @Test
    @DisplayName("처분/종료: 기간을 고치고 기간 밖의 운행기록을 삭제한다")
    void updateMember() throws Exception {
        given(serviceCarManageMapper.findMemberByIdx(7L)).willReturn(savedMember());
        given(serviceCarManageMapper.updateMember(any())).willReturn(1);

        post("/member/update", "{\"idx\":7,\"startDate\":\"20260301\",\"endDate\":\"20260630\"}").andExpect(status().isOk());

        verify(serviceCarRecordMapper).deleteByOutOfPeriod(savedMember(), "20260301", "20260630", "2025000");
        verify(serviceCarManageMapper).updateMember(any());
    }

    @ParameterizedTest
    @CsvSource({"20260301,,INVALID_PARAM", "20260301,20260230,SERVICE_CAR_DATE_INVALID", "20251231,20260301,SERVICE_CAR_NOT_CONTRACT_DATE",
            "20260301,20270101,SERVICE_CAR_NOT_CONTRACT_DATE", "20260401,20260301,SERVICE_CAR_USER_PERIOD_INVALID"})
    @DisplayName("처분/종료: 잘못된 기간은 저장하지 않고 기록도 지우지 않는다")
    void updateMemberInvalid(String startDate, String endDate, String message) throws Exception {
        given(serviceCarManageMapper.findMemberByIdx(7L)).willReturn(savedMember());

        post("/member/update", "{\"idx\":7,\"startDate\":\"" + startDate + "\",\"endDate\":\"" + (endDate == null ? "" : endDate) + "\"}")
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value(message));
        verify(serviceCarRecordMapper, never()).deleteByOutOfPeriod(any(), any(), any(), any());
        verify(serviceCarManageMapper, never()).updateMember(any());
    }

    @Test
    @DisplayName("사용자 삭제: 그 사용자의 운행기록도 삭제한다")
    void deleteMember() throws Exception {
        given(serviceCarManageMapper.findMemberByIdx(7L)).willReturn(savedMember());
        given(serviceCarManageMapper.deleteMember(7L, "2025000")).willReturn(1);

        post("/member/delete", "{\"idx\":7}").andExpect(status().isOk());
        verify(serviceCarRecordMapper).deleteByMember(savedMember(), "2025000");
        post("/member/delete", "{\"idx\":99}").andExpect(status().isBadRequest()).andExpect(jsonPath("$.message").value("DATA_NOT_FOUND"));
    }
}
