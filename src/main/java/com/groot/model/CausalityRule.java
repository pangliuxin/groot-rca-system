package com.groot.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 因果规则实体类
 * 基于论文中的规则定义: Rule = <Target-Type, Source-Events, Target-Events, Direction, Target-Service, Condition>
 */
@Entity
@Table(name = "causality_rules")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CausalityRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "规则名称不能为空")
    @Size(max = 200, message = "规则名称长度不能超过200个字符")
    @Column(name = "rule_name", nullable = false, unique = true)
    private String ruleName;

    @NotNull(message = "目标类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "target_type", nullable = false)
    private TargetType targetType = TargetType.STATIC;

    @NotNull(message = "源事件类型不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_event_type_id", nullable = false)
    private EventType sourceEventType;

    @NotNull(message = "目标事件类型不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_event_type_id", nullable = false)
    private EventType targetEventType;

    @NotNull(message = "方向不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "direction", nullable = false)
    private Direction direction = Direction.CAUSES;

    @NotNull(message = "目标服务不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "target_service", nullable = false)
    private TargetService targetService = TargetService.SELF;

    @Size(max = 255, message = "特定服务名称长度不能超过255个字符")
    @Column(name = "specific_service_name")
    private String specificServiceName;

    @Column(name = "condition_expression", columnDefinition = "TEXT")
    private String conditionExpression;

    @DecimalMin(value = "0.0", message = "权重不能小于0")
    @DecimalMax(value = "10.0", message = "权重不能大于10")
    @Column(name = "weight", precision = 3, scale = 2)
    private BigDecimal weight = BigDecimal.ONE;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "priority")
    private Integer priority = 0;

    @Size(max = 100, message = "创建者长度不能超过100个字符")
    @Column(name = "created_by")
    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    /**
     * 目标类型枚举
     */
    public enum TargetType {
        STATIC("静态规则"),
        DYNAMIC("动态规则");

        private final String description;

        TargetType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 方向枚举
     */
    public enum Direction {
        CAUSES("导致"),
        CAUSED_BY("被导致");

        private final String description;

        Direction(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    /**
     * 目标服务枚举
     */
    public enum TargetService {
        SELF("同服务"),
        UPSTREAM("上游服务"),
        DOWNSTREAM("下游服务"),
        SPECIFIC("特定服务");

        private final String description;

        TargetService(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public CausalityRule() {
    }

    public CausalityRule(String ruleName, EventType sourceEventType, EventType targetEventType) {
        this.ruleName = ruleName;
        this.sourceEventType = sourceEventType;
        this.targetEventType = targetEventType;
    }

    public CausalityRule(String ruleName, EventType sourceEventType, EventType targetEventType, 
                        Direction direction, TargetService targetService) {
        this.ruleName = ruleName;
        this.sourceEventType = sourceEventType;
        this.targetEventType = targetEventType;
        this.direction = direction;
        this.targetService = targetService;
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 检查是否为条件规则
     */
    public boolean isConditionalRule() {
        return conditionExpression != null && !conditionExpression.trim().isEmpty();
    }

    /**
     * 检查是否为动态规则
     */
    public boolean isDynamicRule() {
        return targetType == TargetType.DYNAMIC;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRuleName() {
        return ruleName;
    }

    public void setRuleName(String ruleName) {
        this.ruleName = ruleName;
    }

    public TargetType getTargetType() {
        return targetType;
    }

    public void setTargetType(TargetType targetType) {
        this.targetType = targetType;
    }

    public EventType getSourceEventType() {
        return sourceEventType;
    }

    public void setSourceEventType(EventType sourceEventType) {
        this.sourceEventType = sourceEventType;
    }

    public EventType getTargetEventType() {
        return targetEventType;
    }

    public void setTargetEventType(EventType targetEventType) {
        this.targetEventType = targetEventType;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public TargetService getTargetService() {
        return targetService;
    }

    public void setTargetService(TargetService targetService) {
        this.targetService = targetService;
    }

    public String getSpecificServiceName() {
        return specificServiceName;
    }

    public void setSpecificServiceName(String specificServiceName) {
        this.specificServiceName = specificServiceName;
    }

    public String getConditionExpression() {
        return conditionExpression;
    }

    public void setConditionExpression(String conditionExpression) {
        this.conditionExpression = conditionExpression;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CausalityRule that = (CausalityRule) o;
        return Objects.equals(ruleName, that.ruleName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ruleName);
    }

    @Override
    public String toString() {
        return "CausalityRule{" +
                "id=" + id +
                ", ruleName='" + ruleName + '\'' +
                ", targetType=" + targetType +
                ", sourceEventType=" + (sourceEventType != null ? sourceEventType.getName() : null) +
                ", targetEventType=" + (targetEventType != null ? targetEventType.getName() : null) +
                ", direction=" + direction +
                ", targetService=" + targetService +
                ", specificServiceName='" + specificServiceName + '\'' +
                ", conditionExpression='" + conditionExpression + '\'' +
                ", weight=" + weight +
                ", isActive=" + isActive +
                ", priority=" + priority +
                ", createdBy='" + createdBy + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}