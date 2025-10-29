package com.groot.repository;

import com.groot.model.CausalityRule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 因果规则数据访问接口
 */
@Repository
public interface CausalityRuleRepository extends JpaRepository<CausalityRule, Long> {

    /**
     * 根据规则名称查找规则
     */
    Optional<CausalityRule> findByRuleName(String ruleName);

    /**
     * 查找所有活跃的规则
     */
    List<CausalityRule> findByIsActiveTrue();

    /**
     * 根据目标类型查找规则
     */
    List<CausalityRule> findByTargetType(CausalityRule.TargetType targetType);

    /**
     * 根据源事件类型名称查找规则
     */
    @Query("SELECT cr FROM CausalityRule cr WHERE cr.sourceEventType.name = :eventTypeName AND cr.isActive = true")
    List<CausalityRule> findBySourceEventTypeName(@Param("eventTypeName") String eventTypeName);

    /**
     * 根据目标事件类型名称查找规则
     */
    @Query("SELECT cr FROM CausalityRule cr WHERE cr.targetEventType.name = :eventTypeName AND cr.isActive = true")
    List<CausalityRule> findByTargetEventTypeName(@Param("eventTypeName") String eventTypeName);

    /**
     * 查找条件规则
     */
    @Query("SELECT cr FROM CausalityRule cr WHERE cr.conditionExpression IS NOT NULL AND cr.conditionExpression != '' AND cr.isActive = true")
    List<CausalityRule> findConditionalRules();

    /**
     * 根据目标服务类型查找规则
     */
    List<CausalityRule> findByTargetService(CausalityRule.TargetService targetService);

    /**
     * 根据优先级排序查找规则
     */
    @Query("SELECT cr FROM CausalityRule cr WHERE cr.isActive = true ORDER BY cr.priority DESC, cr.createdAt ASC")
    List<CausalityRule> findActiveRulesOrderByPriority();

    /**
     * 根据创建者查找规则
     */
    List<CausalityRule> findByCreatedBy(String createdBy);

    /**
     * 检查规则名称是否存在
     */
    boolean existsByRuleName(String ruleName);

    /**
     * 更新规则的活跃状态
     */
    @Modifying
    @Query("UPDATE CausalityRule cr SET cr.isActive = :isActive WHERE cr.id = :ruleId")
    void updateIsActive(@Param("ruleId") Long ruleId, @Param("isActive") Boolean isActive);

    /**
     * 根据权重范围查找规则
     */
    @Query("SELECT cr FROM CausalityRule cr WHERE cr.weight BETWEEN :minWeight AND :maxWeight AND cr.isActive = true")
    List<CausalityRule> findByWeightBetween(@Param("minWeight") java.math.BigDecimal minWeight, 
                                           @Param("maxWeight") java.math.BigDecimal maxWeight);

    /**
     * 统计各目标类型的规则数量
     */
    @Query("SELECT cr.targetType, COUNT(cr) FROM CausalityRule cr GROUP BY cr.targetType")
    List<Object[]> countByTargetType();

    /**
     * 统计各目标服务的规则数量
     */
    @Query("SELECT cr.targetService, COUNT(cr) FROM CausalityRule cr GROUP BY cr.targetService")
    List<Object[]> countByTargetService();
}