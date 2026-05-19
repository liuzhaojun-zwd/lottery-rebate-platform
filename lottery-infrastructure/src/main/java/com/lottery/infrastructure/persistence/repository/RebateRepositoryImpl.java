package com.lottery.infrastructure.persistence.repository;

import com.lottery.domain.rebate.model.AuditTask;
import com.lottery.domain.rebate.model.RebateOrder;
import com.lottery.domain.rebate.repository.RebateRepository;
import com.lottery.infrastructure.persistence.entity.RebateOrderDO;
import com.lottery.infrastructure.persistence.mapper.RebateMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class RebateRepositoryImpl implements RebateRepository {

    private final RebateMapper rebateMapper;

    public RebateRepositoryImpl(RebateMapper rebateMapper) {
        this.rebateMapper = rebateMapper;
    }

    @Override
    public void saveOrder(RebateOrder order) {
        rebateMapper.insert(toDO(order));
    }

    @Override
    public void updateOrder(RebateOrder order) {
        rebateMapper.update(toDO(order));
    }

    @Override
    public Optional<RebateOrder> findByOrderId(String orderId) {
        RebateOrderDO doObj = rebateMapper.findByOrderId(orderId);
        if (doObj == null) return Optional.empty();
        return Optional.of(toDomain(doObj));
    }

    @Override
    public List<RebateOrder> findByUserId(String userId, int offset, int limit) {
        return rebateMapper.findByUserId(userId, offset, limit).stream()
                .map(this::toDomain).toList();
    }

    @Override
    public List<RebateOrder> findPendingOrders(int offset, int limit) {
        return rebateMapper.findPendingOrders(offset, limit).stream()
                .map(this::toDomain).toList();
    }

    @Override
    public List<RebateOrder> findExpiredOrders() {
        return rebateMapper.findExpiredOrders().stream()
                .map(this::toDomain).toList();
    }

    @Override
    public void saveAuditTask(AuditTask task) {
        // For simplicity, audit tasks are handled via the same table or separate mechanism
    }

    private RebateOrder toDomain(RebateOrderDO doObj) {
        RebateOrder o = new RebateOrder();
        o.setOrderId(doObj.getOrderId());
        o.setUserId(doObj.getUserId());
        o.setAmount(doObj.getAmount());
        o.setStatus(doObj.getStatus());
        o.setRemark(doObj.getRemark());
        o.setCreatedAt(doObj.getCreatedAt());
        o.setUpdatedAt(doObj.getUpdatedAt());
        return o;
    }

    private RebateOrderDO toDO(RebateOrder o) {
        RebateOrderDO doObj = new RebateOrderDO();
        doObj.setOrderId(o.getOrderId());
        doObj.setUserId(o.getUserId());
        doObj.setAmount(o.getAmount());
        doObj.setStatus(o.getStatus());
        doObj.setRemark(o.getRemark());
        return doObj;
    }
}