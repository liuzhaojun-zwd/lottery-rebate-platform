package com.lottery.domain.lottery.repository;

import com.lottery.domain.lottery.model.DrawOrder;
import com.lottery.domain.lottery.model.GuaranteeCounter;

import java.util.Optional;

/**
 * 抽奖仓储接口
 */
public interface LotteryRepository {

    void saveDrawOrder(DrawOrder order);

    Optional<DrawOrder> findByDrawId(String drawId);

    Optional<GuaranteeCounter> findGuaranteeCounter(String userId, String activityId);

    void saveGuaranteeCounter(GuaranteeCounter counter);

    int updateGuaranteeCounter(GuaranteeCounter counter);
}