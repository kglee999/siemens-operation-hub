package com.operation.hub.util;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.VerticalAlignment;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.streaming.SXSSFCell;
import org.apache.poi.xssf.streaming.SXSSFRow;
import org.apache.poi.xssf.streaming.SXSSFSheet;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.stereotype.Component;
import org.springframework.util.ReflectionUtils;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriUtils;
import com.operation.hub.annotation.ExcelColumn;
import com.operation.hub.annotation.ExcelExport;
import com.operation.hub.annotation.ExcelRead;
import com.operation.hub.exception.ExcelUploadException;
import com.operation.hub.model.excel.ExcelModel;
import com.operation.hub.config.xss.XssEscaper;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

/**
 * 엑셀 다운로드 (nubebe-influencer 프로젝트의 ExcelHelper) 와 업로드한 엑셀 읽기 (showcle 의 @ExcelRead, 세부 처리는 CS Webtool 의 ExcelHelper.read).
 * 모델의 @ExcelExport(시트 이름, 제목)와 필드의 @ExcelColumn(순서, 열 제목)을 읽어 목록을 .xlsx 로 내려보낸다.
 * 1행: 제목, 3행: 열 제목, 4행부터: 목록. 파일 이름은 "시트이름_yyyyMMddHHmmss.xlsx".
 * <pre>
 *   // 컨트롤러
 *   public void excel(HrTableCondition search, HttpServletResponse response) {
 *       excelHelper.export(response, HrTableExcelDownload.class, hrTableService.findExcelList(search));
 *   }
 * </pre>
 * 원본과 다른 점: 목록이 비어도 제목 줄만 있는 파일을 내려보내도록 모델 클래스를 따로 받는다.
 * 글자 값은 XSS 입력 필터로 바뀌어 저장돼 있으므로 원래 글자로 되돌려 넣는다 (&amp;lt; → &lt;).
 */
@Slf4j
@Component
public class ExcelHelper {

    // 열 너비 (글자 수)
    private static final int COLUMN_WIDTH = 18;

    // 한 번에 업로드할 수 있는 행 수 (CS Webtool 과 같은 값)
    public static final int MAX_READ_ROWS = 2000;

    public <T> void export(HttpServletResponse response, Class<T> type, List<T> list) {
        ExcelExport excel = type.getAnnotation(ExcelExport.class);
        if (excel == null) throw new IllegalArgumentException("@ExcelExport 가 없는 클래스입니다: " + type.getName());
        List<ExcelModel> modelList = getModelList(type);

        int rownum = 0;
        int colnum = 0;

        try (SXSSFWorkbook workbook = new SXSSFWorkbook()) {
            // 임시 파일 생성시 압축해서 생성
            workbook.setCompressTempFiles(true);

            // 시트 생성
            SXSSFSheet sheet = workbook.createSheet(excel.sheetName());
            // 메모리 행 1000개씩 flush 로 처리 ( Out of memory 방지 )
            sheet.setRandomAccessWindowSize(1000);

            // 셀 스타일 생성
            CellStyle titleStyle = titleStyle(workbook);
            CellStyle headerStyle = headerStyle(workbook);
            CellStyle bodyStyle = bodyStyle(workbook);

            // 타이틀 영역
            SXSSFRow row = sheet.createRow(rownum++);
            SXSSFCell cell = row.createCell(colnum, CellType.STRING);
            cell.setCellStyle(titleStyle);
            cell.setCellValue(excel.title());
            rownum++;

            // 헤더 영역
            row = sheet.createRow(rownum++);
            for (ExcelModel model : modelList) {
                sheet.setColumnWidth(colnum, COLUMN_WIDTH * 256);
                cell = row.createCell(colnum++, CellType.STRING);
                cell.setCellStyle(headerStyle);
                cell.setCellValue(model.getTitle());
            }

            // 본문 영역
            for (T t : list) {
                row = sheet.createRow(rownum++);
                colnum = 0;
                for (ExcelModel model : modelList) {
                    cell = row.createCell(colnum++, model.getCellType());
                    cell.setCellStyle(bodyStyle);
                    Object value = getValue(t, model);
                    if (value != null) {
                        if (value instanceof String str) {
                            cell.setCellValue(XssEscaper.unescape(str));
                        } else if (value instanceof Number num && model.getCellType() == CellType.NUMERIC) {
                            cell.setCellValue(num.doubleValue());
                        } else if (value instanceof Date dt) {
                            cell.setCellValue(dt);
                        } else {
                            cell.setCellValue(value.toString());
                        }
                    }
                }
            }

            write(response, workbook, excel.sheetName() + "_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ".xlsx");
        } catch (Exception e) {
            log.error("excel export error", e);
            throw new IllegalStateException(e.getMessage(), e);
        }
    }

    // 만든 엑셀을 내려받는 파일로 응답에 쓴다
    private static void write(HttpServletResponse response, SXSSFWorkbook workbook, String name) throws java.io.IOException {
        // 한글 / 공백이 든 파일 이름도 그대로 받도록 인코딩한다
        String fileName = UriUtils.encode(name, StandardCharsets.UTF_8);

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + fileName + "\"; filename*=UTF-8''" + fileName);
        ServletOutputStream out = response.getOutputStream();
        workbook.write(out);
        out.flush();
    }

