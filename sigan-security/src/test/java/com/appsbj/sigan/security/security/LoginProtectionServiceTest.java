package com.appsbj.sigan.security.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginProtectionServiceTest {

    private LoginProtectionService service;

    @BeforeEach
    void setUp() {
        service = new LoginProtectionService();
        ReflectionTestUtils.setField(service, "defaultProtectionEnabled", true);
    }

    @Test
    void burstLimitThrottlesRepeatedRequests() {
        assertEquals(LoginProtectionResult.ALLOWED,
                service.checkRequest(LoginProtectionChannel.WEB, "127.0.0.1", "admin"));
        assertEquals(LoginProtectionResult.ALLOWED,
                service.checkRequest(LoginProtectionChannel.WEB, "127.0.0.1", "admin"));
        assertEquals(LoginProtectionResult.THROTTLED,
                service.checkRequest(LoginProtectionChannel.WEB, "127.0.0.1", "admin"));
    }

    @Test
    void repeatedFailuresLockTheAccount() {
        for (int i = 0; i < 5; i++) {
            service.recordLoginFailure(LoginProtectionChannel.API, "admin");
        }
        assertTrue(service.isAccountLocked(LoginProtectionChannel.API, "admin"));
        assertEquals(LoginProtectionResult.ACCOUNT_LOCKED,
                service.checkRequest(LoginProtectionChannel.API, "10.0.0.1", "admin"));
        service.clearLoginFailure("admin");
        assertFalse(service.isAccountLocked(LoginProtectionChannel.API, "admin"));
    }

    @Test
    void disabledProtectionAlwaysAllows() {
        ReflectionTestUtils.setField(service, "defaultProtectionEnabled", false);
        assertEquals(LoginProtectionResult.ALLOWED,
                service.checkRequest(LoginProtectionChannel.WEB, "127.0.0.1", "admin"));
    }
}
