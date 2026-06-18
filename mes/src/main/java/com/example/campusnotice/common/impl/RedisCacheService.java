package com.example.campusnotice.common.impl;

import com.alibaba.fastjson.JSON;
import com.example.campusnotice.common.CacheService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis 缓存服务实现
 * 封装 StringRedisTemplate，支持优雅降级（Redis 不可用时静默返回 null）
 */
@Service
public class RedisCacheService implements CacheService {

    private static final Logger log = LoggerFactory.getLogger(RedisCacheService.class);

    private final StringRedisTemplate redisTemplate;

    public RedisCacheService(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @Override
    public <T> T get(String key, Class<T> clazz) {
        try {
            String value = redisTemplate.opsForValue().get(key);
            if (StringUtils.hasText(value)) {
                return JSON.parseObject(value, clazz);
            }
        } catch (Exception e) {
            log.warn("Redis 读取缓存失败 [{}]: {}", key, e.getMessage());
        }
        return null;
    }

    @Override
    public void set(String key, Object value, long ttl, TimeUnit unit) {
        try {
            redisTemplate.opsForValue().set(key, JSON.toJSONString(value), ttl, unit);
        } catch (Exception e) {
            log.warn("Redis 写入缓存失败 [{}]: {}", key, e.getMessage());
        }
    }

    @Override
    public void delete(String key) {
        try {
            redisTemplate.delete(key);
        } catch (Exception e) {
            log.warn("Redis 删除缓存失败 [{}]: {}", key, e.getMessage());
        }
    }

    @Override
    public void deletePattern(String pattern) {
        try {
            Set<String> keys = redisTemplate.keys(pattern);
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
        } catch (Exception e) {
            log.warn("Redis 批量删除缓存失败 [{}]: {}", pattern, e.getMessage());
        }
    }
}
