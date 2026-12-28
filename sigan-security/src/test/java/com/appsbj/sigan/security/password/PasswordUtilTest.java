package com.appsbj.sigan.security.password;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordUtilTest {

    @Test
    void bcryptAndSha256RoundTrip() {
        String encoded = PasswordUtil.encode("aaaaaa");
        assertTrue(PasswordUtil.matches("aaaaaa", encoded));
        assertFalse(PasswordUtil.matches("bbbbbb", encoded));
        assertEquals(EnhancedPasswordEncoder.sha256("aaaaaa"), PasswordUtil.sha256("aaaaaa"));
    }

    @Test
    void insertSqlContainsUsernameAndEncodedPassword() {
        String sql = PasswordUtil.generateInsertSQL("admin", "aaaaaa", "admin@example.com", "系统管理员");
        assertTrue(sql.contains("'admin'"));
        assertTrue(sql.contains("admin@example.com"));
        assertTrue(sql.contains("$2a$") || sql.contains("$2b$"));
    }
}
