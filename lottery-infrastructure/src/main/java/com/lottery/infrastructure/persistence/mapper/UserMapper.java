package com.lottery.infrastructure.persistence.mapper;

import com.lottery.infrastructure.persistence.entity.UserDO;
import org.apache.ibatis.annotations.*;

@Mapper
public interface UserMapper {

    @Select("SELECT * FROM `user` WHERE user_id = #{userId}")
    @Results(id = "userMap", value = {
        @Result(property = "userId", column = "user_id"),
        @Result(property = "createdAt", column = "created_at"),
        @Result(property = "updatedAt", column = "updated_at")
    })
    UserDO findById(String userId);

    @Insert("INSERT INTO `user` (user_id, nickname, phone, status) VALUES (#{userId}, #{nickname}, #{phone}, #{status})")
    int insert(UserDO user);

    @Update("UPDATE `user` SET nickname=#{nickname}, phone=#{phone}, status=#{status}, updated_at=NOW() WHERE user_id=#{userId}")
    int update(UserDO user);
}