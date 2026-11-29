package com.operation.hub;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableCaching       // 스프링 캐시 (@Cacheable)
@EnableScheduling    // 배치 (@Scheduled)
@EnableAsync         // 비동기 실행 (@Async)
public class SiemensOperationHubApplication {

    public static void main(String[] args) {
        SpringApplication.run(SiemensOperationHubApplication.class, args);
    }

}
