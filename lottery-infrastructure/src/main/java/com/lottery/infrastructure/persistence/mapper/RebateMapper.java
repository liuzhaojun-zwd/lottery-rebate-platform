package com.lottery.infrastructure.persistence.mapper;

import com.lottery.infrastructure.persistence.entity.RebateOrderDO;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface RebateMapper {

    @Select("SELECT * FROM rebate_order WHERE order_id = #{orderId}")
    @Results(id = "rebateMap", value = {
        @Result(property = "orderId", column = "order_id"),
        @Result(property = "userId", column = "user_id"),
        @Result(property = "createdAt", column = "created_at"),
        @Result(property = "updatedAt", column = "updated_at")
    })
    RebateOrderDO findByOrderId(String orderId);

    @Insert("INSERT INTO rebate_order (order_id, user_id, amount, status, remark) VALUES (#{orderId}, #{userId}, #{amount}, #{status}, #{remark})")
    int insert(RebateOrderDO order);

    @Update("UPDATE rebate_order SET status = #{status}, remark = #{remark}, updated_at = NOW() WHERE order_id = #{orderId}")
    int update(RebateOrderDO order);

    @Select("SELECT * FROM rebate_order WHERE user_id = #{userId} ORDER BY created_at DESC LIMIT #{limit} OFFSET #{offset}")
    List<RebateOrderDO> findByUserId(@Param("userId") String userId, @Param("offset") int offset, @Param("limit") int limit);

    @Select("SELECT * FROM rebate_order WHERE status = 'PENDING_AUDIT' ORDER BY created_at ASC LIMIT #{limit} OFFSET #{offset}")
    List<RebateOrderDO> findPendingOrders(@Param("offset") int offset, @Param("limit") int limit);

    @Select("SELECT * FROM rebate_order WHERE status = 'PENDING_AUDIT' AND created_at < DATE_SUB(NOW(), INTERVAL 24 HOUR)")
    List<RebateOrderDO> findExpiredOrders();
}