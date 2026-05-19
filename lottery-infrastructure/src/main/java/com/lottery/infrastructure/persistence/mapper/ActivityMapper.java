package com.lottery.infrastructure.persistence.mapper;

import com.lottery.infrastructure.persistence.entity.ActivityDO;
import com.lottery.infrastructure.persistence.entity.ActivityRuleDO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ActivityMapper {

    @Select("SELECT * FROM activity WHERE activity_id = #{activityId}")
    @Results(id = "activityMap", value = {
        @Result(property = "activityId", column = "activity_id"),
        @Result(property = "startTime", column = "start_time"),
        @Result(property = "endTime", column = "end_time"),
        @Result(property = "createdAt", column = "created_at"),
        @Result(property = "updatedAt", column = "updated_at")
    })
    ActivityDO findById(String activityId);

    @Select("SELECT * FROM activity WHERE status = 1 AND NOW() BETWEEN start_time AND end_time")
    List<ActivityDO> findActive();

    @Insert("INSERT INTO activity (activity_id, name, start_time, end_time, status) VALUES (#{activityId}, #{name}, #{startTime}, #{endTime}, #{status})")
    int insert(ActivityDO activity);

    @Update("UPDATE activity SET name=#{name}, start_time=#{startTime}, end_time=#{endTime}, status=#{status}, updated_at=NOW() WHERE activity_id=#{activityId}")
    int update(ActivityDO activity);

    @Select("SELECT * FROM activity_rule WHERE activity_id = #{activityId}")
    @Results(id = "ruleMap", value = {
        @Result(property = "ruleId", column = "rule_id"),
        @Result(property = "activityId", column = "activity_id"),
        @Result(property = "ruleType", column = "rule_type")
    })
    List<ActivityRuleDO> findRulesByActivityId(String activityId);

    @Insert("INSERT INTO activity_rule (activity_id, rule_type, params, status) VALUES (#{activityId}, #{ruleType}, #{params}, #{status})")
    int insertRule(ActivityRuleDO rule);

    @Update("UPDATE activity_rule SET params=#{params}, status=#{status} WHERE rule_id=#{ruleId}")
    int updateRule(ActivityRuleDO rule);
}