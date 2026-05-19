package com.lottery.infrastructure.persistence.mapper;

import com.lottery.infrastructure.persistence.entity.BlacklistEntryDO;
import org.apache.ibatis.annotations.*;

@Mapper
public interface BlacklistMapper {

    @Select("SELECT * FROM blacklist_entry WHERE user_id = #{userId}")
    @Results(id = "blMap", value = {
        @Result(property = "userId", column = "user_id"),
        @Result(property = "detectedAt", column = "detected_at"),
        @Result(property = "expiresAt", column = "expires_at")
    })
    BlacklistEntryDO findByUserId(String userId);

    @Insert("INSERT INTO blacklist_entry (user_id, reason, expires_at) VALUES (#{userId}, #{reason}, #{expiresAt})")
    int insert(BlacklistEntryDO entry);

    @Delete("DELETE FROM blacklist_entry WHERE user_id = #{userId}")
    int deleteByUserId(String userId);
}