package com.appsbj.sigan.web.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.cors.CorsConfiguration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CorsConfigTest {

    @Test
    void defaultOriginsStayOnLocalhost() {
        CorsConfig config = new CorsConfig();
        ReflectionTestUtils.setField(config, "allowedOriginPatterns", "http://localhost:*,http://127.0.0.1:*");
        ReflectionTestUtils.setField(config, "allowCredentials", true);
        CorsConfiguration cors = config.corsConfigurationSource()
                .getCorsConfiguration(new MockHttpServletRequest("GET", "/api/v1/auth/login"));
        assertTrue(cors.getAllowedOriginPatterns().contains("http://localhost:*"));
        assertFalse(cors.getAllowedOriginPatterns().contains("*"));
    }
}
