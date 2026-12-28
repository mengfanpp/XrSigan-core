package com.appsbj.starter.security.security;

import com.appsbj.starter.security.captcha.CaptchaService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 登录验证码过滤器
 * 在 Spring Security 认证之前验证验证码
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Component
public class LoginCaptchaFilter extends OncePerRequestFilter {
    
    private static final Logger logger = LoggerFactory.getLogger(LoginCaptchaFilter.class);
    
    @Autowired
    private CaptchaService captchaService;
    
    @Value("${app.security.admin-base-path:/console}")
    private String adminBasePath;
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                   HttpServletResponse response, 
                                   FilterChain filterChain) throws ServletException, IOException {
        
        String loginPath = adminBasePath + "/login";
        
        // 只处理 POST /console/login 请求
        if ("POST".equalsIgnoreCase(request.getMethod()) && loginPath.equals(request.getRequestURI())) {
            // 如果验证码未启用，直接跳过验证
            if (!captchaService.isCaptchaEnabled()) {
                filterChain.doFilter(request, response);
                return;
            }
            
            HttpSession session = request.getSession(false);
            // 验证码启用时无 Session 一律拒绝，避免省略 Cookie 绕过校验
            if (session == null) {
                logger.warn("登录验证码校验失败：无 Session - IP: {}", request.getRemoteAddr());
                response.sendRedirect(loginPath + "?error=true&captchaError=true");
                return;
            }

            String captchaInput = request.getParameter("captcha");
            if (!captchaService.validateCaptcha(session, captchaInput)) {
                logger.warn("登录验证码验证失败 - IP: {}", request.getRemoteAddr());
                response.sendRedirect(loginPath + "?error=true&captchaError=true");
                return;
            }
        }
        
        // 继续执行过滤器链
        filterChain.doFilter(request, response);
    }
}
