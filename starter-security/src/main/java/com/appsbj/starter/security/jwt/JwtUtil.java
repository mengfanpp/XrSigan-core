package com.appsbj.starter.security.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * JWT工具类
 * 用于生成和验证JWT Token
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Component
public class JwtUtil {
    
    private static final Logger logger = LoggerFactory.getLogger(JwtUtil.class);
    
    @Value("${jwt.secret}")
    private String secret;
    
    @Value("${jwt.expiration}")
    private Long expiration;
    
    @Value("${jwt.refresh-expiration:604800000}")
    private Long refreshExpiration; // Refresh Token有效期，默认7天
    
    /**
     * 获取签名密钥
     * 确保密钥长度至少32字节（256位），符合JWT HMAC-SHA算法要求
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        
        // JWT HMAC-SHA算法要求密钥至少32字节（256位）
        // 如果密钥长度不足，使用SHA-256哈希扩展
        if (keyBytes.length < 32) {
            try {
                MessageDigest digest = MessageDigest.getInstance("SHA-256");
                keyBytes = digest.digest(keyBytes);
                logger.warn("JWT密钥长度不足32字节，已使用SHA-256哈希扩展。建议在生产环境中使用至少32字符的密钥。");
            } catch (NoSuchAlgorithmException e) {
                logger.error("无法使用SHA-256算法扩展密钥", e);
                throw new RuntimeException("无法生成JWT签名密钥", e);
            }
        }
        
        return Keys.hmacShaKeyFor(keyBytes);
    }
    
    /**
     * 从Token中提取用户名
     */
    public String getUsernameFromToken(String token) {
        return getClaimFromToken(token, Claims::getSubject);
    }
    
    /**
     * 从Token中提取过期时间
     */
    public Date getExpirationDateFromToken(String token) {
        return getClaimFromToken(token, Claims::getExpiration);
    }
    
    /**
     * 从Token中提取指定Claim
     */
    public <T> T getClaimFromToken(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }
    
    /**
     * 从Token中提取所有Claims
     */
    private Claims getAllClaimsFromToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (Exception e) {
            logger.error("解析JWT Token失败: {}", e.getMessage());
            throw e;
        }
    }
    
    /**
     * 检查Token是否过期
     */
    private Boolean isTokenExpired(String token) {
        final Date expiration = getExpirationDateFromToken(token);
        return expiration.before(new Date());
    }
    
    /**
     * 生成Token（仅包含用户名）
     */
    public String generateToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        return createToken(claims, username, expiration);
    }
    
    /**
     * 生成Token（包含额外信息）
     */
    public String generateToken(String username, Map<String, Object> claims) {
        return createToken(claims, username, expiration);
    }
    
    /**
     * 生成Refresh Token
     * Refresh Token有效期更长，用于刷新Access Token
     */
    public String generateRefreshToken(String username) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("type", "refresh"); // 标记为Refresh Token
        return createToken(claims, username, refreshExpiration);
    }

    /**
     * 生成Refresh Token（包含额外 Claims，如 sid）
     */
    public String generateRefreshToken(String username, Map<String, Object> extraClaims) {
        Map<String, Object> claims = new HashMap<>();
        if (extraClaims != null) {
            claims.putAll(extraClaims);
        }
        claims.put("type", "refresh");
        return createToken(claims, username, refreshExpiration);
    }

    /**
     * 从 Token 中提取 sid（单设备登录会话凭证）
     */
    public String getSessionIdFromToken(String token) {
        try {
            Claims claims = getAllClaimsFromToken(token);
            Object sid = claims.get("sid");
            return sid != null ? sid.toString() : null;
        } catch (Exception e) {
            logger.debug("从 Token 提取 sid 失败: {}", e.getMessage());
            return null;
        }
    }
    
    /**
     * 验证是否为Refresh Token
     */
    public Boolean isRefreshToken(String token) {
        try {
            Claims claims = getAllClaimsFromToken(token);
            return "refresh".equals(claims.get("type"));
        } catch (Exception e) {
            return false;
        }
    }
    
    /**
     * 创建Token
     */
    private String createToken(Map<String, Object> claims, String subject, Long expirationTime) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationTime);
        
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }
    
    /**
     * 验证Token
     */
    public Boolean validateToken(String token, String username) {
        try {
            final String tokenUsername = getUsernameFromToken(token);
            return (tokenUsername.equals(username) && !isTokenExpired(token));
        } catch (Exception e) {
            logger.error("验证JWT Token失败: {}", e.getMessage());
            return false;
        }
    }
    
    /**
     * 验证Token（不检查用户名）
     */
    public Boolean validateToken(String token) {
        try {
            return !isTokenExpired(token);
        } catch (Exception e) {
            logger.error("验证JWT Token失败: {}", e.getMessage());
            return false;
        }
    }
}
