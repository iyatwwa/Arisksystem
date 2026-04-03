package com.lab.common.response;


import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 全局统一状态码枚举
 */
@Getter
@AllArgsConstructor
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAILED(500, "系统内部错误"),
    VALIDATE_FAILED(404, "参数检验失败"),
    UNAUTHORIZED(401, "暂未登录或token已经过期"),
    FORBIDDEN(403, "没有相关权限"),

    // 业务专属状态码可以继续往下加，例如：
    RISK_ASSESS_FAILED(5001, "智能风险评估计算异常"),
    PROJECT_NOT_FOUND(4001, "实验项目不存在");

    private final long code;
    private final String message;
}
