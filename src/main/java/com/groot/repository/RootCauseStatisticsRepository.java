package com.groot.repository;

import com.groot.model.EventType;
import com.groot.model.RootCauseStatistics;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 根因统计数据访问接口
 */
@Repository
public interface RootCauseStatisticsRepository extends JpaRepository<RootCauseStatistics, Long> {

    /**
     * 根据事件类型和触发条件查找统计
     */
    Optional<RootCauseStatistics> findByEventTypeAndTriggerCondition(EventType eventType, String triggerCondition);

    /**
     * 根据事件类型ID查找统计
     */
    List<RootCauseStatistics> findByEventTypeId(Long eventTypeId);

    /**
     * 根据频率范围查找统计，按频率降序排列
     */
    List<RootCauseStatistics> findByFrequencyGreaterThanOrderByFrequencyDesc(BigDecimal minFrequency);

    /**
     * 根据发生次数范围查找统计
     */
    @Query("SELECT rcs FROM RootCauseStatistics rcs WHERE rcs.occurrenceCount BETWEEN :minCount AND :maxCount ORDER BY rcs.occurrenceCount DESC")
    List<RootCauseStatistics> findByOccurrenceCountBetween(@Param("minCount") Integer minCount, 
                                                           @Param("maxCount") Integer maxCount);

    /**
     * 查找最近更新的统计
     */
    @Query("SELECT rcs FROM RootCauseStatistics rcs WHERE rcs.lastOccurrence >= :since ORDER BY rcs.lastOccurrence DESC")
    List<RootCauseStatistics> findRecentlyUpdated(@Param("since") LocalDateTime since);

    /**
     * 删除指定时间之前的统计数据
     */
    @Modifying
    @Query("DELETE FROM RootCauseStatistics rcs WHERE rcs.lastOccurrence < :cutoffTime")
    int deleteByLastOccurrenceBefore(@Param("cutoffTime") LocalDateTime cutoffTime);

    /**
     * 统计各事件类型的根因频率
     */
    @Query("SELECT rcs.eventType.name, AVG(rcs.frequency) FROM RootCauseStatistics rcs GROUP BY rcs.eventType.name ORDER BY AVG(rcs.frequency) DESC")
    List<Object[]> getAverageFrequencyByEventType();

    /**
     * 查找Top-K高频根因
     */
    @Query("SELECT rcs FROM RootCauseStatistics rcs ORDER BY rcs.frequency DESC, rcs.occurrenceCount DESC")
    List<RootCauseStatistics> findTopKByOrderByFrequencyDescOccurrenceCountDesc(Pageable pageable);

    /**
     * 统计总的根因事件数量
     */
    @Query("SELECT SUM(rcs.successCount) FROM RootCauseStatistics rcs")
    Long getTotalRootCauseCount();

    /**
     * 统计总的事件发生数量
     */
    @Query("SELECT SUM(rcs.occurrenceCount) FROM RootCauseStatistics rcs")
    Long getTotalOccurrenceCount();
}