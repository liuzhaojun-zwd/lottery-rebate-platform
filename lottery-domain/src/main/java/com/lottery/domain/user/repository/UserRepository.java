package com.lottery.domain.user.repository;

import com.lottery.domain.user.model.User;

import java.util.Optional;

/**
 * 用户仓储接口
 */
public interface UserRepository {

    Optional<User> findById(String userId);

    void save(User user);

    void update(User user);
}