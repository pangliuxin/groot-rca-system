package com.groot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Groot系统配置类
 */
@Configuration
@ConfigurationProperties(prefix = "groot")
public class GrootConfig {

    private ServiceDependencyGraph serviceDependencyGraph = new ServiceDependencyGraph();
    private PageRank pageRank = new PageRank();
    private EventProcessing eventProcessing = new EventProcessing();
    private Rca rca = new Rca();

    // Getters and Setters
    public ServiceDependencyGraph getServiceDependencyGraph() {
        return serviceDependencyGraph;
    }

    public void setServiceDependencyGraph(ServiceDependencyGraph serviceDependencyGraph) {
        this.serviceDependencyGraph = serviceDependencyGraph;
    }

    public PageRank getPageRank() {
        return pageRank;
    }

    public void setPageRank(PageRank pageRank) {
        this.pageRank = pageRank;
    }

    public EventProcessing getEventProcessing() {
        return eventProcessing;
    }

    public void setEventProcessing(EventProcessing eventProcessing) {
        this.eventProcessing = eventProcessing;
    }

    public Rca getRca() {
        return rca;
    }

    public void setRca(Rca rca) {
        this.rca = rca;
    }

    /**
     * 服务依赖图配置
     */
    public static class ServiceDependencyGraph {
        private boolean enableWeightedEdges = true;
        private double defaultWeight = 1.0;
        private int maxDependencyDepth = 5;

        // Getters and Setters
        public boolean isEnableWeightedEdges() {
            return enableWeightedEdges;
        }

        public void setEnableWeightedEdges(boolean enableWeightedEdges) {
            this.enableWeightedEdges = enableWeightedEdges;
        }

        public double getDefaultWeight() {
            return defaultWeight;
        }

        public void setDefaultWeight(double defaultWeight) {
            this.defaultWeight = defaultWeight;
        }

        public int getMaxDependencyDepth() {
            return maxDependencyDepth;
        }

        public void setMaxDependencyDepth(int maxDependencyDepth) {
            this.maxDependencyDepth = maxDependencyDepth;
        }
    }

    /**
     * PageRank算法配置
     */
    public static class PageRank {
        private double dampingFactor = 0.85;
        private double convergenceThreshold = 0.0001;
        private int maxIterations = 100;

        // Getters and Setters
        public double getDampingFactor() {
            return dampingFactor;
        }

        public void setDampingFactor(double dampingFactor) {
            this.dampingFactor = dampingFactor;
        }

        public double getConvergenceThreshold() {
            return convergenceThreshold;
        }

        public void setConvergenceThreshold(double convergenceThreshold) {
            this.convergenceThreshold = convergenceThreshold;
        }

        public int getMaxIterations() {
            return maxIterations;
        }

        public void setMaxIterations(int maxIterations) {
            this.maxIterations = maxIterations;
        }
    }

    /**
     * 事件处理配置
     */
    public static class EventProcessing {
        private int lookbackMinutes = 30;
        private int maxEventsPerService = 1000;
        private boolean enableEventFiltering = true;

        // Getters and Setters
        public int getLookbackMinutes() {
            return lookbackMinutes;
        }

        public void setLookbackMinutes(int lookbackMinutes) {
            this.lookbackMinutes = lookbackMinutes;
        }

        public int getMaxEventsPerService() {
            return maxEventsPerService;
        }

        public void setMaxEventsPerService(int maxEventsPerService) {
            this.maxEventsPerService = maxEventsPerService;
        }

        public boolean isEnableEventFiltering() {
            return enableEventFiltering;
        }

        public void setEnableEventFiltering(boolean enableEventFiltering) {
            this.enableEventFiltering = enableEventFiltering;
        }
    }

    /**
     * 根因分析配置
     */
    public static class Rca {
        private int topKResults = 10;
        private int maxExecutionTimeSeconds = 30;
        private boolean enableHistoricalFrequency = true;
        private boolean enableAccessDistance = true;
        private double confidenceThreshold = 0.5;

        // Getters and Setters
        public int getTopKResults() {
            return topKResults;
        }

        public void setTopKResults(int topKResults) {
            this.topKResults = topKResults;
        }

        public int getMaxExecutionTimeSeconds() {
            return maxExecutionTimeSeconds;
        }

        public void setMaxExecutionTimeSeconds(int maxExecutionTimeSeconds) {
            this.maxExecutionTimeSeconds = maxExecutionTimeSeconds;
        }

        public boolean isEnableHistoricalFrequency() {
            return enableHistoricalFrequency;
        }

        public void setEnableHistoricalFrequency(boolean enableHistoricalFrequency) {
            this.enableHistoricalFrequency = enableHistoricalFrequency;
        }

        public boolean isEnableAccessDistance() {
            return enableAccessDistance;
        }

        public void setEnableAccessDistance(boolean enableAccessDistance) {
            this.enableAccessDistance = enableAccessDistance;
        }

        public double getConfidenceThreshold() {
            return confidenceThreshold;
        }

        public void setConfidenceThreshold(double confidenceThreshold) {
            this.confidenceThreshold = confidenceThreshold;
        }
    }
}