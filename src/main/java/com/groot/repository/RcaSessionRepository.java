package com.groot.repository;

import com.groot.model.RcaSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * RCA会话数据访问接口
 */
@Repository
public interface RcaSessionRepository extends JpaRepository<RcaSession, Long> {

    /**
     * 根据会话ID查找会话
     */
    Optional<RcaSession> findBySessionId(String sessionId);

    /**
     * 根据状态查找会话
     */
    List<RcaSession> findByStatus(RcaSession.SessionStatus status);

    /**
     * 根据创建者查找会话
     */
    List<RcaSession> findByCreatedBy(String createdBy);

    /**
     * 查找指定时间范围内的会话
     */
    @Query("SELECT s FROM RcaSession s WHERE s.triggerTime BETWEEN :startTime AND :endTime ORDER BY s.triggerTime DESC")
    List<RcaSession> findByTriggerTimeBetween(@Param("startTime") LocalDateTime startTime, 
                                             @Param("endTime") LocalDateTime endTime);

    /**
     * 查找最近的会话
     */
    @Query("SELECT s FROM RcaSession s ORDER BY s.triggerTime DESC")
    List<RcaSession> findRecentSessions();

    /**
     * 统计各状态的会话数量
     */
    @Query("SELECT s.status, COUNT(s) FROM RcaSession s GROUP BY s.status")
    List<Object[]> countByStatus();

    /**
     * 查找运行时间超过指定阈值的会话
     */
    @Query("SELECT s FROM RcaSession s WHERE s.executionTimeMs > :thresholdMs ORDER BY s.executionTimeMs DESC")
    List<RcaSession> findLongRunningSessionsOrderByExecutionTime(@Param("thresholdMs") Long thresholdMs);
}