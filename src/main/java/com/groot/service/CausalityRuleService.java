package com.groot.service;

import com.groot.model.CausalityRule;
import com.groot.model.EventType;
import com.groot.repository.CausalityRuleRepository;
import com.groot.repository.EventTypeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * 因果规则服务
 */
@Service
@Transactional
public class CausalityRuleService {

    private static final Logger logger = LoggerFactory.getLogger(CausalityRuleService.class);

    @Autowired
    private CausalityRuleRepository causalityRuleRepository;

    @Autowired
    private EventTypeRepository eventTypeRepository;

    /**
     * 获取所有活跃的规则
     */
    public List<CausalityRule> getActiveRules() {
        return causalityRuleRepository.findByIsActiveTrue();
    }

    /**
     * 根据源事件类型获取规则
     */
    public List<CausalityRule> getRulesBySourceEventType(String eventTypeName) {
        return causalityRuleRepository.findBySourceEventTypeName(eventTypeName);
    }

    /**
     * 根据目标事件类型获取规则
     */
    public List<CausalityRule> getRulesByTargetEventType(String eventTypeName) {
        return causalityRuleRepository.findByTargetEventTypeName(eventTypeName);
    }

    /**
     * 获取动态规则
     */
    public List<CausalityRule> getDynamicRules() {
        return causalityRuleRepository.findByTargetType(CausalityRule.TargetType.DYNAMIC);
    }

    /**
     * 获取条件规则
     */
    public List<CausalityRule> getConditionalRules() {
        return causalityRuleRepository.findConditionalRules();
    }

    /**
     * 创建规则
     */
    public CausalityRule createRule(String ruleName, String sourceEventTypeName, String targetEventTypeName,
                                   CausalityRule.Direction direction, CausalityRule.TargetService targetService,
                                   String conditionExpression, String createdBy) {
        Optional<EventType> sourceEventType = eventTypeRepository.findByName(sourceEventTypeName);
        Optional<EventType> targetEventType = eventTypeRepository.findByName(targetEventTypeName);

        if (!sourceEventType.isPresent()) {
            throw new IllegalArgumentException("源事件类型不存在: " + sourceEventTypeName);
        }

        if (!targetEventType.isPresent()) {
            throw new IllegalArgumentException("目标事件类型不存在: " + targetEventTypeName);
        }

        CausalityRule rule = new CausalityRule(ruleName, sourceEventType.get(), targetEventType.get(), direction, targetService);
        rule.setConditionExpression(conditionExpression);
        rule.setCreatedBy(createdBy);

        return causalityRuleRepository.save(rule);
    }

    /**
     * 更新规则
     */
    public CausalityRule updateRule(Long ruleId, CausalityRule updatedRule) {
        Optional<CausalityRule> existingRule = causalityRuleRepository.findById(ruleId);
        if (!existingRule.isPresent()) {
            throw new IllegalArgumentException("规则不存在: " + ruleId);
        }

        CausalityRule rule = existingRule.get();
        rule.setRuleName(updatedRule.getRuleName());
        rule.setTargetType(updatedRule.getTargetType());
        rule.setDirection(updatedRule.getDirection());
        rule.setTargetService(updatedRule.getTargetService());
        rule.setSpecificServiceName(updatedRule.getSpecificServiceName());
        rule.setConditionExpression(updatedRule.getConditionExpression());
        rule.setWeight(updatedRule.getWeight());
        rule.setIsActive(updatedRule.getIsActive());
        rule.setPriority(updatedRule.getPriority());

        return causalityRuleRepository.save(rule);
    }

    /**
     * 删除规则
     */
    public void deleteRule(Long ruleId) {
        causalityRuleRepository.deleteById(ruleId);
    }

    /**
     * 激活/停用规则
     */
    public void toggleRuleStatus(Long ruleId, boolean isActive) {
        causalityRuleRepository.updateIsActive(ruleId, isActive);
    }

    /**
     * 根据ID获取规则
     */
    public Optional<CausalityRule> getRuleById(Long ruleId) {
        return causalityRuleRepository.findById(ruleId);
    }

    /**
     * 根据规则名称获取规则
     */
    public Optional<CausalityRule> getRuleByName(String ruleName) {
        return causalityRuleRepository.findByRuleName(ruleName);
    }

    /**
     * 检查规则名称是否存在
     */
    public boolean ruleNameExists(String ruleName) {
        return causalityRuleRepository.existsByRuleName(ruleName);
    }

    /**
     * 获取所有规则
     */
    public List<CausalityRule> getAllRules() {
        return causalityRuleRepository.findAll();
    }
}