package com.groot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;
import org.springframework.validation.annotation.Validated;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

/**
 * 根因分析配置类
 * 集中管理所有RCA相关的配置参数
 */
@Configuration
@ConfigurationProperties(prefix = "groot.rca")
@Validated
public class RcaConfiguration {

    /**
     * 默认返回的Top-K结果数量
     */
    @Min(value = 1, message = "Top-K结果数量不能小于1")
    @Max(value = 100, message = "Top-K结果数量不能大于100")
    private int topKResults = 10;

    /**
     * 最大执行时间（秒）
     */
    @Positive(message = "最大执行时间必须为正数")
    private int maxExecutionTimeSeconds = 30;

    /**
     * 是否启用历史频率分析
     */
    @NotNull
    private boolean enableHistoricalFrequency = true;

    /**
     * 是否启用访问距离计算
     */
    @NotNull
    private boolean enableAccessDistance = true;

    /**
     * GrootRank算法配置
     */
    private GrootRankConfig grootRank = new GrootRankConfig();

    /**
     * 事件图构建配置
     */
    private EventGraphConfig eventGraph = new EventGraphConfig();

    /**
     * 缓存配置
     */
    private CacheConfig cache = new CacheConfig();

    /**
     * GrootRank算法配置
     */
    public static class GrootRankConfig {
        /**
         * 阻尼因子
         */
        @Min(value = 0, message = "阻尼因子不能小于0")
        @Max(value = 1, message = "阻尼因子不能大于1")
        private double dampingFactor = 0.85;

        /**
         * 收敛阈值
         */
        @Min(value = 0, message = "收敛阈值不能小于0")
        private double convergenceThreshold = 1e-6;

        /**
         * 最大迭代次数
         */
        @Positive(message = "最大迭代次数必须为正数")
        private int maxIterations = 100;

        /**
         * 历史频率权重
         */
        @Min(value = 0, message = "历史频率权重不能小于0")
        @Max(value = 1, message = "历史频率权重不能大于1")
        private double historicalFrequencyWeight = 0.3;

        /**
         * 访问距离权重
         */
        @Min(value = 0, message = "访问距离权重不能小于0")
        @Max(value = 1, message = "访问距离权重不能大于1")
        private double accessDistanceWeight = 0.2;

        // Getters and Setters
        public double getDampingFactor() { return dampingFactor; }
        public void setDampingFactor(double dampingFactor) { this.dampingFactor = dampingFactor; }
        public double getConvergenceThreshold() { return convergenceThreshold; }
        public void setConvergenceThreshold(double convergenceThreshold) { this.convergenceThreshold = convergenceThreshold; }
        public int getMaxIterations() { return maxIterations; }
        public void setMaxIterations(int maxIterations) { this.maxIterations = maxIterations; }
        public double getHistoricalFrequencyWeight() { return historicalFrequencyWeight; }
        public void setHistoricalFrequencyWeight(double historicalFrequencyWeight) { this.historicalFrequencyWeight = historicalFrequencyWeight; }
        public double getAccessDistanceWeight() { return accessDistanceWeight; }
        public void setAccessDistanceWeight(double accessDistanceWeight) { this.accessDistanceWeight = accessDistanceWeight; }
    }

    /**
     * 事件图构建配置
     */
    public static class EventGraphConfig {
        /**
         * 默认回溯时间（分钟）
         */
        @Positive(message = "回溯时间必须为正数")
        private int defaultLookbackMinutes = 60;

        /**
         * 最大事件数量
         */
        @Positive(message = "最大事件数量必须为正数")
        private int maxEvents = 10000;

        /**
         * 最小置信度阈值
         */
        @Min(value = 0, message = "置信度阈值不能小于0")
        @Max(value = 1, message = "置信度阈值不能大于1")
        private double minConfidenceThreshold = 0.1;

        // Getters and Setters
        public int getDefaultLookbackMinutes() { return defaultLookbackMinutes; }
        public void setDefaultLookbackMinutes(int defaultLookbackMinutes) { this.defaultLookbackMinutes = defaultLookbackMinutes; }
        public int getMaxEvents() { return maxEvents; }
        public void setMaxEvents(int maxEvents) { this.maxEvents = maxEvents; }
        public double getMinConfidenceThreshold() { return minConfidenceThreshold; }
        public void setMinConfidenceThreshold(double minConfidenceThreshold) { this.minConfidenceThreshold = minConfidenceThreshold; }
    }

    /**
     * 缓存配置
     */
    public static class CacheConfig {
        /**
         * 是否启用缓存
         */
        private boolean enabled = true;

        /**
         * 缓存过期时间（分钟）
         */
        @Positive(message = "缓存过期时间必须为正数")
        private int expirationMinutes = 30;

        /**
         * 最大缓存大小
         */
        @Positive(message = "最大缓存大小必须为正数")
        private int maxSize = 1000;

        // Getters and Setters
        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }
        public int getExpirationMinutes() { return expirationMinutes; }
        public void setExpirationMinutes(int expirationMinutes) { this.expirationMinutes = expirationMinutes; }
        public int getMaxSize() { return maxSize; }
        public void setMaxSize(int maxSize) { this.maxSize = maxSize; }
    }

    // Main class getters and setters
    public int getTopKResults() { return topKResults; }
    public void setTopKResults(int topKResults) { this.topKResults = topKResults; }
    public int getMaxExecutionTimeSeconds() { return maxExecutionTimeSeconds; }
    public void setMaxExecutionTimeSeconds(int maxExecutionTimeSeconds) { this.maxExecutionTimeSeconds = maxExecutionTimeSeconds; }
    public boolean isEnableHistoricalFrequency() { return enableHistoricalFrequency; }
    public void setEnableHistoricalFrequency(boolean enableHistoricalFrequency) { this.enableHistoricalFrequency = enableHistoricalFrequency; }
    public boolean isEnableAccessDistance() { return enableAccessDistance; }
    public void setEnableAccessDistance(boolean enableAccessDistance) { this.enableAccessDistance = enableAccessDistance; }
    public GrootRankConfig getGrootRank() { return grootRank; }
    public void setGrootRank(GrootRankConfig grootRank) { this.grootRank = grootRank; }
    public EventGraphConfig getEventGraph() { return eventGraph; }
    public void setEventGraph(EventGraphConfig eventGraph) { this.eventGraph = eventGraph; }
    public CacheConfig getCache() { return cache; }
    public void setCache(CacheConfig cache) { this.cache = cache; }
}