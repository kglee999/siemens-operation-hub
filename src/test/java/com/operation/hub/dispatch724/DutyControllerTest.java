package com.operation.hub.dispatch724;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.groups.Tuple.tuple;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.List;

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

import com.operation.hub.annotation.ExcelRead;
import com.operation.hub.common.mapper.LoginMapper;
import com.operation.hub.constants.Constant;
import com.operation.hub.dispatch724.mapper.DutyMapper;
import com.operation.hub.dispatch724.model.Duty;
import com.operation.hub.dispatch724.model.excel.DutyExcelUpload;
import com.operation.hub.enums.FileType;
import com.operation.hub.model.LoginVO;
import com.operation.hub.util.ExcelHelper;

// 724 당직 관리 (DutyController): 화면, 조회, 그리드 저장, 엑셀 업로드를 화면과 같은 요청으로 확인한다.
// DB 없이 돌도록 매퍼를 가짜로 바꾸고, 저장은 매퍼에 넘어간 값으로 확인한다
@SpringBootTest
@AutoConfigureMockMvc
@WithUserDetails(value = "2025000", userDetailsServiceBeanName = "loginService", setupBefore = TestExecutionEvent.TEST_EXECUTION)
@DisplayName("724 당직 관리")
class DutyControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private DutyMapper dutyMapper;

    @MockitoBean
    private LoginMapper loginMapper;

    private final ExcelHelper excelHelper = new ExcelHelper();

    // 기본 로그인 사용자 2025000 은 Basic / SG / CT, 이 사번은 Advanced
    private static final String ADVANCED = "2025009";

    @BeforeEach
    void setUp() {
        LoginVO user = new LoginVO();
        user.setPernr("2025000");
        user.setAccessLevel("BAS");
        user.setRegion("SG");
        user.setMainModality("CT");
        given(loginMapper.findByPernr("2025000")).willReturn(user);

        // Advanced 이상은 Region / Modality 와 관계없이 모든 당직관리를 쓴다
        LoginVO advanced = new LoginVO();
        advanced.setPernr(ADVANCED);
        advanced.setAccessLevel("ADV");
        given(loginMapper.findByPernr(ADVANCED)).willReturn(advanced);

        given(dutyMapper.findHrListByName("홍길동")).willReturn(List.of(hr(11L, "1001", "Gildong Hong", "홍길동")));
        given(dutyMapper.findHrListByName("Chulsoo Kim")).willReturn(List.of(hr(12L, "1002", "Chulsoo Kim", "김철수")));
    }

    private static Duty hr(Long hrIdx, String pernr, String name, String korName) {
        Duty d = new Duty();
        d.setPernr(pernr);
        d.setName(name);
        d.setKorName(korName);
        d.setHrIdx(hrIdx);
        return d;
    }

    private static MockMultipartFile excel(String[]... rows) throws Exception {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("DUTY");
            Row header = sheet.createRow(0);
            String[] titles = {"당직날짜", "Region", "Modality", "이름(한글)"};
            for (int i = 0; i < titles.length; i++) header.createCell(i).setCellValue(titles[i]);
            for (int r = 0; r < rows.length; r++) {
                Row row = sheet.createRow(r + 1);
                for (int c = 0; c < rows[r].length; c++) row.createCell(c).setCellValue(rows[r][c]);
            }
            workbook.write(out);
            return new MockMultipartFile("excelFile", "upload.xlsx", FileType.APPLICATION_XLSX, out.toByteArray());
        }
    }

    // ---------------------------------------------------------------- 화면 / 조회

    @Test
    @DisplayName("화면: Basic(SG-CT) 은 /dispatch724/duty/ct/sg 만 열고, 다른 Region 은 403")
    void page() throws Exception {
        mockMvc.perform(get("/dispatch724/duty/ct/sg"))
                .andExpect(status().isOk())
                .andExpect(view().name("dispatch724/duty"));
        mockMvc.perform(get("/dispatch724/duty/ct/rw"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithUserDetails(value = ADVANCED, userDetailsServiceBeanName = "loginService", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @DisplayName("화면: Advanced 는 모든 Region 을 열고, 없는 Region 은 404")
    void pageAdvanced() throws Exception {
        mockMvc.perform(get("/dispatch724/duty/ct/sg")).andExpect(status().isOk());
        mockMvc.perform(get("/dispatch724/duty/ct/rw")).andExpect(status().isOk());
        mockMvc.perform(get("/dispatch724/duty/ct/xx")).andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("조회: Basic 은 다른 Region 의 순번표를 조회할 수 없다 (403)")
    void listRejectsOtherRegion() throws Exception {
        mockMvc.perform(get("/dispatch724/duty/list").param("dutyDate", "20261211").param("region", "RW").param("modality", "CT"))
                .andExpect(status().isForbidden());

        verify(dutyMapper, never()).findAll(anyString(), anyString(), anyString());
    }

    @Test
    @DisplayName("조회: 저장된 순번을 앞에서부터 채운 한 행 (이름은 한글명으로 출력)")
    void listFillsEngineers() throws Exception {
        given(dutyMapper.findAll("20261211", "SG", "CT")).willReturn(List.of(hr(11L, "1001", "Gildong Hong", "홍길동"), hr(12L, "1002", "Chulsoo Kim", "김철수")));

        mockMvc.perform(get("/dispatch724/duty/list").param("dutyDate", "20261211").param("region", "sg").param("modality", "CT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.dutyDate").value("20261211"))
                .andExpect(jsonPath("$.data.region").value("SG"))
                .andExpect(jsonPath("$.data.engineer1").value("홍길동"))
                .andExpect(jsonPath("$.data.engineer2").value("김철수"))
                .andExpect(jsonPath("$.data.engineer3").doesNotExist());
    }

    @Test
    @DisplayName("조회: 날짜 형식이 틀리면 400 INVALID_PARAM")
    void listRejectsBadDate() throws Exception {
        mockMvc.perform(get("/dispatch724/duty/list").param("dutyDate", "2026-12-11").param("region", "SG").param("modality", "CT"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("INVALID_PARAM"));
    }

    // ---------------------------------------------------------------- 그리드 저장

    @Test
    @DisplayName("그리드 저장: 순번표를 지우고 빈 칸을 건너뛰어 순번을 다시 매겨 넣는다 (등록자는 로그인 사번)")
    void saveReplacesDutyRow() throws Exception {
        mockMvc.perform(post("/dispatch724/duty/save").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"list":[{"dutyDate":"20261211","region":"SG","modality":"CT","engineer1":" 홍길동 ","engineer2":"","engineer3":"Chulsoo Kim"}]}"""))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(true))
                .andExpect(jsonPath("$.data.idxList", contains(11, 12)));

        verify(dutyMapper).deleteByDutyKey("20261211", "SG", "CT");
        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Duty>> rows = ArgumentCaptor.forClass(List.class);
        verify(dutyMapper).insert(rows.capture());
        assertThat(rows.getValue()).extracting(Duty::getDutySeq, Duty::getPernr, Duty::getKorName, Duty::getCreatedBy).containsExactly(
                tuple(1, "1001", "홍길동", "2025000"),
                tuple(2, "1002", "김철수", "2025000"));
    }

    @Test
    @DisplayName("그리드 저장: 이름이 모두 비면 순번표를 비운다 (지우기만 한다)")
    void saveEmptyRowClearsDuty() throws Exception {
        mockMvc.perform(post("/dispatch724/duty/save").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"list\":[{\"dutyDate\":\"20261211\",\"region\":\"SG\",\"modality\":\"CT\",\"engineer1\":\"\"}]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.idxList", hasSize(0)));

        verify(dutyMapper).deleteByDutyKey("20261211", "SG", "CT");
        verify(dutyMapper, never()).insert(any());
    }

    @Test
    @DisplayName("그리드 저장: Basic 이 다른 Region 의 행을 보내면 오류이고 아무것도 저장하지 않는다")
    void saveRejectsOtherRegion() throws Exception {
        mockMvc.perform(post("/dispatch724/duty/save").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"list":[{"dutyDate":"20261211","region":"SG","modality":"CT","engineer1":"홍길동"},
                                         {"dutyDate":"20261211","region":"RW","modality":"CT","engineer1":"Chulsoo Kim"}]}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("DUTY_INVALID"))
                .andExpect(jsonPath("$.data", contains("권한이 없는 당직관리입니다. : CT-RW")));

        verify(dutyMapper, never()).deleteByDutyKey(anyString(), anyString(), anyString());
        verify(dutyMapper, never()).insert(any());
    }

    @Test
    @DisplayName("그리드 저장: 없는 이름 / 동명이인 / 같은 사람 두 번이면 모든 오류를 돌려주고 아무것도 저장하지 않는다")
    void saveFailsWithAllErrors() throws Exception {
        given(dutyMapper.findHrListByName("없는사람")).willReturn(List.of());
        given(dutyMapper.findHrListByName("김민수")).willReturn(List.of(hr(21L, "2001", "Minsoo Kim", "김민수"), hr(22L, "2002", "Minsu Kim", "김민수")));

        mockMvc.perform(post("/dispatch724/duty/save").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"list":[{"dutyDate":"20261211","region":"SG","modality":"CT",
                                  "engineer1":"없는사람","engineer2":"김민수","engineer3":"홍길동","engineer4":"홍길동"}]}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("DUTY_INVALID"))
                .andExpect(jsonPath("$.data", hasSize(3)))
                .andExpect(jsonPath("$.data", hasItem("입력하신 성명 없는사람 은/는 존재하지 않습니다.")))
                .andExpect(jsonPath("$.data", hasItem("입력하신 성명 김민수 은/는 동명이인이 있어 등록할 수 없습니다.")))
                .andExpect(jsonPath("$.data", hasItem("같은 순번표에 중복된 엔지니어가 있습니다. : 홍길동")));

        verify(dutyMapper, never()).deleteByDutyKey(anyString(), anyString(), anyString());
        verify(dutyMapper, never()).insert(any());
    }

    @Test
    @DisplayName("그리드 저장: 없는 날짜(20261131)와 잘못된 Region 은 오류")
    void saveRejectsBadDateAndRegion() throws Exception {
        mockMvc.perform(post("/dispatch724/duty/save").with(csrf()).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"list":[{"dutyDate":"20261131","region":"SG","modality":"CT"},
                                         {"dutyDate":"20261211","region":"XX","modality":"CT"}]}"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data", hasItem("날짜형식이 잘못되었습니다. : 20261131")))
                .andExpect(jsonPath("$.data", hasItem("Region 이 잘못되었습니다. : XX")));

        verify(dutyMapper, never()).insert(any());
    }

    // ---------------------------------------------------------------- 엑셀

    @Test
    @WithUserDetails(value = ADVANCED, userDetailsServiceBeanName = "loginService", setupBefore = TestExecutionEvent.TEST_EXECUTION)
    @DisplayName("엑셀 업로드: 행마다 순번표를 바꾸고, 같은 날짜 / Region / Modality 가 두 번이면 아무것도 저장하지 않는다")
    void excelUpload() throws Exception {
        mockMvc.perform(multipart("/dispatch724/duty/excel-upload").file(excel(
                        new String[]{"20261211", "SG", "CT", "홍길동"},
                        new String[]{"20261211", "RW", "CT", "Chulsoo Kim"})).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.idxList", contains(11, 12)));
        verify(dutyMapper).deleteByDutyKey("20261211", "SG", "CT");
        verify(dutyMapper).deleteByDutyKey("20261211", "RW", "CT");

        mockMvc.perform(multipart("/dispatch724/duty/excel-upload").file(excel(
                        new String[]{"20261212", "SG", "CT", "홍길동"},
                        new String[]{"20261212", "sg", "ct", "Chulsoo Kim"})).with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data[0]").value("중복된 행이 있습니다. : 20261212 CT-SG"));
        verify(dutyMapper, never()).deleteByDutyKey("20261212", "SG", "CT");
    }

    @Test
    @DisplayName("엑셀 업로드: Basic 의 파일에 다른 Region 행이 있으면 아무것도 저장하지 않는다")
    void excelUploadRejectsOtherRegion() throws Exception {
        mockMvc.perform(multipart("/dispatch724/duty/excel-upload").file(excel(
                        new String[]{"20261211", "SG", "CT", "홍길동"},
                        new String[]{"20261211", "RW", "CT", "Chulsoo Kim"})).with(csrf()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.data", contains("권한이 없는 당직관리입니다. : CT-RW")));

        verify(dutyMapper, never()).deleteByDutyKey(anyString(), anyString(), anyString());
        verify(dutyMapper, never()).insert(any());
    }

    @Test
    @DisplayName("샘플: resources 의 파일을 내려보내고, 열 제목이 업로드 모델(@ExcelRead)과 같다")
    void sample() throws Exception {
        mockMvc.perform(get("/dispatch724/duty/excel-upload-sample"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", FileType.APPLICATION_XLSX))
                .andExpect(header().string("Content-Disposition", containsString("siemens_duty_sample.xlsx")));

        try (InputStream in = new ClassPathResource(Constant.DUTY_EXCEL_SAMPLE).getInputStream(); Workbook workbook = new XSSFWorkbook(in)) {
            Row header = workbook.getSheetAt(0).getRow(0);
            for (var field : DutyExcelUpload.class.getDeclaredFields()) {
                ExcelRead read = field.getAnnotation(ExcelRead.class);
                // 양식에는 순번 1 (D 열)까지만 있다
                if (read == null || read.order() >= header.getLastCellNum()) continue;
                assertThat(header.getCell(read.order()).getStringCellValue()).as(field.getName()).isEqualTo(read.title());
            }
        }
        try (InputStream in = new ClassPathResource(Constant.DUTY_EXCEL_SAMPLE).getInputStream()) {
            List<DutyExcelUpload> list = excelHelper.read(new MockMultipartFile("excelFile", "s.xlsx", null, in.readAllBytes()), 1, DutyExcelUpload.class);
            assertThat(list).isNotEmpty().allSatisfy(row -> assertThat(row.getDutyDate()).matches("\\d{8}"));
        }
    }
}
