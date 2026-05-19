package com.lottery.infrastructure.persistence.mapper;

import com.lottery.infrastructure.persistence.entity.SignInRecordDO;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;

@Mapper
public interface SignInMapper {

    @Select("SELECT * FROM sign_in_record WHERE user_id = #{userId} AND sign_in_date = #{date}")
    @Results(id = "signInMap", value = {
        @Result(property = "signInDate", column = "sign_in_date"),
        @Result(property = "consecutiveDays", column = "consecutive_days"),
        @Result(property = "pointsEarned", column = "points_earned"),
        @Result(property = "bonusApplied", column = "bonus_applied"),
        @Result(property = "createdAt", column = "created_at")
    })
    SignInRecordDO findByUserIdAndDate(@Param("userId") String userId, @Param("date") LocalDate date);

    @Insert("INSERT INTO sign_in_record (user_id, sign_in_date, consecutive_days, points_earned, bonus_applied) " +
            "VALUES (#{userId}, #{signInDate}, #{consecutiveDays}, #{pointsEarned}, #{bonusApplied})")
    int insert(SignInRecordDO record);

    @Select("SELECT * FROM sign_in_record WHERE user_id = #{userId} ORDER BY sign_in_date DESC LIMIT 1")
    SignInRecordDO findLatestByUserId(String userId);
}