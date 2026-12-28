package com.appsbj.sigan.web.scope;

import com.appsbj.sigan.security.api.scope.OperatorScope;
import com.appsbj.sigan.security.api.scope.OperatorScopeMode;
import com.appsbj.sigan.user.entity.User;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OperatorScopeResolverChainTest {

    @Test
    void superAdminWinsThenCustomResolverThenPlatform() {
        User superAdmin = user(true);
        OperatorScopeResolverChain emptyChain = new OperatorScopeResolverChain(List.of());
        assertEquals(OperatorScopeMode.SUPER_ADMIN,
                emptyChain.resolve(auth(), superAdmin).getMode());

        User normal = user(false);
        OperatorScopeResolver resolver = new OperatorScopeResolver() {
            @Override
            public boolean supports(org.springframework.security.core.Authentication authentication, User user) {
                return true;
            }

            @Override
            public OperatorScope resolve(org.springframework.security.core.Authentication authentication, User user) {
                return OperatorScope.scoped(user.getId(), Map.of("orgId", user.getId()));
            }
        };
        OperatorScopeResolverChain chain = new OperatorScopeResolverChain(List.of(resolver));
        assertEquals(OperatorScopeMode.SCOPED, chain.resolve(auth(), normal).getMode());
        assertEquals(OperatorScopeMode.PLATFORM, emptyChain.resolve(auth(), normal).getMode());
    }

    private static User user(boolean superAdmin) {
        User user = new User();
        user.setId(UUID.randomUUID());
        if (superAdmin) {
            user.setAsSuperAdmin();
        }
        return user;
    }

    private static UsernamePasswordAuthenticationToken auth() {
        return new UsernamePasswordAuthenticationToken("admin", "n/a", List.of());
    }
}
