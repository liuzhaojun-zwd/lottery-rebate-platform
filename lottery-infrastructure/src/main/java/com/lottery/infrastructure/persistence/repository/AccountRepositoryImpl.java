package com.lottery.infrastructure.persistence.repository;

import com.lottery.domain.account.model.Account;
import com.lottery.domain.account.model.Transaction;
import com.lottery.domain.account.repository.AccountRepository;
import com.lottery.infrastructure.persistence.entity.AccountDO;
import com.lottery.infrastructure.persistence.entity.TransactionDO;
import com.lottery.infrastructure.persistence.mapper.AccountMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class AccountRepositoryImpl implements AccountRepository {

    private final AccountMapper accountMapper;

    public AccountRepositoryImpl(AccountMapper accountMapper) {
        this.accountMapper = accountMapper;
    }

    @Override
    public Optional<Account> findByUserId(String userId) {
        AccountDO doObj = accountMapper.findByUserId(userId);
        if (doObj == null) return Optional.empty();
        return Optional.of(toDomain(doObj));
    }

    @Override
    public int updateBalance(Account account) {
        return accountMapper.updateBalance(toDO(account));
    }

    @Override
    public void save(Account account) {
        accountMapper.insert(toDO(account));
    }

    @Override
    public void saveTransaction(Transaction tx) {
        accountMapper.insertTransaction(toTxDO(tx));
    }

    @Override
    public boolean existsByEventId(String eventId) {
        return accountMapper.countByEventId(eventId) > 0;
    }

    @Override
    public List<Transaction> findTransactions(String userId, int offset, int limit) {
        return accountMapper.findTransactions(userId, offset, limit).stream()
                .map(this::toTxDomain).toList();
    }

    @Override
    public List<Transaction> findTransactionsByType(String userId, String type, int offset, int limit) {
        return accountMapper.findTransactionsByType(userId, type, offset, limit).stream()
                .map(this::toTxDomain).toList();
    }

    private Account toDomain(AccountDO doObj) {
        Account a = new Account();
        a.setUserId(doObj.getUserId());
        a.setBalance(doObj.getBalance());
        a.setVersion(doObj.getVersion());
        a.setCreatedAt(doObj.getCreatedAt());
        a.setUpdatedAt(doObj.getUpdatedAt());
        return a;
    }

    private AccountDO toDO(Account a) {
        AccountDO doObj = new AccountDO();
        doObj.setUserId(a.getUserId());
        doObj.setBalance(a.getBalance());
        doObj.setVersion(a.getVersion());
        return doObj;
    }

    private TransactionDO toTxDO(Transaction tx) {
        TransactionDO doObj = new TransactionDO();
        doObj.setUserId(tx.getUserId());
        doObj.setAmount(tx.getAmount());
        doObj.setType(tx.getType());
        doObj.setSourceId(tx.getSourceId());
        doObj.setEventId(tx.getEventId());
        doObj.setBalanceBefore(tx.getBalanceBefore());
        doObj.setBalanceAfter(tx.getBalanceAfter());
        return doObj;
    }

    private Transaction toTxDomain(TransactionDO doObj) {
        Transaction tx = new Transaction();
        tx.setTxId(doObj.getTxId());
        tx.setUserId(doObj.getUserId());
        tx.setAmount(doObj.getAmount());
        tx.setType(doObj.getType());
        tx.setSourceId(doObj.getSourceId());
        tx.setEventId(doObj.getEventId());
        tx.setBalanceBefore(doObj.getBalanceBefore());
        tx.setBalanceAfter(doObj.getBalanceAfter());
        tx.setCreatedAt(doObj.getCreatedAt());
        return tx;
    }
}