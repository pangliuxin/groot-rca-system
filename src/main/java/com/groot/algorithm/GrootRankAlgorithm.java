package com.groot.algorithm;

import com.groot.model.Event;
import com.groot.model.EventCausalityLink;
import org.jgrapht.Graph;
import org.jgrapht.graph.DefaultDirectedWeightedGraph;
import org.jgrapht.graph.DefaultWeightedEdge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.stream.Collectors;

/**
 * GrootRank算法实现
 * 基于论文中的定制化PageRank算法，用于计算事件的根因排序分数
 * 
 * 核心特性:
 * 1. 个性化向量：悬空节点更可能是根因
 * 2. 迭代计算：基于因果链接传播分数
 * 3. 收敛检测：达到阈值或最大迭代次数停止
 */
@Component
public class GrootRankAlgorithm {

    private static final Logger logger = LoggerFactory.getLogger(GrootRankAlgorithm.class);

    @Value("${groot.pagerank.alpha:0.85}")
    private double alpha;

    @Value("${groot.pagerank.max-iterations:100}")
    private int maxIterations;

    @Value("${groot.pagerank.convergence-threshold:0.0001}")
    private double convergenceThreshold;

    @Value("${groot.pagerank.dangling-node-factor:0.5}")
    private double danglingNodeFactor;

    /**
     * 计算GrootRank分数
     * 
     * @param events 事件列表
     * @param causalityLinks 因果链接列表
     * @param initialAlertEvents 初始告警事件
     * @return 事件到GrootRank分数的映射
     */
    public Map<Event, BigDecimal> calculateGrootRank(List<Event> events, 
                                                    List<EventCausalityLink> causalityLinks,
                                                    Set<Event> initialAlertEvents) {
        logger.info("开始计算GrootRank，事件数量: {}, 因果链接数量: {}", events.size(), causalityLinks.size());
        
        if (events.isEmpty()) {
            return new HashMap<>();
        }

        // 构建图
        Graph<Event, DefaultWeightedEdge> graph = buildEventGraph(events, causalityLinks);
        
        // 初始化分数
        Map<Event, Double> scores = initializeScores(events);
        Map<Event, Double> newScores = new HashMap<>();
        
        // 计算悬空节点
        Set<Event> danglingNodes = findDanglingNodes(graph, events);
        logger.debug("悬空节点数量: {}", danglingNodes.size());
        
        // 迭代计算
        for (int iteration = 0; iteration < maxIterations; iteration++) {
            newScores.clear();
            
            // 为每个事件计算新分数
            for (Event event : events) {
                double score = calculateEventScore(event, graph, scores, danglingNodes, events.size());
                newScores.put(event, score);
            }
            
            // 检查收敛
            if (hasConverged(scores, newScores)) {
                logger.info("GrootRank算法在第{}次迭代后收敛", iteration + 1);
                break;
            }
            
            // 更新分数
            scores.putAll(newScores);
        }
        
        // 转换为BigDecimal并返回
        return scores.entrySet().stream()
                .collect(Collectors.toMap(
                    Map.Entry::getKey,
                    entry -> BigDecimal.valueOf(entry.getValue()).setScale(8, RoundingMode.HALF_UP)
                ));
    }

    /**
     * 构建事件图
     */
    private Graph<Event, DefaultWeightedEdge> buildEventGraph(List<Event> events, 
                                                             List<EventCausalityLink> causalityLinks) {
        Graph<Event, DefaultWeightedEdge> graph = new DefaultDirectedWeightedGraph<>(DefaultWeightedEdge.class);
        
        // 添加节点
        for (Event event : events) {
            graph.addVertex(event);
        }
        
        // 添加边
        for (EventCausalityLink link : causalityLinks) {
            Event source = link.getSourceEvent();
            Event target = link.getTargetEvent();
            
            if (graph.containsVertex(source) && graph.containsVertex(target)) {
                DefaultWeightedEdge edge = graph.addEdge(source, target);
                if (edge != null) {
                    double weight = link.getWeight().doubleValue() * link.getConfidence().doubleValue();
                    graph.setEdgeWeight(edge, weight);
                }
            }
        }
        
        logger.debug("构建事件图完成，节点数: {}, 边数: {}", graph.vertexSet().size(), graph.edgeSet().size());
        return graph;
    }

    /**
     * 初始化分数
     */
    private Map<Event, Double> initializeScores(List<Event> events) {
        double initialScore = 1.0 / events.size();
        return events.stream()
                .collect(Collectors.toMap(
                    event -> event,
                    event -> initialScore
                ));
    }

    /**
     * 查找悬空节点（没有出度的节点）
     */
    private Set<Event> findDanglingNodes(Graph<Event, DefaultWeightedEdge> graph, List<Event> events) {
        return events.stream()
                .filter(event -> graph.outDegreeOf(event) == 0)
                .collect(Collectors.toSet());
    }

