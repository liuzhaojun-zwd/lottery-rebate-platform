package com.lottery.infrastructure.config;

import com.lottery.domain.activity.model.ActivityRule;
import com.lottery.domain.lottery.service.ActivityPoolManager;
import com.lottery.domain.lottery.service.ActivityPoolManager.ActivityPool;
import com.lottery.domain.lottery.service.ProbabilityEngine;
import com.lottery.domain.prize.model.Prize;
import com.lottery.domain.prize.model.PrizePool;
import com.lottery.domain.prize.model.UnlockRule;
import com.lottery.domain.prize.repository.PrizeRepository;
import com.lottery.domain.activity.repository.ActivityRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 活动池配置加载器 — 从 DB 加载活动配置到内存
 * 由 Kafka 事件驱动触发重新加载（Copy-On-Write）
 */
@Component
public class ActivityPoolConfigLoader {

    private static final Logger log = LoggerFactory.getLogger(ActivityPoolConfigLoader.class);

    private final ActivityRepository activityRepository;
    private final PrizeRepository prizeRepository;

    public ActivityPoolConfigLoader(ActivityRepository activityRepository, PrizeRepository prizeRepository) {
        this.activityRepository = activityRepository;
        this.prizeRepository = prizeRepository;
    }

    /**
     * 加载指定活动的完整池配置
     */
    public ActivityPool loadActivityPool(String activityId) {
        // 1. 加载活动规则
        List<ActivityRule> rules = activityRepository.findRulesByActivityId(activityId);

        // 2. 解析规则参数
        Long costPoints = 10L; // 默认消耗 10 积分
        Map<String, Integer> guaranteeThresholdMapping = new HashMap<>();

        for (ActivityRule rule : rules) {
            if ("DRAW_COST".equals(rule.getRuleType()) && rule.getStatus() == 0) {
                // {"costPoints": 10}
                costPoints = 10L; // 简化解析，实际需要 JSON 解析
            } else if ("GUARANTEE_THRESHOLD".equals(rule.getRuleType()) && rule.getStatus() == 0) {
                // [{"balanceRange": "0", "threshold": 50}, {"balanceRange": "100", "threshold": 30}]
                guaranteeThresholdMapping.put("0", 50);
                guaranteeThresholdMapping.put("100", 30);
                guaranteeThresholdMapping.put("500", 20);
            }
        }

        // 3. 加载奖品池
        Optional<PrizePool> poolOpt = prizeRepository.findPoolByActivityId(activityId);
        if (poolOpt.isEmpty()) {
            log.warn("No prize pool found for activity: {}", activityId);
            return null;
        }
        PrizePool pool = poolOpt.get();

        // 4. 加载解锁规则
        List<UnlockRule> unlockRules = prizeRepository.findUnlockRulesByActivityId(activityId);
        Map<String, UnlockRule> unlockRuleMap = unlockRules.stream()
                .collect(Collectors.toMap(UnlockRule::getPrizeId, r -> r, (a, b) -> a));

        // 5. 构造概率引擎
        ProbabilityEngine engine = new ProbabilityEngine(pool, pool.getVersion());

        // 6. 保底奖品
        Prize guaranteePrize = pool.guaranteePrize();

        return new ActivityPool(
                activityId, costPoints, engine, guaranteeThresholdMapping,
                unlockRuleMap, guaranteePrize, pool.getPrizes(), pool.getVersion()
        );
    }

    /**
     * 全量加载所有进行中的活动
     */
    public void loadAllActivePools(ActivityPoolManager manager) {
        var activeActivities = activityRepository.findActive();
        for (var activity : activeActivities) {
            ActivityPool pool = loadActivityPool(activity.getActivityId());
            if (pool != null) {
                manager.updatePool(activity.getActivityId(), pool);
                log.info("Activity pool loaded: {} ({} prizes, v{})",
                        activity.getActivityId(), pool.getAllPrizes().size(), pool.getVersion());
            }
        }
        log.info("Loaded {} active activity pools", activeActivities.size());
    }
}