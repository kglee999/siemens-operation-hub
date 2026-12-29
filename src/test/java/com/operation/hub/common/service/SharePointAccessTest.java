package com.operation.hub.common.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.FormulaEvaluator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriUtils;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

/**
 * SharePoint 의 엑셀 파일을 자바로 읽을 수 있는지 확인한다 (Microsoft Graph API, 로그인 사용자 없이 앱 계정으로 접근).
 * 순서: 토큰 발급 → 파일 정보 조회 → 임시 다운로드 URL 로 내려받기 → POI 로 첫 번째 시트 읽기.
 *
 * 1) 접속 정보 없이 흐름만 확인 (가짜 서버): ./mvnw test -Dtest=SharePointAccessTest
 * 2) 실제 SharePoint 확인: 아래 환경 변수를 넣고 ./mvnw test -Dtest=SharePointAccessTest -Dsharepoint.test=true
 *    공통      SHAREPOINT_TENANT_ID, SHAREPOINT_CLIENT_ID, SHAREPOINT_CLIENT_SECRET (파일에 적지 않는다)
 *    파일 지정 (둘 중 하나)
 *      - ID:   SHAREPOINT_DRIVE_ID, SHAREPOINT_ITEM_ID
 *      - 경로: SHAREPOINT_HOST (예: xxx.sharepoint.com), SHAREPOINT_SITE_PATH (예: /sites/팀이름),
 *              SHAREPOINT_FILE_PATH (사이트의 기본 문서 라이브러리 아래 경로. 예: 폴더/파일.xlsx)
 *    앱에 특정 파일의 권한만 있으면(Files.SelectedOperations.Selected) 사이트를 조회할 수 없으므로 ID 로 지정한다.
 */
class SharePointAccessTest {

    private static final String LOGIN_URL = "https://login.microsoftonline.com";
    private static final String GRAPH_URL = "https://graph.microsoft.com/v1.0";
    private static final ParameterizedTypeReference<Map<String, Object>> MAP_TYPE = new ParameterizedTypeReference<>() {};
    // 콘솔에 출력할 최대 행 수
    private static final int PRINT_ROWS = 10;

    private final RestClient restClient = createRestClient();

    // 실제 SharePoint 의 파일을 읽는다. 실패하면 Microsoft 가 돌려준 상태 코드와 오류 문구가 테스트 결과에 나온다
    @Test
    @EnabledIfSystemProperty(named = "sharepoint.test", matches = "true")
    void readRealFile() throws Exception {
        String token = findToken(LOGIN_URL, env("SHAREPOINT_TENANT_ID"), env("SHAREPOINT_CLIENT_ID"), env("SHAREPOINT_CLIENT_SECRET"));
        System.out.println("[1] 토큰 발급 성공");

        URI itemUri = findItemUri(token);
        Map<String, Object> item = findItem(itemUri, token);
        System.out.println("[2] 파일 조회 성공: " + item.get("name") + " (" + item.get("size") + " bytes)");
        System.out.println("    item-id: " + item.get("id") + ", 위치: " + item.get("parentReference"));

        byte[] file = download(item);
        System.out.println("[3] 다운로드 성공: " + file.length + " bytes");

        List<List<String>> rowList = readExcel(file);
        System.out.println("[4] 엑셀 읽기 성공: " + rowList.size() + "행");
        rowList.stream().limit(PRINT_ROWS).forEach(row -> System.out.println("    " + row));

        assertThat(rowList).isNotEmpty();
    }

    // 접속 정보 없이 같은 코드를 가짜 서버로 확인한다
    @Test
    void readFakeFile() throws Exception {
        byte[] excel = createExcel();
        List<String> requestList = new ArrayList<>();

        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        String baseUrl = "http://localhost:" + server.getAddress().getPort();
        server.createContext("/", exchange -> {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String authorization = exchange.getRequestHeaders().getFirst("Authorization");
            String uri = exchange.getRequestURI().toString();
            requestList.add(exchange.getRequestMethod() + " " + uri + " | " + authorization + " | " + body);

            if (uri.equals("/tenant/oauth2/v2.0/token")) {
                respond(exchange, "application/json", "{\"access_token\":\"test-token\"}".getBytes(StandardCharsets.UTF_8));
            } else if (uri.equals("/drives/drive-1/items/item-1")) {
                String json = "{\"id\":\"item-1\",\"name\":\"test.xlsx\",\"@microsoft.graph.downloadUrl\":\"" + baseUrl + "/download?tempauth=a%2Bb\"}";
                respond(exchange, "application/json", json.getBytes(StandardCharsets.UTF_8));
            } else {
                respond(exchange, "application/octet-stream", excel);
            }
        });
        server.start();

        try {
            String token = findToken(baseUrl, "tenant", "client", "secret+/=");
            Map<String, Object> item = findItem(itemUri(baseUrl, "drive-1", "item-1"), token);
            byte[] file = download(item);
            List<List<String>> rowList = readExcel(file);

            assertThat(rowList).containsExactly(List.of("사번", "이름"), List.of("2025000", "홍길동"));
        } finally {
            server.stop(0);
        }

        assertThat(requestList).hasSize(3);
        assertThat(requestList.get(0)).startsWith("POST ")
                .contains("grant_type=client_credentials", "client_id=client", "client_secret=secret%2B%2F%3D");
        assertThat(requestList.get(1)).contains("| Bearer test-token |");
        // 다운로드 URL 은 받은 그대로 부르고 토큰을 보내지 않는다
        assertThat(requestList.get(2)).startsWith("GET /download?tempauth=a%2Bb | null |");
    }

