package com.appsbj.sigan.security.session;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SingleSessionServiceTest {

    private SingleSessionService service;

    @BeforeEach
    void setUp() {
        service = new SingleSessionService();
        ReflectionTestUtils.setField(service, "defaultEnabled", true);
        ReflectionTestUtils.setField(service, "refreshExpirationMs", 60_000L);
    }

    @Test
    void registerValidateAndClearSession() {
        String sid = service.registerSession("admin", SingleSessionChannel.API);
        assertNotNull(sid);
        assertTrue(service.hasActiveSession("admin", SingleSessionChannel.API));
        assertTrue(service.validateSession("admin", sid, SingleSessionChannel.API));
        assertFalse(service.validateSession("admin", "other", SingleSessionChannel.API));
        assertFalse(service.hasActiveSession("admin", SingleSessionChannel.WEB));

        service.clearSession("admin", SingleSessionChannel.API);
        assertFalse(service.hasActiveSession("admin", SingleSessionChannel.API));
    }

    @Test
    void disabledFeatureSkipsRegistrationAndAcceptsAnySid() {
        ReflectionTestUtils.setField(service, "defaultEnabled", false);
        assertNull(service.registerSession("admin", SingleSessionChannel.WEB));
        assertTrue(service.validateSession("admin", null, SingleSessionChannel.WEB));
    }
}
