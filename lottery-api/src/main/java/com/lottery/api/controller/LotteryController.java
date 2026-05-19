package com.lottery.api.controller;

import com.lottery.application.coordinator.DrawCoordinator;
import com.lottery.common.exception.BizException;
import com.lottery.common.util.Result;
import com.lottery.domain.lottery.model.DrawResult;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/lottery")
public class LotteryController {

    private final DrawCoordinator drawCoordinator;

    public LotteryController(DrawCoordinator drawCoordinator) {
        this.drawCoordinator = drawCoordinator;
    }

    /**
     * 抽奖（性能关键路径，目标 <100ms）
     */
    @PostMapping("/draw")
    public Result<DrawResultDTO> draw(@RequestBody DrawRequest request) {
        try {
            DrawResult result = drawCoordinator.draw(request.userId(), request.activityId());
            return Result.success(new DrawResultDTO(result));
        } catch (BizException e) {
            return Result.failure(e);
        }
    }

    /**
     * 保底进度查询
     */
    @GetMapping("/guarantee/status")
    public Result<GuaranteeStatusDTO> guaranteeStatus(
            @RequestParam String userId, @RequestParam String activityId) {
        var status = drawCoordinator.getGuaranteeStatus(userId, activityId);
        return Result.success(new GuaranteeStatusDTO(status));
    }

    // ---- DTO ----
    public record DrawRequest(String userId, String activityId) {}

    public record DrawResultDTO(String prizeId, String prizeType, String prizeName,
                                Long returnPoints, boolean guaranteeHit, int guaranteeRemaining) {
        DrawResultDTO(DrawResult r) {
            this(r.getPrizeId(), r.getPrizeType(), r.getPrizeName(),
                    r.getReturnPoints(), r.isGuaranteeHit(), r.getGuaranteeRemaining());
        }
    }

    public record GuaranteeStatusDTO(int currentCount, int currentThreshold) {
        GuaranteeStatusDTO(DrawCoordinator.GuaranteeStatus s) {
            this(s.currentCount(), s.currentThreshold());
        }
    }
}