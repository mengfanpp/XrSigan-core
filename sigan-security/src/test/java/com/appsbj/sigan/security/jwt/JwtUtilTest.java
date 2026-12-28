package com.appsbj.sigan.security.jwt;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() {
        jwtUtil = new JwtUtil();
        ReflectionTestUtils.setField(jwtUtil, "secret", "xrsigan-test-jwt-secret-key-32b");
        ReflectionTestUtils.setField(jwtUtil, "expiration", 60_000L);
        ReflectionTestUtils.setField(jwtUtil, "refreshExpiration", 120_000L);
    }

    @Test
    void accessTokenRoundTripAndValidation() {
        String token = jwtUtil.generateToken("admin", Map.of("sid", "session-1"));
        assertEquals("admin", jwtUtil.getUsernameFromToken(token));
        assertEquals("session-1", jwtUtil.getSessionIdFromToken(token));
        assertTrue(jwtUtil.validateToken(token, "admin"));
        assertTrue(jwtUtil.validateToken(token));
        assertFalse(jwtUtil.validateToken(token, "other"));
        assertFalse(jwtUtil.isRefreshToken(token));
    }

    @Test
    void refreshTokenIsMarkedAndShortSecretsAreHashed() {
        ReflectionTestUtils.setField(jwtUtil, "secret", "short");
        String refresh = jwtUtil.generateRefreshToken("admin", Map.of("sid", "session-2"));
        assertTrue(jwtUtil.isRefreshToken(refresh));
        assertEquals("session-2", jwtUtil.getSessionIdFromToken(refresh));
        assertFalse(jwtUtil.validateToken("not-a-token"));
    }
}
