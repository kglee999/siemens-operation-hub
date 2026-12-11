package com.operation.hub.util;

import java.nio.charset.StandardCharsets;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.util.UriUtils;
import com.operation.hub.enums.FileType;

/**
 * 파일 다운로드 공통. 컨트롤러는 내려보낼 파일을 정하고 응답은 download 로 만든다.
 *   return fileHelper.download(Constant.PMTS_EXCEL_SAMPLE);           // 클래스패스 파일 (업로드 양식)
 *   return fileHelper.download(resource, "보고서.pdf");                // 다른 Resource (저장된 파일 등), 받는 파일 이름 지정
 * 파일 형식(Content-Type)은 파일 이름의 확장자로 정하고, 한글 / 공백이 든 파일 이름도 그대로 받도록 인코딩한다.
 * 만들어서 바로 쓰는 엑셀(ExcelHelper.export)도 같은 Content-Disposition(attachment) 을 쓴다.
 */
@Component
public class FileHelper {

    // 클래스패스(src/main/resources) 의 파일을 그 파일 이름으로 내려보낸다
    public ResponseEntity<Resource> download(String classPath) {
        Resource file = new ClassPathResource(classPath);
        return download(file, file.getFilename());
    }

    // Resource 를 fileName 으로 내려보낸다. 파일이 없으면 서버 오류 (배포 누락이라 화면 사용자가 고칠 수 없다)
    public ResponseEntity<Resource> download(Resource file, String fileName) {
        if (file == null || !file.exists()) throw new IllegalStateException("다운로드할 파일이 없습니다: " + (file == null ? fileName : file.getDescription()));

        return ResponseEntity.ok()
                .contentType(contentType(fileName))
                .header(HttpHeaders.CONTENT_DISPOSITION, attachment(fileName))
                .body(file);
    }

    // 파일 이름의 확장자로 정한 형식. 엑셀은 FileType 의 값, 그 밖은 Spring 의 확장자 목록, 모르면 octet-stream
    private static MediaType contentType(String fileName) {
        if ("xlsx".equalsIgnoreCase(StringUtils.getFilenameExtension(fileName))) return MediaType.parseMediaType(FileType.APPLICATION_XLSX);
        return MediaTypeFactory.getMediaType(fileName).orElse(MediaType.APPLICATION_OCTET_STREAM);
    }

    // 내려받기 헤더 값. 한글 / 공백이 든 이름도 브라우저마다 그대로 받도록 두 곳 모두 UTF-8 URL 인코딩한 값을 쓴다
    // (attachment; filename="%EC%83%98..."; filename*=UTF-8''%EC%83%98...)
    public static String attachment(String fileName) {
        String encoded = UriUtils.encode(fileName, StandardCharsets.UTF_8);
        return "attachment; filename=\"" + encoded + "\"; filename*=UTF-8''" + encoded;
    }
}
