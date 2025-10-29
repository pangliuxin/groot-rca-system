package com.groot.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Objects;

/**
 * 事件类型属性定义实体类
 * 定义事件类型的属性结构
 */
@Entity
@Table(name = "event_type_properties")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class EventTypeProperty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "事件类型不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_type_id", nullable = false)
    private EventType eventType;

    @NotBlank(message = "属性名称不能为空")
    @Size(max = 100, message = "属性名称长度不能超过100个字符")
    @Column(name = "property_name", nullable = false)
    private String propertyName;

    @NotNull(message = "属性类型不能为空")
    @Enumerated(EnumType.STRING)
    @Column(name = "property_type", nullable = false)
    private PropertyType propertyType;

    @Column(name = "is_required", nullable = false)
    private Boolean isRequired = false;

    @Column(name = "default_value", columnDefinition = "TEXT")
    private String defaultValue;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    /**
     * 属性类型枚举
     */
    public enum PropertyType {
        STRING("字符串"),
        INTEGER("整数"),
        FLOAT("浮点数"),
        BOOLEAN("布尔值"),
        TIMESTAMP("时间戳");

        private final String description;

        PropertyType(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public EventTypeProperty() {
    }

    public EventTypeProperty(EventType eventType, String propertyName, PropertyType propertyType) {
        this.eventType = eventType;
        this.propertyName = propertyName;
        this.propertyType = propertyType;
    }

    public EventTypeProperty(EventType eventType, String propertyName, PropertyType propertyType, Boolean isRequired) {
        this.eventType = eventType;
        this.propertyName = propertyName;
        this.propertyType = propertyType;
        this.isRequired = isRequired;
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

    public String getPropertyName() {
        return propertyName;
    }

    public void setPropertyName(String propertyName) {
        this.propertyName = propertyName;
    }

    public PropertyType getPropertyType() {
        return propertyType;
    }

    public void setPropertyType(PropertyType propertyType) {
        this.propertyType = propertyType;
    }

    public Boolean getIsRequired() {
        return isRequired;
    }

    public void setIsRequired(Boolean isRequired) {
        this.isRequired = isRequired;
    }

    public String getDefaultValue() {
        return defaultValue;
    }

    public void setDefaultValue(String defaultValue) {
        this.defaultValue = defaultValue;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EventTypeProperty that = (EventTypeProperty) o;
        return Objects.equals(eventType, that.eventType) &&
                Objects.equals(propertyName, that.propertyName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(eventType, propertyName);
    }

    @Override
    public String toString() {
        return "EventTypeProperty{" +
                "id=" + id +
                ", propertyName='" + propertyName + '\'' +
                ", propertyType=" + propertyType +
                ", isRequired=" + isRequired +
                ", defaultValue='" + defaultValue + '\'' +
                ", description='" + description + '\'' +
                '}';
    }
}