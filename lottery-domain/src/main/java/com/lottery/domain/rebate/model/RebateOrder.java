package com.lottery.domain.rebate.model;

import java.time.LocalDateTime;

/**
 * 返利订单 — 聚合根
 * 状态：PENDING_AUDIT → APPROVED/REJECTED → DELIVERED
 *                    ↘ TIMEOUT_REFUNDED（24h超时自动回退）
 */
public class RebateOrder {

    private String orderId;
    private String userId;
    private Long amount;                // 返利积分数量
    private String status;              // PENDING_AUDIT / APPROVED / REJECTED / TIMEOUT_REFUNDED / DELIVERED
    private String remark;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public RebateOrder() {}

    public RebateOrder(String orderId, String userId, Long amount) {
        this.orderId = orderId;
        this.userId = userId;
        this.amount = amount;
        this.status = "PENDING_AUDIT";
        this.createdAt = LocalDateTime.now();
    }

    public void approve() {
        if (!"PENDING_AUDIT".equals(status)) {
            throw new IllegalStateException("订单状态不是待审核，无法通过: " + status);
        }
        this.status = "APPROVED";
        this.updatedAt = LocalDateTime.now();
    }

    public void reject() {
        if (!"PENDING_AUDIT".equals(status)) {
            throw new IllegalStateException("订单状态不是待审核，无法拒绝: " + status);
        }
        this.status = "REJECTED";
        this.updatedAt = LocalDateTime.now();
    }

    public void timeoutRefund() {
        if (!"PENDING_AUDIT".equals(status)) {
            return; // 非待审核状态不处理
        }
        this.status = "TIMEOUT_REFUNDED";
        this.updatedAt = LocalDateTime.now();
    }

    public void deliver() {
        if (!"APPROVED".equals(status)) {
            throw new IllegalStateException("订单状态不是已通过，无法发放: " + status);
        }
        this.status = "DELIVERED";
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isPending() {
        return "PENDING_AUDIT".equals(status);
    }

    public boolean isExpired(LocalDateTime now) {
        return isPending() && createdAt.plusHours(24).isBefore(now);
    }

    // ---- getters/setters ----
    public String getOrderId() { return orderId; }
    public void setOrderId(String orderId) { this.orderId = orderId; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public Long getAmount() { return amount; }
    public void setAmount(Long amount) { this.amount = amount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}