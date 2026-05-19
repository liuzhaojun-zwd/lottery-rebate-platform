package com.lottery.infrastructure.persistence.repository;

import com.lottery.domain.user.model.User;
import com.lottery.domain.user.repository.UserRepository;
import com.lottery.infrastructure.persistence.entity.UserDO;
import com.lottery.infrastructure.persistence.mapper.UserMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class UserRepositoryImpl implements UserRepository {

    private final UserMapper userMapper;

    public UserRepositoryImpl(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    @Override
    public Optional<User> findById(String userId) {
        UserDO userDO = userMapper.findById(userId);
        if (userDO == null) return Optional.empty();
        return Optional.of(toDomain(userDO));
    }

    @Override
    public void save(User user) {
        try {
            userMapper.insert(toDO(user));
        } catch (org.springframework.dao.DuplicateKeyException e) {
            // 用户已存在，幂等忽略
        }
    }

    @Override
    public void update(User user) {
        userMapper.update(toDO(user));
    }

    private User toDomain(UserDO doObj) {
        User user = new User();
        user.setUserId(doObj.getUserId());
        user.setNickname(doObj.getNickname());
        user.setPhone(doObj.getPhone());
        user.setStatus(doObj.getStatus());
        user.setCreatedAt(doObj.getCreatedAt());
        user.setUpdatedAt(doObj.getUpdatedAt());
        return user;
    }

    private UserDO toDO(User user) {
        UserDO doObj = new UserDO();
        doObj.setUserId(user.getUserId());
        doObj.setNickname(user.getNickname());
        doObj.setPhone(user.getPhone());
        doObj.setStatus(user.getStatus());
        return doObj;
    }
}