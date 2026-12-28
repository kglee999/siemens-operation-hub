package com.operation.hub.config;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.operation.hub.model.search.HrTableCondition;

// XSS 는 화면에 출력할 때 막는다. 요청 값과 JSON 응답은 서버가 바꾸지 않고 원래 글자 그대로 주고받는지 확인
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "BASIC")
@Import(RawInputTest.EchoController.class)
class RawInputTest {

    private static final String TEXT = "<b>D&A</b> \"'·";

    @RestController
    static class EchoController {
        @GetMapping("/test/raw/model")
        Map<String, String> model(HrTableCondition search) {
            return Map.of("text", search.getKorName());
        }

        @PostMapping("/test/raw/multipart")
        Map<String, String> multipart(@RequestParam String title, @RequestParam MultipartFile file) {
            return Map.of("text", title);
        }

        // length: 서버가 받은 글자 수 (바뀐 글자로 길이를 검사하지 않는지)
        @PostMapping("/test/raw/body")
        Map<String, Object> body(@RequestBody Map<String, String> body) {
            return Map.of("text", body.get("text"), "length", body.get("text").length());
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("검색 조건(query)은 원래 글자 그대로")
    void parameter() throws Exception {
        mockMvc.perform(get("/test/raw/model").param("korName", TEXT))
                .andExpect(status().isOk()).andExpect(jsonPath("$.text").value(TEXT));
    }

    @Test
    @DisplayName("파일 업로드 요청의 일반 값은 원래 글자 그대로")
    void multipartValue() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "a.txt", "text/plain", "x".getBytes());
        mockMvc.perform(multipart("/test/raw/multipart").file(file).param("title", TEXT).with(csrf()))
                .andExpect(status().isOk()).andExpect(jsonPath("$.text").value(TEXT));
    }

    @Test
    @DisplayName("JSON 본문과 응답은 원래 글자 그대로. 응답은 HTML 로 해석되지 않는 형식이다")
    void body() throws Exception {
        String json = "{\"text\":\"" + TEXT.replace("\"", "\\\"") + "\"}";
        mockMvc.perform(post("/test/raw/body").with(csrf()).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(jsonPath("$.text").value(TEXT))
                .andExpect(jsonPath("$.length").value(TEXT.length()));
    }
}
