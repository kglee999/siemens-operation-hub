package com.operation.hub.domain.snowflake;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.io.ByteArrayInputStream;
import java.util.List;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.test.context.support.WithAnonymousUser;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.operation.hub.enums.FileType;
import com.operation.hub.enums.MainDbType;
import com.operation.hub.domain.snowflake.mapper.EquipmentMapper;
import com.operation.hub.model.Equipment;
import com.operation.hub.model.search.EquipmentCondition;
import com.operation.hub.model.search.EquipmentSearchCondition;
import com.operation.hub.model.excel.EquipmentExcelDownload;

// Main DB (MainDbController, /snowflake/mainDb): siemens_main_db_cfrm 조회 화면. 로그인한 사용자(Basic)는 모두 볼 수 있다.
// DB 없이 돌도록 매퍼를 가짜로 바꾸고, 검색 조건은 매퍼에 넘어간 값으로 확인한다
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "BASIC")
@DisplayName("Main DB")
class MainDbControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EquipmentMapper equipmentMapper;

    private static Equipment equipment(String equipmentNo) {
        Equipment e = new Equipment();
        e.setEquipmentNo(equipmentNo);
        e.setEquipmentName("SOMATOM go.Up");
        e.setSerialNo("S" + equipmentNo);
        return e;
    }

    @Test
    @DisplayName("화면: 묶은 BL 과 CS Region / Contract Status 선택값을 함께 넘긴다")
    void page() throws Exception {
        given(equipmentMapper.findCsRegionList()).willReturn(List.of("SG"));
        given(equipmentMapper.findContractStatusList()).willReturn(List.of("Active"));

        mockMvc.perform(get("/snowflake/mainDb"))
                .andExpect(status().isOk())
                .andExpect(view().name("snowflake/main-db"))
                .andExpect(model().attribute("blList", MainDbType.MAIN_DB_BL.values()))
                .andExpect(model().attribute("csRegionList", List.of("SG")))
                .andExpect(model().attribute("contractStatusList", List.of("Active")));
    }

    @Test
    @WithAnonymousUser
    @DisplayName("권한: 로그인하지 않으면 로그인 화면으로")
    void pageNeedsLogin() throws Exception {
        mockMvc.perform(get("/snowflake/mainDb"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("/user/login"));
    }

    @Test
    @DisplayName("목록: 한 페이지와 전체 건수. 검색어는 입력한 글자 그대로 비교한다")
    void listReturnsPage() throws Exception {
        given(equipmentMapper.findAll(any())).willReturn(List.of(equipment("1001"), equipment("1002")));
        given(equipmentMapper.countAll(any())).willReturn(250);

        mockMvc.perform(get("/snowflake/mainDb/list").param("endUserFlocKr", "D&A").param("bl", "DA").param("offset", "100").param("limit", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(true))
                .andExpect(jsonPath("$.data.list", hasSize(2)))
                .andExpect(jsonPath("$.data.list[0].equipmentNo").value("1001"))
                .andExpect(jsonPath("$.data.totalCount").value(250))
                .andExpect(jsonPath("$.data.offset").value(100));

        ArgumentCaptor<EquipmentCondition> search = ArgumentCaptor.forClass(EquipmentCondition.class);
        verify(equipmentMapper).findAll(search.capture());
        assertThat(search.getValue().getEndUserFlocKr()).isEqualTo("D&A");
        // 검색 BL 은 묶은 값의 이름으로 오고, 매퍼는 그 값이 묶는 BL 원문(공백 제거 / 대문자)으로 비교한다
        assertThat(search.getValue().getBlSearch()).isEqualTo(MainDbType.MAIN_DB_BL.DA);
        assertThat(search.getValue().getBlSearch().getExactList()).containsExactly("D&A");
    }

    @Test
    @DisplayName("목록: 한 페이지 건수가 범위를 넘으면 400")
    void listRejectsBadLimit() throws Exception {
        mockMvc.perform(get("/snowflake/mainDb/list").param("limit", "5000"))
                .andExpect(status().isBadRequest());

        verify(equipmentMapper, never()).findAll(any());
    }

    @Test
    @DisplayName("장비 검색: 검색어의 앞뒤 공백만 빼고 찾는다, 최대 100건")
    void search() throws Exception {
        given(equipmentMapper.findSearchList(any())).willReturn(List.of(equipment("1001")));

        for (String[] param : List.of(new String[]{"FUNC_LOC", "106384", "106384"}, new String[]{"FUNC_LOC", "728-106384", "728-106384"},
                new String[]{"SERIAL_NO", " 12207-0099 ", "12207-0099"})) {
            clearInvocations(equipmentMapper);
            mockMvc.perform(get("/snowflake/mainDb/search").param("searchType", param[0]).param("searchKey", param[1]))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data", hasSize(1)))
                    .andExpect(jsonPath("$.data[0].equipmentNo").value("1001"));

            ArgumentCaptor<EquipmentSearchCondition> search = ArgumentCaptor.forClass(EquipmentSearchCondition.class);
            verify(equipmentMapper).findSearchList(search.capture());
            assertThat(search.getValue().getSearchType()).isEqualTo(param[0]);
            assertThat(search.getValue().getSearchKey()).isEqualTo(param[2]);
            assertThat(search.getValue().getLimit()).isEqualTo(100);
        }
    }

    @Test
    @DisplayName("장비 검색: 구분이나 번호가 없거나, DUMMY 이거나, 번호가 20자를 넘으면 400")
    void searchInvalid() throws Exception {
        for (String[] param : List.of(new String[]{"", "106384"}, new String[]{"DUMMY", "106384"}, new String[]{"SERIAL_NO", " "},
                new String[]{"SERIAL_NO", "1".repeat(21)})) {
            mockMvc.perform(get("/snowflake/mainDb/search").param("searchType", param[0]).param("searchKey", param[1]))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.message").value("INVALID_PARAM"));
        }
        verify(equipmentMapper, never()).findSearchList(any());
    }

    @Test
    @DisplayName("장비 검색: 화면(siemens-equipment.js)이 읽는 이름으로 값을 돌려준다")
    void searchResponseKeys() throws Exception {
        Equipment equipment = equipment("1001");
        equipment.setEndUserFlocKr("서울병원");
        equipment.setContractStatus("Installation");
        equipment.setApplicationType("Apps Support");
        equipment.setSsm("김영업");
        given(equipmentMapper.findSearchList(any())).willReturn(List.of(equipment));

        mockMvc.perform(get("/snowflake/mainDb/search").param("searchType", "SERIAL_NO").param("searchKey", "S1001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].endUserFlocKr").value("서울병원"))
                .andExpect(jsonPath("$.data[0].equipmentName").value("SOMATOM go.Up"))
                .andExpect(jsonPath("$.data[0].serialNo").value("S1001"))
                .andExpect(jsonPath("$.data[0].contractStatus").value("Installation"))
                .andExpect(jsonPath("$.data[0].applicationType").value("Apps Support"))
                .andExpect(jsonPath("$.data[0].ssm").value("김영업"));
    }

    @Test
    @DisplayName("장비 검색: 결과가 없으면 오류가 아니라 빈 목록")
    void searchEmpty() throws Exception {
        given(equipmentMapper.findSearchList(any())).willReturn(List.of());

        mockMvc.perform(get("/snowflake/mainDb/search").param("searchType", "FUNC_LOC").param("searchKey", "999999"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(true))
                .andExpect(jsonPath("$.data", hasSize(0)));
    }

    @Test
    @WithAnonymousUser
    @DisplayName("장비 검색: 로그인하지 않은 ajax 요청은 401")
    void searchNeedsLogin() throws Exception {
        mockMvc.perform(get("/snowflake/mainDb/search").header("x-ajax-call", "true").param("searchType", "FUNC_LOC").param("searchKey", "106384"))
                .andExpect(status().isUnauthorized());

        verify(equipmentMapper, never()).findSearchList(any());
    }

    @Test
    @DisplayName("엑셀 다운로드: 모든 컬럼, 열 제목은 Snowflake 표시명")
    void excelDownload() throws Exception {
        EquipmentExcelDownload row = new EquipmentExcelDownload();
        row.setEquipmentNo("1001");
        row.setMaintStartDate("20260101");
        given(equipmentMapper.findExcelList(any())).willReturn(List.of(row));

        byte[] body = mockMvc.perform(get("/snowflake/mainDb/excel"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", FileType.APPLICATION_XLSX))
                .andReturn().getResponse().getContentAsByteArray();

        // 1행 제목, 3행 열 제목, 4행부터 목록. maint_start_date 컬럼은 "Warr Start Date" (24번째 열)
        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(body))) {
            Sheet sheet = workbook.getSheetAt(0);
            assertThat(sheet.getRow(2).getLastCellNum()).isEqualTo((short) 38);
            assertThat(sheet.getRow(2).getCell(0).getStringCellValue()).isEqualTo("Equipment No");
            assertThat(sheet.getRow(2).getCell(23).getStringCellValue()).isEqualTo("Warr Start Date");
            assertThat(sheet.getRow(3).getCell(0).getStringCellValue()).isEqualTo("1001");
            assertThat(sheet.getRow(3).getCell(23).getStringCellValue()).isEqualTo("20260101");
        }
    }
}
