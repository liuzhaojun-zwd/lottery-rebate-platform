package com.lottery.infrastructure.persistence.repository;

import com.lottery.domain.activity.model.Activity;
import com.lottery.domain.activity.model.ActivityRule;
import com.lottery.domain.activity.repository.ActivityRepository;
import com.lottery.infrastructure.persistence.entity.ActivityDO;
import com.lottery.infrastructure.persistence.entity.ActivityRuleDO;
import com.lottery.infrastructure.persistence.mapper.ActivityMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class ActivityRepositoryImpl implements ActivityRepository {

    private final ActivityMapper activityMapper;

    public ActivityRepositoryImpl(ActivityMapper activityMapper) {
        this.activityMapper = activityMapper;
    }

    @Override
    public Optional<Activity> findById(String activityId) {
        ActivityDO doObj = activityMapper.findById(activityId);
        if (doObj == null) return Optional.empty();
        Activity activity = toDomain(doObj);
        activity.setRules(findRulesByActivityId(activityId));
        return Optional.of(activity);
    }

    @Override
    public List<Activity> findActive() {
        return activityMapper.findActive().stream().map(this::toDomain).toList();
    }

    @Override
    public void save(Activity activity) {
        activityMapper.insert(toDO(activity));
    }

    @Override
    public void update(Activity activity) {
        activityMapper.update(toDO(activity));
    }

    @Override
    public List<ActivityRule> findRulesByActivityId(String activityId) {
        return activityMapper.findRulesByActivityId(activityId).stream()
                .map(this::toRuleDomain).toList();
    }

    @Override
    public void saveRule(ActivityRule rule) {
        activityMapper.insertRule(toRuleDO(rule));
    }

    @Override
    public void updateRule(ActivityRule rule) {
        activityMapper.updateRule(toRuleDO(rule));
    }

    private Activity toDomain(ActivityDO doObj) {
        Activity a = new Activity();
        a.setActivityId(doObj.getActivityId());
        a.setName(doObj.getName());
        a.setStartTime(doObj.getStartTime());
        a.setEndTime(doObj.getEndTime());
        a.setStatus(doObj.getStatus());
        a.setCreatedAt(doObj.getCreatedAt());
        a.setUpdatedAt(doObj.getUpdatedAt());
        return a;
    }

    private ActivityDO toDO(Activity a) {
        ActivityDO doObj = new ActivityDO();
        doObj.setActivityId(a.getActivityId());
        doObj.setName(a.getName());
        doObj.setStartTime(a.getStartTime());
        doObj.setEndTime(a.getEndTime());
        doObj.setStatus(a.getStatus());
        return doObj;
    }

    private ActivityRule toRuleDomain(ActivityRuleDO doObj) {
        ActivityRule r = new ActivityRule();
        r.setRuleId(doObj.getRuleId());
        r.setActivityId(doObj.getActivityId());
        r.setRuleType(doObj.getRuleType());
        r.setParams(doObj.getParams());
        r.setStatus(doObj.getStatus());
        return r;
    }

    private ActivityRuleDO toRuleDO(ActivityRule r) {
        ActivityRuleDO doObj = new ActivityRuleDO();
        doObj.setActivityId(r.getActivityId());
        doObj.setRuleType(r.getRuleType());
        doObj.setParams(r.getParams());
        doObj.setStatus(r.getStatus());
        return doObj;
    }
}