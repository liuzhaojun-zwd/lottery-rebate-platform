package com.lottery.domain.lottery.service;

import com.lottery.domain.prize.model.Prize;
import com.lottery.domain.prize.model.PrizePool;

import java.util.ArrayList;
import java.util.List;

/**
 * 概率引擎 — 管理每个活动的 AliasTable，支持热更新
 * 非线程安全设计：整体替换 ActivityPool 方式实现热更新
 */
public class ProbabilityEngine {

    private final String activityId;
    private final List<Prize> prizeList;
    private final VoseAliasMethod aliasTable;
    private final long version;

    public ProbabilityEngine(PrizePool pool, long version) {
        this.activityId = pool.getActivityId();
        this.version = version;

        // 过滤已启用的非保底奖品
        List<Prize> activePrizes = pool.getPrizes().stream()
                .filter(p -> p.getStatus() == 0 && !"GUARANTEE".equals(p.getType())
                        && !"THANKS".equals(p.getType()))
                .toList();
        this.prizeList = new ArrayList<>(activePrizes);

        // 构造权重数组
        double[] weights = prizeList.stream()
                .mapToDouble(p -> p.getProbability() != null ? p.getProbability() : 0)
                .toArray();

        this.aliasTable = weights.length > 0 ? new VoseAliasMethod(weights) : null;
    }

    /**
     * 按概率选择奖品
     * @return 选中的奖品，无可选奖品返回 null
     */
    public Prize select() {
        if (aliasTable == null || prizeList.isEmpty()) {
            return null;
        }
        int idx = aliasTable.next();
        return idx < prizeList.size() ? prizeList.get(idx) : null;
    }

    public String getActivityId() {
        return activityId;
    }

    public long getVersion() {
        return version;
    }

    /**
     * 奖品数量
     */
    public int prizeCount() {
        return prizeList.size();
    }
}