    /**
     * 计算单个事件的分数
     */
    private double calculateEventScore(Event event, Graph<Event, DefaultWeightedEdge> graph,
                                     Map<Event, Double> scores, Set<Event> danglingNodes, int totalNodes) {
        double score = 0.0;
        
        // 来自入边的分数传播
        Set<DefaultWeightedEdge> incomingEdges = graph.incomingEdgesOf(event);
        for (DefaultWeightedEdge edge : incomingEdges) {
            Event sourceEvent = graph.getEdgeSource(edge);
            double sourceScore = scores.get(sourceEvent);
            double edgeWeight = graph.getEdgeWeight(edge);
            
            // 计算源节点的出度权重总和
            double outWeightSum = graph.outgoingEdgesOf(sourceEvent).stream()
                    .mapToDouble(graph::getEdgeWeight)
                    .sum();
            
            if (outWeightSum > 0) {
                score += alpha * sourceScore * edgeWeight / outWeightSum;
            }
        }
        
        // 个性化向量：悬空节点获得更高的基础分数
        double personalizationScore = danglingNodes.contains(event) ? danglingNodeFactor : (1.0 - danglingNodeFactor);
        score += (1.0 - alpha) * personalizationScore / totalNodes;
        
        // 悬空节点分数的重新分配
        double danglingContribution = 0.0;
        for (Event danglingNode : danglingNodes) {
            danglingContribution += scores.get(danglingNode);
        }
        score += alpha * danglingContribution * personalizationScore / totalNodes;
        
        return score;
    }

    /**
     * 检查是否收敛
     */
    private boolean hasConverged(Map<Event, Double> oldScores, Map<Event, Double> newScores) {
        for (Event event : oldScores.keySet()) {
            double oldScore = oldScores.get(event);
            double newScore = newScores.get(event);
            if (Math.abs(newScore - oldScore) > convergenceThreshold) {
                return false;
            }
        }
        return true;
    }

    /**
     * 打破平局：计算访问距离
     * 
     * @param events 事件列表
     * @param serviceDependencyGraph 服务依赖图
     * @param initialAlertServices 初始告警服务
     * @return 事件到访问距离的映射
     */
    public Map<Event, Integer> calculateAccessDistances(List<Event> events,
                                                       Graph<String, DefaultWeightedEdge> serviceDependencyGraph,
                                                       Set<String> initialAlertServices) {
        Map<Event, Integer> accessDistances = new HashMap<>();
        
        for (Event event : events) {
            String eventServiceName = event.getService().getServiceName();
            int minDistance = Integer.MAX_VALUE;
            
            // 计算到所有初始告警服务的最短距离
            for (String alertService : initialAlertServices) {
                int distance = calculateShortestPath(serviceDependencyGraph, alertService, eventServiceName);
                minDistance = Math.min(minDistance, distance);
            }
            
            accessDistances.put(event, minDistance == Integer.MAX_VALUE ? 
                               initialAlertServices.size() + 1 : minDistance);
        }
        
        return accessDistances;
    }

    /**
     * 计算最短路径距离
     */
    private int calculateShortestPath(Graph<String, DefaultWeightedEdge> graph, String source, String target) {
        if (source.equals(target)) {
            return 0;
        }
        
        if (!graph.containsVertex(source) || !graph.containsVertex(target)) {
            return Integer.MAX_VALUE;
        }
        
        // 使用BFS计算最短路径
        Queue<String> queue = new LinkedList<>();
        Map<String, Integer> distances = new HashMap<>();
        Set<String> visited = new HashSet<>();
        
        queue.offer(source);
        distances.put(source, 0);
        visited.add(source);
        
        while (!queue.isEmpty()) {
            String current = queue.poll();
            int currentDistance = distances.get(current);
            
            if (current.equals(target)) {
                return currentDistance;
            }
            
            // 遍历邻接节点
            Set<DefaultWeightedEdge> outgoingEdges = graph.outgoingEdgesOf(current);
            for (DefaultWeightedEdge edge : outgoingEdges) {
                String neighbor = graph.getEdgeTarget(edge);
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    distances.put(neighbor, currentDistance + 1);
                    queue.offer(neighbor);
                }
            }
            
            // 也考虑反向边（无向图的情况）
            Set<DefaultWeightedEdge> incomingEdges = graph.incomingEdgesOf(current);
            for (DefaultWeightedEdge edge : incomingEdges) {
                String neighbor = graph.getEdgeSource(edge);
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    distances.put(neighbor, currentDistance + 1);
                    queue.offer(neighbor);
                }
            }
        }
        
        return Integer.MAX_VALUE;
    }

    /**
     * 最终排序：结合GrootRank分数、访问距离和历史频率
     */
    public List<Event> rankEvents(Map<Event, BigDecimal> grootRankScores,
                                 Map<Event, Integer> accessDistances,
                                 Map<Event, BigDecimal> historicalFrequencies) {
        
        return grootRankScores.entrySet().stream()
                .sorted((e1, e2) -> {
                    // 首先按GrootRank分数排序
                    int scoreComparison = e2.getValue().compareTo(e1.getValue());
                    if (scoreComparison != 0) {
                        return scoreComparison;
                    }
                    
                    // 如果分数相同，按访问距离排序（距离越小越好）
                    Integer dist1 = accessDistances.get(e1.getKey());
                    Integer dist2 = accessDistances.get(e2.getKey());
                    if (dist1 != null && dist2 != null) {
                        int distanceComparison = dist1.compareTo(dist2);
                        if (distanceComparison != 0) {
                            return distanceComparison;
                        }
                    }
                    
                    // 如果距离也相同，按历史频率排序（频率越高越好）
                    BigDecimal freq1 = historicalFrequencies.get(e1.getKey());
                    BigDecimal freq2 = historicalFrequencies.get(e2.getKey());
                    if (freq1 != null && freq2 != null) {
                        return freq2.compareTo(freq1);
                    }
                    
                    return 0;
                })
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }
}