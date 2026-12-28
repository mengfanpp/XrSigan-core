package com.appsbj.sigan.user.dto;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordRuleConfigTest {

    @Test
    void nullFlagsFallBackToDefaultsAndHintListsRequirements() {
        PasswordRuleConfig config = new PasswordRuleConfig();
        config.setRequireDigit(null);
        config.setRequireLowercase(null);
        config.setRequireUppercase(null);
        config.setRequireSpecialChar(null);
        config.setHint(null);
        config.setValidationMessage(null);

        assertFalse(config.getRequireDigit());
        assertEquals("密码长度至少6位", config.getHint());
        assertEquals("密码不符合要求", config.getValidationMessage());

        config.setMinLength(8);
        config.setMaxLength(20);
        config.setRequireDigit(true);
        config.setRequireUppercase(true);
        String hint = config.generateHint();
        assertTrue(hint.contains("8-20"));
        assertTrue(hint.contains("数字"));
        assertTrue(hint.contains("大写字母"));
    }
}
