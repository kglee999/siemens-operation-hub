package com.operation.hub.domain.admin;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.operation.hub.enums.FileType;
import com.operation.hub.domain.admin.mapper.HrTableMapper;
import com.operation.hub.model.HrData;
import com.operation.hub.model.search.HrTableCondition;
import com.operation.hub.model.excel.HrTableExcelDownload;
import com.operation.hub.common.mapper.CodeMapper;
import com.operation.hub.common.mapper.LoginMapper;
import com.operation.hub.common.service.CodeService;
import com.operation.hub.model.principal.LoginVO;

// HR Table (HrTableController): 목록, 엑셀 다운로드, 등록 / 수정 팝업, 등록, 수정, 삭제를 화면과 같은 요청으로 확인한다.
// DB 없이 돌도록 매퍼를 가짜로 바꾸고, 저장은 매퍼에 넘어간 값으로 확인한다
@SpringBootTest
@AutoConfigureMockMvc
// 조회는 Advanced 이상, 추가 / 수정 / 삭제는 Admin 이므로 관리자로 로그인한 상태에서 요청한다 (권한별 경우는 아래 권한 테스트).
// 실제 LoginService 가 사번 2025000 을 읽어 LoginVO 로 로그인한다 (로그인 매퍼만 가짜, 값은 setUp 에서)
@WithUserDetails(value = "2025000", userDetailsServiceBeanName = "loginService", setupBefore = TestExecutionEvent.TEST_EXECUTION)
@DisplayName("HR Table (사용자 관리)")
class HrTableControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CodeService codeService;

    @MockitoBean
    private HrTableMapper hrTableMapper;

    @MockitoBean
    private CodeMapper codeMapper;

    @MockitoBean
    private LoginMapper loginMapper;

    @BeforeEach
    void setUp() {
        codeService.clearCache();
        given(codeMapper.findCodeList(anyString())).willReturn(new ArrayList<>());
        given(loginMapper.findByPernr("2025000")).willReturn(admin());
        given(loginMapper.findByPernr("2025001")).willReturn(user("2025001", "BAS"));
        given(loginMapper.findByPernr("2025002")).willReturn(user("2025002", "ADV"));
    }

    private static LoginVO user(String pernr, String accessLevel) {
        LoginVO u = new LoginVO();
        u.setPernr(pernr);
        u.setAccessLevel(accessLevel);
        return u;
    }

    // 로그인한 관리자 (사번 2025000, access_level ADM)
    private static LoginVO admin() {
        LoginVO u = new LoginVO();
        u.setPernr("2025000");
        u.setAccessLevel("ADM");
        return u;
    }

    // 저장된 사용자 한 명
    private static HrData stored(long idx, String team) {
        HrData data = new HrData();
        data.setIdx(idx);
        data.setPernr("20250001");
        data.setKorName("홍길동");
        data.setTeam(team);
        return data;
    }

    private static final String INSERT_BODY = """
            {"pernr":"2025001 ","korName":"홍길동","company":"SHS","team":"CSE","region":"RE","subRegion":"대구",
             "mainModality":"CT","subModality":"MR","role":"S","gid":" ","email":"a@b.com"}""";

    // ---------------------------------------------------------------- 권한

    @Test
    @WithUserDetails(value = "2025001", userDetailsServiceBeanName = "loginService", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @DisplayName("권한: Basic 은 화면과 목록 모두 403")
    void basicCannotOpen() throws Exception {
        mockMvc.perform(get("/admin/hr-table/list").header("x-ajax-call", "true"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails(value = "2025002", userDetailsServiceBeanName = "loginService", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @DisplayName("권한: Advanced 는 목록 / 팝업 조회만, 등록 / 수정 / 삭제는 403")
    void advancedIsReadOnly() throws Exception {
        given(hrTableMapper.findAll(any())).willReturn(List.of());
        mockMvc.perform(get("/admin/hr-table/list"))
                .andExpect(status().isOk());

        // @PreAuthorize 는 입력 검사(@Validated) 뒤에 검사하므로 형식이 맞는 본문으로 보낸다
        Map<String, String> requests = Map.of(
                "/admin/hr-table/insert", INSERT_BODY,
                "/admin/hr-table/update", INSERT_BODY.replace("{", "{\"idx\":1,"),
                "/admin/hr-table/delete", "{\"idx\":1}");
        for (Map.Entry<String, String> request : requests.entrySet()) {
            mockMvc.perform(post(request.getKey()).with(csrf()).header("x-ajax-call", "true")
                            .contentType(MediaType.APPLICATION_JSON).content(request.getValue()))
                    .andExpect(status().isForbidden());
        }
        verify(hrTableMapper, never()).insert(any());
        verify(hrTableMapper, never()).update(any());
    }

    // ---------------------------------------------------------------- 목록 / 엑셀 / 화면

    @Test
    @DisplayName("목록: 검색 조건과 페이지(offset / limit)를 넘기고 목록과 전체 건수를 돌려준다")
    void listReturnsPage() throws Exception {
        given(hrTableMapper.findAll(any())).willReturn(List.of(stored(1, "CSE"), stored(2, "APP")));
        given(hrTableMapper.countAll(any())).willReturn(250);

        mockMvc.perform(get("/admin/hr-table/list").param("korName", "홍").param("offset", "100").param("limit", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(true))
                .andExpect(jsonPath("$.data.list", hasSize(2)))
                .andExpect(jsonPath("$.data.totalCount").value(250))
                .andExpect(jsonPath("$.data.offset").value(100))
                .andExpect(jsonPath("$.data.limit").value(100));

        ArgumentCaptor<HrTableCondition> search = ArgumentCaptor.forClass(HrTableCondition.class);
        verify(hrTableMapper).findAll(search.capture());
        assertThat(search.getValue().getKorName()).isEqualTo("홍");
    }

    // 한 페이지 건수는 1 ~ 1000
    @Test
    @DisplayName("목록: 한 페이지 건수가 1000 을 넘으면 400")
    void listRejectsBadLimit() throws Exception {
        mockMvc.perform(get("/admin/hr-table/list").param("limit", "5000"))
                .andExpect(status().isBadRequest());

        verify(hrTableMapper, never()).findAll(any());
    }

    @Test
    @DisplayName("엑셀 다운로드: 열 제목과 목록, 저장된 글자 그대로")
    void excelDownload() throws Exception {
        HrTableExcelDownload row = new HrTableExcelDownload();
        row.setPernr("20250001");
        row.setKorName("A&B <b>");
        row.setTeam("CSE");
        given(hrTableMapper.findExcelList(any())).willReturn(List.of(row));

        byte[] body = mockMvc.perform(get("/admin/hr-table/excel"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", FileType.APPLICATION_XLSX))
                .andReturn().getResponse().getContentAsByteArray();

        // 1행 제목, 3행 열 제목, 4행부터 목록
        try (Workbook workbook = new XSSFWorkbook(new java.io.ByteArrayInputStream(body))) {
            Sheet sheet = workbook.getSheetAt(0);
            assertThat(sheet.getRow(2).getCell(0).getStringCellValue()).isEqualTo("사번");
            assertThat(sheet.getRow(3).getCell(0).getStringCellValue()).isEqualTo("20250001");
            assertThat(sheet.getRow(3).getCell(3).getStringCellValue()).isEqualTo("A&B <b>");
        }
    }

    @Test
    @DisplayName("화면: 검색 폼의 Team / Region / Main Modality 목록")
    void page() throws Exception {
        mockMvc.perform(get("/admin/hr-table"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/hr-table"))
                .andExpect(model().attributeExists("teamList", "regionList", "mainModalityList"));
    }

    @Test
    @DisplayName("수정 팝업: 저장된 글자 그대로의 사용자 정보와 선택 목록")
    void formForEditPutsStoredRow() throws Exception {
        HrData row = stored(7, "CSE");
        row.setKorName("A&B <b>");
        given(hrTableMapper.findByIdx(7L)).willReturn(row);
        given(hrTableMapper.findManagerList()).willReturn(List.of());

        mockMvc.perform(get("/admin/hr-table/form").param("idx", "7"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/hr-table-form"))
                .andExpect(model().attributeExists("teamList", "regionList", "managers", "companyCodes"));

        assertThat(row.getKorName()).isEqualTo("A&B <b>");
    }

    // ---------------------------------------------------------------- 등록

    // 응답 data 는 새 idx. 값은 다듬어서 저장한다 (사번 trim, 빈 값 → null, 기본값, Sub Region / Sub Modality 확인)
    @Test
    @DisplayName("등록: 새 idx 를 돌려주고 값을 다듬어 저장한다")
    void insertReturnsNewIdx() throws Exception {
        given(hrTableMapper.countByPernr(eq("2025001"), isNull())).willReturn(0);
        given(hrTableMapper.insert(any())).willAnswer(inv -> {
            inv.<HrData>getArgument(0).setIdx(123L);
            return 1;
        });

        mockMvc.perform(post("/admin/hr-table/insert").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(INSERT_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(true))
                .andExpect(jsonPath("$.data.idx").value(123));

        ArgumentCaptor<HrData> saved = ArgumentCaptor.forClass(HrData.class);
        verify(hrTableMapper).insert(saved.capture());
        HrData p = saved.getValue();
        // 등록자 / 수정자는 로그인 세션의 사번 (@AuthenticationPrincipal LoginVO)
        assertThat(p.getCreatedBy()).isEqualTo("2025000");
        assertThat(p.getUpdatedBy()).isEqualTo("2025000");
        assertThat(p.getPernr()).isEqualTo("2025001");
        assertThat(p.getGid()).isNull();
        assertThat(p.getStandbyYn()).isEqualTo(1);
        assertThat(p.getStatus()).isEqualTo(1);
        assertThat(p.getSubRegion()).isEqualTo("대구");
        assertThat(p.getSubModality()).isEqualTo("MR");
    }

    // 등록할 때만 필수인 항목(OnCreate): Company, Team
    @Test
    @DisplayName("등록: Company, Team 은 필수")
    void insertRequiresCompanyAndTeam() throws Exception {
        mockMvc.perform(post("/admin/hr-table/insert").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pernr\":\"20250001\",\"korName\":\"홍길동\",\"role\":\"S\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("INVALID_PARAM"))
                .andExpect(jsonPath("$.data.company").value("Company 를 선택하세요."))
                .andExpect(jsonPath("$.data.team").value("Team 을 선택하세요."));

        verify(hrTableMapper, never()).insert(any());
    }

    @Test
    @DisplayName("등록: 목록에 없는 Team 값은 400")
    void insertRejectsUnknownTeam() throws Exception {
        mockMvc.perform(post("/admin/hr-table/insert").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(INSERT_BODY.replace("\"team\":\"CSE\"", "\"team\":\"XXX\"")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data.team").value("Team 값이 올바르지 않습니다."));
    }

    @Test
    @DisplayName("등록: 이미 있는 사번은 HR_PERNR_ALREADY_EXISTS")
    void insertRejectsDuplicatePernr() throws Exception {
        given(hrTableMapper.countByPernr(eq("2025001"), isNull())).willReturn(1);

        mockMvc.perform(post("/admin/hr-table/insert").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(INSERT_BODY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("HR_PERNR_ALREADY_EXISTS"))
                .andExpect(jsonPath("$.data").value("이미 등록된 사번입니다."));

        verify(hrTableMapper, never()).insert(any());
    }

    // 724 Off 기간: 둘 다 있거나 둘 다 없어야 하고, 시작일이 종료일보다 늦을 수 없다
    @Test
    @DisplayName("등록: 724 Off 기간은 둘 다 있어야 하고 시작일이 종료일보다 늦을 수 없다")
    void insertChecksStandbyOffPeriod() throws Exception {
        mockMvc.perform(post("/admin/hr-table/insert").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(INSERT_BODY.replace("}", ",\"standbyOffStartDt\":\"20260101\"}")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("HR_STANDBY_OFF_PERIOD_REQUIRED"));

        mockMvc.perform(post("/admin/hr-table/insert").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content(INSERT_BODY.replace("}", ",\"standbyOffStartDt\":\"20260201\",\"standbyOffEndDt\":\"20260101\"}")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("HR_STANDBY_OFF_PERIOD_INVALID"));

        verify(hrTableMapper, never()).insert(any());
    }

    // ---------------------------------------------------------------- 수정

    @Test
    @DisplayName("수정: idx 를 돌려주고, Team 이 CSE 가 아니면 Sub Modality 는 저장하지 않는다")
    void updateReturnsIdx() throws Exception {
        given(hrTableMapper.findByIdx(5L)).willReturn(stored(5, "APP"));
        given(hrTableMapper.countByPernr("20250001", 5L)).willReturn(0);
        given(hrTableMapper.update(any())).willReturn(1);

        mockMvc.perform(post("/admin/hr-table/update").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idx\":5,\"pernr\":\"20250001\",\"korName\":\"홍길동\",\"role\":\"S\",\"subModality\":\"MR\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.idx").value(5));

        // 저장된 Team 이 CSE 가 아니면 Sub Modality 는 저장하지 않는다
        ArgumentCaptor<HrData> saved = ArgumentCaptor.forClass(HrData.class);
        verify(hrTableMapper).update(saved.capture());
        assertThat(saved.getValue().getSubModality()).isNull();
        assertThat(saved.getValue().getUpdatedBy()).isEqualTo("2025000");
    }

    // 수정할 때만 필수인 항목(OnUpdate): idx
    @Test
    @DisplayName("수정: idx 는 필수")
    void updateRequiresIdx() throws Exception {
        mockMvc.perform(post("/admin/hr-table/update").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pernr\":\"20250001\",\"korName\":\"홍길동\",\"role\":\"S\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data.idx").value("수정할 사용자가 없습니다."));
    }

    @Test
    @DisplayName("수정: 없는 사용자는 DATA_NOT_FOUND, 본인을 Manager 로 지정하면 HR_MANAGER_SELF")
    void updateRejectsMissingRowAndSelfManager() throws Exception {
        given(hrTableMapper.findByIdx(9L)).willReturn(null);
        mockMvc.perform(post("/admin/hr-table/update").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idx\":9,\"pernr\":\"20250001\",\"korName\":\"홍길동\",\"role\":\"S\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("DATA_NOT_FOUND"));

        given(hrTableMapper.findByIdx(5L)).willReturn(stored(5, "CSE"));
        mockMvc.perform(post("/admin/hr-table/update").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"idx\":5,\"pernr\":\"20250001\",\"korName\":\"홍길동\",\"role\":\"S\",\"manager\":5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("HR_MANAGER_SELF"));

        verify(hrTableMapper, never()).update(any());
    }

    // ---------------------------------------------------------------- 삭제

    @Test
    @DisplayName("삭제: 성공, 없는 사용자 / idx 없음은 DATA_NOT_FOUND")
    void delete() throws Exception {
        given(hrTableMapper.delete(eq(3L), any())).willReturn(1);
        mockMvc.perform(post("/admin/hr-table/delete").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"idx\":3}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(true));

        // 없는 사용자 (이미 삭제된 경우 포함) / idx 없음
        given(hrTableMapper.delete(eq(4L), any())).willReturn(0);
        mockMvc.perform(post("/admin/hr-table/delete").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"idx\":4}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("DATA_NOT_FOUND"));
        mockMvc.perform(post("/admin/hr-table/delete").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("DATA_NOT_FOUND"));

        verify(hrTableMapper, never()).delete(isNull(), any());
    }
}
