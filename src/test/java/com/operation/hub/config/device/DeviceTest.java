package com.operation.hub.config.device;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.ServletWebRequest;

class DeviceTest {

    private static final String WINDOWS_CHROME =
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";
    private static final String MAC_SAFARI =
        "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.6 Safari/605.1.15";
    private static final String IPHONE =
        "Mozilla/5.0 (iPhone; CPU iPhone OS 17_6 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.6 Mobile/15E148 Safari/604.1";
    private static final String ANDROID_PHONE =
        "Mozilla/5.0 (Linux; Android 14; SM-S921N) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Mobile Safari/537.36";
    private static final String ANDROID_TABLET =
        "Mozilla/5.0 (Linux; Android 14; SM-X710) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";
    private static final String IPAD =
        "Mozilla/5.0 (iPad; CPU OS 16_7 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/16.6 Mobile/15E148 Safari/604.1";

    @Test
    void pc() {
        assertThat(Device.from(WINDOWS_CHROME)).isEqualTo(Device.PC);
        assertThat(Device.from(MAC_SAFARI)).isEqualTo(Device.PC);
        assertThat(Device.from((String) null)).isEqualTo(Device.PC);
        assertThat(Device.from(" ")).isEqualTo(Device.PC);
    }

    @Test
    void mobile() {
        assertThat(Device.from(IPHONE)).isEqualTo(Device.MOBILE);
        assertThat(Device.from(ANDROID_PHONE)).isEqualTo(Device.MOBILE);
        assertThat(Device.from(ANDROID_PHONE).isMobile()).isTrue();
    }

    @Test
    void tablet() {
        // iPad 의 User-Agent 에도 Mobile 이 있으므로 태블릿을 먼저 판별해야 한다
        assertThat(Device.from(IPAD)).isEqualTo(Device.TABLET);
        assertThat(Device.from(ANDROID_TABLET)).isEqualTo(Device.TABLET);
        assertThat(Device.from(ANDROID_TABLET).isTablet()).isTrue();
    }

    @Test
    void mobileHintHeader() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("User-Agent", WINDOWS_CHROME);
        request.addHeader("Sec-CH-UA-Mobile", "?1");
        assertThat(Device.from(request)).isEqualTo(Device.MOBILE);
    }

    @Test
    void argumentResolver() throws Exception {
        DeviceArgumentResolver resolver = new DeviceArgumentResolver();
        MethodParameter parameter = new MethodParameter(DeviceTest.class.getDeclaredMethod("handler", Device.class, String.class), 0);
        MethodParameter other = new MethodParameter(DeviceTest.class.getDeclaredMethod("handler", Device.class, String.class), 1);
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("User-Agent", IPHONE);

        assertThat(resolver.supportsParameter(parameter)).isTrue();
        assertThat(resolver.supportsParameter(other)).isFalse();
        assertThat(resolver.resolveArgument(parameter, null, new ServletWebRequest(request), null)).isEqualTo(Device.MOBILE);
    }

    @SuppressWarnings("unused")
    private void handler(Device device, String name) {
    }
}
