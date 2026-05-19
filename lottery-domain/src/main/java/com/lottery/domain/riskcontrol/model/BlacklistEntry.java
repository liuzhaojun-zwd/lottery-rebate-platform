package com.lottery.domain.riskcontrol.model;

import java.time.LocalDateTime;

/**
 * 黑名单记录 — 聚合根
 */
public class BlacklistEntry {

    private Long id;
    private String userId;
    private String reason;           // 限流超限 / 人工添加
    private LocalDateTime detectedAt;
    private LocalDateTime expiresAt; // 过期时间（冷却期结束自动移除）

    public BlacklistEntry() {}

    public BlacklistEntry(String userId, String reason, int durationMinutes) {
        this.userId = userId;
        this.reason = reason;
        this.detectedAt = LocalDateTime.now();
        this.expiresAt = LocalDateTime.now().plusMinutes(durationMinutes);
    }

    public boolean isExpired() {
        return expiresAt != null && LocalDateTime.now().isAfter(expiresAt);
    }

    // ---- getters/setters ----
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public LocalDateTime getDetectedAt() { return detectedAt; }
    public void setDetectedAt(LocalDateTime detectedAt) { this.detectedAt = detectedAt; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public void setExpiresAt(LocalDateTime expiresAt) { this.expiresAt = expiresAt; }
}