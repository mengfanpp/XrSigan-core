package com.appsbj.sigan.security.account;

import com.appsbj.sigan.security.api.user.UserDetailsProvider;
import com.appsbj.sigan.security.session.SingleSessionChannel;
import com.appsbj.sigan.security.session.SingleSessionService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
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
 * Web 管理端账户状态校验：已登录用户若被禁用，立即失效 Session 并跳转登录页。
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Component
public class AccountStatusWebFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(AccountStatusWebFilter.class);

    @Autowired(required = false)
    private UserDetailsProvider userDetailsProvider;

    @Autowired(required = false)
    private SingleSessionService singleSessionService;

    /** 账号禁用后的跳转地址（相对 contextPath） */
    @Value("${app.security.account-status.disabled-login-url:/login?error=true&disabled=true}")
    private String disabledLoginUrl;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return isApiRequest(request);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (userDetailsProvider == null) {
            filterChain.doFilter(request, response);
            return;
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()
                || auth.getPrincipal() == null
                || "anonymousUser".equals(auth.getName())) {
            filterChain.doFilter(request, response);
            return;
        }

        String username = auth.getName();
        try {
            UserDetailsProvider.UserInfo userInfo = userDetailsProvider.findByUsername(username);
            if (userInfo != null && userInfo.isEnabled()) {
                filterChain.doFilter(request, response);
                return;
            }
            logger.info("Web 账号已被禁用，强制登出: {}", username);
            forceLogout(request, username);
            request.setAttribute(AccountStatusConstants.DISABLED_ATTRIBUTE, Boolean.TRUE);
            if (isAjaxRequest(request)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write(
                        "{\"success\":false,\"message\":\""
                                + AccountStatusConstants.DISABLED_MESSAGE
                                + "\",\"code\":\""
                                + AccountStatusConstants.DISABLED_ERROR_CODE + "\"}");
                return;
            }
            response.sendRedirect(request.getContextPath() + disabledLoginUrl);
        } catch (Exception e) {
            logger.warn("检查 Web 账户状态失败 username={}", username, e);
            filterChain.doFilter(request, response);
        }
    }

    private void forceLogout(HttpServletRequest request, String username) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();
        if (singleSessionService != null) {
            singleSessionService.clearSession(username, SingleSessionChannel.WEB);
        }
    }

    private boolean isAjaxRequest(HttpServletRequest request) {
        String requestedWith = request.getHeader("X-Requested-With");
        String contentType = request.getContentType();
        String accept = request.getHeader("Accept");
        return "XMLHttpRequest".equals(requestedWith)
                || (contentType != null && contentType.contains("application/json"))
                || (accept != null && accept.contains("application/json"));
    }

    private boolean isApiRequest(HttpServletRequest request) {
        String path = request.getServletPath();
        if (path == null || path.isEmpty()) {
            path = request.getRequestURI();
            String contextPath = request.getContextPath();
            if (contextPath != null && !contextPath.isEmpty() && path.startsWith(contextPath)) {
                path = path.substring(contextPath.length());
            }
        }
        return path.startsWith("/api/");
    }
}
