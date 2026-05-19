package com.lottery.domain.prize.model;

import java.time.LocalDateTime;

/**
 * 奖品 — 聚合根
 */
public class Prize {

    private String prizeId;
    private String activityId;
    private String name;
    private String type;             // POINT_RETURN / THANKS / COUPON / PHYSICAL / GUARANTEE
    private Long value;              // 积分返还值 / 优惠券面额 / 保底奖价值
    private Long totalStock;         // 总库存
    private Long remainStock;        // 剩余库存
    private Integer probability;     // 基准概率（万分比，如 500 = 5%）
    private Integer status;          // 0-启用 1-停用
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Prize() {}

    public boolean hasStock() {
        return remainStock != null && remainStock > 0;
    }

    public void deductStock() {
        if (remainStock > 0) {
            remainStock--;
        }
    }

    // ---- getters/setters ----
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