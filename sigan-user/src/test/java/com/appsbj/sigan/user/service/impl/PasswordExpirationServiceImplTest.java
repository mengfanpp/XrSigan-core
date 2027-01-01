package com.appsbj.sigan.user.service.impl;

import com.appsbj.sigan.system.entity.SystemConfig;
import com.appsbj.sigan.system.service.SystemConfigService;
import com.appsbj.sigan.user.entity.User;
import com.appsbj.sigan.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PasswordExpirationServiceImplTest {

    private PasswordExpirationServiceImpl service;
    private UserRepository userRepository;
    private SystemConfigService systemConfigService;

    @BeforeEach
    void setUp() {
        service = new PasswordExpirationServiceImpl();
        userRepository = mock(UserRepository.class);
        systemConfigService = mock(SystemConfigService.class);
        ReflectionTestUtils.setField(service, "userRepository", userRepository);
        ReflectionTestUtils.setField(service, "systemConfigService", systemConfigService);
    }

    @Test
    void blankOrMissingUsersAreNotExpired() {
        assertFalse(service.isPasswordExpired((String) null));
        assertFalse(service.isPasswordExpired(" "));
        when(userRepository.findByUsername("ghost")).thenReturn(Optional.empty());
        assertFalse(service.isPasswordExpired("ghost"));
    }

    @Test
    void missingChangeTimeIsTreatedAsExpired() {
        assertTrue(service.isPasswordExpired((User) null));
        assertTrue(service.isPasswordExpired(new User()));
        assertNull(service.getPasswordExpirationRemainingDays(new User()));
    }

    @Test
    void configuredDaysControlExpiration() {
        SystemConfig config = new SystemConfig();
        config.setValueType(SystemConfig.ValueType.NUMBER);
        config.setConfigValue("30");
        when(systemConfigService.findByConfigKey("password.expiration.days")).thenReturn(Optional.of(config));

        User fresh = new User();
        fresh.setUsername("admin");
        fresh.setPasswordChangedAt(LocalDateTime.now().minusDays(1));
        assertFalse(service.isPasswordExpired(fresh));
        assertTrue(service.getPasswordExpirationRemainingDays(fresh) >= 28);

        User stale = new User();
        stale.setPasswordChangedAt(LocalDateTime.now().minusDays(40));
        assertTrue(service.isPasswordExpired(stale));
        assertEquals(30, service.getPasswordExpirationDays());
    }

    @Test
    void missingOrZeroConfigMeansNeverExpires() {
        when(systemConfigService.findByConfigKey("password.expiration.days")).thenReturn(Optional.empty());
        User user = new User();
        user.setPasswordChangedAt(LocalDateTime.now().minusYears(2));
        assertFalse(service.isPasswordExpired(user));
        assertNull(service.getPasswordExpirationRemainingDays(user));
    }

    @Test
    void defaultDemoPasswordIsTreatedAsExpired() {
        org.springframework.security.crypto.password.PasswordEncoder encoder =
                mock(org.springframework.security.crypto.password.PasswordEncoder.class);
        ReflectionTestUtils.setField(service, "passwordEncoder", encoder);
        User user = new User();
        user.setPassword("encoded");
        user.setPasswordChangedAt(LocalDateTime.now());
        when(encoder.matches("aaaaaa", "encoded")).thenReturn(true);
        assertTrue(service.isPasswordExpired(user));
    }
}
