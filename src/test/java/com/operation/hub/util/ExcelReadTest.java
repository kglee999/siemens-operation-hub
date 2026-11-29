package com.operation.hub.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.ByteArrayOutputStream;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.operation.hub.annotation.ExcelRead;
import com.operation.hub.exception.ExcelUploadException;
import com.operation.hub.exception.GlobalExceptionHandler;

import lombok.Getter;
import lombok.Setter;

// 엑셀 업로드 읽기: 메모리에서 만든 엑셀 파일을 읽어 값을 확인한다
class ExcelReadTest {

    private final ExcelHelper excelHelper = new ExcelHelper();

    @Getter
    @Setter
    public static class Upload {
        @ExcelRead(order = 0, title = "연도")
        private Integer year;
        @ExcelRead(order = 1, title = "이름")
        private String korName;
        @ExcelRead(order = 3, title = "금액")
        private Long amount;
        @ExcelRead(order = 4, title = "날짜")
        private String date;
        // @ExcelRead 가 없는 필드는 읽지 않는다
        private String memo;
    }

    // 1행은 열 제목, 2행부터 데이터인 엑셀 파일
    private static MockMultipartFile excel(String fileName, boolean xls, Consumer<Sheet> rows) throws Exception {
        try (Workbook workbook = xls ? new HSSFWorkbook() : new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("업로드");
            Row header = sheet.createRow(0);
            String[] titles = {"연도", "이름", "비고", "금액", "날짜"};
            for (int i = 0; i < titles.length; i++) header.createCell(i).setCellValue(titles[i]);
            rows.accept(sheet);
            workbook.write(out);
            return new MockMultipartFile("excelFile", fileName, "application/octet-stream", out.toByteArray());
        }
    }

    @Test
    void 엑셀을_목록으로_읽는다() throws Exception {
        MockMultipartFile file = excel("upload.xlsx", false, sheet -> {
            Workbook wb = sheet.getWorkbook();
            CellStyle dateStyle = wb.createCellStyle();
            dateStyle.setDataFormat(wb.getCreationHelper().createDataFormat().getFormat("yyyy-mm-dd"));

            Row r1 = sheet.createRow(1);
            r1.createCell(0).setCellValue(2026);                    // 숫자 칸 → Integer
            r1.createCell(1).setCellValue("  홍길동  ");             // 앞뒤 공백은 지운다
            r1.createCell(2).setCellValue("읽지 않는 열");
            r1.createCell(3).setCellFormula("1000*3");              // 수식은 계산한 값
            r1.createCell(4).setCellValue(LocalDate.of(2026, 12, 1));
            r1.getCell(4).setCellStyle(dateStyle);                  // 날짜는 칸의 표시 형식 그대로

            sheet.createRow(2);                                     // 빈 행은 건너뛴다
            Row r3 = sheet.createRow(3);
            r3.createCell(2).setCellValue("읽는 칸은 모두 비어 있다"); // 읽는 칸이 모두 비면 건너뛴다

            Row r4 = sheet.createRow(5);                            // 중간에 행이 없어도 다음 행을 읽는다
            r4.createCell(0).setCellValue("2,027");                 // 글자로 된 숫자 (쉼표 포함)
            r4.createCell(1).setCellValue("A & B <b>");             // 글자는 입력 필터와 같이 바꿔서 넣는다
            r4.createCell(3).setCellValue(1500.0);
        });

        List<Upload> list = excelHelper.read(file, 1, Upload.class);

        assertThat(list).hasSize(2);
        Upload first = list.get(0);
        assertThat(first.getYear()).isEqualTo(2026);
        assertThat(first.getKorName()).isEqualTo("홍길동");
        assertThat(first.getAmount()).isEqualTo(3000L);
        assertThat(first.getDate()).isEqualTo("2026-12-01");
        assertThat(first.getMemo()).isNull();

        Upload second = list.get(1);
        assertThat(second.getYear()).isEqualTo(2027);
        assertThat(second.getKorName()).isEqualTo("A &amp; B &lt;b&gt;");
        assertThat(second.getAmount()).isEqualTo(1500L);
        assertThat(second.getDate()).isNull();
    }

