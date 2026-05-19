package com.lottery.domain.prize.model;

import java.util.List;

/**
 * 奖品池 — 活动下的奖品集合，含概率配置
 */
public class PrizePool {

    private Long poolId;
    private String activityId;
    private List<Prize> prizes;       // 该活动的所有奖品
    private Long version;             // 乐观锁/版本号（用于热更新判断）

    public PrizePool() {}

    public PrizePool(String activityId, List<Prize> prizes) {
        this.activityId = activityId;
        this.prizes = prizes;
        this.version = 0L;
    }

    /**
     * 已启用的非保底奖品列表
     */
    public List<Prize> activePrizes() {
        return prizes.stream()
                .filter(p -> p.getStatus() == 0 && !"GUARANTEE".equals(p.getType()))
                .toList();
    }

    /**
     * 保底奖品
     */
    public Prize guaranteePrize() {
        return prizes.stream()
                .filter(p -> "GUARANTEE".equals(p.getType()) && p.getStatus() == 0)
                .findFirst().orElse(null);
    }

    // ---- getters/setters ----
    public Long getPoolId() { return poolId; }
    public void setPoolId(Long poolId) { this.poolId = poolId; }
    public String getActivityId() { return activityId; }
    public void setActivityId(String activityId) { this.activityId = activityId; }
    public List<Prize> getPrizes() { return prizes; }
    public void setPrizes(List<Prize> prizes) { this.prizes = prizes; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
}