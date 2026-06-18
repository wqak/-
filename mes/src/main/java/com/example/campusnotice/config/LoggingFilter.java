package com.example.campusnotice.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

/**
 * 请求日志过滤器
 * - 为每个请求生成 traceId 并放入 MDC
 * - 记录请求方法、URI、处理耗时
 * - 从请求属性中提取 userId 放入 MDC
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class LoggingFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // 生成 traceId
        String traceId = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        MDC.put("traceId", traceId);

        try {
            filterChain.doFilter(request, response);

            // 请求结束后从 request 属性取出 userId（由拦截器设置）
            Object userIdAttr = request.getAttribute("userId");
            if (userIdAttr != null) {
                MDC.put("userId", String.valueOf(userIdAttr));
            }
        } finally {
            // 清理 MDC，防止线程池复用导致数据污染
            MDC.clear();
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        // 不对静态资源和 Actuator 健康检查做日志
        return path.startsWith("/uploads/")
                || path.startsWith("/actuator/health")
                || path.startsWith("/swagger-")
                || path.startsWith("/v3/api-docs");
    }
}
