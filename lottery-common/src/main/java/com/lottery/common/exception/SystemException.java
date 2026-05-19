package com.lottery.common.exception;

/**
 * 系统异常 — 不可预期的内部错误
 */
public class SystemException extends RuntimeException {

    public SystemException(String message) {
        super(message);
    }

    public SystemException(String message, Throwable cause) {
        super(message, cause);
    }
}