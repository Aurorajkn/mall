package com.mall.parent.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类，用于生成和验证JWT Token
 */
public class JwtUtil {
    
    // 密钥，实际项目中应配置在配置文件中
    private static final String SECRET_KEY = "mall-secret-key-2025";
    
    // Token过期时间，单位：毫秒，这里设置为7天
    private static final long EXPIRATION_TIME = 7 * 24 * 60 * 60 * 1000;
    
    /**
     * 生成JWT Token
     * @param userId 用户ID
     * @return JWT Token
     */
    public static String generateToken(Long userId) {
        // 创建Claims
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        
        // 生成Token
        return Jwts.builder()
                .setClaims(claims)
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();
    }
    
    /**
     * 验证JWT Token
     * @param token JWT Token
     * @return 是否有效
     */
    public static boolean validateToken(String token) {
        try {
            Jwts.parser().setSigningKey(SECRET_KEY).parseClaimsJws(token);
            return true;
        } catch (Exception e) {
            // Token无效或过期
            return false;
        }
    }
    
    /**
     * 从JWT Token中获取用户ID
     * @param token JWT Token
     * @return 用户ID
     */
    public static Long getUserIdFromToken(String token) {
        Claims claims = Jwts.parser().setSigningKey(SECRET_KEY).parseClaimsJws(token).getBody();
        return Long.valueOf(claims.get("userId").toString());
    }
    
    /**
     * 从JWT Token中获取过期时间
     * @param token JWT Token
     * @return 过期时间
     */
    public static Date getExpirationFromToken(String token) {
        Claims claims = Jwts.parser().setSigningKey(SECRET_KEY).parseClaimsJws(token).getBody();
        return claims.getExpiration();
    }
}