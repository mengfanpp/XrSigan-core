package com.appsbj.sigan.security.web;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RepeatedlyReadableRequestWrapperTest {

    @Test
    void bodyCanBeReadMoreThanOnce() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setContent("{\"username\":\"admin\"}".getBytes(StandardCharsets.UTF_8));
        RepeatedlyReadableRequestWrapper wrapper = new RepeatedlyReadableRequestWrapper(request);

        assertEquals("{\"username\":\"admin\"}", wrapper.getReader().readLine());
        assertEquals("{\"username\":\"admin\"}", new String(wrapper.getInputStream().readAllBytes(), StandardCharsets.UTF_8));
        assertEquals("{\"username\":\"admin\"}", new String(wrapper.getCachedBody(), StandardCharsets.UTF_8));
    }
}
