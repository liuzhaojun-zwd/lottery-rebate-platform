package com.lottery.domain.lottery.service;

import com.lottery.domain.lottery.model.DrawResult;
import com.lottery.domain.lottery.model.GuaranteeCounter;
import com.lottery.domain.prize.model.Prize;
import com.lottery.domain.prize.model.PrizePool;
import com.lottery.domain.prize.model.UnlockRule;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 活动池管理器 — Copy-On-Write 热更新
 *
 * 运营改配置 → DB更新 → Kafka事件 → ConfigReloader消费
 * → 重新构造 ActivityPool → COW 替换 volatile 引用
 */
public class ActivityPoolManager {

    /**
     * 活动池 — 单个活动的完整配置快照
     */
    public static class ActivityPool {
        private final String activityId;
        private final Long costPoints;                    // 单次抽奖消耗积分
        private final ProbabilityEngine probabilityEngine;
        private final Map<String, Integer> guaranteeThresholdMapping;
        private final Map<String, UnlockRule> unlockRules;
        private final Prize guaranteePrize;
        private final List<Prize> allPrizes;
        private final long version;

        public ActivityPool(String activityId, Long costPoints,
                            ProbabilityEngine probabilityEngine,
                            Map<String, Integer> guaranteeThresholdMapping,
                            Map<String, UnlockRule> unlockRules,
                            Prize guaranteePrize,
                            List<Prize> allPrizes,
                            long version) {
            this.activityId = activityId;
            this.costPoints = costPoints;
            this.probabilityEngine = probabilityEngine;
            this.guaranteeThresholdMapping = guaranteeThresholdMapping;
            this.unlockRules = unlockRules;
            this.guaranteePrize = guaranteePrize;
            this.allPrizes = allPrizes;
            this.version = version;
        }

        public String getActivityId() { return activityId; }
        public Long getCostPoints() { return costPoints; }
        public ProbabilityEngine getProbabilityEngine() { return probabilityEngine; }
        public Map<String, Integer> getGuaranteeThresholdMapping() { return guaranteeThresholdMapping; }
        public Map<String, UnlockRule> getUnlockRules() { return unlockRules; }
        public Prize getGuaranteePrize() { return guaranteePrize; }
        public List<Prize> getAllPrizes() { return allPrizes; }
        public long getVersion() { return version; }
    }

    private volatile Map<String, ActivityPool> pools = new ConcurrentHashMap<>();

    /**
     * 获取活动的池配置（线程安全，volatile + COW）
     */
    public ActivityPool getPool(String activityId) {
        return pools.get(activityId);
    }

    /**
     * 热更新 — 整体替换活动池
     */
    public void updatePool(String activityId, ActivityPool newPool) {
        Map<String, ActivityPool> newPools = new HashMap<>(pools);
        newPools.put(activityId, newPool);
        this.pools = Collections.unmodifiableMap(newPools);
    }

    /**
     * 移除活动池
     */
    public void removePool(String activityId) {
        Map<String, ActivityPool> newPools = new HashMap<>(pools);
        newPools.remove(activityId);
        this.pools = Collections.unmodifiableMap(newPools);
    }

    /**
     * 获取所有活动ID
     */
    public Set<String> getActiveActivityIds() {
        return pools.keySet();
    }

    public int poolCount() {
        return pools.size();
    }
}