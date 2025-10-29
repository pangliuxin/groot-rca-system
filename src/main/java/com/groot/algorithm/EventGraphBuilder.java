package com.groot.algorithm;

import com.groot.model.*;
import com.groot.service.ServiceDependencyService;
import com.groot.service.EventService;
import com.groot.service.CausalityRuleService;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultDirectedWeightedGraph;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 事件图构建器
 * 基于论文中的事件图构建方法，实现服务依赖图构建和事件因果图构建
 * 
 * 主要功能:
 * 1. 构建服务依赖子图
 * 2. 收集相关事件
 * 3. 应用因果规则构建事件因果链接
 * 4. 支持动态规则和条件规则
 */
@Component
public class EventGraphBuilder {

    private static final Logger logger = LoggerFactory.getLogger(EventGraphBuilder.class);

    @Autowired
    private ServiceDependencyService serviceDependencyService;

    @Autowired
    private EventService eventService;

    @Autowired
    private CausalityRuleService causalityRuleService;

    @Value("${groot.dependency-graph.radius:2}")
    private int dependencyGraphRadius;

    @Value("${groot.event.default-lookback-minutes:60}")
    private int defaultLookbackMinutes;

    /**
     * 事件图构建结果
     */
    public static class EventGraphResult {
        private final Graph<String, DefaultWeightedEdge> serviceDependencyGraph;
        private final List<Event> events;
        private final List<EventCausalityLink> causalityLinks;
        private final Set<String> involvedServices;

        public EventGraphResult(Graph<String, DefaultWeightedEdge> serviceDependencyGraph,
                               List<Event> events,
                               List<EventCausalityLink> causalityLinks,
                               Set<String> involvedServices) {
            this.serviceDependencyGraph = serviceDependencyGraph;
            this.events = events;
            this.causalityLinks = causalityLinks;
            this.involvedServices = involvedServices;
        }

        // Getters
        public Graph<String, DefaultWeightedEdge> getServiceDependencyGraph() { return serviceDependencyGraph; }
        public List<Event> getEvents() { return events; }
        public List<EventCausalityLink> getCausalityLinks() { return causalityLinks; }
        public Set<String> getInvolvedServices() { return involvedServices; }
    }

    /**
     * 构建完整的事件图
     * 
     * @param initialAlertServices 初始告警服务列表
     * @param triggerTime 触发时间
     * @return 事件图构建结果
     */
    public EventGraphResult buildEventGraph(Set<String> initialAlertServices, LocalDateTime triggerTime) {
        logger.info("开始构建事件图，初始告警服务: {}, 触发时间: {}", initialAlertServices, triggerTime);

        // 1. 构建服务依赖子图
        Graph<String, DefaultWeightedEdge> serviceDependencyGraph = buildServiceDependencySubgraph(initialAlertServices);
        Set<String> involvedServices = serviceDependencyGraph.vertexSet();
        
        logger.info("服务依赖子图构建完成，涉及服务数量: {}", involvedServices.size());

        // 2. 收集相关事件
        List<Event> events = collectRelevantEvents(involvedServices, triggerTime);
        logger.info("收集到相关事件数量: {}", events.size());

        // 3. 构建事件因果链接
        List<EventCausalityLink> causalityLinks = buildEventCausalityLinks(events, serviceDependencyGraph);
        logger.info("构建事件因果链接数量: {}", causalityLinks.size());

        return new EventGraphResult(serviceDependencyGraph, events, causalityLinks, involvedServices);
    }

