package com.example.campusnotice.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ResultTest {

    @Test
    void testSuccessWithData() {
        Result<String> result = Result.success("test data");
        assertTrue(result.isSuccess());
        assertEquals(200, result.getCode());
        assertEquals("test data", result.getData());
        assertNotNull(result.getTimestamp());
    }

    @Test
    void testSuccessWithoutData() {
        Result<Void> result = Result.success();
        assertTrue(result.isSuccess());
        assertEquals(200, result.getCode());
        assertNull(result.getData());
    }

    @Test
    void testErrorWithMessage() {
        Result<Void> result = Result.error("发生错误");
        assertFalse(result.isSuccess());
        assertEquals(5000, result.getCode());
        assertEquals("发生错误", result.getMessage());
    }

    @Test
    void testErrorWithErrorCode() {
        Result<Void> result = Result.error(ErrorCode.UNAUTHORIZED);
        assertFalse(result.isSuccess());
        assertEquals(401, result.getCode());
        assertEquals("未登录或令牌已过期", result.getMessage());
    }

    @Test
    void testErrorWithCustomMessage() {
        Result<Void> result = Result.error(ErrorCode.BAD_REQUEST, "自定义错误消息");
        assertFalse(result.isSuccess());
        assertEquals(400, result.getCode());
        assertEquals("自定义错误消息", result.getMessage());
    }

    @Test
    void testAllErrorCodes() {
        for (ErrorCode ec : ErrorCode.values()) {
            Result<Void> result = Result.error(ec);
            assertNotNull(result.getCode());
            assertNotNull(result.getMessage());
            assertNotNull(result.getTimestamp());
            assertEquals(result.getCode(), result.getErrorCode());
        }
    }
}
