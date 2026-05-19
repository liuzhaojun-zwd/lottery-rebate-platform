package com.lottery.application.service;

import com.lottery.domain.signin.model.SignInRecord;
import com.lottery.domain.signin.repository.SignInRepository;
import com.lottery.infrastructure.cache.RedisCacheService;
import com.lottery.infrastructure.messaging.event.LotteryEvent;
import com.lottery.infrastructure.messaging.producer.EventPublisher;
import com.lottery.infrastructure.monitor.DrawMetrics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static com.lottery.common.constant.LotteryConstants.TOPIC_SIGN_IN;

/**
 * 签到应用服务
 *
 * 业务规则：
 * - 每日只能签到一次
 * - 连续 1-4 天：正常积分（10分）
 * - 连续第 5 天：双倍积分（20分）
 * - 连续中断 → 重置计数
 */
@Service
public class SignInApplicationService {

    private static final Logger log = LoggerFactory.getLogger(SignInApplicationService.class);
    private static final long BASE_POINTS = 10L;
    private static final int BONUS_DAY = 5;

    private final SignInRepository signInRepository;
    private final RedisCacheService redisCache;
    private final EventPublisher eventPublisher;
    private final DrawMetrics drawMetrics;

    public SignInApplicationService(SignInRepository signInRepository,
                                    RedisCacheService redisCache,
                                    EventPublisher eventPublisher,
                                    DrawMetrics drawMetrics) {
        this.signInRepository = signInRepository;
        this.redisCache = redisCache;
        this.eventPublisher = eventPublisher;
        this.drawMetrics = drawMetrics;
    }

    /**
     * 签到
     */
    @Transactional
    public SignInResult signIn(String userId) {
        LocalDate today = LocalDate.now();

        // 1. 检查是否已签到
        if (signInRepository.findByUserIdAndDate(userId, today).isPresent()) {
            throw new com.lottery.common.exception.BizException(
                    com.lottery.common.exception.BizException.ALREADY_SIGNED_IN,
                    "今日已签到");
        }

        // 2. 计算连续天数
        int consecutiveDays = 1;
        var latestOpt = signInRepository.findLatestByUserId(userId);
        if (latestOpt.isPresent()) {
            SignInRecord latest = latestOpt.get();
            if (latest.getSignInDate().equals(today.minusDays(1))) {
                consecutiveDays = latest.getConsecutiveDays() + 1;
            }
            // 否则中断，重置为 1
        }

        // 3. 判断是否翻倍
        boolean bonus = (consecutiveDays >= BONUS_DAY);
        // 翻倍后重置连续天数（第5天发完双倍后从1重新开始）
        int displayConsecutive = consecutiveDays;
        if (bonus) {
            consecutiveDays = 1;
        } else if (consecutiveDays > BONUS_DAY) {
            // 安全兜底：超过5天修正为1
            consecutiveDays = 1;
        }

        long pointsEarned = bonus ? BASE_POINTS * 2 : BASE_POINTS;

        // 4. 保存签到记录
        SignInRecord record = new SignInRecord(userId, today, displayConsecutive, pointsEarned, bonus);
        signInRepository.save(record);

        // 5. 发 Kafka 事件（积分域异步消费）
        Map<String, Object> payload = new HashMap<>();
        payload.put("points", pointsEarned);
        payload.put("consecutiveDays", displayConsecutive);
        payload.put("bonus", bonus);

        LotteryEvent event = new LotteryEvent(
                UUID.randomUUID().toString(),
                "SIGN_IN",
                userId,
                String.valueOf(record.getId()),
                payload
        );
        eventPublisher.publish(TOPIC_SIGN_IN, event);

        drawMetrics.recordSignIn();

        log.info("SignIn success: userId={}, consecutive={}, points={}, bonus={}",
                userId, displayConsecutive, pointsEarned, bonus);

        return new SignInResult(true, displayConsecutive, pointsEarned, bonus);
    }

    /**
     * 查询签到状态
     */
    public SignInStatus getStatus(String userId) {
        LocalDate today = LocalDate.now();
        boolean todaySigned = signInRepository.findByUserIdAndDate(userId, today).isPresent();
        int consecutiveDays = 0;
        var latestOpt = signInRepository.findLatestByUserId(userId);
        if (latestOpt.isPresent()) {
            SignInRecord latest = latestOpt.get();
            if (latest.getSignInDate().equals(today) || latest.getSignInDate().equals(today.minusDays(1))) {
                consecutiveDays = latest.getConsecutiveDays();
                if (latest.getSignInDate().equals(today.minusDays(1)) && !todaySigned) {
                    consecutiveDays = 1; // 昨天签到了但今天还没签 → 连续从1开始
                }
            }
        }
        boolean nextIsBonusDay = (consecutiveDays >= BONUS_DAY - 1);
        return new SignInStatus(todaySigned, consecutiveDays, nextIsBonusDay);
    }

    // ---- Response DTOs ----
    public record SignInResult(boolean success, int consecutiveDays, long pointsEarned, boolean bonusApplied) {}
    public record SignInStatus(boolean todaySigned, int consecutiveDays, boolean nextIsBonusDay) {}
}