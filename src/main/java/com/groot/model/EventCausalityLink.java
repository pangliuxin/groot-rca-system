package com.groot.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import javax.persistence.*;
import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 事件因果链接实体类
 * 表示两个事件之间的因果关系
 */
@Entity
@Table(name = "event_causality_links")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class EventCausalityLink {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "源事件不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_event_id", nullable = false)
    private Event sourceEvent;

    @NotNull(message = "目标事件不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_event_id", nullable = false)
    private Event targetEvent;

    @NotNull(message = "规则不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rule_id", nullable = false)
    private CausalityRule rule;

    @DecimalMin(value = "0.0", message = "权重不能小于0")
    @DecimalMax(value = "10.0", message = "权重不能大于10")
    @Column(name = "weight", precision = 3, scale = 2)
    private BigDecimal weight = BigDecimal.ONE;

    @DecimalMin(value = "0.0", message = "置信度不能小于0")
    @DecimalMax(value = "1.0", message = "置信度不能大于1")
    @Column(name = "confidence", precision = 3, scale = 2)
    private BigDecimal confidence = BigDecimal.ONE;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public EventCausalityLink() {
    }

    public EventCausalityLink(Event sourceEvent, Event targetEvent, CausalityRule rule) {
        this.sourceEvent = sourceEvent;
        this.targetEvent = targetEvent;
        this.rule = rule;
        this.weight = rule.getWeight();
    }

    public EventCausalityLink(Event sourceEvent, Event targetEvent, CausalityRule rule, BigDecimal weight, BigDecimal confidence) {
        this.sourceEvent = sourceEvent;
        this.targetEvent = targetEvent;
        this.rule = rule;
        this.weight = weight;
        this.confidence = confidence;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    /**
     * 获取链接的唯一标识符
     */
    public String getLinkKey() {
        return sourceEvent.getEventKey() + " -> " + targetEvent.getEventKey();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Event getSourceEvent() {
        return sourceEvent;
    }

    public void setSourceEvent(Event sourceEvent) {
        this.sourceEvent = sourceEvent;
    }

    public Event getTargetEvent() {
        return targetEvent;
    }

    public void setTargetEvent(Event targetEvent) {
        this.targetEvent = targetEvent;
    }

    public CausalityRule getRule() {
        return rule;
    }

    public void setRule(CausalityRule rule) {
        this.rule = rule;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
    }

    public BigDecimal getConfidence() {
        return confidence;
    }

    public void setConfidence(BigDecimal confidence) {
        this.confidence = confidence;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EventCausalityLink that = (EventCausalityLink) o;
        return Objects.equals(sourceEvent, that.sourceEvent) &&
                Objects.equals(targetEvent, that.targetEvent);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sourceEvent, targetEvent);
    }

    @Override
    public String toString() {
        return "EventCausalityLink{" +
                "id=" + id +
                ", sourceEvent=" + (sourceEvent != null ? sourceEvent.getEventKey() : null) +
                ", targetEvent=" + (targetEvent != null ? targetEvent.getEventKey() : null) +
                ", rule=" + (rule != null ? rule.getRuleName() : null) +
                ", weight=" + weight +
                ", confidence=" + confidence +
                ", createdAt=" + createdAt +
                '}';
    }
}