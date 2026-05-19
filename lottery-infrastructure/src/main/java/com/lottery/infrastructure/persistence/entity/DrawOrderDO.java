package com.lottery.infrastructure.persistence.entity;

import java.time.LocalDateTime;

public class DrawOrderDO {
    private String drawId;
    private String userId;
    private String activityId;
    private Long costPoints;
    private String resultPrizeId;
    private String resultType;
    private Long returnPoints;
    private Boolean isGuaranteeHit;
    private LocalDateTime createdAt;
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