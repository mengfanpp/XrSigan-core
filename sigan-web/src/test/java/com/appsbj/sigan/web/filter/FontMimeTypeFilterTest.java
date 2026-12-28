package com.appsbj.sigan.web.filter;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class FontMimeTypeFilterTest {

    @Test
    void setsFontContentTypeAndCacheHeader() throws Exception {
        FontMimeTypeFilter filter = new FontMimeTypeFilter();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/fonts/app.woff2");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = mock(FilterChain.class);

        filter.doFilter(request, response, chain);

        assertEquals("font/woff2", response.getContentType());
        assertEquals("public, max-age=31536000", response.getHeader("Cache-Control"));
        verify(chain).doFilter(request, response);
    }

    @Test
    void leavesNonFontRequestsUnchanged() throws Exception {
        FontMimeTypeFilter filter = new FontMimeTypeFilter();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/css/app.css");
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, mock(FilterChain.class));
        assertNull(response.getHeader("Cache-Control"));
    }
}
