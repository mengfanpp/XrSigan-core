package com.appsbj.sigan.security.session;

import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthCookiesTest {

    @Test
    void writesHttpOnlyCookiesAndReadsThemBack() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        MockHttpServletResponse response = new MockHttpServletResponse();
        AuthCookies.write(request, response, "access-token", "refresh-token", 60, 120);

        String access = response.getHeader("Set-Cookie");
        assertTrue(response.getHeaders("Set-Cookie").stream().anyMatch(value ->
                value.startsWith("xrsigan_access=access-token") && value.contains("HttpOnly") && value.contains("SameSite=Lax")));
        assertTrue(response.getHeaders("Set-Cookie").stream().anyMatch(value ->
                value.startsWith("xrsigan_refresh=refresh-token") && value.contains("HttpOnly")));
        assertTrue(access != null);

        request.setCookies(
                new Cookie(AuthCookies.ACCESS, "access-token"),
                new Cookie(AuthCookies.REFRESH, "refresh-token"));
        assertEquals("access-token", AuthCookies.read(request, AuthCookies.ACCESS));
        assertEquals("refresh-token", AuthCookies.read(request, AuthCookies.REFRESH));
    }

    @Test
    void missingCookieReturnsNull() {
        assertNull(AuthCookies.read(new MockHttpServletRequest(), AuthCookies.ACCESS));
    }
}
