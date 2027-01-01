package com.appsbj.sigan.security.session;

import com.appsbj.sigan.security.jwt.JwtUtil;
import com.appsbj.sigan.util.redis.RedisUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mockStatic;

class AuthTokenServiceTest {

    private AuthTokenService service;
    private JwtUtil jwtUtil;
    private MockedStatic<RedisUtil> redis;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "xrsigan-test-jwt-secret-key-32b");
        ReflectionTestUtils.setField(jwtUtil, "expiration", 60_000L);
        ReflectionTestUtils.setField(jwtUtil, "refreshExpiration", 120_000L);

        service = new AuthTokenService();
        ReflectionTestUtils.setField(service, "jwtUtil", jwtUtil);
        ReflectionTestUtils.setField(service, "singleSessionService", new SingleSessionService());
        ReflectionTestUtils.setField(service, "refreshExpirationMs", 120_000L);
        ReflectionTestUtils.setField(service, "accessExpirationMs", 60_000L);

        redis = mockStatic(RedisUtil.class);
        redis.when(RedisUtil::isPoolReady).thenReturn(false);
    }

    @AfterEach
    void tearDown() {
        redis.close();
    }

    @Test
    void blankRefreshTokenIsTreatedAsRevoked() {
        assertTrue(service.isRefreshRevoked(" "));
        assertTrue(service.isRefreshRevoked(null));
    }

    @Test
    void memoryBlacklistRevokesTokenWhenRedisIsUnavailable() {
        String refreshToken = jwtUtil.generateRefreshToken("admin");
        service.revoke(refreshToken);
        assertTrue(service.isRefreshRevoked(refreshToken));
    }

    @Test
    void unknownTokenIsNotRevokedWhenRedisIsUnavailable() {
        String refreshToken = jwtUtil.generateRefreshToken("admin");
        assertFalse(service.isRefreshRevoked(refreshToken));
    }

    @Test
    void redisBlacklistHitRevokesToken() {
        String refreshToken = jwtUtil.generateRefreshToken("admin");
        redis.when(RedisUtil::isPoolReady).thenReturn(true);
        redis.when(() -> RedisUtil.hasKey(anyString())).thenReturn(true);
        assertTrue(service.isRefreshRevoked(refreshToken));
    }

    @Test
    void redisBlacklistMissLeavesTokenValid() {
        String refreshToken = jwtUtil.generateRefreshToken("admin");
        redis.when(RedisUtil::isPoolReady).thenReturn(true);
        redis.when(() -> RedisUtil.hasKey(anyString())).thenReturn(false);
        assertFalse(service.isRefreshRevoked(refreshToken));
    }

    @Test
    void logoutRevokesAccessToken() {
        String accessToken = jwtUtil.generateToken("admin");
        service.revoke(null, accessToken);
        assertTrue(service.isAccessRevoked(accessToken));
        assertFalse(service.validateAccessTokenSession(accessToken));
    }

    @Test
    void redisBlacklistReadFailureIsTreatedAsRevoked() {
        String refreshToken = jwtUtil.generateRefreshToken("admin");
        redis.when(RedisUtil::isPoolReady).thenReturn(true);
        redis.when(() -> RedisUtil.hasKey(anyString())).thenThrow(new IllegalStateException("redis down"));
        assertTrue(service.isRefreshRevoked(refreshToken));
    }
}
