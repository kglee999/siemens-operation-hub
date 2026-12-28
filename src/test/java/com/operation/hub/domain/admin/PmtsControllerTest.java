package com.operation.hub.domain.admin;

import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

import com.operation.hub.model.search.PmtsCondition;
import org.apache.poi.ss.usermodel.Row;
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
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.TestExecutionEvent;
import org.springframework.security.test.context.support.WithUserDetails;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.operation.hub.enums.FileType;
import com.operation.hub.domain.admin.mapper.PmtsMapper;
import com.operation.hub.model.Pmts;
import com.operation.hub.model.PmtsData;
import com.operation.hub.model.excel.PmtsExcelUpload;
import com.operation.hub.annotation.ExcelRead;
import com.operation.hub.common.mapper.LoginMapper;
import com.operation.hub.constants.Constant;
import com.operation.hub.model.principal.LoginVO;
import com.operation.hub.util.ExcelHelper;

// PM/TS 그룹 관리 (PmtsController): 샘플 다운로드, 그리드 저장, 엑셀 업로드를 화면과 같은 요청으로 확인한다.
// DB 없이 돌도록 매퍼를 가짜로 바꾸고, 저장은 매퍼에 넘어간 값으로 확인한다
@SpringBootTest
@AutoConfigureMockMvc
// /admin/** 는 관리자만 열 수 있으므로 관리자로 로그인한 상태에서 요청한다.
// 실제 LoginService 가 사번 2025000 을 읽어 LoginVO 로 로그인한다 (로그인 매퍼만 가짜, 값은 setUp 에서)
@WithUserDetails(value = "2025000", userDetailsServiceBeanName = "loginService", setupBefore = TestExecutionEvent.TEST_EXECUTION)
@DisplayName("PM/TS 그룹 관리")
class PmtsControllerTest {

    private static final String HR_NOT_FOUND_TEXT = "삭제되었거나 대상(CSE)이 아닌 사용자가 있습니다. 다시 조회한 뒤 저장하세요.";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PmtsMapper pmtsMapper;

    @MockitoBean
    private LoginMapper loginMapper;

    @BeforeEach
    void setUp() {
        given(loginMapper.findByPernr("2025000")).willReturn(admin());
    }

    // 로그인한 관리자 (사번 2025000, access_level ADM)
    private static LoginVO admin() {
        LoginVO u = new LoginVO();
        u.setPernr("2025000");
        u.setAccessLevel("ADM");
        return u;
    }

    private final ExcelHelper excelHelper = new ExcelHelper();

    // 대상 CSE 한 명 (DB 에서 읽은 값)
    private static PmtsData hr(long idx, String korName) {
        PmtsData data = new PmtsData();
        data.setHrIdx(idx);
        data.setKorName(korName);
        data.setTeam("CSE");
        data.setRegion("RE");
        return data;
    }

