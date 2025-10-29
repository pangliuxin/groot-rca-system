package com.groot.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.Objects;

/**
 * 事件属性值实体类
 * 存储事件的具体属性值
 */
@Entity
@Table(name = "event_properties")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class EventProperty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "事件不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @NotBlank(message = "属性名称不能为空")
    @Size(max = 100, message = "属性名称长度不能超过100个字符")
    @Column(name = "property_name", nullable = false)
    private String propertyName;

    @Column(name = "property_value", columnDefinition = "TEXT")
    private String propertyValue;

    public EventProperty() {
    }

    public EventProperty(Event event, String propertyName, String propertyValue) {
        this.event = event;
        this.propertyName = propertyName;
        this.propertyValue = propertyValue;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public String getPropertyName() {
        return propertyName;
    }

    public void setPropertyName(String propertyName) {
        this.propertyName = propertyName;
    }

    public String getPropertyValue() {
        return propertyValue;
    }

    public void setPropertyValue(String propertyValue) {
        this.propertyValue = propertyValue;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EventProperty that = (EventProperty) o;
        return Objects.equals(event, that.event) &&
                Objects.equals(propertyName, that.propertyName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(event, propertyName);
    }

    @Override
    public String toString() {
        return "EventProperty{" +
                "id=" + id +
                ", propertyName='" + propertyName + '\'' +
                ", propertyValue='" + propertyValue + '\'' +
                '}';
    }
}