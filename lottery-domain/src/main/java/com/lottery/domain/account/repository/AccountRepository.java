package com.lottery.domain.account.repository;

import com.lottery.domain.account.model.Account;
import com.lottery.domain.account.model.Transaction;

import java.util.List;
import java.util.Optional;

/**
 * 积分账户仓储接口
 */
public interface AccountRepository {

    Optional<Account> findByUserId(String userId);

    /**
     * 乐观锁更新余额
     * @param account 含新版本号的账户
     * @return 影响行数（0=并发冲突）
     */
    int updateBalance(Account account);

    void save(Account account);

    void saveTransaction(Transaction tx);

    boolean existsByEventId(String eventId);

    List<Transaction> findTransactions(String userId, int offset, int limit);

    List<Transaction> findTransactionsByType(String userId, String type, int offset, int limit);
}