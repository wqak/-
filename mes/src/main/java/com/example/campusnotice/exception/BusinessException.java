package com.example.campusnotice.exception;

import com.example.campusnotice.common.ErrorCode;

/**
 * 业务异常：用于可预见的业务规则冲突
 * 例如：学号已存在、原密码错误、分类下有公告等
 */
public class BusinessException extends BaseException {

    public BusinessException(ErrorCode errorCode) {
        super(errorCode);
    }

    public BusinessException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    public BusinessException(ErrorCode errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }
}
