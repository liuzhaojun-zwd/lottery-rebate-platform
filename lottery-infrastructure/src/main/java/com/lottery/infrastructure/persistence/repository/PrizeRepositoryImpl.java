package com.lottery.infrastructure.persistence.repository;

import com.lottery.domain.prize.model.Prize;
import com.lottery.domain.prize.model.PrizePool;
import com.lottery.domain.prize.model.UnlockRule;
import com.lottery.domain.prize.repository.PrizeRepository;
import com.lottery.infrastructure.persistence.entity.PrizeDO;
import com.lottery.infrastructure.persistence.entity.PrizePoolDO;
import com.lottery.infrastructure.persistence.mapper.PrizeMapper;
import com.lottery.infrastructure.persistence.mapper.PrizePoolMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class PrizeRepositoryImpl implements PrizeRepository {

    private final PrizeMapper prizeMapper;
    private final PrizePoolMapper prizePoolMapper;

    public PrizeRepositoryImpl(PrizeMapper prizeMapper, PrizePoolMapper prizePoolMapper) {
        this.prizeMapper = prizeMapper;
        this.prizePoolMapper = prizePoolMapper;
    }

    @Override
    public Optional<Prize> findById(String prizeId) {
        PrizeDO doObj = prizeMapper.findById(prizeId);
        if (doObj == null) return Optional.empty();
        return Optional.of(toDomain(doObj));
    }

    @Override
    public List<Prize> findByActivityId(String activityId) {
        return prizeMapper.findByActivityId(activityId).stream()
                .map(this::toDomain).toList();
    }

    @Override
    public Optional<PrizePool> findPoolByActivityId(String activityId) {
        PrizePoolDO poolDO = prizePoolMapper.findByActivityId(activityId);
        if (poolDO == null) return Optional.empty();
        List<Prize> prizes = findByActivityId(activityId);
        PrizePool pool = new PrizePool(activityId, prizes);
        pool.setVersion(poolDO.getVersion());
        return Optional.of(pool);
    }

    @Override
    public List<UnlockRule> findUnlockRulesByActivityId(String activityId) {
        return prizePoolMapper.findUnlockRules(activityId).stream()
                .map(doObj -> {
                    if ("CONTINUOUS_DRAW".equals(doObj.getRuleType())) {
                        return new UnlockRule(doObj.getPrizeId(), doObj.getRuleType(), doObj.getRequiredCount());
                    }
                    return new UnlockRule(doObj.getPrizeId(), doObj.getRuleType(), doObj.getRequiredBalance());
                }).toList();
    }

    @Override
    public int deductStock(String prizeId) {
        return prizeMapper.deductStock(prizeId);
    }

    @Override
    public void save(Prize prize) {
        prizeMapper.insert(toDO(prize));
    }

    @Override
    public void savePool(PrizePool pool) {
        PrizePoolDO doObj = new PrizePoolDO();
        doObj.setActivityId(pool.getActivityId());
        doObj.setVersion(pool.getVersion());
        prizePoolMapper.insert(doObj);
    }

    private Prize toDomain(PrizeDO doObj) {
        Prize p = new Prize();
        p.setPrizeId(doObj.getPrizeId());
        p.setActivityId(doObj.getActivityId());
        p.setName(doObj.getName());
        p.setType(doObj.getType());
        p.setValue(doObj.getValue());
        p.setTotalStock(doObj.getTotalStock());
        p.setRemainStock(doObj.getRemainStock());
        p.setProbability(doObj.getProbability());
        p.setStatus(doObj.getStatus());
        p.setCreatedAt(doObj.getCreatedAt());
        p.setUpdatedAt(doObj.getUpdatedAt());
        return p;
    }

    private PrizeDO toDO(Prize p) {
        PrizeDO doObj = new PrizeDO();
        doObj.setPrizeId(p.getPrizeId());
        doObj.setActivityId(p.getActivityId());
        doObj.setName(p.getName());
        doObj.setType(p.getType());
        doObj.setValue(p.getValue());
        doObj.setTotalStock(p.getTotalStock());
        doObj.setRemainStock(p.getRemainStock());
        doObj.setProbability(p.getProbability());
        doObj.setStatus(p.getStatus());
        return doObj;
    }
}