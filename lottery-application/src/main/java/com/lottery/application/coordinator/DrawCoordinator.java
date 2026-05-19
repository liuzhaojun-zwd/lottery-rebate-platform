package com.lottery.application.coordinator;

import com.lottery.domain.lottery.model.DrawOrder;
import com.lottery.domain.lottery.model.DrawResult;
import com.lottery.domain.lottery.model.GuaranteeCounter;
import com.lottery.domain.lottery.repository.LotteryRepository;
import com.lottery.domain.lottery.service.ActivityPoolManager;
import com.lottery.domain.lottery.service.ActivityPoolManager.ActivityPool;
import com.lottery.domain.prize.model.Prize;
import com.lottery.domain.prize.repository.PrizeRepository;
import com.lottery.domain.account.repository.AccountRepository;
import com.lottery.common.exception.BizException;
import com.lottery.infrastructure.cache.RedisCacheService;
import com.lottery.infrastructure.messaging.event.LotteryEvent;
import com.lottery.infrastructure.messaging.producer.EventPublisher;
import com.lottery.infrastructure.monitor.DrawMetrics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static com.lottery.common.constant.LotteryConstants.*;

/**
 * 抽奖流程编排器
 *
 * 全链路（目标 <100ms）：
 * 1. 风控检查(Redis) ➜ 2. 积分预扣(Redis+DB) ➜ 3. 保底判断 ➜ 4. 概率抽奖 ➜ 5. 结果落地
 */
@Component
public class DrawCoordinator {

    private static final Logger log = LoggerFactory.getLogger(DrawCoordinator.class);

    private static final int MAX_RATE_PER_SECOND = 1000; // 压测用：每秒最多 1000 次抽奖请求

    private final ActivityPoolManager poolManager;
    private final AccountRepository accountRepository;
    private final LotteryRepository lotteryRepository;
    private final PrizeRepository prizeRepository;
    private final RedisCacheService redisCache;
    private final EventPublisher eventPublisher;
    private final DrawMetrics drawMetrics;

    public DrawCoordinator(ActivityPoolManager poolManager,
                           AccountRepository accountRepository,
                           LotteryRepository lotteryRepository,
                           PrizeRepository prizeRepository,
                           RedisCacheService redisCache,
                           EventPublisher eventPublisher,
                           DrawMetrics drawMetrics) {
        this.poolManager = poolManager;
        this.accountRepository = accountRepository;
        this.lotteryRepository = lotteryRepository;
        this.prizeRepository = prizeRepository;
        this.redisCache = redisCache;
        this.eventPublisher = eventPublisher;
        this.drawMetrics = drawMetrics;
    }

    /**
     * 执行抽奖
     */
    public DrawResult draw(String userId, String activityId) {
        long startTime = System.currentTimeMillis();

        // 1. 获取活动池配置（内存，<1ms）
        ActivityPool pool = poolManager.getPool(activityId);
        if (pool == null) {
            throw new BizException(BizException.ACTIVITY_NOT_ACTIVE, "活动不存在或未激活");
        }

        // 2. 风控前置检查（Redis，<5ms）
        riskCheck(userId);

        // 3. 积分预扣（Redis→DB，<10ms）
        Long costPoints = pool.getCostPoints();
        deductPoints(userId, costPoints);

        // 4. 保底判断 + 概率抽奖
        GuaranteeCounter gc = getOrCreateGuaranteeCounter(userId, activityId);
        DrawResult result = executeDraw(userId, activityId, pool, gc, costPoints);

        // 5. 保底计数器更新
        if (result.isGuaranteeHit()) {
            gc.reset();
        } else {
            gc.increment();
        }
        lotteryRepository.updateGuaranteeCounter(gc);
        redisCache.setGuaranteeCounter(userId, activityId, gc.getCurrentCount());

        // 测量延迟 + 记录业务指标
        long elapsed = System.currentTimeMillis() - startTime;
        drawMetrics.recordDraw(elapsed);
        if (result.isGuaranteeHit()) {
            drawMetrics.recordGuaranteeHit();
        }

        // 6. 落地抽奖订单 + 发事件
        persistDrawResult(userId, activityId, pool, result, costPoints);

        return result;
    }

    /**
     * 查询保底进度
     */
    public GuaranteeStatus getGuaranteeStatus(String userId, String activityId) {
        ActivityPool pool = poolManager.getPool(activityId);
        if (pool == null) {
            throw new BizException(BizException.ACTIVITY_NOT_ACTIVE, "活动不存在或未激活");
        }
        GuaranteeCounter gc = getOrCreateGuaranteeCounter(userId, activityId);
        int threshold = pool.getGuaranteeThresholdMapping().entrySet().stream()
                .findFirst().map(e -> e.getValue()).orElse(50);
        return new GuaranteeStatus(gc.getCurrentCount(), threshold);
    }

