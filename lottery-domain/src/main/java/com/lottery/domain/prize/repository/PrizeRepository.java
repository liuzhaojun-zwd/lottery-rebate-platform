package com.lottery.domain.prize.repository;

import com.lottery.domain.prize.model.Prize;
import com.lottery.domain.prize.model.PrizePool;
import com.lottery.domain.prize.model.UnlockRule;

import java.util.List;
import java.util.Optional;

/**
 * 奖品仓储接口
 */
public interface PrizeRepository {

    Optional<Prize> findById(String prizeId);

    List<Prize> findByActivityId(String activityId);

    Optional<PrizePool> findPoolByActivityId(String activityId);

    List<UnlockRule> findUnlockRulesByActivityId(String activityId);

    int deductStock(String prizeId);

    void save(Prize prize);

    void savePool(PrizePool pool);
}