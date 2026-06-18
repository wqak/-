package com.example.campusnotice.common;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * 统一 API 响应对象
 * 所有控制器方法统一返回此对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {

    /** 状态码（兼容旧版，始终与 errorCode 一致） */
    private Integer code;

    /** 错误码（增强版，对应 ErrorCode 枚举） */
    private Integer errorCode;

    /** 提示消息 */
    private String message;

    /** 响应数据 */
    private T data;

    /** 响应时间戳 */
    private Long timestamp;

    // ========== 兼容旧版构造器 ==========

    public Result(Integer code, String message, T data) {
        this.code = code;
        this.errorCode = code;
        this.message = message;
        this.data = data;
        this.timestamp = Instant.now().toEpochMilli();
    }

    // ========== 成功响应 ==========

    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    public static <T> Result<T> success() {
        return new Result<>(200, "操作成功", null);
    }

    public static <T> Result<T> success(String message, T data) {
        Result<T> result = new Result<>(200, message, data);
        return result;
    }

    /** 仅返回成功消息（无数据） */
    public static Result<Void> successMessage(String message) {
        return new Result<>(200, message, null);
    }

    // ========== 错误响应（旧版兼容） ==========

    public static <T> Result<T> error(String message) {
        return error(ErrorCode.INTERNAL_ERROR, message);
    }

    // ========== 错误响应（增强版，基于 ErrorCode） ==========

    public static <T> Result<T> error(ErrorCode errorCode) {
        return error(errorCode, errorCode.getMessage());
    }

    public static <T> Result<T> error(ErrorCode errorCode, String message) {
        Result<T> result = new Result<>();
        result.setCode(errorCode.getCode());
        result.setErrorCode(errorCode.getCode());
        result.setMessage(message);
        result.setData(null);
        result.setTimestamp(Instant.now().toEpochMilli());
        return result;
    }

    // ========== 便捷方法 ==========

    public boolean isSuccess() {
        return code != null && code == 200;
    }
}
