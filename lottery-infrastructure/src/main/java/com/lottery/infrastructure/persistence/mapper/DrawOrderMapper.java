package com.lottery.infrastructure.persistence.mapper;

import com.lottery.infrastructure.persistence.entity.DrawOrderDO;
import com.lottery.infrastructure.persistence.entity.GuaranteeCounterDO;
import org.apache.ibatis.annotations.*;

@Mapper
public interface DrawOrderMapper {

    @Select("SELECT * FROM draw_order WHERE draw_id = #{drawId}")
    @Results(id = "drawMap", value = {
        @Result(property = "drawId", column = "draw_id"),
        @Result(property = "userId", column = "user_id"),
        @Result(property = "activityId", column = "activity_id"),
        @Result(property = "costPoints", column = "cost_points"),
        @Result(property = "resultPrizeId", column = "result_prize_id"),
        @Result(property = "resultType", column = "result_type"),
        @Result(property = "returnPoints", column = "return_points"),
        @Result(property = "isGuaranteeHit", column = "is_guarantee_hit"),
        @Result(property = "createdAt", column = "created_at")
    })
    DrawOrderDO findByDrawId(String drawId);

    @Insert("INSERT INTO draw_order (draw_id, user_id, activity_id, cost_points, result_prize_id, result_type, return_points, is_guarantee_hit) " +
            "VALUES (#{drawId}, #{userId}, #{activityId}, #{costPoints}, #{resultPrizeId}, #{resultType}, #{returnPoints}, #{isGuaranteeHit})")
    int insert(DrawOrderDO order);

    @Select("SELECT * FROM guarantee_counter WHERE user_id = #{userId} AND activity_id = #{activityId}")
    @Results(id = "gcMap", value = {
        @Result(property = "userId", column = "user_id"),
        @Result(property = "activityId", column = "activity_id"),
        @Result(property = "currentCount", column = "current_count"),
        @Result(property = "lastDrawAt", column = "last_draw_at")
    })
    GuaranteeCounterDO findGuaranteeCounter(@Param("userId") String userId, @Param("activityId") String activityId);

    @Insert("INSERT INTO guarantee_counter (user_id, activity_id, current_count) VALUES (#{userId}, #{activityId}, #{currentCount})")
    int insertGuaranteeCounter(GuaranteeCounterDO counter);

    @Update("UPDATE guarantee_counter SET current_count = #{currentCount}, last_draw_at = NOW() WHERE user_id = #{userId} AND activity_id = #{activityId}")
    int updateGuaranteeCounter(GuaranteeCounterDO counter);
}