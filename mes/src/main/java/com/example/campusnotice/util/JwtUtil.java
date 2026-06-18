package com.example.campusnotice.util;

import com.example.campusnotice.config.ServerStartupManager;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类
 * 密钥从配置文件读取，支持多环境差异化配置
 */
@Component
public class JwtUtil {

    /** JWT 签名密钥（从配置读取，生产环境从环境变量注入） */
    @Value("${jwt.secret:campus-notice-jwt-dev-secret-key-2026}")
    private String secretKey;

    /** 令牌有效期（毫秒），默认 7 天 */
    @Value("${jwt.expiration:604800000}")
    private long expirationTime;

    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成JWT令牌
     */
    public String generateToken(Integer userId, String stuNo, Integer role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("stuNo", stuNo);
        claims.put("role", role);
        claims.put("startupId", ServerStartupManager.getStartupId());

        return Jwts.builder()
                .claims(claims)
                .subject(stuNo)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expirationTime))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * 解析JWT令牌
     */
    public Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 验证令牌是否有效
     */
    public boolean validateToken(String token) {
        try {
            Claims claims = parseToken(token);

            // 检查 Token 中的启动标识是否与当前服务器一致
            String tokenStartupId = claims.get("startupId", String.class);
            if (tokenStartupId == null || !tokenStartupId.equals(ServerStartupManager.getStartupId())) {
                return false;
            }

            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public Integer getUserIdFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.get("userId", Integer.class);
    }

    public String getStuNoFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.get("stuNo", String.class);
    }

    public Integer getRoleFromToken(String token) {
        Claims claims = parseToken(token);
        return claims.get("role", Integer.class);
    }

    /**
     * 获取Token剩余有效时间（毫秒）
     */
    public long getRemainingExpiration(String token) {
        Claims claims = parseToken(token);
        return claims.getExpiration().getTime() - System.currentTimeMillis();
    }
}
