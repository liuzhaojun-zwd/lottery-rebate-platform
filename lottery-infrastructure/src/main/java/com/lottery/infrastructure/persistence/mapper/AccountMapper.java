package com.lottery.infrastructure.persistence.mapper;

import com.lottery.infrastructure.persistence.entity.AccountDO;
import com.lottery.infrastructure.persistence.entity.TransactionDO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface AccountMapper {

    @Select("SELECT * FROM account WHERE user_id = #{userId}")
    @Results(id = "accountMap", value = {
        @Result(property = "userId", column = "user_id"),
        @Result(property = "createdAt", column = "created_at"),
        @Result(property = "updatedAt", column = "updated_at")
    })
    AccountDO findByUserId(String userId);

    @Insert("INSERT INTO account (user_id, balance, version) VALUES (#{userId}, #{balance}, #{version})")
    int insert(AccountDO account);

    @Update("UPDATE account SET balance = #{balance}, version = #{version}, updated_at=NOW() WHERE user_id = #{userId} AND version = #{version} - 1")
    int updateBalance(AccountDO account);

    @Insert("INSERT INTO account_tx_log (user_id, amount, type, source_id, event_id, balance_before, balance_after) " +
            "VALUES (#{userId}, #{amount}, #{type}, #{sourceId}, #{eventId}, #{balanceBefore}, #{balanceAfter})")
    int insertTransaction(TransactionDO tx);

    @Select("SELECT COUNT(1) FROM account_tx_log WHERE event_id = #{eventId}")
    int countByEventId(String eventId);

    @Select("SELECT * FROM account_tx_log WHERE user_id = #{userId} ORDER BY created_at DESC LIMIT #{limit} OFFSET #{offset}")
    @Results(id = "txMap", value = {
        @Result(property = "txId", column = "tx_id"),
        @Result(property = "userId", column = "user_id"),
        @Result(property = "sourceId", column = "source_id"),
        @Result(property = "eventId", column = "event_id"),
        @Result(property = "balanceBefore", column = "balance_before"),
        @Result(property = "balanceAfter", column = "balance_after"),
        @Result(property = "createdAt", column = "created_at")
    })
    List<TransactionDO> findTransactions(@Param("userId") String userId, @Param("offset") int offset, @Param("limit") int limit);

    @Select("SELECT * FROM account_tx_log WHERE user_id = #{userId} AND type = #{type} ORDER BY created_at DESC LIMIT #{limit} OFFSET #{offset}")
    List<TransactionDO> findTransactionsByType(@Param("userId") String userId, @Param("type") String type,
                                                @Param("offset") int offset, @Param("limit") int limit);
}