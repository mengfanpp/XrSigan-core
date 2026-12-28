package com.appsbj.sigan.security.gate;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertTrue;

class AllowAllRequestGateTest {

    @Test
    void communityGateAlwaysAllows() {
        assertTrue(new AllowAllRequestGate().allow(new MockHttpServletRequest(), new MockHttpServletResponse()));
    }
}
