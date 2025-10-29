package com.groot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.concurrent.ConcurrentMapCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;

/**
 * 缓存配置
 * 提供事件图和RCA结果的缓存支持
 */
@Configuration
@EnableCaching
@ConfigurationProperties(prefix = "groot.cache")
@Validated
public class CacheConfig {

    /**
     * 是否启用缓存
     */
    @NotNull
    private Boolean enableCache = true;

    /**
     * 事件图缓存TTL（分钟）
     */
    @Min(1)
    private Integer eventGraphCacheTtlMinutes = 30;

    /**
     * RCA结果缓存TTL（分钟）
     */
    @Min(1)
    private Integer rcaResultCacheTtlMinutes = 15;

    /**
     * 最大缓存大小
     */
    @Min(100)
    private Integer maxCacheSize = 1000;

    /**
     * 缓存管理器
     */
    @Bean
    public CacheManager cacheManager() {
        ConcurrentMapCacheManager cacheManager = new ConcurrentMapCacheManager();
        
        // 设置缓存名称
        cacheManager.setCacheNames(java.util.Arrays.asList(
            "eventGraphCache",
            "rcaResultCache",
            "serviceTopologyCache",
            "eventTypeCache"
        ));
        
        // 允许空值缓存
        cacheManager.setAllowNullValues(false);
        
        return cacheManager;
    }

    // Getters and Setters
    public Boolean getEnableCache() {
        return enableCache;
    }

    public void setEnableCache(Boolean enableCache) {
        this.enableCache = enableCache;
    }

    public Integer getEventGraphCacheTtlMinutes() {
        return eventGraphCacheTtlMinutes;
    }

    public void setEventGraphCacheTtlMinutes(Integer eventGraphCacheTtlMinutes) {
        this.eventGraphCacheTtlMinutes = eventGraphCacheTtlMinutes;
    }

    public Integer getRcaResultCacheTtlMinutes() {
        return rcaResultCacheTtlMinutes;
    }

    public void setRcaResultCacheTtlMinutes(Integer rcaResultCacheTtlMinutes) {
        this.rcaResultCacheTtlMinutes = rcaResultCacheTtlMinutes;
    }

    public Integer getMaxCacheSize() {
        return maxCacheSize;
    }

    public void setMaxCacheSize(Integer maxCacheSize) {
        this.maxCacheSize = maxCacheSize;
    }
}