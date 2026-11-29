package com.operation.hub.config;

import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 스프링 캐시 (@Cacheable / @CacheEvict). 캐시는 SiemensOperationHubApplication 의 @EnableCaching 으로 켠다.
 * 저장소는 스프링 기본(메모리)이라 캐시 이름을 따로 등록하지 않아도 @Cacheable(value = "이름") 만으로 만들어진다.
 * 유지 시간이 없으므로 값이 바뀌면 @CacheEvict 로 비운다 (서버를 다시 띄워도 비워진다).
 */
@Slf4j
@Configuration
@RequiredArgsConstructor
public class CacheConfig {

    private final CacheManager cacheManager;

    // 서버가 뜰 때 캐시를 모두 비운다
    @EventListener(ApplicationReadyEvent.class)
    public void clearCacheOnStartup() {
        cacheManager.getCacheNames().forEach(name -> {
            Cache cache = cacheManager.getCache(name);
            if (cache != null) cache.clear();
            log.info("Cache Cleared: {}", name);
        });
    }
}
