package com.lottery.domain.lottery.model;

import java.time.LocalDateTime;

/**
 * 抽奖订单 — 聚合根
 */
public class DrawOrder {

    private String drawId;
    private String userId;
    private String activityId;
    private Long costPoints;           // 本次消耗积分
    private String resultPrizeId;      // 中奖奖品ID
    private String resultType;         // 抽奖结果类型（对应奖品类型）
    private Long returnPoints;         // 返还积分（如有）
    private Boolean isGuaranteeHit;    // 是否触发保底
    private LocalDateTime createdAt;

    public DrawOrder() {}

    public DrawOrder(String drawId, String userId, String activityId, Long costPoints,
                     String resultPrizeId, String resultType, Long returnPoints,
                     boolean isGuaranteeHit) {
        this.drawId = drawId;
        this.userId = userId;
        this.activityId = activityId;
        this.costPoints = costPoints;
        this.resultPrizeId = resultPrizeId;
        this.resultType = resultType;
        this.returnPoints = returnPoints;
        this.isGuaranteeHit = isGuaranteeHit;
        this.createdAt = LocalDateTime.now();
    }

    // ---- getters/setters ----
    public String getDrawId() { return drawId; }
    public void setDrawId(String drawId) { this.drawId = drawId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getActivityId() { return activityId; }
    public void setActivityId(String activityId) { this.activityId = activityId; }
    public Long getCostPoints() { return costPoints; }
    public void setCostPoints(Long costPoints) { this.costPoints = costPoints; }
    public String getResultPrizeId() { return resultPrizeId; }
    public void setResultPrizeId(String resultPrizeId) { this.resultPrizeId = resultPrizeId; }
    public String getResultType() { return resultType; }
    public void setResultType(String resultType) { this.resultType = resultType; }
    public Long getReturnPoints() { return returnPoints; }
    public void setReturnPoints(Long returnPoints) { this.returnPoints = returnPoints; }
    public Boolean getIsGuaranteeHit() { return isGuaranteeHit; }
    public void setIsGuaranteeHit(Boolean isGuaranteeHit) { this.isGuaranteeHit = isGuaranteeHit; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}