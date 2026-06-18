package com.example.campusnotice.common;

/**
 * 错误码枚举
 * 定义了系统所有标准错误码，包含错误码编号、消息和对应 HTTP 状态码
 */
public enum ErrorCode {

    // ========== 成功 ==========
    SUCCESS(200, "操作成功"),

    // ========== 客户端错误 (4xx) ==========
    BAD_REQUEST(400, "请求参数错误"),
    UNAUTHORIZED(401, "未登录或令牌已过期"),
    FORBIDDEN(403, "权限不足"),
    NOT_FOUND(404, "请求的资源不存在"),
    METHOD_NOT_ALLOWED(405, "请求方法不允许"),
    CONFLICT(409, "资源冲突"),
    UNSUPPORTED_MEDIA_TYPE(415, "不支持的媒体类型"),
    VALIDATION_ERROR(422, "参数校验失败"),
    TOO_MANY_REQUESTS(429, "请求过于频繁，请稍后再试"),

    // ========== 业务错误 (4600-4699) ==========
    USER_NOT_FOUND(4600, "用户不存在"),
    USER_DISABLED(4601, "用户已被禁用"),
    PASSWORD_ERROR(4602, "原密码错误"),
    STUDENT_NO_EXISTS(4603, "学号已存在"),
    INVITE_CODE_INVALID(4604, "邀请码无效"),
    NOTICE_NOT_FOUND(4610, "公告不存在"),
    CATEGORY_NOT_FOUND(4620, "分类不存在"),
    CATEGORY_HAS_NOTICES(4621, "分类下存在公告，无法删除"),
    COMMENT_NOT_FOUND(4630, "评论不存在"),
    FAVORITE_EXISTS(4640, "已收藏，请勿重复操作"),
    FAVORITE_NOT_FOUND(4641, "收藏记录不存在"),

    // ========== 系统错误 (5xx) ==========
    INTERNAL_ERROR(5000, "服务器内部错误"),
    SERVICE_UNAVAILABLE(5003, "服务暂不可用"),
    DATA_ACCESS_ERROR(5001, "数据访问异常"),
    CACHE_UNAVAILABLE(5002, "缓存服务异常"),
    FILE_UPLOAD_ERROR(5004, "文件上传失败"),
    FILE_TOO_LARGE(5005, "文件大小超过限制");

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
