package com.appsbj.sigan.web.scope;

import com.appsbj.sigan.security.permission.PermissionConfigProvider;
import com.appsbj.sigan.user.entity.User;
import com.appsbj.sigan.user.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 管理端请求入口解析 {@link com.appsbj.sigan.security.api.scope.OperatorScope}。
 * 操作权限由 {@code PermissionFilter} 负责；本拦截器仅解析数据范围。
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Component
public class OperatorScopeInterceptor implements HandlerInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(OperatorScopeInterceptor.class);

    @Autowired(required = false)
    private OperatorScopeResolverChain operatorScopeResolverChain;

    @Autowired(required = false)
    private UserRepository userRepository;

    @Autowired(required = false)
    private PermissionConfigProvider permissionConfigProvider;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if (operatorScopeResolverChain == null || userRepository == null) {
            return true;
        }
        if (!isAdminRequest(request)) {
            return true;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return true;
        }
        String username = authentication.getName();
        if (username == null || username.isBlank() || "anonymousUser".equals(username)) {
            return true;
        }

        User user = userRepository.findByUsernameWithRolesAndPermissions(username).orElse(null);
        if (user == null) {
            logger.debug("OperatorScopeInterceptor: 用户不存在，跳过 scope 解析: {}", username);
            return true;
        }

        RequestOperatorContext.set(request, operatorScopeResolverChain.resolve(authentication, user));
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        if (request != null) {
            request.removeAttribute(RequestOperatorContext.REQUEST_ATTRIBUTE);
        }
    }

    private boolean isAdminRequest(HttpServletRequest request) {
        String path = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty() && path.startsWith(contextPath)) {
            path = path.substring(contextPath.length());
        }
        String adminBase = resolveAdminBasePath();
        if (adminBase == null || adminBase.isBlank()) {
            return false;
        }
        String normalized = adminBase.endsWith("/") ? adminBase.substring(0, adminBase.length() - 1) : adminBase;
        return path.equals(normalized) || path.startsWith(normalized + "/");
    }

    private String resolveAdminBasePath() {
        if (permissionConfigProvider != null) {
            String configured = permissionConfigProvider.getAdminBasePath();
            if (configured != null && !configured.isBlank()) {
                return configured.trim();
            }
        }
        return "/console";
    }
}
