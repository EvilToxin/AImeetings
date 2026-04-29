package com.eviltoxin.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Map;

public class JwtUtil {

    /**
     * 创建JWT
     * @param secret 密钥
     * @param expiration 过期时间（ms）
     * @param claims 自定义数据
     * @return JWT Token
     */
    public static String generateToken(String secret, long expiration, Map<String, Object> claims){

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));

        return Jwts.builder()
                .claims(claims)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key)
                .compact();
    }

    /**
     * 解析JWT Token
     * @param secret 密钥
     * @param token Token字符串
     * @return Claims对象，包含Token中的数据
     */
    public static Claims parseToken(String secret, String token) {
        SecretKey key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));

        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 验证Token是否有效
     * @param secret 密钥
     * @param token Token字符串
     * @return 是否有效
     */
    public static boolean validateToken(String secret, String token) {
        try {
            parseToken(secret, token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }


    /**
     * 从Token中获取用户ID
     * @param secret 密钥
     * @param token Token字符串
     * @return 用户ID
     */
    public static Long getUserIdFromToken(String secret, String token) {
        Claims claims = parseToken(secret, token);
        return claims.get("userId", Long.class);
    }
}
