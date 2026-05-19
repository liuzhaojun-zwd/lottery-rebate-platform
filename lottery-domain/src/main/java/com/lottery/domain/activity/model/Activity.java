package com.lottery.domain.activity.model;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 活动 — 聚合根
 */
public class Activity {

    private String activityId;
    private String name;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Integer status;           // 0-草稿 1-进行中 2-已结束 3-已关闭
    private List<ActivityRule> rules;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Activity() {}

    public boolean isActive() {
        if (status == null || status != 1) return false;
        LocalDateTime now = LocalDateTime.now();
        return now.isAfter(startTime) && now.isBefore(endTime);
    }

    public void start() {
        this.status = 1;
    }

    public void end() {
        this.status = 2;
    }

    // ---- getters/setters ----
    public String getActivityId() { return activityId; }
    public void setActivityId(String activityId) { this.activityId = activityId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public List<ActivityRule> getRules() { return rules; }
    public void setRules(List<ActivityRule> rules) { this.rules = rules; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}