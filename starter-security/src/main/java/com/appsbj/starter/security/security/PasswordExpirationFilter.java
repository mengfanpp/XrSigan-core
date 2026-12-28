package com.appsbj.starter.security.security;

import com.appsbj.starter.user.api.UserService;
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
 * 密码过期检查过滤器
 * 如果用户密码已过期，强制跳转到修改密码页面
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Component
public class PasswordExpirationFilter extends OncePerRequestFilter {
    
    private static final Logger logger = LoggerFactory.getLogger(PasswordExpirationFilter.class);
    
    @Autowired(required = false)
    private UserService userService;
    
    @Value("${app.security.admin-base-path:/console}")
    private String adminBasePath;
    
    /**
     * 允许访问的路径（不需要检查密码过期）
     */
    private String[] getAllowedPaths() {
        return new String[]{
            adminBasePath + "/login",
            adminBasePath + "/logout",
            adminBasePath + "/forgot-password",
            "/.well-known/",
            "/api/",
            "/css/",
            "/js/",
            "/fonts/",
            "/images/",
            "/favicon.ico",
            "/swagger-ui/",
            "/v3/api-docs/",
            "/error"
        };
    }
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                   HttpServletResponse response, 
                                   FilterChain filterChain) throws ServletException, IOException {
        
        // 如果 UserService 未配置，跳过检查
        if (userService == null) {
            filterChain.doFilter(request, response);
            return;
        }
        
        String requestPath = request.getRequestURI();
        
        // 检查是否在允许的路径中
        if (isAllowedPath(requestPath)) {
            filterChain.doFilter(request, response);
            return;
        }
        
        // 检查是否是修改密码相关的路径
        if (requestPath.startsWith(adminBasePath + "/profile/change-password") || 
            requestPath.startsWith(adminBasePath + "/profile/save-password")) {
            filterChain.doFilter(request, response);
            return;
        }
        
        // 获取当前认证用户
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || 
            "anonymousUser".equals(authentication.getPrincipal())) {
            filterChain.doFilter(request, response);
            return;
        }
        
        try {
            String username = authentication.getName();
            com.appsbj.starter.user.api.UserInfo userInfo = userService.findByUsername(username);
            
            // 注意：这里需要 PasswordExpirationService 来判断密码是否过期
            // 由于 PasswordExpirationService 在 starter-user 模块中，这里暂时跳过
            // 实际使用时，可以通过接口或事件机制来实现
            // if (userInfo != null && passwordExpirationService.isPasswordExpired(userInfo)) {
            //     logger.info("密码已过期，强制跳转到修改密码页面 - 用户: {}", username);
            //     response.sendRedirect(adminBasePath + "/profile/change-password?expired=true");
            //     return;
            // }
        } catch (Exception e) {
            logger.error("检查密码过期状态失败", e);
        }
        
        filterChain.doFilter(request, response);
    }
    
    /**
     * 检查路径是否在允许列表中
     */
    private boolean isAllowedPath(String path) {
        for (String allowedPath : getAllowedPaths()) {
            if (path.startsWith(allowedPath)) {
                return true;
            }
        }
        return false;
    }
}
