package com.lottery.common.exception;

/**
 * 业务异常 — 带错误码，全局异常处理器统一拦截
 */
public class BizException extends RuntimeException {

    private final String code;

    public BizException(String code, String message) {
        super(message);
        this.code = code;
    }

    public BizException(String code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    // ---- 预定义错误码 ----
    public static final String INSUFFICIENT_BALANCE = "BALANCE_001";
    public static final String ACCOUNT_NOT_FOUND = "BALANCE_002";
    public static final String DAILY_LIMIT_EXCEEDED = "BALANCE_003";

    public static final String DRAW_FAILED = "DRAW_001";
    public static final String DRAW_COOLDOWN = "DRAW_002";
    public static final String ACTIVITY_NOT_ACTIVE = "DRAW_003";

    public static final String USER_BLACKLISTED = "RISK_001";
    public static final String RATE_LIMITED = "RISK_002";

    public static final String ALREADY_SIGNED_IN = "SIGN_001";

    public static final String REBATE_NOT_FOUND = "REBATE_001";
    public static final String REBATE_ALREADY_AUDITED = "REBATE_002";
    public static final String REBATE_AMOUNT_INVALID = "REBATE_003";

    public static final String PRIZE_STOCK_EMPTY = "PRIZE_001";
    public static final String PRIZE_NOT_FOUND = "PRIZE_002";

    public static final String USER_NOT_FOUND = "USER_001";
}