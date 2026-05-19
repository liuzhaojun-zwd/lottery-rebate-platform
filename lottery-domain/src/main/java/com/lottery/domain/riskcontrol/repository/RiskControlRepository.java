package com.lottery.domain.riskcontrol.repository;

import com.lottery.domain.riskcontrol.model.BlacklistEntry;

import java.util.Optional;

/**
 * 风控仓储接口
 */
public interface RiskControlRepository {

    Optional<BlacklistEntry> findByUserId(String userId);

    void save(BlacklistEntry entry);

    void deleteByUserId(String userId);
}