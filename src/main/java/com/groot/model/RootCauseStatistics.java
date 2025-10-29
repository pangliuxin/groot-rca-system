package com.groot.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import javax.persistence.*;
import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 根因统计实体类
 * 用于存储历史根因频率统计信息
 */
@Entity
@Table(name = "root_cause_statistics")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class RootCauseStatistics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "事件类型不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_type_id", nullable = false)
    private EventType eventType;

    @Column(name = "trigger_condition", length = 500)
    private String triggerCondition;

    @Min(value = 1, message = "发生次数不能小于1")
    @Column(name = "occurrence_count", nullable = false)
    private Integer occurrenceCount = 1;

    @Min(value = 0, message = "成功次数不能小于0")
    @Column(name = "success_count", nullable = false)
    private Integer successCount = 0;

    @DecimalMin(value = "0.0", message = "频率不能小于0")
    @DecimalMax(value = "1.0", message = "频率不能大于1")
    @Column(name = "frequency", precision = 5, scale = 4, nullable = false)
    private BigDecimal frequency = BigDecimal.ZERO;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "last_occurrence", nullable = false)
    private LocalDateTime lastOccurrence;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public RootCauseStatistics() {
        this.lastOccurrence = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public RootCauseStatistics(EventType eventType, String triggerCondition) {
        this();
        this.eventType = eventType;
        this.triggerCondition = triggerCondition;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    /**
     * 计算成功率
     */
    public double getSuccessRate() {
        if (occurrenceCount == 0) {
            return 0.0;
        }
        return (double) successCount / occurrenceCount;
    }

    /**
     * 增加发生次数
     */
    public void incrementOccurrence(boolean isSuccess) {
        this.occurrenceCount++;
        if (isSuccess) {
            this.successCount++;
        }
        this.lastOccurrence = LocalDateTime.now();
        updateFrequency();
    }

    /**
     * 更新频率
     */
    private void updateFrequency() {
        if (occurrenceCount > 0) {
            this.frequency = BigDecimal.valueOf(successCount)
                    .divide(BigDecimal.valueOf(occurrenceCount), 4, BigDecimal.ROUND_HALF_UP);
        } else {
            this.frequency = BigDecimal.ZERO;
        }
    }

    /**
     * 检查是否为高频根因
     */
    public boolean isHighFrequencyRootCause(BigDecimal threshold) {
        return frequency.compareTo(threshold) >= 0 && occurrenceCount >= 5;
    }

    /**
     * 获取统计摘要
     */
    public String getStatisticsSummary() {
        return String.format("事件类型: %s, 触发条件: %s, 发生次数: %d, 成功次数: %d, 频率: %.4f",
                eventType.getName(), triggerCondition, occurrenceCount, successCount, frequency);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public EventType getEventType() {
        return eventType;
    }

    public void setEventType(EventType eventType) {
        this.eventType = eventType;
    }

    public String getTriggerCondition() {
        return triggerCondition;
    }

    public void setTriggerCondition(String triggerCondition) {
        this.triggerCondition = triggerCondition;
    }

    public Integer getOccurrenceCount() {
        return occurrenceCount;
    }

    public void setOccurrenceCount(Integer occurrenceCount) {
        this.occurrenceCount = occurrenceCount;
        updateFrequency();
    }

    public Integer getSuccessCount() {
        return successCount;
    }

    public void setSuccessCount(Integer successCount) {
        this.successCount = successCount;
        updateFrequency();
    }

    public BigDecimal getFrequency() {
        return frequency;
    }

    public void setFrequency(BigDecimal frequency) {
        this.frequency = frequency;
    }

    public LocalDateTime getLastOccurrence() {
        return lastOccurrence;
    }

    public void setLastOccurrence(LocalDateTime lastOccurrence) {
        this.lastOccurrence = lastOccurrence;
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
        RootCauseStatistics that = (RootCauseStatistics) o;
        return Objects.equals(eventType, that.eventType) &&
                Objects.equals(triggerCondition, that.triggerCondition);
    }

    @Override
    public int hashCode() {
        return Objects.hash(eventType, triggerCondition);
    }

    @Override
    public String toString() {
        return "RootCauseStatistics{" +
                "id=" + id +
                ", eventType=" + (eventType != null ? eventType.getName() : null) +
                ", triggerCondition='" + triggerCondition + '\'' +
                ", occurrenceCount=" + occurrenceCount +
                ", successCount=" + successCount +
                ", frequency=" + frequency +
                ", lastOccurrence=" + lastOccurrence +
                ", updatedAt=" + updatedAt +
                '}';
    }
}