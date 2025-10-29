package com.groot.service;

import com.groot.algorithm.EventGraphBuilder;
import com.groot.algorithm.GrootRankAlgorithm;
import com.groot.model.*;
import com.groot.repository.RcaSessionRepository;
import com.groot.repository.RcaResultRepository;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 根因分析服务
 * 实现完整的Groot根因分析流程
 * 
 * 主要功能:
 * 1. 协调事件图构建
 * 2. 执行GrootRank算法
 * 3. 生成排序结果
 * 4. 管理分析会话
 */
@Service
@Transactional
public class RootCauseAnalysisService {

    private static final Logger logger = LoggerFactory.getLogger(RootCauseAnalysisService.class);

    @Autowired
    private EventGraphBuilder eventGraphBuilder;

    @Autowired
    private GrootRankAlgorithm grootRankAlgorithm;

    @Autowired
    private RcaSessionRepository rcaSessionRepository;

    @Autowired
    private RcaResultRepository rcaResultRepository;

    @Autowired
    private RootCauseStatisticsService statisticsService;

    @Value("${groot.rca.top-k-results:10}")
    private int topKResults;

    @Value("${groot.rca.max-execution-time-seconds:30}")
    private int maxExecutionTimeSeconds;

    @Value("${groot.rca.enable-historical-frequency:true}")
    private boolean enableHistoricalFrequency;

    @Value("${groot.rca.enable-access-distance:true}")
    private boolean enableAccessDistance;

    /**
     * 根因分析请求
     */
    public static class RcaRequest {
        private Set<String> initialAlertServices;
        private LocalDateTime triggerTime;
        private String createdBy;
        private Map<String, Object> additionalContext;

        public RcaRequest(Set<String> initialAlertServices, LocalDateTime triggerTime) {
            this.initialAlertServices = initialAlertServices;
            this.triggerTime = triggerTime;
        }

        // Getters and Setters
        public Set<String> getInitialAlertServices() { return initialAlertServices; }
        public void setInitialAlertServices(Set<String> initialAlertServices) { this.initialAlertServices = initialAlertServices; }
        public LocalDateTime getTriggerTime() { return triggerTime; }
        public void setTriggerTime(LocalDateTime triggerTime) { this.triggerTime = triggerTime; }
        public String getCreatedBy() { return createdBy; }
        public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
        public Map<String, Object> getAdditionalContext() { return additionalContext; }
        public void setAdditionalContext(Map<String, Object> additionalContext) { this.additionalContext = additionalContext; }
    }

    /**
     * 根因分析响应
     */
    public static class RcaResponse {
        private String sessionId;
        private RcaSession.SessionStatus status;
        private List<RcaResult> results;
        private Long executionTimeMs;
        private String errorMessage;
        private Map<String, Object> metadata;

        public RcaResponse(String sessionId) {
            this.sessionId = sessionId;
            this.metadata = new HashMap<>();
        }

        // Getters and Setters
        public String getSessionId() { return sessionId; }
        public void setSessionId(String sessionId) { this.sessionId = sessionId; }
        public RcaSession.SessionStatus getStatus() { return status; }
        public void setStatus(RcaSession.SessionStatus status) { this.status = status; }
        public List<RcaResult> getResults() { return results; }
        public void setResults(List<RcaResult> results) { this.results = results; }
        public Long getExecutionTimeMs() { return executionTimeMs; }
        public void setExecutionTimeMs(Long executionTimeMs) { this.executionTimeMs = executionTimeMs; }
        public String getErrorMessage() { return errorMessage; }
        public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
        public Map<String, Object> getMetadata() { return metadata; }
        public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
    }

