package com.lottery.infrastructure.persistence.entity;

public class ActivityRuleDO {
    private Long ruleId;
    private String activityId;
    private String ruleType;
    private String params;
    private Integer status;
    public Long getRuleId() { return ruleId; }
    public void setRuleId(Long ruleId) { this.ruleId = ruleId; }
    public String getActivityId() { return activityId; }
    public void setActivityId(String activityId) { this.activityId = activityId; }
    public String getRuleType() { return ruleType; }
    public void setRuleType(String ruleType) { this.ruleType = ruleType; }
    public String getParams() { return params; }
    public void setParams(String params) { this.params = params; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
}