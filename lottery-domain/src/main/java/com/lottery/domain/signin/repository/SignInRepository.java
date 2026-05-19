package com.lottery.domain.signin.repository;

import com.lottery.domain.signin.model.SignInRecord;

import java.time.LocalDate;
import java.util.Optional;

/**
 * 签到仓储接口
 */
public interface SignInRepository {

    void save(SignInRecord record);

    Optional<SignInRecord> findByUserIdAndDate(String userId, LocalDate date);

    /**
     * 最近一次签到记录（用于计算连续天数）
     */
    Optional<SignInRecord> findLatestByUserId(String userId);
}