    private static RestClient createRestClient() {
        HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
        JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
        requestFactory.setReadTimeout(Duration.ofSeconds(60));
        return RestClient.builder().requestFactory(requestFactory).build();
    }

    // 앱 계정(client credentials)의 토큰
    private String findToken(String loginUrl, String tenantId, String clientId, String clientSecret) {
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", "client_credentials");
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);
        form.add("scope", "https://graph.microsoft.com/.default");

        Map<String, Object> response = restClient.post()
                .uri(loginUrl + "/{tenantId}/oauth2/v2.0/token", tenantId)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .body(MAP_TYPE);
        return (String) response.get("access_token");
    }

    // 환경 변수로 지정한 파일의 Graph 주소. ID 가 있으면 ID, 없으면 사이트를 찾아 경로로 만든다
    private URI findItemUri(String token) {
        String driveId = System.getenv("SHAREPOINT_DRIVE_ID");
        String itemId = System.getenv("SHAREPOINT_ITEM_ID");
        if (driveId != null && itemId != null) return itemUri(GRAPH_URL, driveId, itemId);

        String sitePath = UriUtils.encodePath(env("SHAREPOINT_SITE_PATH"), StandardCharsets.UTF_8);
        URI siteUri = URI.create(GRAPH_URL + "/sites/" + env("SHAREPOINT_HOST") + ":" + sitePath);
        Map<String, Object> site = findItem(siteUri, token);

        String filePath = UriUtils.encodePath(env("SHAREPOINT_FILE_PATH"), StandardCharsets.UTF_8);
        return URI.create(GRAPH_URL + "/sites/" + site.get("id") + "/drive/root:/" + filePath);
    }

    private static URI itemUri(String graphUrl, String driveId, String itemId) {
        return URI.create(graphUrl + "/drives/" + driveId + "/items/" + itemId);
    }

    private Map<String, Object> findItem(URI uri, String token) {
        return restClient.get()
                .uri(uri)
                .headers(headers -> headers.setBearerAuth(token))
                .retrieve()
                .body(MAP_TYPE);
    }

    // 이미 인증된 임시 URL 이라 토큰을 보내지 않는다. 다시 인코딩되지 않게 URI 로 넘긴다
    private byte[] download(Map<String, Object> item) {
        String downloadUrl = (String) item.get("@microsoft.graph.downloadUrl");
        assertThat(downloadUrl).as("다운로드 URL (폴더를 지정하면 없다)").isNotNull();

        return restClient.get()
                .uri(URI.create(downloadUrl))
                .retrieve()
                .body(byte[].class);
    }

    // 첫 번째 시트의 값을 엑셀에 보이는 글자로 읽는다
    private static List<List<String>> readExcel(byte[] file) throws IOException {
        try (Workbook workbook = WorkbookFactory.create(new ByteArrayInputStream(file))) {
            DataFormatter formatter = new DataFormatter();
            FormulaEvaluator evaluator = workbook.getCreationHelper().createFormulaEvaluator();
            Sheet sheet = workbook.getSheetAt(0);

            List<List<String>> rowList = new ArrayList<>();
            for (Row row : sheet) {
                List<String> cellList = new ArrayList<>();
                for (Cell cell : row) {
                    cellList.add(formatter.formatCellValue(cell, evaluator));
                }
                rowList.add(cellList);
            }
            return rowList;
        }
    }

    private static byte[] createExcel() throws IOException {
        try (Workbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("test");
            Row title = sheet.createRow(0);
            title.createCell(0).setCellValue("사번");
            title.createCell(1).setCellValue("이름");
            Row row = sheet.createRow(1);
            row.createCell(0).setCellValue(2025000);
            row.createCell(1).setCellValue("홍길동");
            workbook.write(out);
            return out.toByteArray();
        }
    }

    private static void respond(HttpExchange exchange, String contentType, byte[] body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, body.length);
        exchange.getResponseBody().write(body);
        exchange.close();
    }

    private static String env(String name) {
        String value = System.getenv(name);
        assertThat(value).as("환경 변수 " + name).isNotBlank();
        return value;
    }
}
