package com.operation.hub.config.xss;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import tools.jackson.databind.json.JsonMapper;

class XssTest {

    private static final String ATTACK = "<script>alert('x')</script> A&B \"q\"";
    private static final String ESCAPED = "&lt;script&gt;alert(&#39;x&#39;)&lt;/script&gt; A&amp;B &quot;q&quot;";

    @RestController
    static class EchoController {
        record Body(String name, int count, List<String> tags) {
        }

        @GetMapping("/echo")
        String param(@RequestParam String q) {
            return q;
        }

        @PostMapping("/echo/body")
        String body(@RequestBody Body body) {
            return body.name() + "|" + body.count() + "|" + body.tags().get(0);
        }

        @PostMapping("/echo/map")
        String map(@RequestBody Map<String, Object> body) {
            return String.valueOf(body.get("name")) + "|" + ((List<?>) body.get("tags")).get(0);
        }
    }

    private MockMvc mockMvc(String... excludePaths) {
        XssConfig config = new XssConfig(JsonMapper.builder().build());
        return MockMvcBuilders.standaloneSetup(new EchoController())
            .addFilters(new XssEscapeFilter(List.of(excludePaths)))
            .setMessageConverters(new org.springframework.http.converter.StringHttpMessageConverter(java.nio.charset.StandardCharsets.UTF_8),
                jsonConverter(config))
            .build();
    }

    /** XssConfig 가 등록하는 JSON 변환기를 꺼낸다 */
    private static org.springframework.http.converter.HttpMessageConverter<?> jsonConverter(XssConfig config) {
        var builder = org.springframework.http.converter.HttpMessageConverters.forServer();
        config.configureMessageConverters(builder);
        for (var converter : builder.build()) {
            if (converter instanceof org.springframework.http.converter.json.JacksonJsonHttpMessageConverter) {
                return converter;
            }
        }
        throw new IllegalStateException("JSON converter not registered");
    }

    @Test
    void escapeAndUnescape() {
        assertThat(XssEscaper.escape(ATTACK)).isEqualTo(ESCAPED);
        assertThat(XssEscaper.unescape(ESCAPED)).isEqualTo(ATTACK);
        assertThat(XssEscaper.escape("홍길동 123")).isEqualTo("홍길동 123");
        assertThat(XssEscaper.escape(null)).isNull();
        assertThat(XssEscaper.unescape("&amp;lt;")).isEqualTo("&lt;");   // 한 번만 되돌린다
        assertThat(XssEscaper.unescape(null)).isNull();

        // lucy(XssPreventer)와 같이 HTML4 에 이름이 있는 글자도 바꾼다. 한글은 그대로
        assertThat(XssEscaper.escape("서울·부산 © 3×4 café")).isEqualTo("서울&middot;부산 &copy; 3&times;4 caf&eacute;");
        assertThat(XssEscaper.unescape("서울&middot;부산 &copy; 3&times;4 caf&eacute;")).isEqualTo("서울·부산 © 3×4 café");
    }

    static class Parent {
        String name = ESCAPED;
    }

    static class Child extends Parent {
        static final String FIXED = ESCAPED;
        private String memo = "A &amp; B";
        private String empty;
        private int count = 3;
    }

    @Test
    void unescapeAllFields() {
        Child one = XssEscaper.unescapeAll(new Child());
        assertThat(one.name).isEqualTo(ATTACK);          // 상속받은 필드
        assertThat(one.memo).isEqualTo("A & B");
        assertThat(one.empty).isNull();
        assertThat(one.count).isEqualTo(3);
        assertThat(Child.FIXED).isEqualTo(ESCAPED);       // static 은 건드리지 않는다

        java.util.List<Child> list = XssEscaper.unescapeAll(java.util.List.of(new Child(), new Child()));
        assertThat(list).allSatisfy(c -> assertThat(c.memo).isEqualTo("A & B"));
        assertThat(XssEscaper.unescapeAll((Child) null)).isNull();
        assertThat(XssEscaper.unescapeAll("&lt;")).isEqualTo("&lt;");   // VO 가 아닌 값은 그대로
    }

    @Test
    void requestWrapper() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addParameter("name", ATTACK);
        request.addParameter("ids", "1", "<2>");
        XssRequestWrapper wrapper = new XssRequestWrapper(request);

        assertThat(wrapper.getParameter("name")).isEqualTo(ESCAPED);
        assertThat(wrapper.getParameter("none")).isNull();
        assertThat(wrapper.getParameterValues("ids")).containsExactly("1", "&lt;2&gt;");
        assertThat(wrapper.getParameterMap().get("ids")).containsExactly("1", "&lt;2&gt;");
    }

    @Test
    void formParameter() throws Exception {
        mockMvc().perform(get("/echo").param("q", ATTACK))
            .andExpect(status().isOk()).andExpect(content().string(ESCAPED));
    }

    @Test
    void excludedPath() throws Exception {
        mockMvc("/echo/**", "/echo").perform(get("/echo").param("q", ATTACK))
            .andExpect(status().isOk()).andExpect(content().string(ATTACK));
    }

    @Test
    void jsonBody() throws Exception {
        String json = JsonMapper.builder().build().writeValueAsString(Map.of("name", ATTACK, "count", 3, "tags", List.of("<b>")));

        mockMvc().perform(post("/echo/body").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isOk()).andExpect(content().string(ESCAPED + "|3|&lt;b&gt;"));
        mockMvc().perform(post("/echo/map").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isOk()).andExpect(content().string(ESCAPED + "|&lt;b&gt;"));
    }

    // 제외한 주소는 JSON 본문도 바꾸지 않는다 (외부 시스템이 보내는 원본 데이터: /api/snowflake/**)
    @Test
    void excludedJsonBody() throws Exception {
        String json = JsonMapper.builder().build().writeValueAsString(Map.of("name", ATTACK, "count", 3, "tags", List.of("D&A")));

        mockMvc("/echo/body").perform(post("/echo/body").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isOk()).andExpect(content().string(ATTACK + "|3|D&A"));
        // 제외하지 않은 주소는 그대로 바꾼다
        mockMvc("/echo/body").perform(post("/echo/map").contentType(MediaType.APPLICATION_JSON).content(json))
            .andExpect(status().isOk()).andExpect(content().string(ESCAPED + "|D&amp;A"));
    }
}
