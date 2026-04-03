package com.lab.common.exception;

import com.lab.common.response.ResultCode;
import lombok.Getter;

/**
 * 自定义全局业务异常
 */
@Getter
public class BusinessException extends RuntimeException {

    private final long code;

    public BusinessException(String message) {
        super(message);
        this.code = ResultCode.FAILED.getCode();
    }

    public BusinessException(ResultCode resultCode) {
        super(resultCode.getMessage());
        this.code = resultCode.getCode();
    }
}