package com.appsbj.sigan.security.session;

import com.appsbj.sigan.security.jwt.JwtUtil;
import com.appsbj.sigan.util.redis.RedisUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 统一签发/刷新 JWT，并在启用单设备限制时写入 sid 与会话注册。
 * 支持 Refresh Token 吊销（登出 / 旋转后拉黑）。
 *
 * @author XrSigan
 * @version 2.1.0
 */
@Service
public class AuthTokenService {

    private static final Logger logger = LoggerFactory.getLogger(AuthTokenService.class);

    private static final String BLACKLIST_PREFIX = "auth:refresh:bl:";
    private static final String ACCESS_BLACKLIST_PREFIX = "auth:access:bl:";

    @Value("${jwt.expiration:86400000}")
    private Long accessExpirationMs;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private SingleSessionService singleSessionService;

    @Value("${jwt.refresh-expiration:604800000}")
    private Long refreshExpirationMs;

    /** Redis 不可用时的进程内黑名单（单节点兜底） */
    private final ConcurrentMap<String, Long> memoryBlacklist = new ConcurrentHashMap<>();

    /**
     * 新登录签发令牌
     */
    public AuthTokenPair issue(String subject) {
        if (!singleSessionService.isEnabled()) {
            return new AuthTokenPair(
                    jwtUtil.generateToken(subject),
                    jwtUtil.generateRefreshToken(subject),
                    null);
        }
        String sid = singleSessionService.registerSession(subject, SingleSessionChannel.API);
        Map<String, Object> claims = claimsWithSid(sid);
        return new AuthTokenPair(
                jwtUtil.generateToken(subject, claims),
                jwtUtil.generateRefreshToken(subject, claims),
                sid);
    }

    /**
     * 刷新令牌；会话无效或已被吊销时返回 empty。
     * subject 必须以 Token 内 sub 为准。
     */
    public Optional<AuthTokenPair> refresh(String subject, String refreshToken) {
        if (!jwtUtil.validateToken(refreshToken) || !jwtUtil.isRefreshToken(refreshToken)) {
            return Optional.empty();
        }
        if (isRefreshRevoked(refreshToken)) {
            return Optional.empty();
        }
        String tokenSubject = jwtUtil.getUsernameFromToken(refreshToken);
        if (tokenSubject == null || tokenSubject.isBlank()) {
            return Optional.empty();
        }
        if (subject != null && !subject.isBlank() && !tokenSubject.equals(subject)) {
            return Optional.empty();
        }
        String effectiveSubject = tokenSubject;
        AuthTokenPair pair;
        if (!singleSessionService.isEnabled()) {
            pair = new AuthTokenPair(
                    jwtUtil.generateToken(effectiveSubject),
                    jwtUtil.generateRefreshToken(effectiveSubject),
                    null);
        } else {
            String sid = jwtUtil.getSessionIdFromToken(refreshToken);
            if (sid == null || sid.isBlank()) {
                if (singleSessionService.hasActiveSession(effectiveSubject, SingleSessionChannel.API)) {
                    return Optional.empty();
                }
                sid = singleSessionService.registerSession(effectiveSubject, SingleSessionChannel.API);
                if (sid == null) {
                    return Optional.empty();
                }
            } else if (!singleSessionService.validateSession(effectiveSubject, sid, SingleSessionChannel.API)) {
                return Optional.empty();
            }
            Map<String, Object> claims = claimsWithSid(sid);
            pair = new AuthTokenPair(
                    jwtUtil.generateToken(effectiveSubject, claims),
                    jwtUtil.generateRefreshToken(effectiveSubject, claims),
                    sid);
        }
        // 旋转：旧 refresh 立刻失效
        revokeRefreshToken(refreshToken);
        return Optional.of(pair);
    }

    /**
     * 登出：清除 API 会话并吊销 refresh token。
     */
    public void revoke(String refreshToken) {
        revoke(refreshToken, null);
    }

