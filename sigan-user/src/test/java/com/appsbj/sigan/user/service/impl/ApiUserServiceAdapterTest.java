package com.appsbj.sigan.user.service.impl;

import com.appsbj.sigan.user.api.UserInfo;
import com.appsbj.sigan.user.entity.Organization;
import com.appsbj.sigan.user.entity.Role;
import com.appsbj.sigan.user.entity.User;
import com.appsbj.sigan.user.repository.OrganizationRepository;
import com.appsbj.sigan.user.repository.UserRepository;
import com.appsbj.sigan.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ApiUserServiceAdapterTest {

    private ApiUserServiceAdapter adapter;
    private UserService userService;
    private UserRepository userRepository;
    private OrganizationRepository organizationRepository;

    @BeforeEach
    void setUp() {
        adapter = new ApiUserServiceAdapter();
        userService = mock(UserService.class);
        userRepository = mock(UserRepository.class);
        organizationRepository = mock(OrganizationRepository.class);
        ReflectionTestUtils.setField(adapter, "userService", userService);
        ReflectionTestUtils.setField(adapter, "userRepository", userRepository);
        ReflectionTestUtils.setField(adapter, "organizationRepository", organizationRepository);
        doNothing().when(userService).fillOrganizationNames(anyList());
    }

    @Test
    void findByUsernameAndInvalidId() {
        User user = sampleUser();
        when(userService.findByUsername("admin")).thenReturn(user);
        UserInfo info = adapter.findByUsername("admin");
        assertEquals("admin", info.getUsername());
        assertEquals("ADMIN", info.getRoles().iterator().next());
        assertNull(adapter.findById("not-a-uuid"));
    }

    @Test
    void findByRoleAndOrganization() {
        User user = sampleUser();
        when(userRepository.findByRoleCode("ADMIN")).thenReturn(List.of(user));
        assertEquals(1, adapter.findByRole("ADMIN").size());
        assertTrue(adapter.findByRole(" ").isEmpty());

        UUID orgId = UUID.randomUUID();
        Organization organization = new Organization();
        organization.setOrgCode("D001");
        when(organizationRepository.findById(orgId)).thenReturn(Optional.of(organization));
        when(userRepository.findByOrganizationCode("D001")).thenReturn(List.of(user));
        assertEquals(1, adapter.findByOrganization(orgId.toString()).size());
        assertTrue(adapter.findByOrganization(" ").isEmpty());
    }

    private static User sampleUser() {
        User user = new User("admin", "admin@example.com", "管理员");
        user.setId(UUID.randomUUID());
        user.enable();
        Role role = new Role("ADMIN", "管理员", "admin");
        user.setRoles(Set.of(role));
        return user;
    }
}
