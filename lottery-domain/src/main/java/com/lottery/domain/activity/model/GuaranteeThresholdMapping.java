package com.lottery.domain.activity.model;

import java.util.Map;

/**
 * 保底阈值映射 — 值对象
 * 积分余额区间 → 保底阈值
 * 例: [0-100] → 50次, [100-500] → 30次, [500+] → 20次
 */
public class GuaranteeThresholdMapping {

    private final String activityId;
    private final Map<String, Integer> mapping;  // key=积分下限, value=保底阈值

    public GuaranteeThresholdMapping(String activityId, Map<String, Integer> mapping) {
        this.activityId = activityId;
        this.mapping = mapping;
    }

    /**
     * 根据当前积分余额查询对应的保底阈值
     */
    public int getThreshold(long balance) {
        int threshold = 50; // 默认
        for (Map.Entry<String, Integer> entry : mapping.entrySet()) {
            long bound = Long.parseLong(entry.getKey());
            if (balance >= bound && entry.getValue() < threshold) {
                threshold = entry.getValue();
            }
        }
        return threshold;
    }

    public String getActivityId() { return activityId; }
    public Map<String, Integer> getMapping() { return mapping; }
}