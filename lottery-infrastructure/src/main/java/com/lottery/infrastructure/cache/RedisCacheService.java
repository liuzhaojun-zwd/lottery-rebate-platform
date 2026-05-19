package com.lottery.infrastructure.cache;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * Redis 缓存服务 — 积分余额、保底计数器、黑名单、限流
 */
@Service
public class RedisCacheService {

    private static final String ACCOUNT_BALANCE_PREFIX = "lottery:account:balance:";
    private static final String GUARANTEE_COUNTER_PREFIX = "lottery:guarantee:counter:";
    private static final String BLACKLIST_PREFIX = "lottery:blacklist:";
    private static final String RATE_LIMIT_PREFIX = "lottery:ratelimit:";
    private static final String PRIZE_STOCK_PREFIX = "lottery:prize:stock:";

    private final StringRedisTemplate redis;

    public RedisCacheService(StringRedisTemplate redis) {
        this.redis = redis;
    }

    // ---- 积分余额 ----
    public void setAccountBalance(String userId, Long balance) {
        redis.opsForValue().set(ACCOUNT_BALANCE_PREFIX + userId, String.valueOf(balance));
    }

    public Long getAccountBalance(String userId) {
        String val = redis.opsForValue().get(ACCOUNT_BALANCE_PREFIX + userId);
        return val != null ? Long.parseLong(val) : null;
    }

    // ---- 保底计数器 ----
    public void setGuaranteeCounter(String userId, String activityId, int count) {
        redis.opsForValue().set(GUARANTEE_COUNTER_PREFIX + userId + ":" + activityId,
                String.valueOf(count));
    }

    public Integer getGuaranteeCounter(String userId, String activityId) {
        String val = redis.opsForValue().get(GUARANTEE_COUNTER_PREFIX + userId + ":" + activityId);
        return val != null ? Integer.parseInt(val) : null;
    }

    public void incrementGuaranteeCounter(String userId, String activityId) {
        redis.opsForValue().increment(GUARANTEE_COUNTER_PREFIX + userId + ":" + activityId);
    }

    public void resetGuaranteeCounter(String userId, String activityId) {
        redis.delete(GUARANTEE_COUNTER_PREFIX + userId + ":" + activityId);
    }

    // ---- 黑名单 ----
    public void setBlacklist(String userId, long durationMinutes) {
        redis.opsForValue().set(BLACKLIST_PREFIX + userId, "1", durationMinutes, TimeUnit.MINUTES);
    }

    public boolean isBlacklisted(String userId) {
        return Boolean.TRUE.equals(redis.hasKey(BLACKLIST_PREFIX + userId));
    }

    public void removeBlacklist(String userId) {
        redis.delete(BLACKLIST_PREFIX + userId);
    }

    // ---- 限流（滑动窗口：每秒计数） ----
    public long incrementRateLimit(String userId) {
        String key = RATE_LIMIT_PREFIX + userId + ":" + (System.currentTimeMillis() / 1000);
        Long count = redis.opsForValue().increment(key);
        redis.expire(key, 2, TimeUnit.SECONDS); // 2秒过期保障
        return count != null ? count : 0;
    }

    // ---- 奖品库存预扣 ----
    public Long getPrizeStock(String prizeId) {
        String val = redis.opsForValue().get(PRIZE_STOCK_PREFIX + prizeId);
        return val != null ? Long.parseLong(val) : null;
    }

    public void setPrizeStock(String prizeId, Long stock) {
        redis.opsForValue().set(PRIZE_STOCK_PREFIX + prizeId, String.valueOf(stock));
    }

    /**
     * Redis Lua 原子扣减库存
     * @return 扣减后的库存；返回 < 0 表示库存不足
     */
    public Long deductPrizeStock(String prizeId) {
        return redis.opsForValue().decrement(PRIZE_STOCK_PREFIX + prizeId);
    }

    public void clearAll() {
        // 仅测试环境使用
    }
}