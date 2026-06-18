package com.example.campusnotice.interceptor;

import com.example.campusnotice.util.JwtUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT权限拦截器 - 拦截后台管理请求
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(AuthInterceptor.class);

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 从请求头获取Token
        String token = request.getHeader("Authorization");
        
        if (token == null || token.isEmpty()) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"未登录\",\"data\":null}");
            return false;
        }
        
        // 去除Bearer前缀
        if (token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        // 验证Token
        if (!jwtUtil.validateToken(token)) {
            response.setStatus(401);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":401,\"message\":\"令牌无效或已过期\",\"data\":null}");
            return false;
        }

        // 检查Token是否在Redis黑名单中（已被其他标签页登出）
        try {
            String blacklisted = redisTemplate.opsForValue().get("blacklist:token:" + token);
            if (blacklisted != null) {
                log.info("Token已被拉黑，拒绝访问: {}", jwtUtil.getUserIdFromToken(token));
                response.setStatus(401);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write("{\"code\":401,\"message\":\"令牌已失效，请重新登录\",\"data\":null}");
                return false;
            }
        } catch (Exception e) {
            log.warn("Redis不可用，跳过黑名单检查: {}", e.getMessage());
        }

        // 检查是否为管理员
        Integer role = jwtUtil.getRoleFromToken(token);
        if (role != 1) {
            response.setStatus(403);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"code\":403,\"message\":\"无权限访问\",\"data\":null}");
            return false;
        }
        
        // 将用户信息存入request，供Controller使用
        request.setAttribute("userId", jwtUtil.getUserIdFromToken(token));
        request.setAttribute("stuNo", jwtUtil.getStuNoFromToken(token));
        request.setAttribute("role", role);
        
        return true;
    }
}
