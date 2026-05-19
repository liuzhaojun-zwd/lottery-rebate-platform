package com.lottery.domain.account.model;

import java.time.LocalDateTime;

/**
 * 积分流水 — 不可修改，只可追加
 */
public class Transaction {

    private Long txId;
    private String userId;
    private Long amount;              // 正数=增加, 负数=扣减
    private String type;              // SIGN_IN / LOTTERY_COST / LOTTERY_RETURN / REBATE_IN / REBATE_REFUND / EXCHANGE_COST
    private String sourceId;          // 来源ID（签到记录ID/抽奖记录ID/返利订单ID）
    private String eventId;           // 幂等ID（防止重复消费）
    private Long balanceBefore;       // 事务前余额
    private Long balanceAfter;        // 事务后余额
    private LocalDateTime createdAt;

    public Transaction() {}

    public Transaction(String userId, Long amount, String type, String sourceId,
                       String eventId, Long balanceBefore) {
        this.userId = userId;
        this.amount = amount;
        this.type = type;
        this.sourceId = sourceId;
        this.eventId = eventId;
        this.balanceBefore = balanceBefore;
        this.balanceAfter = balanceBefore + amount;
        this.createdAt = LocalDateTime.now();
    }

    // ---- getters/setters ----
    public Long getTxId() { return txId; }
    public void setTxId(Long txId) { this.txId = txId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public Long getAmount() { return amount; }
    public void setAmount(Long amount) { this.amount = amount; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getSourceId() { return sourceId; }
    public void setSourceId(String sourceId) { this.sourceId = sourceId; }
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public Long getBalanceBefore() { return balanceBefore; }
    public void setBalanceBefore(Long balanceBefore) { this.balanceBefore = balanceBefore; }
    public Long getBalanceAfter() { return balanceAfter; }
    public void setBalanceAfter(Long balanceAfter) { this.balanceAfter = balanceAfter; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}