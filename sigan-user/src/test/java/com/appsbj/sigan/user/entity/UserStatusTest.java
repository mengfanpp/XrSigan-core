package com.appsbj.sigan.user.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserStatusTest {

    @Test
    void enableDisableAndSuperAdminFlags() {
        User user = new User();
        assertTrue(user.isEnabled());
        assertFalse(user.isSuperAdmin());
        user.disable();
        assertFalse(user.isEnabled());
        user.enable();
        user.setAsSuperAdmin();
        assertTrue(user.isSuperAdmin());
        user.setAsNormalUser();
        assertFalse(user.isSuperAdmin());
    }
}