    // 1행은 열 제목, 2행부터 값인 업로드 엑셀
    private static MockMultipartFile excel(String[]... rows) throws Exception {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("PMTS");
            Row header = sheet.createRow(0);
            String[] titles = {"연도", "이름", "1월", "2월", "3월", "4월", "5월", "6월", "7월", "8월", "9월", "10월", "11월", "12월"};
            for (int i = 0; i < titles.length; i++) header.createCell(i).setCellValue(titles[i]);
            for (int r = 0; r < rows.length; r++) {
                Row row = sheet.createRow(r + 1);
                for (int c = 0; c < rows[r].length; c++) row.createCell(c).setCellValue(rows[r][c]);
            }
            workbook.write(out);
            return new MockMultipartFile("excelFile", "upload.xlsx", FileType.APPLICATION_XLSX, out.toByteArray());
        }
    }

    private static byte[] sampleBytes() throws Exception {
        try (InputStream in = new ClassPathResource(Constant.PMTS_EXCEL_SAMPLE).getInputStream()) {
            return in.readAllBytes();
        }
    }

    // ---------------------------------------------------------------- 샘플 다운로드

    @Test
    @DisplayName("샘플 다운로드: resources 의 엑셀 파일을 그대로 내려보낸다")
    void sampleDownloadSendsResourceFile() throws Exception {
        byte[] body = mockMvc.perform(get("/admin/pmts/excel-upload-sample"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", FileType.APPLICATION_XLSX))
                .andExpect(header().string("Content-Disposition", containsString("siemens_pmts_sample.xlsx")))
                .andReturn().getResponse().getContentAsByteArray();

        assertThat(body).isEqualTo(sampleBytes());
    }

    // 샘플의 1행 열 제목이 업로드 모델(@ExcelRead)의 순서와 제목과 같고, 2행부터 읽을 수 있다
    @Test
    @DisplayName("샘플 파일: 열 제목이 업로드 모델(@ExcelRead)과 같고 2행부터 읽힌다")
    void sampleMatchesUploadModel() throws Exception {
        try (Workbook workbook = new XSSFWorkbook(new ClassPathResource(Constant.PMTS_EXCEL_SAMPLE).getInputStream())) {
            Row header = workbook.getSheetAt(0).getRow(0);
            for (var field : PmtsExcelUpload.class.getDeclaredFields()) {
                ExcelRead read = field.getAnnotation(ExcelRead.class);
                if (read == null) continue;
                assertThat(header.getCell(read.order()).getStringCellValue()).as(field.getName()).isEqualTo(read.title());
            }
        }

        List<PmtsExcelUpload> list = excelHelper.read(new MockMultipartFile("excelFile", "sample.xlsx", null, sampleBytes()), 1, PmtsExcelUpload.class);
        assertThat(list).isNotEmpty();
        assertThat(list).allSatisfy(row -> {
            assertThat(row.getYear()).matches("\\d{4}");
            assertThat(row.getKorName()).isNotBlank();
        });
    }

    // 샘플을 받은 그대로 올리면 (이름이 모두 대상 CSE 이면) 오류 없이 저장된다
    @Test
    @DisplayName("샘플 파일을 받은 그대로 업로드하면 오류 없이 저장된다")
    void sampleUploadsAsIs() throws Exception {
        AtomicLong seq = new AtomicLong();
        Map<String, Long> idxByName = new ConcurrentHashMap<>();
        given(pmtsMapper.findHrListByKorName(anyString()))
                .willAnswer(inv -> List.of(hr(idxByName.computeIfAbsent(inv.getArgument(0), n -> seq.incrementAndGet()), inv.getArgument(0))));

        MockMultipartFile file = new MockMultipartFile("excelFile", "siemens_pmts_sample.xlsx", null, sampleBytes());
        mockMvc.perform(multipart("/admin/pmts/excel-upload").file(file).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(true));

        int people = excelHelper.read(new MockMultipartFile("excelFile", "sample.xlsx", null, sampleBytes()), 1, PmtsExcelUpload.class).size();
        assertThat(idxByName).hasSize(people);
    }

    // ---------------------------------------------------------------- 그리드 저장

    // 저장한 사람들의 idx 를 돌려주고, CSE 정보는 화면 값이 아니라 DB 값으로 저장한다. 빈 달은 넣지 않는다
    @Test
    @DisplayName("그리드 저장: idxList 를 돌려주고 CSE 정보는 DB 값으로, 빈 달은 저장하지 않는다")
    void saveReturnsIdxListAndUsesDbCse() throws Exception {
        given(pmtsMapper.findHrListByIdx(List.of(18L, 15L))).willReturn(List.of(hr(18, "이호준"), hr(15, "이향준")));

        mockMvc.perform(post("/admin/pmts/save").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"year":"2099","list":[
                                  {"hrIdx":18,"team":"가짜","month1":"PM","month2":"ts"},
                                  {"hrIdx":15,"month3":"TS"}
                                ]}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(true))
                .andExpect(jsonPath("$.data.idxList", contains(18, 15)));

        verify(pmtsMapper).deleteByHrIdx("2099", 18L);
        verify(pmtsMapper).deleteByHrIdx("2099", 15L);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Pmts>> rows = ArgumentCaptor.forClass(List.class);
        verify(pmtsMapper).insert(rows.capture());
        assertThat(rows.getValue()).extracting(Pmts::getHrIdx, Pmts::getMonth, Pmts::getPmts, Pmts::getCse).containsExactly(
                org.assertj.core.groups.Tuple.tuple(18L, "01", "PM", "CSE / RE / 이호준"),
                org.assertj.core.groups.Tuple.tuple(18L, "02", "TS", "CSE / RE / 이호준"),
                org.assertj.core.groups.Tuple.tuple(15L, "03", "TS", "CSE / RE / 이향준"));
        // 등록자는 로그인 세션의 사번 (@AuthenticationPrincipal LoginVO)
        assertThat(rows.getValue()).extracting(Pmts::getCreatedBy).containsOnly("2025000");
    }

    // 삭제되었거나 CSE 가 아닌 사람이 하나라도 있으면 아무것도 지우거나 넣지 않는다
    @Test
    @DisplayName("그리드 저장: 삭제되었거나 CSE 가 아닌 사람이 있으면 아무것도 저장하지 않는다")
    void saveFailsWhenAnyPersonIsNotTarget() throws Exception {
        given(pmtsMapper.findHrListByIdx(any())).willReturn(List.of(hr(18, "이호준")));

        mockMvc.perform(post("/admin/pmts/save").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"year\":\"2099\",\"list\":[{\"hrIdx\":18,\"month1\":\"PM\"},{\"hrIdx\":999999,\"month1\":\"TS\"}]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.result").value(false))
                .andExpect(jsonPath("$.data").value(HR_NOT_FOUND_TEXT));

        verify(pmtsMapper, never()).deleteByHrIdx(anyString(), anyLong());
        verify(pmtsMapper, never()).insert(any());
    }

    // 월 값은 빈 값, PM, TS 만 (@Validated)
    @Test
    @DisplayName("그리드 저장: 월 값은 빈 값, PM, TS 만")
    void saveRejectsBadMonthValue() throws Exception {
        mockMvc.perform(post("/admin/pmts/save").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"year\":\"2099\",\"list\":[{\"hrIdx\":18,\"month1\":\"XX\"}]}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("INVALID_PARAM"))
                .andExpect(jsonPath("$.data['list[0].month1']").value("PM, TS 둘중 하나의 값만 입력이 가능합니다."));

        verify(pmtsMapper, never()).findHrListByIdx(any());
    }

    // ---------------------------------------------------------------- 엑셀 업로드

    @Test
    @DisplayName("엑셀 업로드: 이름으로 사람을 찾아 저장한다")
    void uploadSavesRows() throws Exception {
        given(pmtsMapper.findHrListByKorName("이호준")).willReturn(List.of(hr(18, "이호준")));
        given(pmtsMapper.findHrListByKorName("이향준")).willReturn(List.of(hr(15, "이향준")));

        mockMvc.perform(multipart("/admin/pmts/excel-upload").file(excel(
                        new String[]{"2099", "이호준", "PM", "PM"},
                        new String[]{"2099", "이향준", "", "", "TS"})).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(true))
                .andExpect(jsonPath("$.data.idxList", contains(18, 15)));

        verify(pmtsMapper).deleteByHrIdx("2099", 18L);
        verify(pmtsMapper).deleteByHrIdx("2099", 15L);
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Pmts>> rows = ArgumentCaptor.forClass(List.class);
        verify(pmtsMapper).insert(rows.capture());
        assertThat(rows.getValue()).hasSize(3);
        assertThat(rows.getValue()).extracting(Pmts::getCreatedBy).containsOnly("2025000");
    }

    // 잘못된 행이 여러 개면 모든 오류를 목록(data)으로 돌려주고 아무것도 저장하지 않는다
    @Test
    @DisplayName("엑셀 업로드: 모든 오류를 목록으로 돌려주고 아무것도 저장하지 않는다")
    void uploadReturnsAllErrorsAsList() throws Exception {
        given(pmtsMapper.findHrListByKorName("김윤준")).willReturn(List.of(hr(34, "김윤준")));
        given(pmtsMapper.findHrListByKorName("없는사람")).willReturn(new ArrayList<>());

        mockMvc.perform(multipart("/admin/pmts/excel-upload").file(excel(
                        new String[]{"2099", "", "PM"},
                        new String[]{"20xx", "이호준", "PM"},
                        new String[]{"2099", "이향준", "XX", "", "AB"},
                        new String[]{"2099", "없는사람", "PM"},
                        new String[]{"2099", "김윤준", "TS"},
                        new String[]{"2099", "김윤준", "PM"})).with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("PMTS_EXCEL_UPLOAD_INVALID"))
                .andExpect(jsonPath("$.data", hasSize(5)))
                .andExpect(jsonPath("$.data", contains(
                        "이름이 비어 있는 행이 있습니다.",
                        "이호준 의 연도가 올바르지 않습니다.",
                        "이향준 의 1월, 3월: PM, TS 둘중 하나의 값만 입력이 가능합니다.",
                        "입력하신 성명 없는사람 은/는 존재하지 않습니다.",
                        "2099년 김윤준 이/가 두 번 이상 있습니다.")));

        verify(pmtsMapper, never()).deleteByHrIdx(anyString(), anyLong());
        verify(pmtsMapper, never()).insert(any());
    }

    // 열 제목만 있는 엑셀: 저장할 내용이 없다는 오류 한 건 (목록)
    @Test
    @DisplayName("엑셀 업로드: 열 제목만 있으면 저장할 내용이 없다는 오류")
    void uploadEmptyExcel() throws Exception {
        mockMvc.perform(multipart("/admin/pmts/excel-upload").file(excel()).with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("PMTS_EXCEL_UPLOAD_INVALID"))
                .andExpect(jsonPath("$.data", contains("엑셀에 저장할 내용이 없습니다.")));
    }

    // 엑셀이 아닌 파일 / 파일 없음: 문구 하나 (EXCEL_UPLOAD_ERROR)
    @Test
    @DisplayName("엑셀 업로드: 엑셀이 아닌 파일 / 파일 없음은 EXCEL_UPLOAD_ERROR")
    void uploadRejectsNonExcelAndMissingFile() throws Exception {
        MockMultipartFile text = new MockMultipartFile("excelFile", "a.txt", "text/plain", "hi".getBytes());
        mockMvc.perform(multipart("/admin/pmts/excel-upload").file(text).with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("EXCEL_UPLOAD_ERROR"))
                .andExpect(jsonPath("$.data").value("엑셀 파일(.xlsx, .xls)만 업로드할 수 있습니다."));

        mockMvc.perform(multipart("/admin/pmts/excel-upload").param("dummy", "1").with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("EXCEL_UPLOAD_ERROR"))
                .andExpect(jsonPath("$.data").value("업로드할 엑셀 파일을 선택하세요."));

        verify(pmtsMapper, never()).insert(any());
    }

    @Test
    @DisplayName("화면과 목록: 검색 연도의 목록을 돌려준다")
    void pageAndList() throws Exception {
        mockMvc.perform(get("/admin/pmts")).andExpect(status().isOk()).andExpect(view().name("admin/pmts"))
                .andExpect(model().attributeExists("regionList", "mainModalityList"));

        PmtsData row = new PmtsData();
        row.setHrIdx(3L);
        row.setMonth1("PM");
        given(pmtsMapper.findAll(any())).willReturn(List.of(row));
        mockMvc.perform(get("/admin/pmts/list").param("year", "2026"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].hrIdx").value(3))
                .andExpect(jsonPath("$.data[0].month1").value("PM"));

        ArgumentCaptor<PmtsCondition> search = ArgumentCaptor.forClass(PmtsCondition.class);
        verify(pmtsMapper).findAll(search.capture());
        assertThat(String.valueOf(search.getValue().getYear())).isEqualTo("2026");
    }
}