    /**
     * 执行根因分析
     * 
     * @param request 分析请求
     * @return 分析响应
     */
    public RcaResponse performRootCauseAnalysis(RcaRequest request) {
        String sessionId = generateSessionId();
        RcaResponse response = new RcaResponse(sessionId);
        
        logger.info("开始根因分析，会话ID: {}, 初始告警服务: {}", sessionId, request.getInitialAlertServices());

        // 创建分析会话
        RcaSession session = createRcaSession(sessionId, request);
        
        try {
            session.markStarted();
            rcaSessionRepository.save(session);

            // 1. 构建事件图
            EventGraphBuilder.EventGraphResult eventGraphResult = eventGraphBuilder.buildEventGraph(
                request.getInitialAlertServices(), request.getTriggerTime());

            // 更新会话统计信息
            session.setTotalEventsCount(eventGraphResult.getEvents().size());
            session.setTotalServicesCount(eventGraphResult.getInvolvedServices().size());

            // 2. 执行GrootRank算法
            Set<Event> initialAlertEvents = findInitialAlertEvents(
                eventGraphResult.getEvents(), request.getInitialAlertServices());

            Map<Event, BigDecimal> grootRankScores = grootRankAlgorithm.calculateGrootRank(
                eventGraphResult.getEvents(), 
                eventGraphResult.getCausalityLinks(),
                initialAlertEvents);

            // 3. 计算访问距离（如果启用）
            Map<Event, Integer> accessDistances = new HashMap<>();
            if (enableAccessDistance) {
                accessDistances = grootRankAlgorithm.calculateAccessDistances(
                    eventGraphResult.getEvents(),
                    eventGraphResult.getServiceDependencyGraph(),
                    request.getInitialAlertServices());
            }

            // 4. 获取历史频率（如果启用）
            Map<Event, BigDecimal> historicalFrequencies = new HashMap<>();
            if (enableHistoricalFrequency) {
                historicalFrequencies = statisticsService.getHistoricalFrequencies(
                    eventGraphResult.getEvents(), generateTriggerCondition(request));
            }

            // 5. 最终排序
            List<Event> rankedEvents = grootRankAlgorithm.rankEvents(
                grootRankScores, accessDistances, historicalFrequencies);

            // 6. 生成结果
            List<RcaResult> results = generateRcaResults(
                sessionId, rankedEvents, grootRankScores, accessDistances, historicalFrequencies);

            // 保存结果
            rcaResultRepository.saveAll(results);

            // 标记会话完成
            session.markCompleted();
            rcaSessionRepository.save(session);

            // 构建响应
            response.setStatus(RcaSession.SessionStatus.COMPLETED);
            response.setResults(results.stream().limit(topKResults).collect(Collectors.toList()));
            response.setExecutionTimeMs(session.getExecutionTimeMs());
            
            // 添加元数据
            response.getMetadata().put("totalEvents", eventGraphResult.getEvents().size());
            response.getMetadata().put("totalServices", eventGraphResult.getInvolvedServices().size());
            response.getMetadata().put("causalityLinks", eventGraphResult.getCausalityLinks().size());
            response.getMetadata().put("involvedServices", eventGraphResult.getInvolvedServices());

            logger.info("根因分析完成，会话ID: {}, 执行时间: {}ms, 结果数量: {}", 
                       sessionId, session.getExecutionTimeMs(), results.size());

        } catch (Exception e) {
            logger.error("根因分析失败，会话ID: {}", sessionId, e);
            
            session.markFailed();
            rcaSessionRepository.save(session);
            
            response.setStatus(RcaSession.SessionStatus.FAILED);
            response.setErrorMessage(e.getMessage());
            response.setExecutionTimeMs(session.getExecutionTimeMs());
        }

        return response;
    }

    /**
     * 获取分析会话
     */
    public Optional<RcaSession> getRcaSession(String sessionId) {
        return rcaSessionRepository.findBySessionId(sessionId);
    }

    /**
     * 获取分析结果
     */
    public List<RcaResult> getRcaResults(String sessionId) {
        return rcaResultRepository.findBySessionIdOrderByRankPosition(sessionId);
    }

    /**
     * 获取Top-K结果
     */
    public List<RcaResult> getTopKResults(String sessionId, int k) {
        return rcaResultRepository.findTopKBySessionIdOrderByRankPositionAsc(sessionId, PageRequest.of(0, k));
    }

    /**
     * 创建分析会话
     */
    private RcaSession createRcaSession(String sessionId, RcaRequest request) {
        RcaSession session = new RcaSession();
        session.setSessionId(sessionId);
        session.setInitialAlertServices(convertSetToJson(request.getInitialAlertServices()));
        session.setTriggerTime(request.getTriggerTime());
        session.setCreatedBy(request.getCreatedBy());
        return session;
    }

