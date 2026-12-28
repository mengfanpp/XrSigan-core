package com.appsbj.sigan.user.service.impl;

import com.appsbj.sigan.system.entity.SystemConfig;
import com.appsbj.sigan.system.service.SystemConfigService;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import tools.jackson.databind.json.JsonMapper;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class PasswordValidatorImplTest {

    @Test
    void defaultRuleRequiresSixCharacters() {
        PasswordValidatorImpl validator = new PasswordValidatorImpl();
        assertEquals("密码不能为空", validator.validate(""));
        assertEquals("密码长度至少6位", validator.validate("12345"));
        assertNull(validator.validate("123456"));
        assertEquals("密码长度至少6位", validator.getPasswordHint());
    }

    @Test
    void configuredRuleEnforcesCharacterClasses() {
        PasswordValidatorImpl validator = new PasswordValidatorImpl();
        SystemConfigService configService = mock(SystemConfigService.class);
        SystemConfig config = new SystemConfig();
        config.setValueType(SystemConfig.ValueType.JSON);
        config.setConfigValue("""
                {"minLength":8,"maxLength":12,"requireDigit":true,"requireLowercase":true,
                 "requireUppercase":true,"requireSpecialChar":true,"validationMessage":"密码不符合要求"}
                """);
        when(configService.findByConfigKey("password.rule")).thenReturn(Optional.of(config));
        ReflectionTestUtils.setField(validator, "systemConfigService", configService);
        ReflectionTestUtils.setField(validator, "objectMapper", JsonMapper.shared());

        String error = validator.validate("short");
        assertTrue(error.startsWith("密码不符合要求"));
        assertNull(validator.validate("Abcdef1!"));
        assertTrue(validator.getPasswordHint().contains("密码长度"));
    }
}
