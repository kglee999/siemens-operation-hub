package com.operation.hub.config.xss;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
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
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.operation.hub.model.search.DispatchHistoryCondition;
import com.operation.hub.model.search.HrTableCondition;
import com.operation.hub.model.search.PmtsCondition;
import com.operation.hub.model.search.RealTimeCondition;

/** 실제 애플리케이션 설정(Spring Security, Boot 의 JSON 설정 포함)에서 XSS 입력 필터가 동작하는지 확인 */
@SpringBootTest
@AutoConfigureMockMvc
// 모든 화면은 로그인이 필요하므로 일반 사용자로 로그인한 상태에서 요청한다
@WithMockUser(roles = "BASIC")
@Import(XssIntegrationTest.EchoController.class)
class XssIntegrationTest {

    @RestController
    static class EchoController {
        @GetMapping("/test/xss/param")
        String param(@RequestParam String q) {
            return q;
        }

        // 검색 조건 객체로 받는 경우 (HR Table 목록과 같은 방식)
        @GetMapping("/test/xss/model")
        String model(HrTableCondition search) {
            return search.getKorName();
        }

        // @XssUnescape 필드(funcLoc, serialNo)와 붙이지 않은 필드(cseName)
        @GetMapping("/test/xss/unescape")
        String unescape(DispatchHistoryCondition search) {
            return search.getFuncLoc() + "|" + search.getSerialNo() + "|" + search.getCseName();
        }

        @GetMapping("/test/xss/unescape-modality")
        String unescapeModality(PmtsCondition pmts, RealTimeCondition realTime) {
            return pmts.getMainModality() + "|" + realTime.getMainModality();
        }

        // 파일 업로드(multipart) 요청의 일반 값
        @PostMapping("/test/xss/multipart")
        String multipart(@RequestParam String title, @RequestParam MultipartFile file) {
            return title + "|" + file.getOriginalFilename();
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
    void xssUnescapeFieldKeepsOriginalText() throws Exception {
        mockMvc.perform(get("/test/xss/unescape").param("funcLoc", "A&B").param("serialNo", "").param("cseName", "A&B"))
            .andExpect(status().isOk())
            .andExpect(content().string("A&B|null|A&amp;B"));
        mockMvc.perform(get("/test/xss/unescape-modality").param("mainModality", "D&A"))
            .andExpect(status().isOk())
            .andExpect(content().string("D&A|D&A"));
    }

    @Test
    void modelAttributeIsEscaped() throws Exception {
        mockMvc.perform(get("/test/xss/model").param("korName", "<script>alert('x')</script>"))
            .andExpect(status().isOk())
            .andExpect(content().string("&lt;script&gt;alert(&#39;x&#39;)&lt;/script&gt;"));
    }

    @Test
    void multipartParameterIsEscaped() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "a.txt", "text/plain", "x".getBytes());
        mockMvc.perform(multipart("/test/xss/multipart").file(file).param("title", "<b>\"A\"</b>").with(csrf()))
            .andExpect(status().isOk())
            .andExpect(content().string("&lt;b&gt;&quot;A&quot;&lt;/b&gt;|a.txt"));
    }

    @Test
    void jsonBodyIsEscapedAndResponseIsNotEscapedAgain() throws Exception {
        mockMvc.perform(post("/test/xss/body").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"<b>\",\"count\":3}"))
            .andExpect(status().isOk())
            .andExpect(content().json("{\"name\":\"&lt;b&gt;\",\"count\":3}"));
    }
}
