package com.appsbj.sigan.security.permission;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PermissionInferenceHelperTest {

    private final PermissionConfigProvider provider = new PermissionConfigProvider() {
        @Override
        public String getAdminBasePath() {
            return "/console";
        }

        @Override
        public Map<String, String> getUrlResourceMap() {
            return Map.of("user-admin", "users");
        }

        @Override
        public Map<String, String[]> getSpecialUrlPermissions() {
            return Map.of("/users/*/toggle-status", new String[]{"users", "status"});
        }

        @Override
        public List<String[]> getPermissionDefinitions() {
            return List.of(
                    new String[]{"users.list", "list", "users", "list"},
                    new String[]{"users.read", "read", "users", "read"},
                    new String[]{"users.create", "create", "users", "create"},
                    new String[]{"users.update", "update", "users", "update"},
                    new String[]{"users.delete", "delete", "users", "delete"},
                    new String[]{"users.status", "status", "users", "status"},
                    new String[]{"dashboard.read", "read", "dashboard", "read"}
            );
        }

        @Override
        public Map<String, String> getResourceDisplayNames() {
            return Map.of("users", "用户");
        }

        @Override
        public boolean requiresPermission(String urlPath) {
            return true;
        }
    };

    @Test
    void infersCrudActionsFromPathAndMethod() {
        assertArrayEquals(new String[]{"users", "list"},
                PermissionInferenceHelper.inferPermission("/users", "GET", provider));
        assertArrayEquals(new String[]{"users", "create"},
                PermissionInferenceHelper.inferPermission("/users", "POST", provider));
        assertArrayEquals(new String[]{"users", "read"},
                PermissionInferenceHelper.inferPermission("/users/1", "GET", provider));
        assertArrayEquals(new String[]{"users", "update"},
                PermissionInferenceHelper.inferPermission("/users/1", "PUT", provider));
        assertArrayEquals(new String[]{"users", "delete"},
                PermissionInferenceHelper.inferPermission("/users/1", "DELETE", provider));
    }

    @Test
    void appliesAdminApiPrefixSpecialMappingsAndResourceAliases() {
        assertArrayEquals(new String[]{"users", "list"},
                PermissionInferenceHelper.inferPermission("/api/v1/admin/users", "GET", provider));
        assertArrayEquals(new String[]{"users", "status"},
                PermissionInferenceHelper.inferPermission("/users/9/toggle-status", "POST", provider));
        assertArrayEquals(new String[]{"users", "list"},
                PermissionInferenceHelper.inferPermission("/user-admin", "GET", provider));
        assertArrayEquals(new String[]{"dashboard", "read"},
                PermissionInferenceHelper.inferPermission("/", "GET", provider));
        assertNull(PermissionInferenceHelper.inferPermission("/unknown", "GET", provider));
        assertNull(PermissionInferenceHelper.inferPermission(null, "GET", provider));
    }
}
