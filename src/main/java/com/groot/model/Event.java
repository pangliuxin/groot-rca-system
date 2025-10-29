package com.groot.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import javax.persistence.*;
import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 事件实体类
 * 表示系统中发生的具体事件实例
 * 基于论文中的事件定义: Event = <Service, Type, StartTime, Properties>
 */
@Entity
@Table(name = "events")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "服务不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "service_id", nullable = false)
    private Service service;

    @NotNull(message = "事件类型不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_type_id", nullable = false)
    private EventType eventType;

    @NotNull(message = "开始时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "end_time")
    private LocalDateTime endTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "severity", nullable = false)
    private EventSeverity severity = EventSeverity.MEDIUM;

    @DecimalMin(value = "0.0", message = "置信度分数不能小于0")
    @DecimalMax(value = "1.0", message = "置信度分数不能大于1")
    @Column(name = "confidence_score", precision = 3, scale = 2)
    private BigDecimal confidenceScore = BigDecimal.ONE;

    @Column(name = "raw_data", columnDefinition = "JSON")
    private String rawData;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    // 事件属性值
    @OneToMany(mappedBy = "event", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<EventProperty> properties = new ArrayList<>();

    // 作为源事件的因果链接
    @OneToMany(mappedBy = "sourceEvent", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<EventCausalityLink> outgoingLinks = new ArrayList<>();

    // 作为目标事件的因果链接
    @OneToMany(mappedBy = "targetEvent", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<EventCausalityLink> incomingLinks = new ArrayList<>();

    /**
     * 事件严重程度枚举
     */
    public enum EventSeverity {
        LOW("低"),
        MEDIUM("中"),
        HIGH("高"),
        CRITICAL("严重");

        private final String description;

        EventSeverity(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public Event() {
    }

    public Event(Service service, EventType eventType, LocalDateTime startTime) {
        this.service = service;
        this.eventType = eventType;
        this.startTime = startTime;
    }

    public Event(Service service, EventType eventType, LocalDateTime startTime, EventSeverity severity) {
        this.service = service;
        this.eventType = eventType;
        this.startTime = startTime;
        this.severity = severity;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    /**
     * 获取事件的属性值映射
     */
    public Map<String, String> getPropertyMap() {
        Map<String, String> propertyMap = new HashMap<>();
        for (EventProperty property : properties) {
            propertyMap.put(property.getPropertyName(), property.getPropertyValue());
        }
        return propertyMap;
    }

    /**
     * 设置事件属性值
     */
    public void setProperty(String propertyName, String propertyValue) {
        EventProperty property = properties.stream()
                .filter(p -> p.getPropertyName().equals(propertyName))
                .findFirst()
                .orElse(null);
        
        if (property != null) {
            property.setPropertyValue(propertyValue);
        } else {
            property = new EventProperty();
            property.setEvent(this);
            property.setPropertyName(propertyName);
            property.setPropertyValue(propertyValue);
            properties.add(property);
        }
    }

    /**
     * 获取指定属性的值
     */
    public String getProperty(String propertyName) {
        return properties.stream()
                .filter(p -> p.getPropertyName().equals(propertyName))
                .findFirst()
                .map(EventProperty::getPropertyValue)
                .orElse(null);
    }

    /**
     * 检查是否为悬空节点（没有出度的节点）
     */
    public boolean isDanglingNode() {
        return outgoingLinks.isEmpty();
    }

    /**
     * 获取事件的唯一标识符（用于图算法）
     */
    public String getEventKey() {
        return service.getServiceName() + ":" + eventType.getName() + ":" + startTime.toString();
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Service getService() {
        return service;
    }

    public void setService(Service service) {
        this.service = service;
    }

    public EventType getEventType() {
        return eventType;
    }

    public void setEventType(EventType eventType) {
        this.eventType = eventType;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalDateTime startTime) {
        this.startTime = startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public EventSeverity getSeverity() {
        return severity;
    }

    public void setSeverity(EventSeverity severity) {
        this.severity = severity;
    }

    public BigDecimal getConfidenceScore() {
        return confidenceScore;
    }

    public void setConfidenceScore(BigDecimal confidenceScore) {
        this.confidenceScore = confidenceScore;
    }

    public String getRawData() {
        return rawData;
    }

    public void setRawData(String rawData) {
        this.rawData = rawData;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public List<EventProperty> getProperties() {
        return properties;
    }

    public void setProperties(List<EventProperty> properties) {
        this.properties = properties;
    }

    public List<EventCausalityLink> getOutgoingLinks() {
        return outgoingLinks;
    }

    public void setOutgoingLinks(List<EventCausalityLink> outgoingLinks) {
        this.outgoingLinks = outgoingLinks;
    }

    public List<EventCausalityLink> getIncomingLinks() {
        return incomingLinks;
    }

    public void setIncomingLinks(List<EventCausalityLink> incomingLinks) {
        this.incomingLinks = incomingLinks;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Event event = (Event) o;
        return Objects.equals(id, event.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Event{" +
                "id=" + id +
                ", service=" + (service != null ? service.getServiceName() : null) +
                ", eventType=" + (eventType != null ? eventType.getName() : null) +
                ", startTime=" + startTime +
                ", endTime=" + endTime +
                ", severity=" + severity +
                ", confidenceScore=" + confidenceScore +
                ", createdAt=" + createdAt +
                '}';
    }
}