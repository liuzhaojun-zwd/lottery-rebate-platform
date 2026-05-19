package com.lottery.domain.activity.model;

/**
 * 活动规则 — 值对象
 *
 * 规则类型:
 *   GUARANTEE_THRESHOLD:   保底阈值与积分余额的关联规则
 *   PROBABILITY_CONFIG:    动态概率池配置
 *   SIGN_IN_BONUS:         签到积分配置
 *   RATE_LIMIT:            风控限流阈值
 *   DRAW_COST:             抽奖消耗积分
 */
public class ActivityRule {

    private Long ruleId;
    private String activityId;
    private String ruleType;
    private String params;            // JSON 格式的规则参数
    private Integer status;           // 0-启用 1-停用

    public ActivityRule() {}

    public ActivityRule(String activityId, String ruleType, String params) {
        this.activityId = activityId;
        this.ruleType = ruleType;
        this.params = params;
        this.status = 0;
    }

    // ---- getters/setters ----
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