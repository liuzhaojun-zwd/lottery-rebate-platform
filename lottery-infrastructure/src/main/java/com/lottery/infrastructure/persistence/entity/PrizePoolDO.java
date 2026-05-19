package com.lottery.infrastructure.persistence.entity;

public class PrizePoolDO {
    private Long poolId;
    private String activityId;
    private Long version;
    public Long getPoolId() { return poolId; }
    public void setPoolId(Long poolId) { this.poolId = poolId; }
    public String getActivityId() { return activityId; }
    public void setActivityId(String activityId) { this.activityId = activityId; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}