    // 업로드한 엑셀을 목록으로 읽는다. @ExcelRead(order = 열 위치) 가 붙은 필드에 그 열의 값을 넣는다.
    // startRow: 데이터가 시작하는 행 (0 부터, 열 제목이 1행에 있으면 1). 첫 번째 시트만 읽는다.
    // - 칸의 값은 엑셀 화면에 보이는 글자 그대로 읽는다 (숫자 1 → "1", 날짜는 칸의 표시 형식, 수식은 계산 결과). 앞뒤 공백은 지운다
    // - 글자 값은 XSS 입력 필터와 같이 HTML 특수문자를 바꿔서 넣는다 (화면 입력으로 저장한 값과 같은 모양이 되도록)
    // - 읽을 칸이 모두 빈 행은 건너뛴다
    // - 파일이 없거나 엑셀이 아니거나, 숫자 칸에 숫자가 아닌 값이 있으면 ExcelUploadException (화면에 보여 줄 문구)
    // 예) List<PmtsExcelUpload> list = excelHelper.read(excelFile, 1, PmtsExcelUpload.class);
    public <T> List<T> read(MultipartFile file, int startRow, Class<T> type) {
        if (file == null || file.isEmpty()) throw new ExcelUploadException("업로드할 엑셀 파일을 선택하세요.");
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        if (!name.endsWith(".xlsx") && !name.endsWith(".xls")) throw new ExcelUploadException("엑셀 파일(.xlsx, .xls)만 업로드할 수 있습니다.");
        if (startRow < 0) throw new IllegalArgumentException("startRow 는 0 이상이어야 합니다: " + startRow);

        List<Field> fields = Arrays.stream(type.getDeclaredFields())
                .filter(field -> field.isAnnotationPresent(ExcelRead.class))
                .sorted(Comparator.comparingInt(field -> field.getAnnotation(ExcelRead.class).order()))
                .toList();
        if (fields.isEmpty()) throw new IllegalArgumentException("@ExcelRead 가 붙은 필드가 없는 클래스입니다: " + type.getName());

        try (InputStream in = file.getInputStream(); Workbook workbook = WorkbookFactory.create(in)) {
            Sheet sheet = workbook.getSheetAt(0);
            if (sheet.getLastRowNum() - startRow + 1 > MAX_READ_ROWS) {
                throw new ExcelUploadException("엑셀은 한 번에 " + MAX_READ_ROWS + "행까지 업로드할 수 있습니다.");
            }

            DataFormatter formatter = new DataFormatter();
            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
            List<T> list = new ArrayList<>();

            for (int i = startRow; i <= sheet.getLastRowNum(); i++) {
                Row row = sheet.getRow(i);
                if (row == null) continue;

                T data = type.getDeclaredConstructor().newInstance();
                boolean hasValue = false;
                for (Field field : fields) {
                    ExcelRead read = field.getAnnotation(ExcelRead.class);
                    String text = cellText(row.getCell(read.order()), formatter, evaluator);
                    if (text.isEmpty()) continue;

                    hasValue = true;
                    ReflectionUtils.makeAccessible(field);
                    field.set(data, convert(text, field.getType(), (i + 1) + "행 " + (read.title().isEmpty() ? field.getName() : read.title())));
                }
                if (hasValue) list.add(data);
            }
            return list;
        } catch (ExcelUploadException e) {
            throw e;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("엑셀 값을 넣을 수 없는 클래스입니다 (기본 생성자 필요): " + type.getName(), e);
        } catch (Exception e) {
            log.error("excel read error", e);
            throw new ExcelUploadException("엑셀 파일을 읽을 수 없습니다. 파일을 확인해 주세요.", e);
        }
    }

