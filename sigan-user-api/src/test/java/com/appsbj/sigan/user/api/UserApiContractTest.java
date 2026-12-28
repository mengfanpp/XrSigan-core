package com.appsbj.sigan.user.api;

import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserApiContractTest {

    @Test
    void userInfoAndExpirationCheckerCanBeImplementedWithoutFrameworkTypes() {
        UserInfo info = new UserInfo() {
            @Override
            public String getId() {
                return "1";
            }

            @Override
            public String getUsername() {
                return "admin";
            }

            @Override
            public String getRealName() {
                return "管理员";
            }

            @Override
            public String getEmail() {
                return "admin@example.com";
            }

            @Override
            public Collection<String> getRoles() {
                return List.of("ADMIN");
            }

            @Override
            public String getOrganizationId() {
                return "D001";
            }

            @Override
            public String getOrganizationName() {
                return "总部";
            }

            @Override
            public boolean isEnabled() {
                return true;
            }
        };
        PasswordExpirationChecker checker = username -> "admin".equals(username);

        assertEquals("admin", info.getUsername());
        assertTrue(info.isEnabled());
        assertTrue(checker.isPasswordExpired("admin"));
    }
}
