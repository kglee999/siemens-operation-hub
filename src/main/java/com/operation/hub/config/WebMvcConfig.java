package com.operation.hub.config;

import java.util.List;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.operation.hub.config.device.DeviceArgumentResolver;

/** Spring MVC 공통 설정 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /** 컨트롤러 인자: Device (접속 기기 PC / 모바일 / 태블릿) */
    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(new DeviceArgumentResolver());
    }
}
