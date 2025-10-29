package com.groot.service;

import com.groot.model.Event;
import com.groot.model.RootCauseStatistics;
import com.groot.repository.RootCauseStatisticsRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 根因统计服务
 * 管理历史根因频率统计
 */
@Service
@Transactional
public class RootCauseStatisticsService {

    private static final Logger logger = LoggerFactory.getLogger(RootCauseStatisticsService.class);

    @Autowired
    private RootCauseStatisticsRepository statisticsRepository;

    /**
     * 获取历史频率
     * 
     * @param events 事件列表
     * @param triggerCondition 触发条件
     * @return 事件到历史频率的映射
     */
    public Map<Event, BigDecimal> getHistoricalFrequencies(List<Event> events, String triggerCondition) {
        Map<Event, BigDecimal> frequencies = new HashMap<>();
        
        for (Event event : events) {
            Optional<RootCauseStatistics> stats = statisticsRepository
                .findByEventTypeAndTriggerCondition(event.getEventType(), triggerCondition);
            
            if (stats.isPresent()) {
                frequencies.put(event, stats.get().getFrequency());
            } else {
                frequencies.put(event, BigDecimal.ZERO);
            }
        }
        
        return frequencies;
    }

    /**
     * 更新根因统计
     * 
     * @param event 事件
     * @param triggerCondition 触发条件
     * @param isRootCause 是否为根因
     */
    public void updateRootCauseStatistics(Event event, String triggerCondition, boolean isRootCause) {
        Optional<RootCauseStatistics> existingStats = statisticsRepository
            .findByEventTypeAndTriggerCondition(event.getEventType(), triggerCondition);
        
        RootCauseStatistics stats;
        if (existingStats.isPresent()) {
            stats = existingStats.get();
            stats.setOccurrenceCount(stats.getOccurrenceCount() + 1);
            if (isRootCause) {
                stats.setSuccessCount(stats.getSuccessCount() + 1);
            }
        } else {
            stats = new RootCauseStatistics();
            stats.setEventType(event.getEventType());
            stats.setTriggerCondition(triggerCondition);
            stats.setOccurrenceCount(1);
            stats.setSuccessCount(isRootCause ? 1 : 0);
        }
        
        // 计算频率
        BigDecimal frequency = BigDecimal.valueOf(stats.getSuccessCount())
            .divide(BigDecimal.valueOf(stats.getOccurrenceCount()), 4, RoundingMode.HALF_UP);
        stats.setFrequency(frequency);
        stats.setLastOccurrence(LocalDateTime.now());
        
        statisticsRepository.save(stats);
        
        logger.debug("更新根因统计: 事件类型={}, 触发条件={}, 发生次数={}, 成功次数={}, 频率={}", 
                    event.getEventType().getName(), triggerCondition, 
                    stats.getOccurrenceCount(), stats.getSuccessCount(), frequency);
    }

    /**
     * 批量更新根因统计
     */
    public void batchUpdateRootCauseStatistics(List<Event> rootCauseEvents, List<Event> allEvents, String triggerCondition) {
        for (Event event : allEvents) {
            boolean isRootCause = rootCauseEvents.contains(event);
            updateRootCauseStatistics(event, triggerCondition, isRootCause);
        }
    }

    /**
     * 获取事件类型的统计信息
     */
    public List<RootCauseStatistics> getStatisticsByEventType(Long eventTypeId) {
        return statisticsRepository.findByEventTypeId(eventTypeId);
    }

    /**
     * 获取高频根因事件类型
     */
    public List<RootCauseStatistics> getHighFrequencyRootCauses(BigDecimal minFrequency) {
        return statisticsRepository.findByFrequencyGreaterThanOrderByFrequencyDesc(minFrequency);
    }

    /**
     * 清理过期统计数据
     */
    public void cleanupExpiredStatistics(LocalDateTime cutoffTime) {
        int deletedCount = statisticsRepository.deleteByLastOccurrenceBefore(cutoffTime);
        logger.info("清理过期统计数据，删除记录数: {}", deletedCount);
    }

    /**
     * 获取所有统计数据
     */
    public List<RootCauseStatistics> getAllStatistics() {
        return statisticsRepository.findAll();
    }

    /**
     * 重置统计数据
     */
    public void resetStatistics() {
        statisticsRepository.deleteAll();
        logger.info("已重置所有根因统计数据");
    }
}