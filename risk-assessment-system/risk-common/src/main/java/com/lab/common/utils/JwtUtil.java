package com.lab.common.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.Map;

public class JwtUtil {

    // 🌟 核心修复：定义一个固定的、至少 32 个字符长度的超级密钥（绝对不能用随机生成！）
    private static final String SECRET_STRING = "RiskSystemSuperSecretKeyWhichMustBeAtLeast32BytesLong2026!";

    // 将字符串转换为 JJWT 认识的 Key 对象
    private static final Key SECRET_KEY = Keys.hmacShaKeyFor(SECRET_STRING.getBytes(StandardCharsets.UTF_8));

    // Token 过期时间，比如 24 小时
    private static final long EXPIRATION_TIME = 1000 * 60 * 60 * 24;

    /**
     * 生成 Token (供 risk-auth 使用)
     */
    public static String generateToken(Long userId, String username) {
        return Jwts.builder()
                .claim("userId", userId)
                .claim("username", username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SECRET_KEY) // 🌟 使用固定密钥签名
                .compact();
    }
    // 🌟 修复后的方法
    public static String generateToken(Map<String, Object> claims) {
        return Jwts.builder()
                .setClaims(claims) // 把包含 roleCode 的 map 塞进去
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME)) // 统一使用上面的过期时间
                .signWith(SECRET_KEY) // 使用同一个超级秘钥签名！！！
                .compact();
    }

    /**
     * 解析 Token (供 risk-gateway 使用)
     */
    public static Claims parseToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(SECRET_KEY) // 🌟 使用同一把固定密钥解密
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * 🌟 补齐缺失的方法：直接从 Token 中提取 userId
     */
    public static Long getUserIdFromToken(String token) {
        // 安全校验：剔除前端可能自带的 "Bearer " 前缀
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }

        // 调用我们之前写的解析方法
        Claims claims = parseToken(token);

        // 提取并返回 userId
        return Long.parseLong(claims.get("userId").toString());
    }
}