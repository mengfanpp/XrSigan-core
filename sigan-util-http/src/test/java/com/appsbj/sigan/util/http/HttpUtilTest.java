package com.appsbj.sigan.util.http;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class HttpUtilTest {

    @Test
    void trustsLastForwardedAddressWhenRequestComesFromLocalProxy() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(request.getHeader("X-Forwarded-For")).thenReturn("203.0.113.10, 198.51.100.20");
        assertEquals("198.51.100.20", HttpUtil.getClientIpAddress(request));
    }

    @Test
    void ignoresForwardedHeaderWhenClientConnectsDirectly() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRemoteAddr()).thenReturn("203.0.113.8");
        when(request.getHeader("X-Forwarded-For")).thenReturn("198.51.100.1");
        assertEquals("203.0.113.8", HttpUtil.getClientIpAddress(request));
    }

    @Test
    void fallsBackToRemoteAddrWhenProxyHeadersAreUnknown() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader("X-Forwarded-For")).thenReturn("unknown");
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        assertEquals("127.0.0.1", HttpUtil.getClientIpAddress(request));
    }

    @Test
    void nullRequestReturnsNull() {
        assertNull(HttpUtil.getClientIpAddress(null));
    }
}
