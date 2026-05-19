package com.lottery.domain.riskcontrol.model;

import java.time.LocalDateTime;

/**
 * 滑动窗口限流器 — 值对象
 *
 * 记录用户在 1 秒时间窗口内的请求次数
 * 如果超过阈值则触发限流
 */
public class SlidingWindowRateLimiter {

    private final String userId;
    private final int maxRequestsPerSecond;
    private final String windowKey;

    public SlidingWindowRateLimiter(String userId, int maxRequestsPerSecond) {
        this.userId = userId;
        this.maxRequestsPerSecond = maxRequestsPerSecond;
        this.windowKey = userId + ":" + (System.currentTimeMillis() / 1000);
    }

    /**
     * 检查是否超限（实际限流逻辑由 Redis 实现，此处为领域模型声明）
     */
    public boolean isOverLimit(int currentCount) {
        return currentCount > maxRequestsPerSecond;
    }

    public String getUserId() { return userId; }
    public int getMaxRequestsPerSecond() { return maxRequestsPerSecond; }
    public String getWindowKey() { return windowKey; }
}