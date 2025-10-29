package com.groot.repository;

import com.groot.model.EventType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 事件类型数据访问接口
 */
@Repository
public interface EventTypeRepository extends JpaRepository<EventType, Long> {

    /**
     * 根据名称查找事件类型
     */
    Optional<EventType> findByName(String name);

    /**
     * 根据类别查找事件类型
     */
    List<EventType> findByCategory(EventType.EventCategory category);

    /**
     * 查找所有活跃的事件类型
     */
    List<EventType> findByIsActiveTrue();

    /**
     * 根据检测技术查找事件类型
     */
    List<EventType> findByDetectionTechnique(String detectionTechnique);

    /**
     * 根据回溯时间范围查找事件类型
     */
    @Query("SELECT et FROM EventType et WHERE et.lookbackPeriodMinutes BETWEEN :minMinutes AND :maxMinutes")
    List<EventType> findByLookbackPeriodBetween(@Param("minMinutes") Integer minMinutes, 
                                               @Param("maxMinutes") Integer maxMinutes);

    /**
     * 检查事件类型名称是否存在
     */
    boolean existsByName(String name);

    /**
     * 根据类别统计事件类型数量
     */
    @Query("SELECT et.category, COUNT(et) FROM EventType et GROUP BY et.category")
    List<Object[]> countByCategory();

    /**
     * 查找所有事件类型名称
     */
    @Query("SELECT et.name FROM EventType et WHERE et.isActive = true ORDER BY et.name")
    List<String> findAllActiveEventTypeNames();
}