package com.appsbj.sigan.web.menu;

import com.appsbj.sigan.user.service.PermissionService;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CoreMenuPermissionContributorTest {

    @Test
    void defaultsAreAllVisibleAndContributeUsesPermissionService() {
        CoreMenuPermissionContributor contributor = new CoreMenuPermissionContributor();
        Map<String, Boolean> defaults = new HashMap<>();
        contributor.contributeDefaults(defaults);
        assertEquals(11, defaults.size());
        assertTrue(defaults.get("dashboard"));

        PermissionService permissionService = mock(PermissionService.class);
        when(permissionService.hasPermission("admin", "dashboard", "read")).thenReturn(true);
        when(permissionService.hasPermission("admin", "users", "list")).thenReturn(false);
        Map<String, Boolean> menu = new HashMap<>();
        contributor.contribute("admin", permissionService, menu);
        assertTrue(menu.get("dashboard"));
        assertFalse(menu.get("users"));
    }
}
