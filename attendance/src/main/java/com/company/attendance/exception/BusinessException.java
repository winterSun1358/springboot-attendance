package com.company.attendance.exception;

import lombok.Getter;

/**
 * 业务异常：出现业务规则不符时抛出，全局处理器会转 JSON 返回
 */
@Getter
public class BusinessException extends RuntimeException {

    private final int code;   // 自定义错误码，可扩展

    public BusinessException(String message) {
        super(message);
        this.code = 400;
    }

    public BusinessException(String message, int code) {
        super(message);
        this.code = code;
    }
}