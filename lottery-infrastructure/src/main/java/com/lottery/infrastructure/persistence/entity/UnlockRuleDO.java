package com.lottery.infrastructure.persistence.entity;

public class UnlockRuleDO {
    private Long id;
    private String activityId;
    private String prizeId;
    private String ruleType;
    private Integer requiredCount;
    private Long requiredBalance;
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getActivityId() { return activityId; }
    public void setActivityId(String activityId) { this.activityId = activityId; }
    public String getPrizeId() { return prizeId; }
    public void setPrizeId(String prizeId) { this.prizeId = prizeId; }
    public String getRuleType() { return ruleType; }
    public void setRuleType(String ruleType) { this.ruleType = ruleType; }
    public Integer getRequiredCount() { return requiredCount; }
    public void setRequiredCount(Integer requiredCount) { this.requiredCount = requiredCount; }
    public Long getRequiredBalance() { return requiredBalance; }
    public void setRequiredBalance(Long requiredBalance) { this.requiredBalance = requiredBalance; }
}