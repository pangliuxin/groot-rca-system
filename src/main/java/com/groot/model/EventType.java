package com.groot.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 事件类型实体类
 * 定义事件的类型、属性和检测方式
 */
@Entity
@Table(name = "event_types")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class EventType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "事件类型名称不能为空")
    @Size(max = 100, message = "事件类型名称长度不能超过100个字符")
    @Column(name = "name", nullable = false, unique = true)
    private String name;

    @NotNull(message = "事件类别不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private EventCategory category;

    @Positive(message = "回溯时间必须为正数")
    @Column(name = "lookback_period_minutes", nullable = false)
    private Integer lookbackPeriodMinutes = 60;

    @Size(max = 100, message = "检测技术长度不能超过100个字符")
    @Column(name = "detection_technique")
    private String detectionTechnique;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // 事件类型的属性定义
    @OneToMany(mappedBy = "eventType", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<EventTypeProperty> properties = new ArrayList<>();

    // 该类型的事件实例
    @OneToMany(mappedBy = "eventType", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Event> events = new ArrayList<>();

    /**
     * 事件类别枚举
     */
    public enum EventCategory {
        PERFORMANCE_METRICS("性能指标"),
        STATUS_LOGS("状态日志"),
        DEVELOPER_ACTIVITIES("开发者活动");

        private final String description;

        EventCategory(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public EventType() {
    }

    public EventType(String name, EventCategory category) {
        this.name = name;
        this.category = category;
    }

    public EventType(String name, EventCategory category, Integer lookbackPeriodMinutes, String detectionTechnique) {
        this.name = name;
        this.category = category;
        this.lookbackPeriodMinutes = lookbackPeriodMinutes;
        this.detectionTechnique = detectionTechnique;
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

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public EventCategory getCategory() {
        return category;
    }

    public void setCategory(EventCategory category) {
        this.category = category;
    }

    public Integer getLookbackPeriodMinutes() {
        return lookbackPeriodMinutes;
    }

    public void setLookbackPeriodMinutes(Integer lookbackPeriodMinutes) {
        this.lookbackPeriodMinutes = lookbackPeriodMinutes;
    }

    public String getDetectionTechnique() {
        return detectionTechnique;
    }

    public void setDetectionTechnique(String detectionTechnique) {
        this.detectionTechnique = detectionTechnique;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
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

    public List<EventTypeProperty> getProperties() {
        return properties;
    }

    public void setProperties(List<EventTypeProperty> properties) {
        this.properties = properties;
    }

    public List<Event> getEvents() {
        return events;
    }

    public void setEvents(List<Event> events) {
        this.events = events;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EventType eventType = (EventType) o;
        return Objects.equals(name, eventType.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return "EventType{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", category=" + category +
                ", lookbackPeriodMinutes=" + lookbackPeriodMinutes +
                ", detectionTechnique='" + detectionTechnique + '\'' +
                ", description='" + description + '\'' +
                ", isActive=" + isActive +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}