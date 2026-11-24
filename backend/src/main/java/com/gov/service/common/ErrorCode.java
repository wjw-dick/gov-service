package com.gov.service.common;

public enum ErrorCode {
    PARAM_ERROR(40000, "参数校验失败"),
    UNAUTHORIZED(40100, "未登录或会话已失效"),
    LOGIN_FAILED(40101, "账号或密码错误"),
    ACCOUNT_LOCKED(40102, "账号已锁定，请稍后重试"),
    OTP_REQUIRED(40103, "请输入动态验证码"),
    OTP_INVALID(40104, "动态验证码错误"),
    FORBIDDEN(40300, "无权访问"),
    TENANT_DISABLED(40310, "租户已停用或到期"),
    TENANT_OVERDUE(40311, "租户欠费，仅可查看"),
    QUOTA_EXCEEDED(40320, "已超出套餐配额"),
    NOT_FOUND(40400, "数据不存在"),
    VERSION_CONFLICT(40900, "数据已被他人修改，请刷新后重试"),
    STATUS_CONFLICT(40901, "当前状态不允许该操作"),
    BIZ_ERROR(50000, "业务处理失败"),
    SERVER_ERROR(50001, "系统繁忙，请稍后重试");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
