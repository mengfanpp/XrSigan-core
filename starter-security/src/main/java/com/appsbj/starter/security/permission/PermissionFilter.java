package com.appsbj.starter.security.permission;

import com.appsbj.starter.security.api.gate.RequestGate;
import com.appsbj.starter.security.api.permission.PermissionChecker;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 基于数据库权限的过滤器
 * 在SecurityFilterChain之前检查用户是否有权限访问请求的URL
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Component
public class PermissionFilter extends OncePerRequestFilter {
    
    private static final Logger logger = LoggerFactory.getLogger(PermissionFilter.class);
    
    @Autowired(required = false)
    private PermissionChecker permissionChecker;
    
    @Autowired(required = false)
    private PermissionConfigProvider permissionConfigProvider;

    @Autowired(required = false)
    private RequestGate requestGate;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        if (requestGate != null && !requestGate.allow(request, response)) {
            return;
        }

        // 如果 PermissionChecker 或 PermissionConfigProvider 未配置，跳过权限检查
        if (permissionChecker == null || permissionConfigProvider == null) {
            filterChain.doFilter(request, response);
            return;
        }
        
        String requestPath = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty()) {
            requestPath = requestPath.substring(contextPath.length());
        }
        
        String httpMethod = request.getMethod();
        
        // 检查是否需要权限验证
        if (!permissionConfigProvider.requiresPermission(requestPath)) {
            logger.debug("路径 {} 不需要权限验证，允许通过", requestPath);
            filterChain.doFilter(request, response);
            return;
        }
        
        // 自动推断权限
        String[] permission = PermissionInferenceHelper.inferPermission(requestPath, httpMethod, permissionConfigProvider);
        
        if (permission == null || permission.length < 2) {
            // 路径已标记为需要权限，但无法推断具体 resource/action → fail-closed
            logger.warn("无法推断URL权限: {} {}，拒绝访问", httpMethod, requestPath);
            forbid(request, response, requestPath);
            return;
        }
        
        String resource = permission[0];
        String action = permission[1];
        
        logger.debug("检查权限: {} {} -> resource: {}, action: {}", httpMethod, requestPath, resource, action);
        
        // 获取当前认证用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated() || 
            authentication.getPrincipal() instanceof String && 
            "anonymousUser".equals(authentication.getPrincipal())) {
            // 未认证，交给Spring Security处理（可能会重定向到登录页）
            logger.debug("用户未认证，交给Spring Security处理: {}", requestPath);
            filterChain.doFilter(request, response);
            return;
        }
        
        // 检查权限
        String username = authentication.getName();
        boolean hasPermission = permissionChecker.hasPermission(username, resource, action);
        
        if (hasPermission) {
            logger.debug("用户 {} 有权限访问: {} {} (resource: {}, action: {})", 
                        username, httpMethod, requestPath, resource, action);
            filterChain.doFilter(request, response);
        } else {
            logger.warn("用户 {} 没有权限访问: {} {} (resource: {}, action: {})", 
                       username, httpMethod, requestPath, resource, action);
            forbid(request, response, requestPath);
        }
    }

    private void forbid(HttpServletRequest request, HttpServletResponse response, String requestPath)
            throws IOException, ServletException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        if (requestPath != null && requestPath.startsWith("/api/")) {
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(
                    "{\"success\":false,\"message\":\"没有权限访问该资源\",\"errorCode\":\"AccessDenied\"}");
            return;
        }
        request.setAttribute("jakarta.servlet.error.status_code", HttpServletResponse.SC_FORBIDDEN);
        request.setAttribute("jakarta.servlet.error.message", "没有权限访问该资源");
        request.getRequestDispatcher("/error").forward(request, response);
    }
}
