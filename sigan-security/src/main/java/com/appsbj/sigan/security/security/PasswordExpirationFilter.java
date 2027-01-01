package com.appsbj.sigan.security.security;

import com.appsbj.sigan.user.api.PasswordExpirationChecker;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 密码过期检查过滤器。
 * 已登录用户若密码过期，API 返回 {@code PasswordExpired}，页面请求跳转到改密页。
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Component
public class PasswordExpirationFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(PasswordExpirationFilter.class);

    @Autowired(required = false)
    private PasswordExpirationChecker passwordExpirationChecker;

    @Value("${app.security.admin-base-path:/console}")
    private String adminBasePath;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                   HttpServletResponse response,
                                   FilterChain filterChain) throws ServletException, IOException {

        if (passwordExpirationChecker == null) {
            filterChain.doFilter(request, response);
            return;
        }

        if (isAllowedRequest(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() ||
            "anonymousUser".equals(authentication.getPrincipal())) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            String username = authentication.getName();
            if (passwordExpirationChecker.isPasswordExpired(username)) {
                logger.info("密码已过期，强制修改密码 - 用户: {}", username);
                rejectExpired(request, response);
                return;
            }
        } catch (Exception e) {
            logger.error("检查密码过期状态失败", e);
            rejectCheckFailed(request, response);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void rejectExpired(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (isApiRequest(request)) {
            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(
                    "{\"success\":false,\"message\":\""
                            + PasswordExpirationConstants.MESSAGE
                            + "\",\"errorCode\":\""
                            + PasswordExpirationConstants.ERROR_CODE
                            + "\"}");
            return;
        }
        response.sendRedirect(request.getContextPath() + adminBasePath + "/profile?expired=true");
    }

    private void rejectCheckFailed(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (isApiRequest(request)) {
            response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"success\":false,\"message\":\"暂时无法确认密码状态，请稍后重试\"}");
            return;
        }
        response.sendError(HttpServletResponse.SC_SERVICE_UNAVAILABLE, "暂时无法确认密码状态，请稍后重试");
    }

    private boolean isAllowedRequest(HttpServletRequest request) {
        String path = servletPath(request);
        String method = request.getMethod();

        if (path.startsWith("/api/v1/auth/") || path.equals("/api/v1/auth")
                || path.startsWith("/api/v1/public/")
                || path.equals("/api/v1/admin/bootstrap")
                || path.startsWith("/api/v1/admin/bootstrap/")
                || path.equals("/api/v1/admin/profile/meta")
                || path.equals("/api/v1/admin/profile/change-password")
                || path.equals("/api/v1/terms-rules")
                || path.startsWith("/api/v1/terms-rules/")
                || path.equals("/api/v1/cms")
                || path.startsWith("/api/v1/cms/")
                || path.startsWith("/api/v1/regions/")
                || path.startsWith("/.well-known/")
                || path.startsWith("/css/")
                || path.startsWith("/js/")
                || path.startsWith("/fonts/")
                || path.startsWith("/images/")
                || path.equals("/favicon.ico")
                || path.startsWith("/swagger-ui/")
                || path.startsWith("/v3/api-docs/")
                || path.equals("/error")) {
            return true;
        }

        if (path.equals("/api/v1/admin/profile") && "GET".equalsIgnoreCase(method)) {
            return true;
        }

        return path.startsWith(adminBasePath + "/login")
                || path.startsWith(adminBasePath + "/logout")
                || path.startsWith(adminBasePath + "/forgot-password")
                || path.startsWith(adminBasePath + "/profile");
    }

    private boolean isApiRequest(HttpServletRequest request) {
        return servletPath(request).startsWith("/api/");
    }

    private String servletPath(HttpServletRequest request) {
        String path = request.getServletPath();
        if (path == null || path.isEmpty()) {
            path = request.getRequestURI();
            String contextPath = request.getContextPath();
            if (contextPath != null && !contextPath.isEmpty() && path.startsWith(contextPath)) {
                path = path.substring(contextPath.length());
            }
        }
        return path == null ? "" : path;
    }
}
