package com.operation.hub.config.xss;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** 실제 애플리케이션 설정(Spring Security, Boot 의 JSON 설정 포함)에서 XSS 입력 필터가 동작하는지 확인 */
@SpringBootTest
@AutoConfigureMockMvc
@Import(XssIntegrationTest.EchoController.class)
class XssIntegrationTest {

    @RestController
    static class EchoController {
        @GetMapping("/test/xss/param")
        String param(@RequestParam String q) {
            return q;
        }

        @PostMapping("/test/xss/body")
        Map<String, Object> body(@RequestBody Map<String, Object> body) {
            return body;
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void formParameterIsEscaped() throws Exception {
        mockMvc.perform(get("/test/xss/param").param("q", "<b>A&B</b>"))
            .andExpect(status().isOk())
            .andExpect(content().string("&lt;b&gt;A&amp;B&lt;/b&gt;"));
    }

    @Test
    void jsonBodyIsEscapedAndResponseIsNotEscapedAgain() throws Exception {
        mockMvc.perform(post("/test/xss/body").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"<b>\",\"count\":3}"))
            .andExpect(status().isOk())
            .andExpect(content().json("{\"name\":\"&lt;b&gt;\",\"count\":3}"));
    }
}