    /**
     * 登出：清除 API 会话，并吊销 refresh token 与当前 access token。
     */
    public void revoke(String refreshToken, String accessToken) {
        if (StringUtils.hasText(accessToken)) {
            revokeAccessToken(accessToken);
        }
        if (!StringUtils.hasText(refreshToken)) {
            return;
        }
        try {
            if (jwtUtil.validateToken(refreshToken)) {
                String subject = jwtUtil.getUsernameFromToken(refreshToken);
                if (StringUtils.hasText(subject)) {
                    singleSessionService.clearSession(subject, SingleSessionChannel.API);
                }
            }
        } catch (Exception ignored) {
            // token 已坏也尽量拉黑
        }
        revokeRefreshToken(refreshToken);
    }

    /**
     * 校验 access token 会话是否仍有效
     */
    public boolean validateAccessTokenSession(String token) {
        if (isAccessRevoked(token)) {
            return false;
        }
        if (!singleSessionService.isEnabled()) {
            return true;
        }
        try {
            String subject = jwtUtil.getUsernameFromToken(token);
            String sid = jwtUtil.getSessionIdFromToken(token);
            if (sid == null || sid.isBlank()) {
                return !singleSessionService.hasActiveSession(subject, SingleSessionChannel.API);
            }
            return singleSessionService.validateSession(subject, sid, SingleSessionChannel.API);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isAccessRevoked(String accessToken) {
        return isBlacklisted(accessToken, ACCESS_BLACKLIST_PREFIX);
    }

    public void revokeAccessToken(String accessToken) {
        revokeToken(accessToken, ACCESS_BLACKLIST_PREFIX, accessExpirationMs);
    }

    public boolean isRefreshRevoked(String refreshToken) {
        if (!StringUtils.hasText(refreshToken)) {
            return true;
        }
        return isBlacklisted(refreshToken, BLACKLIST_PREFIX);
    }

    private void revokeRefreshToken(String refreshToken) {
        revokeToken(refreshToken, BLACKLIST_PREFIX, refreshExpirationMs);
    }

    private boolean isBlacklisted(String token, String prefix) {
        if (!StringUtils.hasText(token)) {
            return true;
        }
        String key = blacklistKey(token);
        purgeExpiredMemory();
        Long until = memoryBlacklist.get(prefix + key);
        if (until != null && until > System.currentTimeMillis()) {
            return true;
        }
        if (RedisUtil.isPoolReady()) {
            try {
                return RedisUtil.hasKey(prefix + key);
            } catch (Exception e) {
                logger.warn("读取 Redis token 黑名单失败，按已吊销处理", e);
                return true;
            }
        }
        return false;
    }

    private void revokeToken(String token, String prefix, Long defaultExpirationMs) {
        if (!StringUtils.hasText(token)) {
            return;
        }
        String key = blacklistKey(token);
        int ttlSec = remainingTtlSeconds(token, defaultExpirationMs);
        memoryBlacklist.put(prefix + key, System.currentTimeMillis() + ttlSec * 1000L);
        if (RedisUtil.isPoolReady()) {
            try {
                RedisUtil.setValue(prefix + key, "1", ttlSec);
            } catch (Exception ignored) {
                // 内存黑名单仍有效（本节点）
            }
        }
    }

    private int remainingTtlSeconds(String token, Long defaultExpirationMs) {
        try {
            Date exp = jwtUtil.getExpirationDateFromToken(token);
            long remainingMs = exp.getTime() - System.currentTimeMillis();
            if (remainingMs > 1000L) {
                return (int) Math.min(Integer.MAX_VALUE, remainingMs / 1000L);
            }
        } catch (Exception ignored) {
            // use default
        }
        long fallback = defaultExpirationMs != null ? defaultExpirationMs : 60_000L;
        return Math.max(60, (int) (fallback / 1000));
    }

    private void purgeExpiredMemory() {
        long now = System.currentTimeMillis();
        memoryBlacklist.entrySet().removeIf(e -> e.getValue() <= now);
    }

    private static String blacklistKey(String refreshToken) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(refreshToken.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            return Integer.toHexString(refreshToken.hashCode());
        }
    }

    private Map<String, Object> claimsWithSid(String sid) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(SingleSessionService.SESSION_CLAIM, sid);
        return claims;
    }
}
