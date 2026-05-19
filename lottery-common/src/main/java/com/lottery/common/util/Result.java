package com.lottery.common.util;

import com.lottery.common.exception.BizException;

/**
 * 统一 API 响应
 */
public class Result<T> {

    private int code;
    private String message;
    private T data;

    private Result() {}

    public static <T> Result<T> success(T data) {
        Result<T> r = new Result<>();
        r.code = 200;
        r.message = "success";
        r.data = data;
        return r;
    }

    public static <T> Result<T> success() {
        return success(null);
    }

    public static <T> Result<T> failure(int code, String message) {
        Result<T> r = new Result<>();
        r.code = code;
        r.message = message;
        return r;
    }

    public static <T> Result<T> failure(BizException e) {
        return failure(400, e.getMessage());
    }

    public int getCode() { return code; }
    public String getMessage() { return message; }
    public T getData() { return data; }
}