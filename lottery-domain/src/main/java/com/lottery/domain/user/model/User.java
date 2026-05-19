package com.lottery.domain.user.model;

import java.time.LocalDateTime;

/**
 * 用户 — 聚合根
 */
public class User {

    private String userId;
    private String nickname;
    private String phone;
    private Integer status;       // 0-正常 1-冻结
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public User() {}

    public User(String userId, String nickname) {
        this.userId = userId;
        this.nickname = nickname;
        this.status = 0;
        this.createdAt = LocalDateTime.now();
    }

    // ---- 业务行为 ----
    public void freeze() {
        this.status = 1;
        this.updatedAt = LocalDateTime.now();
    }

    public void unfreeze() {
        this.status = 0;
        this.updatedAt = LocalDateTime.now();
    }

    public boolean isActive() {
        return status != null && status == 0;
    }

    // ---- getters/setters ----
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}