    /**
     * 生成会话ID
     */
    private String generateSessionId() {
        return "RCA-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    /**
     * 查找初始告警事件
     */
    private Set<Event> findInitialAlertEvents(List<Event> allEvents, Set<String> initialAlertServices) {
        return allEvents.stream()
                .filter(event -> initialAlertServices.contains(event.getService().getServiceName()))
                .collect(Collectors.toSet());
    }

    /**
     * 生成RCA结果
     */
    private List<RcaResult> generateRcaResults(String sessionId, List<Event> rankedEvents,
                                              Map<Event, BigDecimal> grootRankScores,
                                              Map<Event, Integer> accessDistances,
                                              Map<Event, BigDecimal> historicalFrequencies) {
        List<RcaResult> results = new ArrayList<>();
        
        for (int i = 0; i < rankedEvents.size(); i++) {
            Event event = rankedEvents.get(i);
            
            RcaResult result = new RcaResult();
            result.setSessionId(sessionId);
            result.setEvent(event);
            result.setRankPosition(i + 1);
            result.setGrootRankScore(grootRankScores.get(event));
            result.setAccessDistance(accessDistances.get(event));
            result.setHistoricalFrequency(historicalFrequencies.get(event));
            
            // 计算最终分数（可以根据需要调整权重）
            BigDecimal finalScore = calculateFinalScore(
                grootRankScores.get(event),
                accessDistances.get(event),
                historicalFrequencies.get(event));
            result.setFinalScore(finalScore);
            
            // 生成解释
            result.setExplanation(generateExplanation(event, result));
            
            results.add(result);
        }
        
        return results;
    }

    /**
     * 计算最终分数
     */
    private BigDecimal calculateFinalScore(BigDecimal grootRankScore, Integer accessDistance, BigDecimal historicalFrequency) {
        BigDecimal score = grootRankScore;
        
        // 访问距离惩罚（距离越远，分数越低）
        if (accessDistance != null && accessDistance > 0) {
            BigDecimal distancePenalty = BigDecimal.valueOf(1.0 / (1.0 + accessDistance * 0.1));
            score = score.multiply(distancePenalty);
        }
        
        // 历史频率加权
        if (historicalFrequency != null && historicalFrequency.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal frequencyBoost = BigDecimal.ONE.add(historicalFrequency.multiply(BigDecimal.valueOf(0.2)));
            score = score.multiply(frequencyBoost);
        }
        
        return score.setScale(8, BigDecimal.ROUND_HALF_UP);
    }

    /**
     * 生成解释
     */
    private String generateExplanation(Event event, RcaResult result) {
        StringBuilder explanation = new StringBuilder();
        
        explanation.append("事件 '").append(event.getEventType().getName())
                  .append("' 在服务 '").append(event.getService().getServiceName())
                  .append("' 中发生，");
        
        explanation.append("GrootRank分数: ").append(result.getGrootRankScore()).append("，");
        
        if (result.getAccessDistance() != null) {
            explanation.append("访问距离: ").append(result.getAccessDistance()).append("，");
        }
        
        if (result.getHistoricalFrequency() != null) {
            explanation.append("历史频率: ").append(result.getHistoricalFrequency()).append("，");
        }
        
        explanation.append("最终分数: ").append(result.getFinalScore());
        
        // 添加事件属性信息
        Map<String, String> properties = event.getPropertyMap();
        if (!properties.isEmpty()) {
            explanation.append("。事件属性: ");
            properties.forEach((key, value) -> 
                explanation.append(key).append("=").append(value).append(" "));
        }
        
        return explanation.toString();
    }

    /**
     * 生成触发条件
     */
    private String generateTriggerCondition(RcaRequest request) {
        // 简化的触发条件生成，可以根据需要扩展
        return String.join(",", request.getInitialAlertServices());
    }

    /**
     * 将Set转换为JSON字符串
     */
    private String convertSetToJson(Set<String> set) {
        if (set == null || set.isEmpty()) {
            return "[]";
        }
        return "[\"" + String.join("\",\"", set) + "\"]";
    }

    /**
     * 异步执行根因分析
     */
    public String performRootCauseAnalysisAsync(RcaRequest request) {
        String sessionId = generateSessionId();
        
        // 在实际实现中，这里应该使用@Async注解或消息队列
        // 这里简化为同步调用
        new Thread(() -> {
            try {
                performRootCauseAnalysis(request);
            } catch (Exception e) {
                logger.error("异步根因分析失败，会话ID: {}", sessionId, e);
            }
        }).start();
        
        return sessionId;
    }
}