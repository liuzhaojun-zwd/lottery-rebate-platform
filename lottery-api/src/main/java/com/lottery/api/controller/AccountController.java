package com.lottery.api.controller;

import com.lottery.common.util.Result;
import com.lottery.domain.account.repository.AccountRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/account")
public class AccountController {

    private final AccountRepository accountRepository;

    public AccountController(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @GetMapping("/balance")
    public Result<BalanceDTO> balance(@RequestParam String userId) {
        return accountRepository.findByUserId(userId)
                .map(a -> Result.success(new BalanceDTO(a.getUserId(), a.getBalance(), a.getVersion())))
                .orElse(Result.failure(404, "账户不存在"));
    }

    @GetMapping("/transactions")
    public Result<?> transactions(@RequestParam String userId,
                                   @RequestParam(defaultValue = "0") int offset,
                                   @RequestParam(defaultValue = "20") int limit) {
        var txs = accountRepository.findTransactions(userId, offset, limit);
        return Result.success(txs);
    }

    public record BalanceDTO(String userId, Long balance, Long version) {}
}