    @Test
    void 예전_형식_xls_도_읽는다() throws Exception {
        MockMultipartFile file = excel("upload.xls", true, sheet -> {
            Row r = sheet.createRow(1);
            r.createCell(0).setCellValue(2026);
            r.createCell(1).setCellValue("홍길동");
        });
        assertThat(excelHelper.read(file, 1, Upload.class)).extracting(Upload::getKorName).containsExactly("홍길동");
    }

    @Test
    void 시작_행을_정할_수_있다() throws Exception {
        MockMultipartFile file = excel("upload.xlsx", false, sheet -> sheet.createRow(1).createCell(1).setCellValue("홍길동"));
        // 열 제목 행부터 읽으면 제목도 데이터가 된다. 연도 칸의 "연도" 는 숫자가 아니므로 오류
        assertThatThrownBy(() -> excelHelper.read(file, 0, Upload.class))
            .isInstanceOf(ExcelUploadException.class).hasMessage("1행 연도: 숫자가 아닙니다 (연도).");
    }

    @Test
    void 숫자_칸에_숫자가_아니면_행과_항목을_알려준다() throws Exception {
        MockMultipartFile file = excel("upload.xlsx", false, sheet -> {
            sheet.createRow(1).createCell(1).setCellValue("홍길동");
            Row r = sheet.createRow(2);
            r.createCell(1).setCellValue("김철수");
            r.createCell(3).setCellValue("<많음>");
        });
        assertThatThrownBy(() -> excelHelper.read(file, 1, Upload.class))
            .isInstanceOf(ExcelUploadException.class).hasMessage("3행 금액: 숫자가 아닙니다 (&lt;많음&gt;).");
    }

    @Test
    void 파일을_확인한다() throws Exception {
        assertThatThrownBy(() -> excelHelper.read(null, 1, Upload.class)).hasMessage("업로드할 엑셀 파일을 선택하세요.");
        assertThatThrownBy(() -> excelHelper.read(new MockMultipartFile("excelFile", "a.xlsx", null, new byte[0]), 1, Upload.class))
            .hasMessage("업로드할 엑셀 파일을 선택하세요.");
        assertThatThrownBy(() -> excelHelper.read(new MockMultipartFile("excelFile", "a.csv", null, "a,b".getBytes()), 1, Upload.class))
            .hasMessage("엑셀 파일(.xlsx, .xls)만 업로드할 수 있습니다.");
        // 확장자만 엑셀이고 내용은 엑셀이 아닌 파일
        assertThatThrownBy(() -> excelHelper.read(new MockMultipartFile("excelFile", "a.xlsx", null, "not excel".getBytes()), 1, Upload.class))
            .isInstanceOf(ExcelUploadException.class).hasMessage("엑셀 파일을 읽을 수 없습니다. 파일을 확인해 주세요.");
    }

    @Test
    void 한_번에_읽을_수_있는_행_수를_넘으면_막는다() throws Exception {
        MockMultipartFile file = excel("upload.xlsx", false, sheet -> {
            for (int i = 1; i <= ExcelHelper.MAX_READ_ROWS + 1; i++) sheet.createRow(i).createCell(1).setCellValue("이름" + i);
        });
        assertThatThrownBy(() -> excelHelper.read(file, 1, Upload.class))
            .isInstanceOf(ExcelUploadException.class).hasMessage("엑셀은 한 번에 2000행까지 업로드할 수 있습니다.");
    }

    @RestController
    static class UploadController {
        private final ExcelHelper excelHelper = new ExcelHelper();

        @PostMapping("/test/excel/upload")
        int upload(@RequestParam(required = false) MultipartFile excelFile) {
            return excelHelper.read(excelFile, 1, Upload.class).size();
        }
    }

    @Test
    void 업로드_오류는_공통_응답으로_돌려준다() throws Exception {
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new UploadController()).setControllerAdvice(new GlobalExceptionHandler()).build();
        mvc.perform(multipart("/test/excel/upload").file(new MockMultipartFile("excelFile", "a.txt", null, "x".getBytes())))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.result").value(false))
            .andExpect(jsonPath("$.message").value("EXCEL_UPLOAD_ERROR"))
            .andExpect(jsonPath("$.data").value("엑셀 파일(.xlsx, .xls)만 업로드할 수 있습니다."));
    }
}
