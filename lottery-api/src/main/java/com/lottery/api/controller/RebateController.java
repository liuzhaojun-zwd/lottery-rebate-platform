package com.lottery.api.controller;

import com.lottery.application.coordinator.RebateAuditCoordinator;
import com.lottery.common.exception.BizException;
import com.lottery.common.util.Result;
import com.lottery.domain.rebate.model.RebateOrder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/rebate")
public class RebateController {

    private final RebateAuditCoordinator rebateCoordinator;

    public RebateController(RebateAuditCoordinator rebateCoordinator) {
        this.rebateCoordinator = rebateCoordinator;
    }

    /**
     * 用户申请返利
     */
    @PostMapping("/apply")
    public Result<RebateOrderDTO> apply(@RequestBody RebateApplyRequest request) {
        try {
            var order = rebateCoordinator.apply(request.userId(), request.amount());
            return Result.success(new RebateOrderDTO(order));
        } catch (BizException e) {
            return Result.failure(e);
        }
    }

    /**
     * 审核返利（管理后台）
     */
    @PostMapping("/audit")
    public Result<RebateOrderDTO> audit(@RequestBody AuditRequest request) {
        try {
            var order = rebateCoordinator.audit(
                    request.orderId(), request.auditorId(), request.approved(), request.remark());
            return Result.success(new RebateOrderDTO(order));
        } catch (BizException e) {
            return Result.failure(e);
        }
    }

    /**
     * 查询订单
     */
    @GetMapping("/order/{orderId}")
    public Result<RebateOrderDTO> getOrder(@PathVariable String orderId) {
        try {
            var order = rebateCoordinator.getOrder(orderId);
            return Result.success(new RebateOrderDTO(order));
        } catch (BizException e) {
            return Result.failure(e);
        }
    }

    // ---- DTO ----
    public record RebateApplyRequest(String userId, Long amount) {}
    public record AuditRequest(String orderId, String auditorId, boolean approved, String remark) {}

    public record RebateOrderDTO(String orderId, String userId, Long amount, String status,
                                 String remark, String createdAt) {
        RebateOrderDTO(RebateOrder o) {
            this(o.getOrderId(), o.getUserId(), o.getAmount(), o.getStatus(),
                    o.getRemark(), o.getCreatedAt() != null ? o.getCreatedAt().toString() : null);
        }
    }
}