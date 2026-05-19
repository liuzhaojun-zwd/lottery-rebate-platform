package com.lottery.infrastructure.persistence.mapper;

import com.lottery.infrastructure.persistence.entity.PrizePoolDO;
import com.lottery.infrastructure.persistence.entity.UnlockRuleDO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface PrizePoolMapper {

    @Select("SELECT * FROM prize_pool WHERE activity_id = #{activityId}")
    @Results(id = "poolMap", value = {
        @Result(property = "poolId", column = "pool_id"),
        @Result(property = "activityId", column = "activity_id")
    })
    PrizePoolDO findByActivityId(String activityId);

    @Insert("INSERT INTO prize_pool (activity_id, version) VALUES (#{activityId}, #{version})")
    int insert(PrizePoolDO pool);

    @Select("SELECT * FROM prize_unlock_rule WHERE activity_id = #{activityId}")
    @Results(id = "unlockMap", value = {
        @Result(property = "ruleType", column = "rule_type"),
        @Result(property = "requiredCount", column = "required_count"),
        @Result(property = "requiredBalance", column = "required_balance")
    })
    List<UnlockRuleDO> findUnlockRules(String activityId);
}