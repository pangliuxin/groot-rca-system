package com.groot.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 服务实体类
 * 表示微服务系统中的一个服务
 */
@Entity
@Table(name = "services")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Service {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "服务名称不能为空")
    @Size(max = 255, message = "服务名称长度不能超过255个字符")
    @Column(name = "service_name", nullable = false, unique = true)
    private String serviceName;

    @Size(max = 100, message = "服务类型长度不能超过100个字符")
    @Column(name = "service_type")
    private String serviceType;

    @Size(max = 100, message = "技术栈长度不能超过100个字符")
    @Column(name = "tech_stack")
    private String techStack;

    @Size(max = 50, message = "数据中心长度不能超过50个字符")
    @Column(name = "data_center")
    private String dataCenter;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    // 上游依赖服务
    @OneToMany(mappedBy = "sourceService", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ServiceDependency> upstreamDependencies = new ArrayList<>();

    // 下游依赖服务
    @OneToMany(mappedBy = "targetService", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ServiceDependency> downstreamDependencies = new ArrayList<>();

    // 服务相关的事件
    @OneToMany(mappedBy = "service", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Event> events = new ArrayList<>();

    public Service() {
    }

    public Service(String serviceName) {
        this.serviceName = serviceName;
    }

    public Service(String serviceName, String serviceType, String techStack, String dataCenter) {
        this.serviceName = serviceName;
        this.serviceType = serviceType;
        this.techStack = techStack;
        this.dataCenter = dataCenter;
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

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getServiceType() {
        return serviceType;
    }

    public void setServiceType(String serviceType) {
        this.serviceType = serviceType;
    }

    public String getTechStack() {
        return techStack;
    }

    public void setTechStack(String techStack) {
        this.techStack = techStack;
    }

    public String getDataCenter() {
        return dataCenter;
    }

    public void setDataCenter(String dataCenter) {
        this.dataCenter = dataCenter;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public List<ServiceDependency> getUpstreamDependencies() {
        return upstreamDependencies;
    }

    public void setUpstreamDependencies(List<ServiceDependency> upstreamDependencies) {
        this.upstreamDependencies = upstreamDependencies;
    }

    public List<ServiceDependency> getDownstreamDependencies() {
        return downstreamDependencies;
    }

    public void setDownstreamDependencies(List<ServiceDependency> downstreamDependencies) {
        this.downstreamDependencies = downstreamDependencies;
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
        Service service = (Service) o;
        return Objects.equals(serviceName, service.serviceName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(serviceName);
    }

    @Override
    public String toString() {
        return "Service{" +
                "id=" + id +
                ", serviceName='" + serviceName + '\'' +
                ", serviceType='" + serviceType + '\'' +
                ", techStack='" + techStack + '\'' +
                ", dataCenter='" + dataCenter + '\'' +
                ", description='" + description + '\'' +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}