package com.appsbj.sigan.web.scope;

import com.appsbj.sigan.security.api.scope.OperatorScope;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequestOperatorContextTest {

    @Test
    void storesAndRequiresScopeOnTheRequest() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        OperatorScope scope = OperatorScope.platform(UUID.randomUUID());
        RequestOperatorContext.set(request, scope);
        assertEquals(scope, RequestOperatorContext.require(request));
        assertTrue(RequestOperatorContext.get(null).isEmpty());
        assertThrows(IllegalStateException.class, () -> RequestOperatorContext.require(new MockHttpServletRequest()));
    }
}
