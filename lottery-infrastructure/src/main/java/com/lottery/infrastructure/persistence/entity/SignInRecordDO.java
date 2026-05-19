package com.lottery.infrastructure.persistence.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class SignInRecordDO {
    private Long id;
    private String userId;
    private LocalDate signInDate;
    private Integer consecutiveDays;
    private Long pointsEarned;
    private Boolean bonusApplied;
    private LocalDateTime createdAt;
    // getters/setters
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