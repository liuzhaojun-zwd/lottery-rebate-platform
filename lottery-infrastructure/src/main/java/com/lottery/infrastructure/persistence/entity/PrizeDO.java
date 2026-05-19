package com.lottery.infrastructure.persistence.entity;

import java.time.LocalDateTime;

public class PrizeDO {
    private String prizeId;
    private String activityId;
    private String name;
    private String type;
    private Long value;
    private Long totalStock;
    private Long remainStock;
    private Integer probability;
    private Integer status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    public String getPrizeId() { return prizeId; }
    public void setPrizeId(String prizeId) { this.prizeId = prizeId; }
    public String getActivityId() { return activityId; }
    public void setActivityId(String activityId) { this.activityId = activityId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public Long getValue() { return value; }
    public void setValue(Long value) { this.value = value; }
    public Long getTotalStock() { return totalStock; }
    public void setTotalStock(Long totalStock) { this.totalStock = totalStock; }
    public Long getRemainStock() { return remainStock; }
    public void setRemainStock(Long remainStock) { this.remainStock = remainStock; }
    public Integer getProbability() { return probability; }
    public void setProbability(Integer probability) { this.probability = probability; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}