package com.lottery.infrastructure.messaging.consumer;

import com.lottery.domain.account.model.Account;
import com.lottery.domain.account.model.Transaction;
import com.lottery.domain.account.repository.AccountRepository;
import com.lottery.infrastructure.messaging.event.LotteryEvent;
import com.lottery.infrastructure.messaging.producer.EventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;

import static com.lottery.common.constant.LotteryConstants.*;

/**
 * 积分域事件消费者
 * 消费签到成功/抽奖返还/返利审核等 Kafka 事件 → 发放/扣减积分
 * 幂等消费：eventId 去重
 */
@Component
public class AccountEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(AccountEventConsumer.class);

    private final AccountRepository accountRepository;
    private final EventPublisher eventPublisher;

    public AccountEventConsumer(AccountRepository accountRepository, EventPublisher eventPublisher) {
        this.accountRepository = accountRepository;
        this.eventPublisher = eventPublisher;
    }

    @KafkaListener(topics = TOPIC_SIGN_IN, groupId = "lottery-account-group")
    public void handleSignInEvent(LotteryEvent event) {
        if (isDuplicate(event.getEventId())) return;

        Map<String, Object> data = (Map<String, Object>) event.getPayload();
        Long points = data.get("points") instanceof Number ? ((Number) data.get("points")).longValue() : 0L;
        processPointsAdd(event.getUserId(), points, TX_TYPE_SIGN_IN, event.getSourceId(), event.getEventId());
        log.info("SignIn points credited: userId={}, points={}, eventId={}", event.getUserId(), points, event.getEventId());
    }

    @KafkaListener(topics = TOPIC_DRAW_RETURN, groupId = "lottery-account-group")
    public void handleDrawReturnEvent(LotteryEvent event) {
        if (isDuplicate(event.getEventId())) return;

        Map<String, Object> data = (Map<String, Object>) event.getPayload();
        Long points = data.get("returnPoints") instanceof Number ? ((Number) data.get("returnPoints")).longValue() : 0L;
        if (points > 0) {
            processPointsAdd(event.getUserId(), points, TX_TYPE_LOTTERY_RETURN, event.getSourceId(), event.getEventId());
        }
        log.info("Draw return points credited: userId={}, points={}, eventId={}", event.getUserId(), points, event.getEventId());
    }

    @KafkaListener(topics = TOPIC_DRAW_COST, groupId = "lottery-account-group")
    public void handleDrawCostEvent(LotteryEvent event) {
        if (isDuplicate(event.getEventId())) return;

        Map<String, Object> data = (Map<String, Object>) event.getPayload();
        Long points = data.get("costPoints") instanceof Number ? ((Number) data.get("costPoints")).longValue() : 0L;
        processPointsDeduct(event.getUserId(), points, TX_TYPE_LOTTERY_COST, event.getSourceId(), event.getEventId());
        log.info("Draw cost points deducted: userId={}, points={}, eventId={}", event.getUserId(), points, event.getEventId());
    }

    @KafkaListener(topics = TOPIC_REBATE_APPROVED, groupId = "lottery-account-group")
    public void handleRebateApprovedEvent(LotteryEvent event) {
        if (isDuplicate(event.getEventId())) return;

        Map<String, Object> data = (Map<String, Object>) event.getPayload();
        Long amount = data.get("amount") instanceof Number ? ((Number) data.get("amount")).longValue() : 0L;
        processPointsAdd(event.getUserId(), amount, TX_TYPE_REBATE_IN, event.getSourceId(), event.getEventId());
        log.info("Rebate approved points credited: userId={}, amount={}, eventId={}", event.getUserId(), amount, event.getEventId());
    }

    @KafkaListener(topics = TOPIC_REBATE_REFUND, groupId = "lottery-account-group")
    public void handleRebateRefundEvent(LotteryEvent event) {
        if (isDuplicate(event.getEventId())) return;

        Map<String, Object> data = (Map<String, Object>) event.getPayload();
        Long amount = data.get("amount") instanceof Number ? ((Number) data.get("amount")).longValue() : 0L;
        processPointsAdd(event.getUserId(), amount, TX_TYPE_REBATE_REFUND, event.getSourceId(), event.getEventId());
        log.info("Rebate refund points credited: userId={}, amount={}, eventId={}", event.getUserId(), amount, event.getEventId());
    }

    private boolean isDuplicate(String eventId) {
        return accountRepository.existsByEventId(eventId);
    }

    private synchronized void processPointsAdd(String userId, Long points, String type, String sourceId, String eventId) {
        Account account = accountRepository.findByUserId(userId)
                .orElseGet(() -> {
                    Account newAcc = new Account(userId);
                    accountRepository.save(newAcc);
                    return newAcc;
                });

        long balanceBefore = account.getBalance();
        account.add(points);

        Transaction tx = new Transaction(userId, points, type, sourceId, eventId, balanceBefore);
        accountRepository.saveTransaction(tx);
        accountRepository.updateBalance(account);
    }

    private synchronized void processPointsDeduct(String userId, Long points, String type, String sourceId, String eventId) {
        Account account = accountRepository.findByUserId(userId)
                .orElseThrow(() -> new RuntimeException("Account not found: " + userId));

        long balanceBefore = account.getBalance();
        account.deduct(points, account.getVersion());

        Transaction tx = new Transaction(userId, -points, type, sourceId, eventId, balanceBefore);
        accountRepository.saveTransaction(tx);
        accountRepository.updateBalance(account);
    }
}