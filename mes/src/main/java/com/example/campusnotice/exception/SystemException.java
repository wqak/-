package com.example.campusnotice.exception;

import com.example.campusnotice.common.ErrorCode;

/**
 * 系统异常：不可恢复的系统级错误
 * 例如：数据库连接失败、文件系统错误等
 */
public class SystemException extends BaseException {

    public SystemException(ErrorCode errorCode) {
        super(errorCode);
    }

    public SystemException(ErrorCode errorCode, String message) {
        super(errorCode, message);
    }

    public SystemException(ErrorCode errorCode, String message, Throwable cause) {
        super(errorCode, message, cause);
    }

    public SystemException(String message, Throwable cause) {
        super(ErrorCode.INTERNAL_ERROR, message, cause);
    }
}
