package com.operation.hub.config;

import java.util.List;
import java.util.Locale;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.operation.hub.config.device.DeviceArgumentResolver;

/** Spring MVC 공통 설정 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    // 파일 리소스 경로 지정
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {}

    // 컨트롤러 인자: Device (접속 기기 PC / 모바일 / 태블릿)
    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(new DeviceArgumentResolver());
    }

    // Message Source
    @Bean
    public ReloadableResourceBundleMessageSource messageSource() {
        ReloadableResourceBundleMessageSource messageSource = new ReloadableResourceBundleMessageSource();
        messageSource.setBasenames("classpath:message/messages");
        messageSource.setDefaultEncoding("UTF-8");
        messageSource.setDefaultLocale(Locale.KOREAN);
        messageSource.setCacheSeconds(10); //reload messages every 10 seconds
        return messageSource;
    }
}