    // 칸의 값: 엑셀 화면에 보이는 글자 (수식은 계산한 값). 빈 칸은 ""
    private static String cellText(Cell cell, DataFormatter formatter, FormulaEvaluator evaluator) {
        if (cell == null) return "";
        return formatter.formatCellValue(cell, evaluator).trim();
    }

    // 글자를 필드 타입으로 바꾼다. label: 오류 문구에 쓰는 위치 ("3행 연도")
    private static Object convert(String text, Class<?> fieldType, String label) {
        if (fieldType == String.class) return XssEscaper.escape(text);
        try {
            String number = text.replace(",", "");
            if (fieldType == Integer.class || fieldType == int.class) return Integer.valueOf(number);
            if (fieldType == Long.class || fieldType == long.class) return Long.valueOf(number);
            if (fieldType == Double.class || fieldType == double.class) return Double.valueOf(number);
        } catch (NumberFormatException e) {
            throw new ExcelUploadException(label + ": 숫자가 아닙니다 (" + XssEscaper.escape(text) + ").");
        }
        throw new IllegalArgumentException("@ExcelRead 로 읽을 수 없는 필드 타입입니다: " + fieldType.getName());
    }

    // @ExcelColumn 이 붙은 필드를 order 순서대로 (부모 클래스의 필드는 보지 않는다)
    public List<ExcelModel> getModelList(Class<?> type) {
        Field[] fields = type.getDeclaredFields();
        return Arrays.stream(fields)
                .filter(field -> field.isAnnotationPresent(ExcelColumn.class))
                .map(field -> {
                    ExcelColumn column = field.getAnnotation(ExcelColumn.class);
                    return new ExcelModel(column.order(), column.title(), field.getName(), column.cellType());
                }).sorted(Comparator.comparingInt(ExcelModel::getOrder)).toList();
    }

    // 필드의 getter 로 값을 읽는다
    public <T> Object getValue(T t, ExcelModel model) {
        try {
            Method method = t.getClass().getMethod(model.getMethod());
            return method.invoke(t);
        } catch (Exception e) {
            log.error(e.getMessage());
            return "";
        }
    }

    // 상단 타이틀 스타일
    private CellStyle titleStyle(SXSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        Font font = workbook.createFont();
        font.setColor(IndexedColors.BROWN.getIndex());
        font.setFontHeightInPoints((short) 20);
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    // 헤더 영역 스타일
    private CellStyle headerStyle(SXSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        Font font = workbook.createFont();
        font.setBold(true);
        style.setFont(font);
        return style;
    }

    // 바디 영역 스타일
    private CellStyle bodyStyle(SXSSFWorkbook workbook) {
        CellStyle style = workbook.createCellStyle();
        style.setAlignment(HorizontalAlignment.CENTER);
        style.setVerticalAlignment(VerticalAlignment.CENTER);
        return style;
    }
}
