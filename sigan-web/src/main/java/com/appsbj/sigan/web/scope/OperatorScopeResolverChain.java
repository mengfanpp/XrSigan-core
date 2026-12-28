package com.appsbj.sigan.web.scope;

import com.appsbj.sigan.security.api.scope.OperatorScope;
import com.appsbj.sigan.user.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.annotation.AnnotationAwareOrderComparator;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * 解析当前用户的操作者数据范围：超管 → 业务 Resolver 链 → 兜底 PLATFORM。
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Component
public class OperatorScopeResolverChain {

    private final List<OperatorScopeResolver> resolvers;

    @Autowired
    public OperatorScopeResolverChain(List<OperatorScopeResolver> resolvers) {
        List<OperatorScopeResolver> sorted = new ArrayList<>(resolvers != null ? resolvers : List.of());
        AnnotationAwareOrderComparator.sort(sorted);
        this.resolvers = List.copyOf(sorted);
    }

    public OperatorScope resolve(Authentication authentication, User user) {
        UUID userId = user.getId();
        if (user.isSuperAdmin()) {
            return OperatorScope.superAdmin(userId);
        }
        for (OperatorScopeResolver resolver : resolvers) {
            if (resolver.supports(authentication, user)) {
                return resolver.resolve(authentication, user);
            }
        }
        return OperatorScope.platform(userId);
    }
}
