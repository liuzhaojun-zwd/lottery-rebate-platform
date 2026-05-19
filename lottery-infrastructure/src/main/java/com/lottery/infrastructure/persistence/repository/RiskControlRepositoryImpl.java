package com.lottery.infrastructure.persistence.repository;

import com.lottery.domain.riskcontrol.model.BlacklistEntry;
import com.lottery.domain.riskcontrol.repository.RiskControlRepository;
import com.lottery.infrastructure.persistence.entity.BlacklistEntryDO;
import com.lottery.infrastructure.persistence.mapper.BlacklistMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class RiskControlRepositoryImpl implements RiskControlRepository {

    private final BlacklistMapper blacklistMapper;

    public RiskControlRepositoryImpl(BlacklistMapper blacklistMapper) {
        this.blacklistMapper = blacklistMapper;
    }

    @Override
    public Optional<BlacklistEntry> findByUserId(String userId) {
        BlacklistEntryDO doObj = blacklistMapper.findByUserId(userId);
        if (doObj == null) return Optional.empty();
        return Optional.of(toDomain(doObj));
    }

    @Override
    public void save(BlacklistEntry entry) {
        blacklistMapper.insert(toDO(entry));
    }

    @Override
    public void deleteByUserId(String userId) {
        blacklistMapper.deleteByUserId(userId);
    }

    private BlacklistEntry toDomain(BlacklistEntryDO doObj) {
        BlacklistEntry e = new BlacklistEntry();
        e.setId(doObj.getId());
        e.setUserId(doObj.getUserId());
        e.setReason(doObj.getReason());
        e.setDetectedAt(doObj.getDetectedAt());
        e.setExpiresAt(doObj.getExpiresAt());
        return e;
    }

    private BlacklistEntryDO toDO(BlacklistEntry e) {
        BlacklistEntryDO doObj = new BlacklistEntryDO();
        doObj.setUserId(e.getUserId());
        doObj.setReason(e.getReason());
        doObj.setExpiresAt(e.getExpiresAt());
        return doObj;
    }
}