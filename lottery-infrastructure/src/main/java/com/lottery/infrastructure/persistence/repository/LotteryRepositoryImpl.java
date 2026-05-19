package com.lottery.infrastructure.persistence.repository;

import com.lottery.domain.lottery.model.DrawOrder;
import com.lottery.domain.lottery.model.GuaranteeCounter;
import com.lottery.domain.lottery.repository.LotteryRepository;
import com.lottery.infrastructure.persistence.entity.DrawOrderDO;
import com.lottery.infrastructure.persistence.entity.GuaranteeCounterDO;
import com.lottery.infrastructure.persistence.mapper.DrawOrderMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class LotteryRepositoryImpl implements LotteryRepository {

    private final DrawOrderMapper drawOrderMapper;

    public LotteryRepositoryImpl(DrawOrderMapper drawOrderMapper) {
        this.drawOrderMapper = drawOrderMapper;
    }

    @Override
    public void saveDrawOrder(DrawOrder order) {
        drawOrderMapper.insert(toOrderDO(order));
    }

    @Override
    public Optional<DrawOrder> findByDrawId(String drawId) {
        DrawOrderDO doObj = drawOrderMapper.findByDrawId(drawId);
        if (doObj == null) return Optional.empty();
        return Optional.of(toOrderDomain(doObj));
    }

    @Override
    public Optional<GuaranteeCounter> findGuaranteeCounter(String userId, String activityId) {
        GuaranteeCounterDO doObj = drawOrderMapper.findGuaranteeCounter(userId, activityId);
        if (doObj == null) return Optional.empty();
        return Optional.of(toGCDomain(doObj));
    }

    @Override
    public void saveGuaranteeCounter(GuaranteeCounter counter) {
        drawOrderMapper.insertGuaranteeCounter(toGCDO(counter));
    }

    @Override
    public int updateGuaranteeCounter(GuaranteeCounter counter) {
        return drawOrderMapper.updateGuaranteeCounter(toGCDO(counter));
    }

    private DrawOrderDO toOrderDO(DrawOrder o) {
        DrawOrderDO doObj = new DrawOrderDO();
        doObj.setDrawId(o.getDrawId());
        doObj.setUserId(o.getUserId());
        doObj.setActivityId(o.getActivityId());
        doObj.setCostPoints(o.getCostPoints());
        doObj.setResultPrizeId(o.getResultPrizeId());
        doObj.setResultType(o.getResultType());
        doObj.setReturnPoints(o.getReturnPoints());
        doObj.setIsGuaranteeHit(o.getIsGuaranteeHit());
        return doObj;
    }

    private DrawOrder toOrderDomain(DrawOrderDO doObj) {
        DrawOrder o = new DrawOrder();
        o.setDrawId(doObj.getDrawId());
        o.setUserId(doObj.getUserId());
        o.setActivityId(doObj.getActivityId());
        o.setCostPoints(doObj.getCostPoints());
        o.setResultPrizeId(doObj.getResultPrizeId());
        o.setResultType(doObj.getResultType());
        o.setReturnPoints(doObj.getReturnPoints());
        o.setIsGuaranteeHit(doObj.getIsGuaranteeHit());
        o.setCreatedAt(doObj.getCreatedAt());
        return o;
    }

    private GuaranteeCounterDO toGCDO(GuaranteeCounter gc) {
        GuaranteeCounterDO doObj = new GuaranteeCounterDO();
        doObj.setUserId(gc.getUserId());
        doObj.setActivityId(gc.getActivityId());
        doObj.setCurrentCount(gc.getCurrentCount());
        return doObj;
    }

    private GuaranteeCounter toGCDomain(GuaranteeCounterDO doObj) {
        GuaranteeCounter gc = new GuaranteeCounter(doObj.getUserId(), doObj.getActivityId());
        gc.setId(doObj.getId());
        gc.setCurrentCount(doObj.getCurrentCount());
        gc.setLastDrawAt(doObj.getLastDrawAt());
        return gc;
    }
}