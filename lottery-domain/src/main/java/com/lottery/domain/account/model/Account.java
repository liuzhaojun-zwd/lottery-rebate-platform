package com.lottery.domain.account.model;

import java.time.LocalDateTime;

/**
 * 积分账户 — 聚合根
 * 统一积分池：签到/抽奖返还/返利共享同一余额
 * 使用 version 乐观锁保证并发安全
 */
public class Account {

    private String userId;
    private Long balance;      // 当前积分余额（单位：分）
    private Long version;      // 乐观锁版本号
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public Account() {}

    public Account(String userId) {
        this.userId = userId;
        this.balance = 0L;
        this.version = 0L;
        this.createdAt = LocalDateTime.now();
    }

    /**
     * 扣减积分（乐观锁版本由仓储层处理）
     * @param amount 扣减数量
     * @param currentVersion 当前版本号（来自 DB 查询）
     * @return true 成功, false 余额不足
     */
    public boolean deduct(Long amount, Long currentVersion) {
        if (this.balance < amount) {
            return false;
        }
        this.balance -= amount;
        this.version = currentVersion + 1;
        this.updatedAt = LocalDateTime.now();
        return true;
    }

    /**
     * 增加积分
     */
    public void add(Long amount) {
        this.balance += amount;
        this.version++;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean hasEnoughBalance(Long amount) {
        return this.balance >= amount;
    }

    // ---- getters/setters ----
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public Long getBalance() { return balance; }
    public void setBalance(Long balance) { this.balance = balance; }
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}