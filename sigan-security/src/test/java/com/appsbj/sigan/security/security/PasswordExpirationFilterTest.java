package com.appsbj.sigan.security.security;

import com.appsbj.sigan.user.api.PasswordExpirationChecker;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PasswordExpirationFilterTest {

    private PasswordExpirationFilter filter;
    private PasswordExpirationChecker checker;

    @BeforeEach
    void setUp() {
        filter = new PasswordExpirationFilter();
        checker = mock(PasswordExpirationChecker.class);
        ReflectionTestUtils.setField(filter, "passwordExpirationChecker", checker);
        ReflectionTestUtils.setField(filter, "adminBasePath", "/console");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("admin", "n/a", List.of()));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void expiredApiRequestReturnsForbiddenJson() throws Exception {
        when(checker.isPasswordExpired("admin")).thenReturn(true);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/admin/users");
        request.setServletPath("/api/v1/admin/users");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean continued = new AtomicBoolean(false);

        filter.doFilter(request, response, (req, res) -> continued.set(true));

        assertEquals(403, response.getStatus());
        assertTrue(response.getContentAsString().contains("PasswordExpired"));
        assertEquals(false, continued.get());
    }

    @Test
    void expiredPageRequestRedirectsToProfile() throws Exception {
        when(checker.isPasswordExpired("admin")).thenReturn(true);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/console/users");
        request.setServletPath("/console/users");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, mock(FilterChain.class));

        assertEquals("/console/profile?expired=true", response.getRedirectedUrl());
    }

    @Test
    void allowedPathsAndFreshPasswordsContinue() throws Exception {
        when(checker.isPasswordExpired("admin")).thenReturn(false);
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/admin/users");
        request.setServletPath("/api/v1/admin/users");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean continued = new AtomicBoolean(false);
        filter.doFilter(request, response, (req, res) -> continued.set(true));
        assertTrue(continued.get());

        when(checker.isPasswordExpired("admin")).thenReturn(true);
        MockHttpServletRequest login = new MockHttpServletRequest("POST", "/api/v1/auth/login");
        login.setServletPath("/api/v1/auth/login");
        AtomicBoolean loginContinued = new AtomicBoolean(false);
        filter.doFilter(login, new MockHttpServletResponse(), (req, res) -> loginContinued.set(true));
        assertTrue(loginContinued.get());

        MockHttpServletRequest terms = new MockHttpServletRequest("GET", "/api/v1/terms-rules");
        terms.setServletPath("/api/v1/terms-rules");
        AtomicBoolean termsContinued = new AtomicBoolean(false);
        filter.doFilter(terms, new MockHttpServletResponse(), (req, res) -> termsContinued.set(true));
        assertTrue(termsContinued.get());

        MockHttpServletRequest cms = new MockHttpServletRequest("GET", "/api/v1/cms/site");
        cms.setServletPath("/api/v1/cms/site");
        AtomicBoolean cmsContinued = new AtomicBoolean(false);
        filter.doFilter(cms, new MockHttpServletResponse(), (req, res) -> cmsContinued.set(true));
        assertTrue(cmsContinued.get());
    }

    @Test
    void checkerFailureDoesNotContinue() throws Exception {
        when(checker.isPasswordExpired("admin")).thenThrow(new IllegalStateException("db down"));
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/v1/admin/users");
        request.setServletPath("/api/v1/admin/users");
        MockHttpServletResponse response = new MockHttpServletResponse();
        AtomicBoolean continued = new AtomicBoolean(false);

        filter.doFilter(request, response, (req, res) -> continued.set(true));

        assertEquals(503, response.getStatus());
        assertEquals(false, continued.get());
    }
}
