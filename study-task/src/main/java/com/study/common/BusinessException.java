package com.study.common;

/**
 * 业务异常：由 Service 主动抛出，Servlet 统一转换为友好提示。
 */
public class BusinessException extends RuntimeException {

    private final int code;

    public BusinessException(String message) {
        this(message, 400);
    }

    public BusinessException(String message, int code) {
        super(message);
        this.code = code;
    }

    public int getCode() {
        return code;
    }
}
