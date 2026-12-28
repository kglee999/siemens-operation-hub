package com.operation.hub.util;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayInputStream;
import java.math.BigDecimal;
import java.util.Arrays;
import org.apache.poi.ss.util.CellRangeAddress;
import com.operation.hub.model.excel.ExcelHeader;
import java.util.List;

import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletResponse;

import com.operation.hub.enums.FileType;
import com.operation.hub.model.excel.HrTableExcelDownload;
import com.operation.hub.annotation.ExcelColumn;
import com.operation.hub.annotation.ExcelExport;

import lombok.Getter;
import lombok.Setter;

// 엑셀 다운로드: 만들어진 파일을 다시 읽어 제목 / 열 순서 / 값을 확인한다
class ExcelHelperTest {

    private final ExcelHelper excelHelper = new ExcelHelper();

    @Getter
    @Setter
    @ExcelExport(sheetName = "샘플 시트", title = "샘플 제목")
    static class Sample {
        @ExcelColumn(order = 2, title = "이름")
        private String name;
        @ExcelColumn(order = 1, title = "번호", cellType = CellType.NUMERIC)
        private Integer no;
        // @ExcelColumn 이 없는 필드는 내보내지 않는다
        private String memo = "숨김";

        Sample(Integer no, String name) {
            this.no = no;
            this.name = name;
        }
    }

    private static XSSFWorkbook read(MockHttpServletResponse response) throws Exception {
        return new XSSFWorkbook(new ByteArrayInputStream(response.getContentAsByteArray()));
    }

    @Test
    void 목록을_엑셀로_내려보낸다() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        excelHelper.export(response, Sample.class, List.of(new Sample(1, "홍길동"), new Sample(2, "A &amp; B &lt;b&gt; &middot;"), new Sample(null, null)));

        assertThat(response.getContentType()).isEqualTo(FileType.APPLICATION_XLSX);
        assertThat(response.getHeader("Content-Disposition")).startsWith("attachment; filename=\"%EC%83%98%ED%94%8C%20%EC%8B%9C%ED%8A%B8_").contains(".xlsx");

        try (XSSFWorkbook workbook = read(response)) {
            XSSFSheet sheet = workbook.getSheet("샘플 시트");
            assertThat(sheet.getRow(0).getCell(0).getStringCellValue()).isEqualTo("샘플 제목");
            assertThat((Object) sheet.getRow(1)).isNull();   // 제목과 열 제목 사이의 빈 줄

            // 열은 order 순서 (번호, 이름). 표시하지 않은 필드는 없다
            Row header = sheet.getRow(2);
            assertThat(header.getLastCellNum()).isEqualTo((short) 2);
            assertThat(header.getCell(0).getStringCellValue()).isEqualTo("번호");
            assertThat(header.getCell(1).getStringCellValue()).isEqualTo("이름");

            assertThat(sheet.getRow(3).getCell(0).getNumericCellValue()).isEqualTo(1.0);
            assertThat(sheet.getRow(3).getCell(1).getStringCellValue()).isEqualTo("홍길동");
            // 저장할 때 바뀐 글자는 원래 글자로 되돌려 넣는다
            assertThat(sheet.getRow(4).getCell(1).getStringCellValue()).isEqualTo("A & B <b> ·");
            // 값이 없는 칸은 비어 있다
            assertThat(sheet.getRow(5).getCell(1).getStringCellValue()).isEmpty();
            assertThat(sheet.getLastRowNum()).isEqualTo(5);
        }
    }

    @Test
    void 목록이_비어도_제목_줄이_있는_파일을_내려보낸다() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        excelHelper.export(response, Sample.class, List.of());

        try (XSSFWorkbook workbook = read(response)) {
            XSSFSheet sheet = workbook.getSheet("샘플 시트");
            assertThat(sheet.getRow(2).getCell(1).getStringCellValue()).isEqualTo("이름");
            assertThat(sheet.getLastRowNum()).isEqualTo(2);
        }
    }

    @Test
    void HR_Table_의_열_구성() {
        assertThat(excelHelper.getModelList(HrTableExcelDownload.class)).extracting("title").containsExactly(
            "사번", "GID", "이름(영문)", "이름(한글)", "Company", "Team", "Region", "Sub Region", "Main Modality", "Sub Modality",
            "Role", "Mobile", "Email", "Manager", "Access Level", "Standby", "Standby Off", "Status");
    }

    @Test
    void ExcelExport_가_없는_클래스는_내보낼_수_없다() {
        assertThatThrownBy(() -> excelHelper.export(new MockHttpServletResponse(), String.class, List.of()))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void 열이_정해지지_않은_목록을_두_줄_제목으로_내려보낸다() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        List<ExcelHeader> headerList = List.of(new ExcelHeader("이름"), new ExcelHeader("1일", List.of("정상", "연장")), new ExcelHeader("2일", List.of("합계")));
        excelHelper.export(response, "두 줄", "두 줄 제목", headerList, List.of(
                List.of("A &amp; B", new BigDecimal("8.00"), 1, "x"), Arrays.asList("홍길동", null, 2.5, null)));

        assertThat(response.getContentType()).isEqualTo(FileType.APPLICATION_XLSX);
        try (XSSFWorkbook workbook = read(response)) {
            XSSFSheet sheet = workbook.getSheet("두 줄");
            assertThat(sheet.getRow(0).getCell(0).getStringCellValue()).isEqualTo("두 줄 제목");
            assertThat((Object) sheet.getRow(1)).isNull();

            assertThat(sheet.getRow(2).getCell(0).getStringCellValue()).isEqualTo("이름");
            assertThat(sheet.getRow(2).getCell(1).getStringCellValue()).isEqualTo("1일");
            assertThat(sheet.getRow(2).getCell(3).getStringCellValue()).isEqualTo("2일");
            assertThat(sheet.getRow(3).getCell(1).getStringCellValue()).isEqualTo("정상");
            assertThat(sheet.getRow(3).getCell(2).getStringCellValue()).isEqualTo("연장");
            assertThat(sheet.getRow(3).getCell(3).getStringCellValue()).isEqualTo("합계");
            // 아래 제목이 없으면 두 줄, 여러 개면 그 열 수만큼 병합한다. 하나면 병합하지 않는다
            assertThat(sheet.getMergedRegions()).extracting(CellRangeAddress::formatAsString).containsExactlyInAnyOrder("A3:A4", "B3:C3");

            assertThat(sheet.getRow(4).getCell(0).getStringCellValue()).isEqualTo("A & B");
            assertThat(sheet.getRow(4).getCell(1).getNumericCellValue()).isEqualTo(8.0);
            assertThat(sheet.getRow(4).getCell(2).getNumericCellValue()).isEqualTo(1.0);
            // 값이 없는 칸은 비어 있고, 다음 열이 밀리지 않는다
            assertThat(sheet.getRow(5).getCell(1).getCellType()).isEqualTo(CellType.BLANK);
            assertThat(sheet.getRow(5).getCell(2).getNumericCellValue()).isEqualTo(2.5);
            assertThat(sheet.getLastRowNum()).isEqualTo(5);
        }
    }
}
