package com.lottery.api.controller;

import com.lottery.application.service.SignInApplicationService;
import com.lottery.common.exception.BizException;
import com.lottery.common.util.Result;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/signin")
public class SignInController {

    private final SignInApplicationService signInService;

    public SignInController(SignInApplicationService signInService) {
        this.signInService = signInService;
    }

    @PostMapping
    public Result<SignInResultDTO> signIn(@RequestBody SignInRequest request) {
        try {
            var result = signInService.signIn(request.userId());
            return Result.success(new SignInResultDTO(result));
        } catch (BizException e) {
            return Result.failure(e);
        }
    }

    @GetMapping("/status")
    public Result<SignInStatusDTO> status(@RequestParam String userId) {
        var status = signInService.getStatus(userId);
        return Result.success(new SignInStatusDTO(status));
    }

    // ---- DTO ----
    public record SignInRequest(String userId) {}

    public record SignInResultDTO(boolean success, int consecutiveDays, long pointsEarned, boolean bonusApplied) {
        SignInResultDTO(SignInApplicationService.SignInResult r) {
            this(r.success(), r.consecutiveDays(), r.pointsEarned(), r.bonusApplied());
        }
    }

    public record SignInStatusDTO(boolean todaySigned, int consecutiveDays, boolean nextIsBonusDay) {
        SignInStatusDTO(SignInApplicationService.SignInStatus s) {
            this(s.todaySigned(), s.consecutiveDays(), s.nextIsBonusDay());
        }
    }
}