package com.lottery.domain.signin.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 签到记录 — 聚合根
 */
public class SignInRecord {

    private Long id;
    private String userId;
    private LocalDate signInDate;
    private Integer consecutiveDays;   // 连续签到天数
    private Long pointsEarned;         // 本次签到获得积分
    private Boolean bonusApplied;      // 是否触发翻倍奖励
    private LocalDateTime createdAt;

    public SignInRecord() {}

    public SignInRecord(String userId, LocalDate signInDate, int consecutiveDays,
                        long pointsEarned, boolean bonusApplied) {
        this.userId = userId;
        this.signInDate = signInDate;
        this.consecutiveDays = consecutiveDays;
        this.pointsEarned = pointsEarned;
        this.bonusApplied = bonusApplied;
        this.createdAt = LocalDateTime.now();
    }

    // ---- getters/setters ----
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public LocalDate getSignInDate() { return signInDate; }
    public void setSignInDate(LocalDate signInDate) { this.signInDate = signInDate; }
    public Integer getConsecutiveDays() { return consecutiveDays; }
    public void setConsecutiveDays(Integer consecutiveDays) { this.consecutiveDays = consecutiveDays; }
    public Long getPointsEarned() { return pointsEarned; }
    public void setPointsEarned(Long pointsEarned) { this.pointsEarned = pointsEarned; }
    public Boolean getBonusApplied() { return bonusApplied; }
    public void setBonusApplied(Boolean bonusApplied) { this.bonusApplied = bonusApplied; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}