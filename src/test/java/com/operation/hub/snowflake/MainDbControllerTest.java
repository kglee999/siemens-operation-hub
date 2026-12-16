package com.operation.hub.snowflake;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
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
import com.operation.hub.snowflake.mapper.EquipmentMapper;
import com.operation.hub.snowflake.model.Equipment;
import com.operation.hub.snowflake.model.search.EquipmentCondition;
import com.operation.hub.snowflake.model.excel.EquipmentExcelDownload;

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
    @DisplayName("목록: 한 페이지와 전체 건수. 이스케이프되어 들어온 검색어는 원래 글자로 비교한다 (장비 정보는 원래 글자로 저장)")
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

    @Test
    @DisplayName("상세 팝업: 장비 한 건과 보여 줄 필드 목록")
    void form() throws Exception {
        Equipment row = equipment("1001");
        given(equipmentMapper.findByEquipmentNo("1001")).willReturn(row);

        mockMvc.perform(get("/snowflake/mainDb/form").param("equipmentNo", "1001"))
                .andExpect(status().isOk())
                .andExpect(view().name("snowflake/main-db-form"))
                .andExpect(model().attribute("equipment", row));
    }

    @Test
    @DisplayName("상세 팝업: 없는 장비는 400 DATA_NOT_FOUND")
    void formNotFound() throws Exception {
        mockMvc.perform(get("/snowflake/mainDb/form").param("equipmentNo", "9999").header("x-ajax-call", "true"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("DATA_NOT_FOUND"));
    }
}
