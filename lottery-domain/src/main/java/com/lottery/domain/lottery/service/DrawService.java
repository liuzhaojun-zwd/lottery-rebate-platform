package com.lottery.domain.lottery.service;

import com.lottery.domain.lottery.model.DrawOrder;
import com.lottery.domain.lottery.model.DrawResult;
import com.lottery.domain.lottery.model.GuaranteeCounter;
import com.lottery.domain.prize.model.Prize;
import com.lottery.domain.prize.model.UnlockRule;

import java.util.List;
import java.util.Map;

/**
 * 抽奖领域服务 — 核心概率+保底业务逻辑
 *
 * 流程：风控前置(外部) → 积分预扣(外部) → 保底判断 → 概率抽奖 → 解锁过滤
 */
public class DrawService {

    private final ProbabilityEngine probabilityEngine;
    private final List<UnlockRule> unlockRules;
    private final Map<String, Integer> guaranteeThresholdMapping; // 积分区间→保底阈值

    // 连续抽奖解锁时的次数统计（传入值）
    private final int userConsecutiveDrawCount;
    // 当前积分余额
    private final long userBalance;

    public DrawService(ProbabilityEngine probabilityEngine,
                       List<UnlockRule> unlockRules,
                       Map<String, Integer> guaranteeThresholdMapping,
                       int userConsecutiveDrawCount,
                       long userBalance) {
        this.probabilityEngine = probabilityEngine;
        this.unlockRules = unlockRules;
        this.guaranteeThresholdMapping = guaranteeThresholdMapping;
        this.userConsecutiveDrawCount = userConsecutiveDrawCount;
        this.userBalance = userBalance;
    }

    /**
     * 执行抽奖
     * @param guaranteeCounter 保底计数器
     * @param costPoints 本次消耗的积分（用于给"谢谢参与"返回值）
     * @return 抽奖结果
     */
    public DrawResult execute(GuaranteeCounter guaranteeCounter, Long costPoints) {
        // 1. 计算本次保底阈值（基于当前积分余额）
        int threshold = computeThreshold(userBalance);

        // 2. 判断是否触发保底
        if (guaranteeCounter.getCurrentCount() >= threshold) {
            Prize guaranteePrize = getGuaranteePrize();
            if (guaranteePrize != null && guaranteePrize.hasStock()) {
                return buildGuaranteeResult(guaranteePrize, threshold);
            }
        }

        // 3. 未触发保底 → 概率引擎抽奖
        //    先解锁过滤：看当前哪些奖品已解锁
        List<Prize> unlockedPrizes = filterUnlocked(probabilityEngine);

        // 4. 从已解锁奖品中按概率选择
        Prize selected = drawFromAvailable(unlockedPrizes);

        // 5. 返回结果
        String prizeId = selected != null ? selected.getPrizeId() : null;
        String prizeType = selected != null ? selected.getType() : "THANKS";
        String prizeName = selected != null ? selected.getName() : "谢谢参与";
        Long returnPoints = selected != null && "POINT_RETURN".equals(prizeType) && selected.getValue() != null
                ? selected.getValue() : 0L;

        int remaining = threshold - (guaranteeCounter.getCurrentCount() + 1);

        return DrawResult.thanks(remaining);
    }

    /**
     * 保底触发 — 构建保底结果
     */
    private DrawResult buildGuaranteeResult(Prize prize, int threshold) {
        Long returnPoints = "POINT_RETURN".equals(prize.getType()) && prize.getValue() != null
                ? prize.getValue() : 0L;
        return new DrawResult(prize.getPrizeId(), prize.getType(), prize.getName(),
                returnPoints, true, 0);
    }

    /**
     * 根据当前积分余额计算保底阈值
     * 余额越高 → 阈值越低（更容易保底）
     */
    private int computeThreshold(long balance) {
        if (guaranteeThresholdMapping == null || guaranteeThresholdMapping.isEmpty()) {
            return 50; // 默认 50 次
        }
        // 按区间匹配：遍历所有区间，找到第一个匹配的
        // mapping key 格式：balanceLowerBound，如 "0"→50, "100"→30, "500"→20
        int matchedThreshold = 50;
        for (Map.Entry<String, Integer> entry : guaranteeThresholdMapping.entrySet()) {
            long bound = Long.parseLong(entry.getKey());
            if (balance >= bound && entry.getValue() < matchedThreshold) {
                matchedThreshold = entry.getValue();
            }
        }
        return matchedThreshold;
    }

    /**
     * 获取保底奖品
     */
    private Prize getGuaranteePrize() {
        // 保底奖品由外部的 PrizePool 提供
        // 此处简化：从 probabilityEngine 不可得，需外部注入
        return null;
    }

    /**
     * 根据解锁规则过滤已解锁的奖品
     */
    private List<Prize> filterUnlocked(ProbabilityEngine engine) {
        // 实际实现中，所有奖品默认已解锁，除非有解锁规则限制
        // 此处简化：暂不实现复杂解锁过滤
        return List.of();
    }

    /**
     * 从可用奖品中选一个
     */
    private Prize drawFromAvailable(List<Prize> prizes) {
        if (prizes == null || prizes.isEmpty()) {
            return null;
        }
        // 使用 ProbabilityEngine 的 alias 方法重新构造
        double[] weights = prizes.stream()
                .mapToDouble(p -> p.getProbability() != null ? p.getProbability() : 0)
                .toArray();
        if (weights.length == 0) return null;
        VoseAliasMethod alias = new VoseAliasMethod(weights);
        int idx = alias.next();
        return idx < prizes.size() ? prizes.get(idx) : null;
    }
}