package com.lottery.infrastructure.persistence.entity;

import java.time.LocalDateTime;

public class GuaranteeCounterDO {
    private Long id;
    private String userId;
    private String activityId;
    private Integer currentCount;
    private LocalDateTime lastDrawAt;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getActivityId() { return activityId; }
    public void setActivityId(String activityId) { this.activityId = activityId; }
    public Integer getCurrentCount() { return currentCount; }
    public void setCurrentCount(Integer currentCount) { this.currentCount = currentCount; }
    public LocalDateTime getLastDrawAt() { return lastDrawAt; }
    public void setLastDrawAt(LocalDateTime lastDrawAt) { this.lastDrawAt = lastDrawAt; }
}