package com.lottery.domain.prize.model;

/**
 * 奖品解锁规则 — 值对象
 * 互斥：连续抽奖解锁 OR 积分阈值解锁，满足任一条件即解锁
 */
public class UnlockRule {

    private String prizeId;
    private String ruleType;          // CONTINUOUS_DRAW / POINT_THRESHOLD
    private Integer requiredCount;    // 连续抽奖次数（ruleType=CONTINUOUS_DRAW）
    private Long requiredBalance;     // 所需积分余额（ruleType=POINT_THRESHOLD）

    public UnlockRule() {}

    public UnlockRule(String prizeId, String ruleType, Integer requiredCount) {
        this.prizeId = prizeId;
        this.ruleType = ruleType;
        this.requiredCount = requiredCount;
    }

    public UnlockRule(String prizeId, String ruleType, Long requiredBalance) {
        this.prizeId = prizeId;
        this.ruleType = ruleType;
        this.requiredBalance = requiredBalance;
    }

    /**
     * 判断是否满足解锁条件
     * @param currentCount 当前累计抽奖次数
     * @param currentBalance 当前积分余额
     * @return true=已解锁
     */
    public boolean isUnlocked(int currentCount, long currentBalance) {
        if ("CONTINUOUS_DRAW".equals(ruleType)) {
            return currentCount >= requiredCount;
        } else if ("POINT_THRESHOLD".equals(ruleType)) {
            return currentBalance >= requiredBalance;
        }
        return false;
    }

    // ---- getters/setters ----
    public String getPrizeId() { return prizeId; }
    public void setPrizeId(String prizeId) { this.prizeId = prizeId; }
    public String getRuleType() { return ruleType; }
    public void setRuleType(String ruleType) { this.ruleType = ruleType; }
    public Integer getRequiredCount() { return requiredCount; }
    public void setRequiredCount(Integer requiredCount) { this.requiredCount = requiredCount; }
    public Long getRequiredBalance() { return requiredBalance; }
    public void setRequiredBalance(Long requiredBalance) { this.requiredBalance = requiredBalance; }
}