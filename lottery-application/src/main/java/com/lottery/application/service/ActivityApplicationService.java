package com.lottery.application.service;

import com.lottery.domain.activity.model.Activity;
import com.lottery.domain.activity.model.ActivityRule;
import com.lottery.domain.activity.repository.ActivityRepository;
import com.lottery.infrastructure.config.ActivityPoolConfigLoader;
import com.lottery.domain.lottery.service.ActivityPoolManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * 活动管理应用服务（运营后台）
 */
@Service
public class ActivityApplicationService {

    private static final Logger log = LoggerFactory.getLogger(ActivityApplicationService.class);

    private final ActivityRepository activityRepository;
    private final ActivityPoolConfigLoader configLoader;
    private final ActivityPoolManager poolManager;

    public ActivityApplicationService(ActivityRepository activityRepository,
                                      ActivityPoolConfigLoader configLoader,
                                      ActivityPoolManager poolManager) {
        this.activityRepository = activityRepository;
        this.configLoader = configLoader;
        this.poolManager = poolManager;
    }

    /**
     * 创建活动
     */
    @Transactional
    public Activity createActivity(String name, String startTime, String endTime) {
        String activityId = "ACT" + UUID.randomUUID().toString().replace("-", "").substring(0, 16).toUpperCase();
        Activity activity = new Activity();
        activity.setActivityId(activityId);
        activity.setName(name);
        activity.setStartTime(java.time.LocalDateTime.parse(startTime));
        activity.setEndTime(java.time.LocalDateTime.parse(endTime));
        activity.setStatus(0); // 草稿
        activityRepository.save(activity);
        log.info("Activity created: {}", activityId);
        return activity;
    }

    /**
     * 启动活动（加载到内存池）
     */
    public void startActivity(String activityId) {
        var opt = activityRepository.findById(activityId);
        if (opt.isEmpty()) {
            throw new IllegalArgumentException("活动不存在");
        }
        Activity activity = opt.get();
        activity.start();
        activityRepository.update(activity);

        // 加载到内存池
        var pool = configLoader.loadActivityPool(activityId);
        if (pool != null) {
            poolManager.updatePool(activityId, pool);
        }
        log.info("Activity started and pool loaded: {}", activityId);
    }

    /**
     * 添加规则
     */
    @Transactional
    public void addRule(String activityId, String ruleType, String params) {
        ActivityRule rule = new ActivityRule(activityId, ruleType, params);
        activityRepository.saveRule(rule);
    }

    /**
     * 配置热更新 → 重新加载活动池
     */
    public void reloadPool(String activityId) {
        var pool = configLoader.loadActivityPool(activityId);
        if (pool != null) {
            poolManager.updatePool(activityId, pool);
            log.info("Activity pool hot-reloaded: {}", activityId);
        }
    }

    /**
     * 查询活动列表
     */
    public List<Activity> listActive() {
        return activityRepository.findActive();
    }

    public Activity getActivity(String activityId) {
        return activityRepository.findById(activityId)
                .orElseThrow(() -> new IllegalArgumentException("活动不存在"));
    }
}