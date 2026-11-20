package com.study.common;

/**
 * 数据访问异常：把受检 SQLException 转换为运行时异常，避免污染上层签名。
 */
public class DataAccessException extends RuntimeException {

    public DataAccessException(String message, Throwable cause) {
        super(message, cause);
    }

    public DataAccessException(String message) {
        super(message);
    }
}
