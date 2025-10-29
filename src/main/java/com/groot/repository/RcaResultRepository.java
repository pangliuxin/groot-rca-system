package com.groot.repository;

import com.groot.model.RcaResult;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * RCA结果数据访问接口
 */
@Repository
public interface RcaResultRepository extends JpaRepository<RcaResult, Long> {

    /**
     * 根据会话ID查找结果，按排名排序
     */
    List<RcaResult> findBySessionIdOrderByRankPosition(String sessionId);

    /**
     * 根据会话ID查找前K个结果
     */
    @Query("SELECT r FROM RcaResult r WHERE r.sessionId = :sessionId ORDER BY r.rankPosition ASC")
    List<RcaResult> findTopKBySessionIdOrderByRankPositionAsc(@Param("sessionId") String sessionId, Pageable pageable);

    /**
     * 根据会话ID查找根因结果
     */
    List<RcaResult> findBySessionIdAndIsRootCauseTrue(String sessionId);

    /**
     * 根据会话ID和排名范围查找结果
     */
    @Query("SELECT r FROM RcaResult r WHERE r.sessionId = :sessionId AND r.rankPosition BETWEEN :startRank AND :endRank ORDER BY r.rankPosition")
    List<RcaResult> findBySessionIdAndRankPositionBetween(@Param("sessionId") String sessionId, 
                                                          @Param("startRank") int startRank, 
                                                          @Param("endRank") int endRank);

    /**
     * 根据会话ID删除结果
     */
    void deleteBySessionId(String sessionId);

    /**
     * 统计会话的结果数量
     */
    long countBySessionId(String sessionId);

    /**
     * 查找最高分的结果
     */
    RcaResult findTopBySessionIdOrderByFinalScoreDesc(String sessionId);
}