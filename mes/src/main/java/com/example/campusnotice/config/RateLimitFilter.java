package com.example.campusnotice.config;

import com.example.campusnotice.common.ErrorCode;
import com.example.campusnotice.common.Result;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Refill;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 请求频率限制过滤器
 * 基于 IP 地址的滑动窗口限流，防止恶意请求和暴力破解
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 3)
public class RateLimitFilter implements Filter {

    private static final Logger log = LoggerFactory.getLogger(RateLimitFilter.class);

    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    /** 通用 API 限流：100 次/分钟 */
    private final Bucket defaultBucket = createBucket(100, 1);

    /** 登录接口限流：10 次/分钟 */
    private final Bucket loginBucket = createBucket(10, 1);

    private static Bucket createBucket(long capacity, long minutes) {
        return Bucket.builder()
                .addLimit(Bandwidth.classic(capacity, Refill.greedy(capacity, Duration.ofMinutes(minutes))))
                .build();
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String clientIp = getClientIp(httpRequest);
        String requestUri = httpRequest.getRequestURI();

        // 选择适当的限流策略
        Bucket bucket;
        if (requestUri.contains("/user/login")) {
            bucket = buckets.computeIfAbsent(clientIp + ":login", k -> loginBucket);
        } else {
            bucket = buckets.computeIfAbsent(clientIp, k -> defaultBucket);
        }

        if (bucket.tryConsume(1)) {
            chain.doFilter(request, response);
        } else {
            log.warn("请求频率超限: IP={}, URI={}", clientIp, requestUri);
            httpResponse.setStatus(429);
            httpResponse.setContentType("application/json;charset=UTF-8");
            Result<Void> result = Result.error(ErrorCode.TOO_MANY_REQUESTS);
            httpResponse.getWriter().write(objectMapper.writeValueAsString(result));
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
}
