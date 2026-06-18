package com.example.campusnotice.common;

import java.util.concurrent.TimeUnit;

/**
 * 缓存服务接口
 * 统一封装缓存操作，支持优雅降级
 */
public interface CacheService {

    /**
     * 获取缓存
     * @param key 缓存键
     * @param clazz 期望类型
     * @return 缓存值，Redis 不可用时返回 null
     */
    <T> T get(String key, Class<T> clazz);

    /**
     * 设置缓存
     * @param key 缓存键
     * @param value 缓存值
     * @param ttl 过期时间
     * @param unit 时间单位
     */
    void set(String key, Object value, long ttl, TimeUnit unit);

    /**
     * 删除缓存
     * @param key 缓存键
     */
    void delete(String key);

    /**
     * 模糊匹配删除
     * @param pattern 键模式（如 "notice:list:*"）
     */
    void deletePattern(String pattern);
}