    /**
     * 构建服务依赖子图
     * 基于初始告警服务，在指定半径范围内构建子图
     */
    private Graph<String, DefaultWeightedEdge> buildServiceDependencySubgraph(Set<String> initialAlertServices) {
        Graph<String, DefaultWeightedEdge> subgraph = new DefaultDirectedWeightedGraph<>(DefaultWeightedEdge.class);
        Set<String> visitedServices = new HashSet<>();
        Queue<String> serviceQueue = new LinkedList<>();
        Map<String, Integer> serviceDistances = new HashMap<>();

        // 初始化
        for (String service : initialAlertServices) {
            subgraph.addVertex(service);
            serviceQueue.offer(service);
            serviceDistances.put(service, 0);
            visitedServices.add(service);
        }

        // BFS遍历构建子图
        while (!serviceQueue.isEmpty()) {
            String currentService = serviceQueue.poll();
            int currentDistance = serviceDistances.get(currentService);

            if (currentDistance >= dependencyGraphRadius) {
                continue;
            }

            // 获取上游和下游服务
            List<ServiceDependency> upstreamDeps = serviceDependencyService.getUpstreamDependencies(currentService);
            List<ServiceDependency> downstreamDeps = serviceDependencyService.getDownstreamDependencies(currentService);

            // 处理上游依赖
            for (ServiceDependency dep : upstreamDeps) {
                String upstreamService = dep.getSourceService().getServiceName();
                addServiceToSubgraph(subgraph, upstreamService, currentService, dep, 
                                   visitedServices, serviceQueue, serviceDistances, currentDistance + 1);
            }

            // 处理下游依赖
            for (ServiceDependency dep : downstreamDeps) {
                String downstreamService = dep.getTargetService().getServiceName();
                addServiceToSubgraph(subgraph, currentService, downstreamService, dep,
                                   visitedServices, serviceQueue, serviceDistances, currentDistance + 1);
            }
        }

        return subgraph;
    }

    /**
     * 添加服务到子图
     */
    private void addServiceToSubgraph(Graph<String, DefaultWeightedEdge> subgraph,
                                     String sourceService, String targetService,
                                     ServiceDependency dependency,
                                     Set<String> visitedServices,
                                     Queue<String> serviceQueue,
                                     Map<String, Integer> serviceDistances,
                                     int distance) {
        // 添加节点
        subgraph.addVertex(sourceService);
        subgraph.addVertex(targetService);

        // 添加边
        DefaultWeightedEdge edge = subgraph.addEdge(sourceService, targetService);
        if (edge != null) {
            subgraph.setEdgeWeight(edge, dependency.getWeight().doubleValue());
        }

        // 添加到队列进行进一步遍历
        if (!visitedServices.contains(targetService) && distance <= dependencyGraphRadius) {
            visitedServices.add(targetService);
            serviceQueue.offer(targetService);
            serviceDistances.put(targetService, distance);
        }
    }

    /**
     * 收集相关事件
     * 基于涉及的服务和时间范围收集事件
     */
    private List<Event> collectRelevantEvents(Set<String> involvedServices, LocalDateTime triggerTime) {
        List<Event> allEvents = new ArrayList<>();

        for (String serviceName : involvedServices) {
            // 获取服务的所有活跃事件类型
            List<EventType> eventTypes = eventService.getActiveEventTypes();
            
            for (EventType eventType : eventTypes) {
                int lookbackMinutes = eventType.getLookbackPeriodMinutes() != null ? 
                                    eventType.getLookbackPeriodMinutes() : defaultLookbackMinutes;
                
                LocalDateTime startTime = triggerTime.minusMinutes(lookbackMinutes);
                
                // 获取指定时间范围内的事件
                List<Event> serviceEvents = eventService.getEventsByServiceAndTypeAndTimeRange(
                    serviceName, eventType.getName(), startTime, triggerTime);
                
                allEvents.addAll(serviceEvents);
            }
        }

        logger.debug("从{}个服务收集到{}个事件", involvedServices.size(), allEvents.size());
        return allEvents;
    }

    /**
     * 构建事件因果链接
     * 应用因果规则构建事件之间的因果关系
     */
    private List<EventCausalityLink> buildEventCausalityLinks(List<Event> events, 
                                                             Graph<String, DefaultWeightedEdge> serviceDependencyGraph) {
        List<EventCausalityLink> causalityLinks = new ArrayList<>();
        List<CausalityRule> allRules = causalityRuleService.getActiveRules();

        // 按优先级排序规则
        allRules.sort(Comparator.comparing(CausalityRule::getPriority).reversed());

        // 首先应用动态规则
        List<CausalityRule> dynamicRules = allRules.stream()
                .filter(CausalityRule::isDynamicRule)
                .collect(Collectors.toList());
        
        Map<String, Event> dynamicEvents = new HashMap<>();
        applyDynamicRules(events, dynamicRules, dynamicEvents, causalityLinks);

        // 将动态创建的事件添加到事件列表
        List<Event> allEvents = new ArrayList<>(events);
        allEvents.addAll(dynamicEvents.values());

        // 应用静态规则（包括条件规则）
        List<CausalityRule> staticRules = allRules.stream()
                .filter(rule -> !rule.isDynamicRule())
                .collect(Collectors.toList());
        
        applyStaticRules(allEvents, staticRules, serviceDependencyGraph, causalityLinks);

        return causalityLinks;
    }

