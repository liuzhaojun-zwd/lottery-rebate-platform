package com.lottery.infrastructure.monitor;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/**
 * 抽奖业务监控指标
 *
 * Prometheus 指标:
 * - lottery_draw_total             抽奖总次数 (counter)
 * - lottery_draw_latency_seconds   抽奖延迟分布 (timer)
 * - lottery_draw_degrade_total     降级触发次数 (counter, tag=reason)
 * - lottery_draw_guarantee_hit     保底触发次数 (counter)
 * - lottery_signin_total           签到总次数 (counter)
 * - lottery_rebate_total           返利操作次数 (counter, tag=type)
 * - lottery_kafka_event_total      Kafka事件数量 (counter, tag=topic)
 */
@Component
public class DrawMetrics {

    private final MeterRegistry registry;

    // 抽奖计数器
    private final Counter drawTotal;
    private final Timer drawLatency;
    private final Counter guaranteeHit;
    private final Counter degradeTotal;

    // 签到
    private final Counter signInTotal;

    // 返利
    private final Counter rebateTotal;

    // Kafka
    private final Counter kafkaEventTotal;

    // Redis
    private final Counter redisHitTotal;
    private final Counter redisMissTotal;

    public DrawMetrics(MeterRegistry registry) {
        this.registry = registry;

        this.drawTotal = Counter.builder("lottery.draw.total")
                .description("Total lottery draws")
                .register(registry);

        this.drawLatency = Timer.builder("lottery.draw.latency")
                .description("Lottery draw latency")
                .publishPercentiles(0.5, 0.9, 0.95, 0.99)
                .register(registry);

        this.guaranteeHit = Counter.builder("lottery.draw.guarantee.hit")
                .description("Guarantee prize triggered")
                .register(registry);

        this.degradeTotal = Counter.builder("lottery.draw.degrade")
                .description("Degrade events count")
                .tag("reason", "unknown")
                .register(registry);

        this.signInTotal = Counter.builder("lottery.signin.total")
                .description("Total sign-ins")
                .register(registry);

        this.rebateTotal = Counter.builder("lottery.rebate.total")
                .description("Total rebate operations")
                .tag("type", "apply")
                .register(registry);

        this.kafkaEventTotal = Counter.builder("lottery.kafka.event.total")
                .description("Kafka events published")
                .tag("topic", "unknown")
                .register(registry);

        this.redisHitTotal = Counter.builder("lottery.redis.cache")
                .description("Redis cache operations")
                .tag("result", "hit")
                .register(registry);

        this.redisMissTotal = Counter.builder("lottery.redis.cache")
                .description("Redis cache operations")
                .tag("result", "miss")
                .register(registry);
    }

    public void recordDraw(long latencyMs) {
        drawTotal.increment();
        drawLatency.record(latencyMs, TimeUnit.MILLISECONDS);
    }

    public void recordGuaranteeHit() {
        guaranteeHit.increment();
    }

    public void recordDegrade(String reason) {
        Counter.builder("lottery.draw.degrade")
                .description("Degrade events count")
                .tag("reason", reason)
                .register(registry)
                .increment();
    }

    public void recordSignIn() {
        signInTotal.increment();
    }

    public void recordRebate(String type) {
        Counter.builder("lottery.rebate.total")
                .description("Total rebate operations")
                .tag("type", type)
                .register(registry)
                .increment();
    }

    public void recordKafkaEvent(String topic) {
        Counter.builder("lottery.kafka.event.total")
                .description("Kafka events published")
                .tag("topic", topic)
                .register(registry)
                .increment();
    }

    public void recordRedisHit() {
        redisHitTotal.increment();
    }

    public void recordRedisMiss() {
        redisMissTotal.increment();
    }
}