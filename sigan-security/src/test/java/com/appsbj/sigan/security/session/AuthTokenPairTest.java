package com.appsbj.sigan.security.session;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AuthTokenPairTest {

    @Test
    void storesAccessRefreshAndSessionId() {
        AuthTokenPair pair = new AuthTokenPair("access", "refresh", "sid");
        assertEquals("access", pair.getAccessToken());
        assertEquals("refresh", pair.getRefreshToken());
        assertEquals("sid", pair.getSessionId());
    }
}
