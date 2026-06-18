package com.example.campusnotice.exception;

import com.example.campusnotice.common.ErrorCode;

/**
 * 资源未找到异常：当请求的资源（用户、公告、评论等）不存在时抛出
 */
public class ResourceNotFoundException extends BusinessException {

    private final String resourceType;
    private final Object resourceId;

    public ResourceNotFoundException(ErrorCode errorCode, String resourceType, Object resourceId) {
        super(errorCode, resourceType + "不存在: " + resourceId);
        this.resourceType = resourceType;
        this.resourceId = resourceId;
    }

    public ResourceNotFoundException(String resourceType, Object resourceId) {
        this(ErrorCode.NOT_FOUND, resourceType, resourceId);
    }

    public String getResourceType() {
        return resourceType;
    }

    public Object getResourceId() {
        return resourceId;
    }
}
