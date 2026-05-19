package com.lottery.domain.activity.repository;

import com.lottery.domain.activity.model.Activity;
import com.lottery.domain.activity.model.ActivityRule;

import java.util.List;
import java.util.Optional;

/**
 * 活动仓储接口
 */
public interface ActivityRepository {

    Optional<Activity> findById(String activityId);

    List<Activity> findActive();

    void save(Activity activity);

    void update(Activity activity);

    List<ActivityRule> findRulesByActivityId(String activityId);

    void saveRule(ActivityRule rule);

    void updateRule(ActivityRule rule);
}