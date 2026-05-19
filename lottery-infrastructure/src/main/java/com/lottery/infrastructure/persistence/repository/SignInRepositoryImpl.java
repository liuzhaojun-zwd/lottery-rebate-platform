package com.lottery.infrastructure.persistence.repository;

import com.lottery.domain.signin.model.SignInRecord;
import com.lottery.domain.signin.repository.SignInRepository;
import com.lottery.infrastructure.persistence.entity.SignInRecordDO;
import com.lottery.infrastructure.persistence.mapper.SignInMapper;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.Optional;

@Repository
public class SignInRepositoryImpl implements SignInRepository {

    private final SignInMapper signInMapper;

    public SignInRepositoryImpl(SignInMapper signInMapper) {
        this.signInMapper = signInMapper;
    }

    @Override
    public void save(SignInRecord record) {
        signInMapper.insert(toDO(record));
    }

    @Override
    public Optional<SignInRecord> findByUserIdAndDate(String userId, LocalDate date) {
        SignInRecordDO doObj = signInMapper.findByUserIdAndDate(userId, date);
        if (doObj == null) return Optional.empty();
        return Optional.of(toDomain(doObj));
    }

    @Override
    public Optional<SignInRecord> findLatestByUserId(String userId) {
        SignInRecordDO doObj = signInMapper.findLatestByUserId(userId);
        if (doObj == null) return Optional.empty();
        return Optional.of(toDomain(doObj));
    }

    private SignInRecord toDomain(SignInRecordDO doObj) {
        return new SignInRecord(
                doObj.getUserId(), doObj.getSignInDate(), doObj.getConsecutiveDays(),
                doObj.getPointsEarned(), doObj.getBonusApplied() != null && doObj.getBonusApplied()
        );
    }

    private SignInRecordDO toDO(SignInRecord r) {
        SignInRecordDO doObj = new SignInRecordDO();
        doObj.setUserId(r.getUserId());
        doObj.setSignInDate(r.getSignInDate());
        doObj.setConsecutiveDays(r.getConsecutiveDays());
        doObj.setPointsEarned(r.getPointsEarned());
        doObj.setBonusApplied(r.getBonusApplied());
        return doObj;
    }
}