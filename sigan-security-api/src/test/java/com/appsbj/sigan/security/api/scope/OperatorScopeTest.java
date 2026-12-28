package com.appsbj.sigan.security.api.scope;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OperatorScopeTest {

    @Test
    void factoriesSetModeAndPlatformFlags() {
        UUID userId = UUID.randomUUID();
        OperatorScope superAdmin = OperatorScope.superAdmin(userId);
        assertEquals(OperatorScopeMode.SUPER_ADMIN, superAdmin.getMode());
        assertTrue(superAdmin.isPlatformWide());
        assertFalse(superAdmin.isScoped());

        OperatorScope platform = OperatorScope.platform(userId);
        assertTrue(platform.isPlatformWide());

        UUID orgId = UUID.randomUUID();
        OperatorScope scoped = OperatorScope.scoped(userId, Map.of("orgId", orgId));
        assertTrue(scoped.isScoped());
        assertFalse(scoped.isPlatformWide());
        assertEquals(orgId, scoped.requireAttribute("orgId"));
        assertTrue(scoped.getAttribute("missing").isEmpty());
        assertThrows(IllegalStateException.class, () -> scoped.requireAttribute("missing"));
    }
}
