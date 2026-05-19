package com.lottery.domain.lottery.model;

import java.time.LocalDateTime;

/**
 * 保底计数器 — 聚合根
 * 全局累计，触发后清零
 */
public class GuaranteeCounter {

    private Long id;
    private String userId;
    private String activityId;
    private Integer currentCount;      // 当前已累计抽奖次数（无中奖）
    private LocalDateTime lastDrawAt;  // 最近一次抽奖时间

    public GuaranteeCounter() {}

    public GuaranteeCounter(String userId, String activityId) {
        this.userId = userId;
        this.activityId = activityId;
        this.currentCount = 0;
    }

    public void increment() {
        this.currentCount++;
        this.lastDrawAt = LocalDateTime.now();
    }

    public void reset() {
        this.currentCount = 0;
        this.lastDrawAt = LocalDateTime.now();
    }

    // ---- getters/setters ----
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