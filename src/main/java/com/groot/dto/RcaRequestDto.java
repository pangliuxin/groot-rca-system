package com.groot.dto;

import com.fasterxml.jackson.annotation.JsonFormat;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.Set;

/**
 * 根因分析请求DTO
 */
public class RcaRequestDto {
    
    @NotEmpty(message = "初始告警服务列表不能为空")
    @Size(max = 100, message = "初始告警服务数量不能超过100个")
    private Set<String> initialAlertServices;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime triggerTime;
    
    @Size(max = 100, message = "创建者名称长度不能超过100个字符")
    private String createdBy;
    
    @Size(max = 500, message = "描述长度不能超过500个字符")
    private String description;
    
    // 可选的分析参数
    private Integer lookbackMinutes;
    private Integer maxResults;
    private Double confidenceThreshold;
    
    public RcaRequestDto() {}
    
    public RcaRequestDto(Set<String> initialAlertServices, LocalDateTime triggerTime) {
        this.initialAlertServices = initialAlertServices;
        this.triggerTime = triggerTime;
    }
    
    // Getters and Setters
    public Set<String> getInitialAlertServices() {
        return initialAlertServices;
    }
    
    public void setInitialAlertServices(Set<String> initialAlertServices) {
        this.initialAlertServices = initialAlertServices;
    }
    
    public LocalDateTime getTriggerTime() {
        return triggerTime;
    }
    
    public void setTriggerTime(LocalDateTime triggerTime) {
        this.triggerTime = triggerTime;
    }
    
    public String getCreatedBy() {
        return createdBy;
    }
    
    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public Integer getLookbackMinutes() {
        return lookbackMinutes;
    }
    
    public void setLookbackMinutes(Integer lookbackMinutes) {
        this.lookbackMinutes = lookbackMinutes;
    }
    
    public Integer getMaxResults() {
        return maxResults;
    }
    
    public void setMaxResults(Integer maxResults) {
        this.maxResults = maxResults;
    }
    
    public Double getConfidenceThreshold() {
        return confidenceThreshold;
    }
    
    public void setConfidenceThreshold(Double confidenceThreshold) {
        this.confidenceThreshold = confidenceThreshold;
    }
    
    @Override
    public String toString() {
        return "RcaRequestDto{" +
                "initialAlertServices=" + initialAlertServices +
                ", triggerTime=" + triggerTime +
                ", createdBy='" + createdBy + '\'' +
                ", description='" + description + '\'' +
                ", lookbackMinutes=" + lookbackMinutes +
                ", maxResults=" + maxResults +
                ", confidenceThreshold=" + confidenceThreshold +
                '}';
    }
}