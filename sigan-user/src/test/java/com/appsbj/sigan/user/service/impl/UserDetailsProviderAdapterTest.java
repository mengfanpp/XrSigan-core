package com.appsbj.sigan.user.service.impl;

import com.appsbj.sigan.security.api.user.UserDetailsProvider;
import com.appsbj.sigan.user.entity.Role;
import com.appsbj.sigan.user.entity.User;
import com.appsbj.sigan.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class UserDetailsProviderAdapterTest {

    private UserDetailsProviderAdapter adapter;
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        adapter = new UserDetailsProviderAdapter();
        userRepository = mock(UserRepository.class);
        ReflectionTestUtils.setField(adapter, "userRepository", userRepository);
    }

    @Test
    void snapshotsRolesAndEnabledFlag() {
        User user = new User("admin", "admin@example.com", "管理员");
        user.setPassword("encoded");
        user.enable();
        user.setRoles(Set.of(new Role("ADMIN", "管理员", "admin")));
        when(userRepository.findByUsernameWithRolesAndPermissions("admin")).thenReturn(Optional.of(user));

        UserDetailsProvider.UserInfo info = adapter.findByUsername("admin");
        assertEquals("admin", info.getUsername());
        assertEquals("encoded", info.getPassword());
        assertTrue(info.isEnabled());
        assertTrue(info.getAuthorities().contains("ROLE_ADMIN"));
        assertTrue(adapter.getRoles("admin").contains("ADMIN"));
        assertNull(adapter.findByUsername("ghost"));
    }
}
