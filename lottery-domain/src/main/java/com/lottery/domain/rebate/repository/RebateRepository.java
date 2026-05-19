package com.lottery.domain.rebate.repository;

import com.lottery.domain.rebate.model.AuditTask;
import com.lottery.domain.rebate.model.RebateOrder;

import java.util.List;
import java.util.Optional;

/**
 * 返利仓储接口
 */
public interface RebateRepository {

    void saveOrder(RebateOrder order);

    void updateOrder(RebateOrder order);

    Optional<RebateOrder> findByOrderId(String orderId);

    List<RebateOrder> findByUserId(String userId, int offset, int limit);

    List<RebateOrder> findPendingOrders(int offset, int limit);

    List<RebateOrder> findExpiredOrders();

    void saveAuditTask(AuditTask task);
}