    /**
     * 应用动态规则
     * 动态创建服务和事件
     */
    private void applyDynamicRules(List<Event> events, List<CausalityRule> dynamicRules,
                                  Map<String, Event> dynamicEvents, List<EventCausalityLink> causalityLinks) {
        for (Event sourceEvent : events) {
            for (CausalityRule rule : dynamicRules) {
                if (rule.getSourceEventType().equals(sourceEvent.getEventType())) {
                    // 检查条件（如果有）
                    if (rule.isConditionalRule() && !evaluateCondition(rule, sourceEvent, null)) {
                        continue;
                    }

                    // 创建动态事件
                    String dynamicServiceName = rule.getSpecificServiceName();
                    String dynamicEventKey = dynamicServiceName + ":" + rule.getTargetEventType().getName();
                    
                    Event dynamicEvent = dynamicEvents.get(dynamicEventKey);
                    if (dynamicEvent == null) {
                        // 创建虚拟服务
                        Service dynamicService = new Service(dynamicServiceName);
                        
                        // 创建动态事件
                        dynamicEvent = new Event(dynamicService, rule.getTargetEventType(), sourceEvent.getStartTime());
                        dynamicEvent.setSeverity(Event.EventSeverity.HIGH);
                        dynamicEvents.put(dynamicEventKey, dynamicEvent);
                        
                        logger.debug("创建动态事件: {} 在服务 {}", rule.getTargetEventType().getName(), dynamicServiceName);
                    }

                    // 创建因果链接
                    EventCausalityLink link = new EventCausalityLink(sourceEvent, dynamicEvent, rule);
                    causalityLinks.add(link);
                }
            }
        }
    }

    /**
     * 应用静态规则
     * 在现有事件之间建立因果链接
     */
    private void applyStaticRules(List<Event> events, List<CausalityRule> staticRules,
                                 Graph<String, DefaultWeightedEdge> serviceDependencyGraph,
                                 List<EventCausalityLink> causalityLinks) {
        for (Event sourceEvent : events) {
            for (CausalityRule rule : staticRules) {
                if (rule.getSourceEventType().equals(sourceEvent.getEventType())) {
                    // 查找目标事件
                    List<Event> targetEvents = findTargetEvents(sourceEvent, rule, events, serviceDependencyGraph);
                    
                    for (Event targetEvent : targetEvents) {
                        // 检查条件（如果有）
                        if (rule.isConditionalRule() && !evaluateCondition(rule, sourceEvent, targetEvent)) {
                            continue;
                        }

                        // 避免重复链接
                        boolean linkExists = causalityLinks.stream()
                                .anyMatch(link -> link.getSourceEvent().equals(sourceEvent) && 
                                                link.getTargetEvent().equals(targetEvent));
                        
                        if (!linkExists) {
                            EventCausalityLink link = new EventCausalityLink(sourceEvent, targetEvent, rule);
                            causalityLinks.add(link);
                            
                            logger.debug("创建因果链接: {} -> {}", 
                                       sourceEvent.getEventKey(), targetEvent.getEventKey());
                        }
                    }
                }
            }
        }
    }

