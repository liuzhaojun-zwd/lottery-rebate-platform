package com.lottery.application.coordinator;

import com.lottery.domain.rebate.model.RebateOrder;
import com.lottery.domain.rebate.repository.RebateRepository;
import com.lottery.common.exception.BizException;
import com.lottery.infrastructure.messaging.event.LotteryEvent;
import com.lottery.infrastructure.messaging.producer.EventPublisher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static com.lottery.common.constant.LotteryConstants.TOPIC_REBATE_APPROVED;
import static com.lottery.common.constant.LotteryConstants.TOPIC_REBATE_REFUND;

/**
 * 返利审核编排器
 *
 * 双向责任链：
 *   审核拒绝 → Chain A: RebateOrder状态更新(REJECTED)
 *              → Chain B: Account积分回退(+amount) via Kafka
 *   审核通过 → Kafka事件 → 积分域消费发放积分
 *   24h超时  → 定时任务扫描 → 自动回退积分
 */
@Component
public class RebateAuditCoordinator {

    private static final Logger log = LoggerFactory.getLogger(RebateAuditCoordinator.class);

    private final RebateRepository rebateRepository;
    private final EventPublisher eventPublisher;

    public RebateAuditCoordinator(RebateRepository rebateRepository, EventPublisher eventPublisher) {
        this.rebateRepository = rebateRepository;
        this.eventPublisher = eventPublisher;
    }

    /**
     * 创建返利申请
     */
    @Transactional
    public RebateOrder apply(String userId, Long amount) {
        if (amount <= 0 || amount > 100000) {
            throw new BizException(BizException.REBATE_AMOUNT_INVALID, "返利金额无效");
        }

        String orderId = "RB" + UUID.randomUUID().toString().replace("-", "").substring(0, 20).toUpperCase();
        RebateOrder order = new RebateOrder(orderId, userId, amount);
        rebateRepository.saveOrder(order);
        log.info("Rebate applied: orderId={}, userId={}, amount={}", orderId, userId, amount);
        return order;
    }

    /**
     * 审核返利订单
     */
    @Transactional
    public RebateOrder audit(String orderId, String auditorId, boolean approved, String remark) {
        RebateOrder order = rebateRepository.findByOrderId(orderId)
                .orElseThrow(() -> new BizException(BizException.REBATE_NOT_FOUND, "返利订单不存在"));

        if (!order.isPending()) {
            throw new BizException(BizException.REBATE_ALREADY_AUDITED, "订单已审核");
        }

        if (approved) {
            order.approve();
            rebateRepository.updateOrder(order);

            // 发 Kafka 事件 → 积分域发放积分
            Map<String, Object> payload = new HashMap<>();
            payload.put("amount", order.getAmount());
            payload.put("remark", remark);
            eventPublisher.publish(TOPIC_REBATE_APPROVED, new LotteryEvent(
                    UUID.randomUUID().toString(), "REBATE_APPROVED", order.getUserId(), orderId, payload));

            log.info("Rebate approved: orderId={}, auditorId={}", orderId, auditorId);
        } else {
            order.reject();
            rebateRepository.updateOrder(order);

            // 发 Kafka 事件 → 积分域回退积分
            Map<String, Object> payload = new HashMap<>();
            payload.put("amount", order.getAmount());
            payload.put("remark", remark);
            eventPublisher.publish(TOPIC_REBATE_REFUND, new LotteryEvent(
                    UUID.randomUUID().toString(), "REBATE_REFUND", order.getUserId(), orderId, payload));

            log.info("Rebate rejected: orderId={}, auditorId={}", orderId, auditorId);
        }

        return order;
    }

    /**
     * 扫描超时订单（定时任务调用）
     */
    @Transactional
    public void processExpiredOrders() {
        List<RebateOrder> expired = rebateRepository.findExpiredOrders();
        for (RebateOrder order : expired) {
            order.timeoutRefund();
            rebateRepository.updateOrder(order);

            Map<String, Object> payload = new HashMap<>();
            payload.put("amount", order.getAmount());
            payload.put("reason", "TIMEOUT");
            eventPublisher.publish(TOPIC_REBATE_REFUND, new LotteryEvent(
                    UUID.randomUUID().toString(), "REBATE_REFUND", order.getUserId(), order.getOrderId(), payload));

            log.info("Rebate timeout refunded: orderId={}, userId={}", order.getOrderId(), order.getUserId());
        }
    }

    /**
     * 查询订单详情
     */
    public RebateOrder getOrder(String orderId) {
        return rebateRepository.findByOrderId(orderId)
                .orElseThrow(() -> new BizException(BizException.REBATE_NOT_FOUND, "返利订单不存在"));
    }
}