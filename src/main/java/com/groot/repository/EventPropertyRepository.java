package com.groot.repository;

import com.groot.model.EventProperty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 事件属性数据访问接口
 */
@Repository
public interface EventPropertyRepository extends JpaRepository<EventProperty, Long> {

    /**
     * 根据事件ID查找属性
     */
    List<EventProperty> findByEventId(Long eventId);

    /**
     * 根据属性名称查找属性
     */
    List<EventProperty> findByPropertyName(String propertyName);

    /**
     * 根据事件ID和属性名称查找属性
     */
    EventProperty findByEventIdAndPropertyName(Long eventId, String propertyName);

    /**
     * 根据属性值查找属性
     */
    List<EventProperty> findByPropertyValue(String propertyValue);

    /**
     * 根据事件ID删除属性
     */
    void deleteByEventId(Long eventId);

    /**
     * 统计各属性名称的使用次数
     */
    @Query("SELECT ep.propertyName, COUNT(ep) FROM EventProperty ep GROUP BY ep.propertyName ORDER BY COUNT(ep) DESC")
    List<Object[]> countByPropertyName();

    /**
     * 查找包含指定属性名称的事件ID
     */
    @Query("SELECT DISTINCT ep.event.id FROM EventProperty ep WHERE ep.propertyName = :propertyName")
    List<Long> findEventIdsByPropertyName(@Param("propertyName") String propertyName);
}