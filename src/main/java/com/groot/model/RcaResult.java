package com.groot.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * 根因分析结果实体类
 * 表示根因分析的排序结果
 */
@Entity
@Table(name = "rca_results")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class RcaResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "会话ID不能为空")
    @Size(max = 100, message = "会话ID长度不能超过100个字符")
    @Column(name = "session_id", nullable = false)
    private String sessionId;

    @NotNull(message = "事件不能为空")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @Positive(message = "排名位置必须为正数")
    @Column(name = "rank_position", nullable = false)
    private Integer rankPosition;

    @NotNull(message = "GrootRank分数不能为空")
    @DecimalMin(value = "0.0", message = "GrootRank分数不能小于0")
    @Column(name = "groot_rank_score", precision = 10, scale = 8, nullable = false)
    private BigDecimal grootRankScore;

    @Min(value = 0, message = "访问距离不能小于0")
    @Column(name = "access_distance")
    private Integer accessDistance;

    @DecimalMin(value = "0.0", message = "历史频率不能小于0")
    @DecimalMax(value = "1.0", message = "历史频率不能大于1")
    @Column(name = "historical_frequency", precision = 5, scale = 4)
    private BigDecimal historicalFrequency;

    @NotNull(message = "最终分数不能为空")
    @DecimalMin(value = "0.0", message = "最终分数不能小于0")
    @Column(name = "final_score", precision = 10, scale = 8, nullable = false)
    private BigDecimal finalScore;

    @Column(name = "is_root_cause", nullable = false)
    private Boolean isRootCause = false;

    @Column(name = "explanation", columnDefinition = "TEXT")
    private String explanation;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public RcaResult() {
    }

    public RcaResult(String sessionId, Event event, Integer rankPosition, BigDecimal grootRankScore, BigDecimal finalScore) {
        this.sessionId = sessionId;
        this.event = event;
        this.rankPosition = rankPosition;
        this.grootRankScore = grootRankScore;
        this.finalScore = finalScore;
    }

    public RcaResult(String sessionId, Event event, Integer rankPosition, BigDecimal grootRankScore, 
                    Integer accessDistance, BigDecimal historicalFrequency, BigDecimal finalScore) {
        this.sessionId = sessionId;
        this.event = event;
        this.rankPosition = rankPosition;
        this.grootRankScore = grootRankScore;
        this.accessDistance = accessDistance;
        this.historicalFrequency = historicalFrequency;
        this.finalScore = finalScore;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    /**
     * 检查是否为Top-K结果
     */
    public boolean isTopK(int k) {
        return rankPosition != null && rankPosition <= k;
    }

    /**
     * 获取结果的详细描述
     */
    public String getDetailedDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append("事件: ").append(event.getEventType().getName())
          .append(" 在服务 ").append(event.getService().getServiceName())
          .append(", 排名: ").append(rankPosition)
          .append(", GrootRank分数: ").append(grootRankScore)
          .append(", 最终分数: ").append(finalScore);
        
        if (accessDistance != null) {
            sb.append(", 访问距离: ").append(accessDistance);
        }
        
        if (historicalFrequency != null) {
            sb.append(", 历史频率: ").append(historicalFrequency);
        }
        
        return sb.toString();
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

    public Event getEvent() {
        return event;
    }

    public void setEvent(Event event) {
        this.event = event;
    }

    public Integer getRankPosition() {
        return rankPosition;
    }

    public void setRankPosition(Integer rankPosition) {
        this.rankPosition = rankPosition;
    }

    public BigDecimal getGrootRankScore() {
        return grootRankScore;
    }

    public void setGrootRankScore(BigDecimal grootRankScore) {
        this.grootRankScore = grootRankScore;
    }

    public Integer getAccessDistance() {
        return accessDistance;
    }

    public void setAccessDistance(Integer accessDistance) {
        this.accessDistance = accessDistance;
    }

    public BigDecimal getHistoricalFrequency() {
        return historicalFrequency;
    }

    public void setHistoricalFrequency(BigDecimal historicalFrequency) {
        this.historicalFrequency = historicalFrequency;
    }

    public BigDecimal getFinalScore() {
        return finalScore;
    }

    public void setFinalScore(BigDecimal finalScore) {
        this.finalScore = finalScore;
    }

    public Boolean getIsRootCause() {
        return isRootCause;
    }

    public void setIsRootCause(Boolean isRootCause) {
        this.isRootCause = isRootCause;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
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
        RcaResult rcaResult = (RcaResult) o;
        return Objects.equals(sessionId, rcaResult.sessionId) &&
                Objects.equals(event, rcaResult.event);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sessionId, event);
    }

    @Override
    public String toString() {
        return "RcaResult{" +
                "id=" + id +
                ", sessionId='" + sessionId + '\'' +
                ", event=" + (event != null ? event.getEventKey() : null) +
                ", rankPosition=" + rankPosition +
                ", grootRankScore=" + grootRankScore +
                ", accessDistance=" + accessDistance +
                ", historicalFrequency=" + historicalFrequency +
                ", finalScore=" + finalScore +
                ", isRootCause=" + isRootCause +
                ", explanation='" + explanation + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}