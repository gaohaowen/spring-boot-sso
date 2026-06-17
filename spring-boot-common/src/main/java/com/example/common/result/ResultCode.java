package com.example.common.result;

/**
 * 返回码枚举
 * 定义系统常用的状态码
 *
 * @author example
 */
public enum ResultCode {

    SUCCESS(200, "操作成功"),
    FAIL(500, "操作失败"),
    UNAUTHORIZED(401, "未登录或登录已过期"),
    FORBIDDEN(403, "无权限访问"),
    NOT_FOUND(404, "资源未找到"),
    METHOD_NOT_ALLOWED(405, "请求方法不支持"),
    PARAM_ERROR(400, "参数错误"),
    LOGIN_ERROR(4011, "用户名或密码错误"),
    ACCOUNT_DISABLED(4012, "账号已被禁用"),
    ACCOUNT_LOCKED(4013, "账号已被锁定"),
    TOKEN_INVALID(4014, "Token无效"),
    TOKEN_EXPIRED(4015, "Token已过期"),
    DATA_EXIST(5001, "数据已存在"),
    DATA_NOT_EXIST(5002, "数据不存在"),
    SYSTEM_ERROR(5000, "系统错误，请稍后重试"),
    SERVICE_UNAVAILABLE(503, "服务暂不可用");

    private final Integer code;
    private final String message;

    ResultCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
