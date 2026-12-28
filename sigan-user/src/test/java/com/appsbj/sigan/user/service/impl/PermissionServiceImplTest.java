package com.appsbj.sigan.user.service.impl;

import com.appsbj.sigan.base.entity.BaseObj;
import com.appsbj.sigan.user.entity.Permission;
import com.appsbj.sigan.user.entity.Role;
import com.appsbj.sigan.user.entity.User;
import com.appsbj.sigan.user.repository.PermissionRepository;
import com.appsbj.sigan.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PermissionServiceImplTest {

    private PermissionServiceImpl service;
    private PermissionRepository permissionRepository;
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        permissionRepository = mock(PermissionRepository.class);
        userRepository = mock(UserRepository.class);
        service = new PermissionServiceImpl(permissionRepository);
        ReflectionTestUtils.setField(service, "permissionRepository", permissionRepository);
        ReflectionTestUtils.setField(service, "userRepository", userRepository);
    }

    @Test
    void superAdminHasEveryPermission() {
        User user = enabledUser("admin");
        user.setAsSuperAdmin();
        when(userRepository.findByUsernameWithRolesAndPermissions("admin")).thenReturn(Optional.of(user));
        assertTrue(service.hasPermission("admin", "users", "delete"));
    }

    @Test
    void rolePermissionMatchAndDisabledUsersAreRejected() {
        Permission permission = new Permission("users.list", "users", "list");
        permission.setId(UUID.randomUUID());
        Role role = new Role("USER");
        role.setPermissions(Set.of(permission));
        User user = enabledUser("alice");
        user.setRoles(Set.of(role));
        when(userRepository.findByUsernameWithRolesAndPermissions("alice")).thenReturn(Optional.of(user));
        when(permissionRepository.findByResourceAndAction("users", "list")).thenReturn(Optional.of(permission));
        assertTrue(service.hasPermission("alice", "users", "list"));
        assertTrue(service.hasPermission(
                new UsernamePasswordAuthenticationToken("alice", "n/a", List.of()), "users", "list"));

        user.disable();
        assertFalse(service.hasPermission("alice", "users", "list"));
        assertFalse(service.hasPermission("missing", "users", "list"));
        assertFalse(service.hasPermission((org.springframework.security.core.Authentication) null, "users", "list"));
    }

    private static User enabledUser(String username) {
        User user = new User();
        user.setUsername(username);
        user.setStatus(BaseObj.ENABLED);
        return user;
    }
}