    /**
     * 查找目标事件
     * 根据规则的目标服务类型查找相应的目标事件
     */
    private List<Event> findTargetEvents(Event sourceEvent, CausalityRule rule, List<Event> allEvents,
                                        Graph<String, DefaultWeightedEdge> serviceDependencyGraph) {
        List<Event> targetEvents = new ArrayList<>();
        String sourceServiceName = sourceEvent.getService().getServiceName();

        switch (rule.getTargetService()) {
            case SELF:
                // 同一服务内的事件
                targetEvents = allEvents.stream()
                        .filter(event -> event.getEventType().equals(rule.getTargetEventType()) &&
                                       event.getService().getServiceName().equals(sourceServiceName) &&
                                       !event.equals(sourceEvent))
                        .collect(Collectors.toList());
                break;

            case UPSTREAM:
                // 上游服务的事件
                Set<String> upstreamServices = getUpstreamServices(sourceServiceName, serviceDependencyGraph);
                targetEvents = allEvents.stream()
                        .filter(event -> event.getEventType().equals(rule.getTargetEventType()) &&
                                       upstreamServices.contains(event.getService().getServiceName()))
                        .collect(Collectors.toList());
                break;

            case DOWNSTREAM:
                // 下游服务的事件
                Set<String> downstreamServices = getDownstreamServices(sourceServiceName, serviceDependencyGraph);
                targetEvents = allEvents.stream()
                        .filter(event -> event.getEventType().equals(rule.getTargetEventType()) &&
                                       downstreamServices.contains(event.getService().getServiceName()))
                        .collect(Collectors.toList());
                break;

            case SPECIFIC:
                // 特定服务的事件
                if (rule.getSpecificServiceName() != null) {
                    targetEvents = allEvents.stream()
                            .filter(event -> event.getEventType().equals(rule.getTargetEventType()) &&
                                           event.getService().getServiceName().equals(rule.getSpecificServiceName()))
                            .collect(Collectors.toList());
                }
                break;
        }

        return targetEvents;
    }

    /**
     * 获取上游服务
     */
    private Set<String> getUpstreamServices(String serviceName, Graph<String, DefaultWeightedEdge> graph) {
        if (!graph.containsVertex(serviceName)) {
            return Collections.emptySet();
        }

        return graph.incomingEdgesOf(serviceName).stream()
                .map(graph::getEdgeSource)
                .collect(Collectors.toSet());
    }

    /**
     * 获取下游服务
     */
    private Set<String> getDownstreamServices(String serviceName, Graph<String, DefaultWeightedEdge> graph) {
        if (!graph.containsVertex(serviceName)) {
            return Collections.emptySet();
        }

        return graph.outgoingEdgesOf(serviceName).stream()
                .map(graph::getEdgeTarget)
                .collect(Collectors.toSet());
    }

    /**
     * 评估条件表达式
     * 简化版本的条件评估，支持基本的属性比较
     */
    private boolean evaluateCondition(CausalityRule rule, Event sourceEvent, Event targetEvent) {
        String condition = rule.getConditionExpression();
        if (condition == null || condition.trim().isEmpty()) {
            return true;
        }

        try {
            // 简化的条件评估逻辑
            // 支持格式: "source.PropertyName == target.PropertyName" 或 "source.PropertyName == 'value'"
            if (condition.contains("==")) {
                String[] parts = condition.split("==");
                if (parts.length == 2) {
                    String leftSide = parts[0].trim();
                    String rightSide = parts[1].trim();

                    String leftValue = evaluatePropertyExpression(leftSide, sourceEvent, targetEvent);
                    String rightValue = evaluatePropertyExpression(rightSide, sourceEvent, targetEvent);

                    return Objects.equals(leftValue, rightValue);
                }
            }

            // 默认返回true（条件表达式无法解析时）
            logger.warn("无法解析条件表达式: {}", condition);
            return true;
        } catch (Exception e) {
            logger.error("条件表达式评估失败: {}", condition, e);
            return false;
        }
    }

    /**
     * 评估属性表达式
     */
    private String evaluatePropertyExpression(String expression, Event sourceEvent, Event targetEvent) {
        expression = expression.trim();

        // 移除引号
        if (expression.startsWith("'") && expression.endsWith("'")) {
            return expression.substring(1, expression.length() - 1);
        }

        // 解析属性引用
        if (expression.startsWith("source.")) {
            String propertyName = expression.substring(7);
            return sourceEvent.getProperty(propertyName);
        } else if (expression.startsWith("target.") && targetEvent != null) {
            String propertyName = expression.substring(7);
            return targetEvent.getProperty(propertyName);
        }

        return expression;
    }
}