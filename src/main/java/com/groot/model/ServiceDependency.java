package com.groot.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import javax.persistence.*;
import javax.validation.constraints.DecimalMax;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 服务依赖关系实体类
 * 表示服务之间的依赖关系
 */
@Entity
@Table(name = "service_dependencies")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ServiceDependency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "源服务不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_service_id", nullable = false)
    private Service sourceService;

    @NotNull(message = "目标服务不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "target_service_id", nullable = false)
    private Service targetService;

    @Size(max = 50, message = "依赖类型长度不能超过50个字符")
    @Column(name = "dependency_type")
    private String dependencyType = "SERVICE_CALL";

    @DecimalMin(value = "0.0", message = "权重不能小于0")
    @DecimalMax(value = "10.0", message = "权重不能大于10")
    @Column(name = "weight", precision = 3, scale = 2)
    private BigDecimal weight = BigDecimal.ONE;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public ServiceDependency() {
    }

    public ServiceDependency(Service sourceService, Service targetService) {
        this.sourceService = sourceService;
        this.targetService = targetService;
    }

    public ServiceDependency(Service sourceService, Service targetService, String dependencyType, BigDecimal weight) {
        this.sourceService = sourceService;
        this.targetService = targetService;
        this.dependencyType = dependencyType;
        this.weight = weight;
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

    public Service getSourceService() {
        return sourceService;
    }

    public void setSourceService(Service sourceService) {
        this.sourceService = sourceService;
    }

    public Service getTargetService() {
        return targetService;
    }

    public void setTargetService(Service targetService) {
        this.targetService = targetService;
    }

    public String getDependencyType() {
        return dependencyType;
    }

    public void setDependencyType(String dependencyType) {
        this.dependencyType = dependencyType;
    }

    public BigDecimal getWeight() {
        return weight;
    }

    public void setWeight(BigDecimal weight) {
        this.weight = weight;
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
        ServiceDependency that = (ServiceDependency) o;
        return Objects.equals(sourceService, that.sourceService) &&
                Objects.equals(targetService, that.targetService);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sourceService, targetService);
    }

    @Override
    public String toString() {
        return "ServiceDependency{" +
                "id=" + id +
                ", sourceService=" + (sourceService != null ? sourceService.getServiceName() : null) +
                ", targetService=" + (targetService != null ? targetService.getServiceName() : null) +
                ", dependencyType='" + dependencyType + '\'' +
                ", weight=" + weight +
                ", createdAt=" + createdAt +
                ", updatedAt=" + updatedAt +
                '}';
    }
}