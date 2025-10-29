package com.groot.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * 根因分析会话实体类
 * 表示一次完整的根因分析过程
 */
@Entity
@Table(name = "rca_sessions")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class RcaSession {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "会话ID不能为空")
    @Size(max = 100, message = "会话ID长度不能超过100个字符")
    @Column(name = "session_id", nullable = false, unique = true)
    private String sessionId;

    @NotNull(message = "初始告警服务不能为空")
    @Column(name = "initial_alert_services", columnDefinition = "JSON", nullable = false)
    private String initialAlertServices;

    @NotNull(message = "触发时间不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "trigger_time", nullable = false)
    private LocalDateTime triggerTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "analysis_start_time")
    private LocalDateTime analysisStartTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "analysis_end_time")
    private LocalDateTime analysisEndTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private SessionStatus status = SessionStatus.RUNNING;

    @Column(name = "total_events_count")
    private Integer totalEventsCount = 0;

    @Column(name = "total_services_count")
    private Integer totalServicesCount = 0;

    @Column(name = "execution_time_ms")
    private Long executionTimeMs;

    @Size(max = 100, message = "创建者长度不能超过100个字符")
    @Column(name = "created_by")
    private String createdBy;

    // 分析结果
    @OneToMany(mappedBy = "sessionId", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<RcaResult> results = new ArrayList<>();

    /**
     * 会话状态枚举
     */
    public enum SessionStatus {
        RUNNING("运行中"),
        COMPLETED("已完成"),
        FAILED("失败");

        private final String description;

        SessionStatus(String description) {
            this.description = description;
        }

        public String getDescription() {
            return description;
        }
    }

    public RcaSession() {
    }

    public RcaSession(String sessionId, String initialAlertServices, LocalDateTime triggerTime) {
        this.sessionId = sessionId;
        this.initialAlertServices = initialAlertServices;
        this.triggerTime = triggerTime;
        this.analysisStartTime = LocalDateTime.now();
    }

    /**
     * 标记会话开始
     */
    public void markStarted() {
        this.analysisStartTime = LocalDateTime.now();
        this.status = SessionStatus.RUNNING;
    }

    /**
     * 标记会话完成
     */
    public void markCompleted() {
        this.analysisEndTime = LocalDateTime.now();
        this.status = SessionStatus.COMPLETED;
        if (this.analysisStartTime != null) {
            this.executionTimeMs = java.time.Duration.between(this.analysisStartTime, this.analysisEndTime).toMillis();
        }
    }

    /**
     * 标记会话失败
     */
    public void markFailed() {
        this.analysisEndTime = LocalDateTime.now();
        this.status = SessionStatus.FAILED;
        if (this.analysisStartTime != null) {
            this.executionTimeMs = java.time.Duration.between(this.analysisStartTime, this.analysisEndTime).toMillis();
        }
    }

    /**
     * 检查会话是否正在运行
     */
    public boolean isRunning() {
        return status == SessionStatus.RUNNING;
    }

    /**
     * 检查会话是否已完成
     */
    public boolean isCompleted() {
        return status == SessionStatus.COMPLETED;
    }

    /**
     * 检查会话是否失败
     */
    public boolean isFailed() {
        return status == SessionStatus.FAILED;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSessionId() {
        return sessionId;
    }

    public void setSessionId(String sessionId) {
        this.sessionId = sessionId;
    }

    public String getInitialAlertServices() {
        return initialAlertServices;
    }

    public void setInitialAlertServices(String initialAlertServices) {
        this.initialAlertServices = initialAlertServices;
    }

    public LocalDateTime getTriggerTime() {
        return triggerTime;
    }

    public void setTriggerTime(LocalDateTime triggerTime) {
        this.triggerTime = triggerTime;
    }

    public LocalDateTime getAnalysisStartTime() {
        return analysisStartTime;
    }

    public void setAnalysisStartTime(LocalDateTime analysisStartTime) {
        this.analysisStartTime = analysisStartTime;
    }

    public LocalDateTime getAnalysisEndTime() {
        return analysisEndTime;
    }

    public void setAnalysisEndTime(LocalDateTime analysisEndTime) {
        this.analysisEndTime = analysisEndTime;
    }

    public SessionStatus getStatus() {
        return status;
    }

    public void setStatus(SessionStatus status) {
        this.status = status;
    }

    public Integer getTotalEventsCount() {
        return totalEventsCount;
    }

    public void setTotalEventsCount(Integer totalEventsCount) {
        this.totalEventsCount = totalEventsCount;
    }

    public Integer getTotalServicesCount() {
        return totalServicesCount;
    }

    public void setTotalServicesCount(Integer totalServicesCount) {
        this.totalServicesCount = totalServicesCount;
    }

    public Long getExecutionTimeMs() {
        return executionTimeMs;
    }

    public void setExecutionTimeMs(Long executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public List<RcaResult> getResults() {
        return results;
    }

    public void setResults(List<RcaResult> results) {
        this.results = results;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        RcaSession that = (RcaSession) o;
        return Objects.equals(sessionId, that.sessionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sessionId);
    }

    @Override
    public String toString() {
        return "RcaSession{" +
                "id=" + id +
                ", sessionId='" + sessionId + '\'' +
                ", initialAlertServices='" + initialAlertServices + '\'' +
                ", triggerTime=" + triggerTime +
                ", analysisStartTime=" + analysisStartTime +
                ", analysisEndTime=" + analysisEndTime +
                ", status=" + status +
                ", totalEventsCount=" + totalEventsCount +
                ", totalServicesCount=" + totalServicesCount +
                ", executionTimeMs=" + executionTimeMs +
                ", createdBy='" + createdBy + '\'' +
                '}';
    }
}