    // ---- 私有方法 ----

    private void riskCheck(String userId) {
        // 限流检查
        long count = redisCache.incrementRateLimit(userId);
        if (count > MAX_RATE_PER_SECOND) {
            redisCache.setBlacklist(userId, 30); // 30分钟冷却
            throw new BizException(BizException.RATE_LIMITED, "请求过于频繁，已加入冷却");
        }

        // 黑名单检查
        if (redisCache.isBlacklisted(userId)) {
            throw new BizException(BizException.USER_BLACKLISTED, "用户已被限制");
        }
    }

    private void deductPoints(String userId, Long costPoints) {
        var accountOpt = accountRepository.findByUserId(userId);
        if (accountOpt.isEmpty()) {
            throw new BizException(BizException.ACCOUNT_NOT_FOUND, "账户不存在");
        }
        var account = accountOpt.get();
        if (!account.hasEnoughBalance(costPoints)) {
            throw new BizException(BizException.INSUFFICIENT_BALANCE, "积分不足");
        }
        account.deduct(costPoints, account.getVersion());
        int rows = accountRepository.updateBalance(account);
        if (rows == 0) {
            throw new BizException(BizException.INSUFFICIENT_BALANCE, "积分扣减并发冲突，请重试");
        }
        redisCache.setAccountBalance(userId, account.getBalance());
    }

    private GuaranteeCounter getOrCreateGuaranteeCounter(String userId, String activityId) {
        return lotteryRepository.findGuaranteeCounter(userId, activityId)
                .orElseGet(() -> {
                    GuaranteeCounter gc = new GuaranteeCounter(userId, activityId);
                    lotteryRepository.saveGuaranteeCounter(gc);
                    return gc;
                });
    }

    private DrawResult executeDraw(String userId, String activityId, ActivityPool pool,
                                   GuaranteeCounter gc, Long costPoints) {
        int currentCount = gc.getCurrentCount();
        var mapping = pool.getGuaranteeThresholdMapping();

        // 保底阈值计算
        int threshold = 50;
        for (Map.Entry<String, Integer> entry : mapping.entrySet()) {
            long bound = Long.parseLong(entry.getKey());
            long balance = redisCache.getAccountBalance(userId) != null ? redisCache.getAccountBalance(userId) : 0;
            if (balance >= bound && entry.getValue() < threshold) {
                threshold = entry.getValue();
            }
        }

        // 保底触发？
        if (currentCount >= threshold) {
            Prize guaranteePrize = pool.getGuaranteePrize();
            if (guaranteePrize != null && guaranteePrize.hasStock()) {
                Long returnPoints = "POINT_RETURN".equals(guaranteePrize.getType()) && guaranteePrize.getValue() != null
                        ? guaranteePrize.getValue() : 0L;
                return new DrawResult(guaranteePrize.getPrizeId(), guaranteePrize.getType(),
                        guaranteePrize.getName(), returnPoints, true, 0);
            }
        }

        // 概率引擎抽奖
        Prize selected = pool.getProbabilityEngine().select();
        if (selected != null) {
            Long returnPoints = "POINT_RETURN".equals(selected.getType()) && selected.getValue() != null
                    ? selected.getValue() : 0L;
            return new DrawResult(selected.getPrizeId(), selected.getType(), selected.getName(),
                    returnPoints, false, threshold - (currentCount + 1));
        }

        return DrawResult.thanks(threshold - (currentCount + 1));
    }

    private void persistDrawResult(String userId, String activityId, ActivityPool pool,
                                   DrawResult result, Long costPoints) {
        String drawId = UUID.randomUUID().toString().replace("-", "");
        DrawOrder order = new DrawOrder(drawId, userId, activityId, costPoints,
                result.getPrizeId(), result.getPrizeType(), result.getReturnPoints(), result.isGuaranteeHit());
        lotteryRepository.saveDrawOrder(order);

        // 发 Kafka 事件
        if (costPoints > 0) {
            Map<String, Object> costPayload = new HashMap<>();
            costPayload.put("costPoints", costPoints);
            eventPublisher.publish(TOPIC_DRAW_COST, new LotteryEvent(
                    UUID.randomUUID().toString(), "DRAW_COST", userId, drawId, costPayload));
        }

        if (result.getReturnPoints() > 0) {
            Map<String, Object> returnPayload = new HashMap<>();
            returnPayload.put("returnPoints", result.getReturnPoints());
            eventPublisher.publish(TOPIC_DRAW_RETURN, new LotteryEvent(
                    UUID.randomUUID().toString(), "DRAW_RETURN", userId, drawId, returnPayload));
        }
    }

    // ---- Response DTO ----
    public record GuaranteeStatus(int currentCount, int currentThreshold) {}
}