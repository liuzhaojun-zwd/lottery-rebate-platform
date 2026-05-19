package com.lottery.infrastructure.persistence.mapper;

import com.lottery.infrastructure.persistence.entity.PrizeDO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PrizeMapper {

    @Select("SELECT * FROM prize WHERE prize_id = #{prizeId}")
    @Results(id = "prizeMap", value = {
        @Result(property = "prizeId", column = "prize_id"),
        @Result(property = "activityId", column = "activity_id"),
        @Result(property = "totalStock", column = "total_stock"),
        @Result(property = "remainStock", column = "remain_stock"),
        @Result(property = "createdAt", column = "created_at"),
        @Result(property = "updatedAt", column = "updated_at")
    })
    PrizeDO findById(String prizeId);

    @Select("SELECT * FROM prize WHERE activity_id = #{activityId}")
    List<PrizeDO> findByActivityId(String activityId);

    @Update("UPDATE prize SET remain_stock = remain_stock - 1 WHERE prize_id = #{prizeId} AND remain_stock > 0")
    int deductStock(String prizeId);

    @Insert("INSERT INTO prize (prize_id, activity_id, name, type, value, total_stock, remain_stock, probability, status) " +
            "VALUES (#{prizeId}, #{activityId}, #{name}, #{type}, #{value}, #{totalStock}, #{remainStock}, #{probability}, #{status})")
    int insert(PrizeDO prize);
}