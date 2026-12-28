package com.appsbj.sigan.security.session;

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
 * Web 管理端单设备校验：当前 HttpSession 中的 sid 须与服务器记录的活跃 sid 一致。
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Component
public class SingleSessionWebFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(SingleSessionWebFilter.class);

    @Autowired
    private SingleSessionService singleSessionService;

    /** 被挤下线后的跳转地址（相对 contextPath），默认 /login?kicked=1 */
    @Value("${app.security.single-session.kicked-login-url:/login?kicked=1}")
    private String kickedLoginUrl;

    /**
     * 仅 Web 管理端 Session 链路校验；API（JWT）由 {@link AuthTokenService} 负责，避免误杀小程序请求。
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return isApiRequest(request);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (!singleSessionService.isEnabled()) {
            filterChain.doFilter(request, response);
            return;
        }

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()
                && auth.getPrincipal() != null
                && !"anonymousUser".equals(auth.getName())) {
            HttpSession session = request.getSession(false);
            String sid = session != null
                    ? (String) session.getAttribute(SingleSessionService.SESSION_ATTR)
                    : null;
            if ((sid == null || sid.isBlank())
                    && !singleSessionService.hasActiveSession(auth.getName(), SingleSessionChannel.WEB)) {
                HttpSession bindSession = session != null ? session : request.getSession(true);
                sid = singleSessionService.registerSession(auth.getName(), SingleSessionChannel.WEB);
                if (sid != null) {
                    bindSession.setAttribute(SingleSessionService.SESSION_ATTR, sid);
                }
            }
            if (!singleSessionService.validateSession(auth.getName(), sid, SingleSessionChannel.WEB)) {
                logger.info("Web 会话已被其他设备挤下线: {}", auth.getName());
                if (session != null) {
                    session.invalidate();
                }
                SecurityContextHolder.clearContext();
                request.setAttribute(SingleSessionService.KICKED_OUT_ATTRIBUTE, Boolean.TRUE);
                if (isAjaxRequest(request)) {
                    response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write(
                            "{\"success\":false,\"message\":\"账号已在其他设备登录，请重新登录\",\"code\":\""
                                    + SingleSessionService.KICKED_OUT_ERROR_CODE + "\"}");
                    return;
                }
                response.sendRedirect(request.getContextPath() + kickedLoginUrl);
                return;
            }
        }

        filterChain.doFilter(request, response);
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
