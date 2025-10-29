package com.groot.repository;

import com.groot.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.data.domain.Pageable; // 添加这行导入

import java.time.LocalDateTime;
import java.util.List;

/**
 * 事件数据访问接口
 */
@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    /**
     * 根据服务名称查找事件
     */
    @Query("SELECT e FROM Event e WHERE e.service.serviceName = :serviceName ORDER BY e.startTime DESC")
    List<Event> findByServiceName(@Param("serviceName") String serviceName);

    /**
     * 根据事件类型名称查找事件
     */
    @Query("SELECT e FROM Event e WHERE e.eventType.name = :eventTypeName ORDER BY e.startTime DESC")
    List<Event> findByEventTypeName(@Param("eventTypeName") String eventTypeName);

    /**
     * 根据时间范围查找事件
     */
    List<Event> findByStartTimeBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 根据服务名称和时间范围查找事件
     */
    @Query("SELECT e FROM Event e WHERE e.service.serviceName = :serviceName AND e.startTime BETWEEN :startTime AND :endTime ORDER BY e.startTime DESC")
    List<Event> findByServiceNameAndTimeRange(@Param("serviceName") String serviceName, 
                                             @Param("startTime") LocalDateTime startTime, 
                                             @Param("endTime") LocalDateTime endTime);

    /**
     * 根据服务名称、事件类型和时间范围查找事件
     */
    @Query("SELECT e FROM Event e WHERE e.service.serviceName = :serviceName AND e.eventType.name = :eventTypeName AND e.startTime BETWEEN :startTime AND :endTime ORDER BY e.startTime DESC")
    List<Event> findByServiceNameAndEventTypeNameAndTimeRange(@Param("serviceName") String serviceName, 
                                                             @Param("eventTypeName") String eventTypeName,
                                                             @Param("startTime") LocalDateTime startTime, 
                                                             @Param("endTime") LocalDateTime endTime);

    /**
     * 根据严重程度查找事件
     */
    List<Event> findBySeverity(Event.EventSeverity severity);

    /**
     * 查找最近的事件
     */
    @Query("SELECT e FROM Event e ORDER BY e.startTime DESC")
    List<Event> findRecentEvents(Pageable pageable);

    /**
     * 根据置信度范围查找事件
     */
    @Query("SELECT e FROM Event e WHERE e.confidenceScore BETWEEN :minConfidence AND :maxConfidence ORDER BY e.confidenceScore DESC")
    List<Event> findByConfidenceScoreBetween(@Param("minConfidence") java.math.BigDecimal minConfidence, 
                                           @Param("maxConfidence") java.math.BigDecimal maxConfidence);

    /**
     * 统计指定时间范围内的事件数量
     */
    @Query("SELECT COUNT(e) FROM Event e WHERE e.startTime BETWEEN :startTime AND :endTime")
    long countByTimeRange(@Param("startTime") LocalDateTime startTime, @Param("endTime") LocalDateTime endTime);

    /**
     * 根据服务名称统计事件数量
     */
    @Query("SELECT e.service.serviceName, COUNT(e) FROM Event e GROUP BY e.service.serviceName ORDER BY COUNT(e) DESC")
    List<Object[]> countByServiceName();

    /**
     * 根据事件类型统计事件数量
     */
    @Query("SELECT e.eventType.name, COUNT(e) FROM Event e GROUP BY e.eventType.name ORDER BY COUNT(e) DESC")
    List<Object[]> countByEventTypeName();
}