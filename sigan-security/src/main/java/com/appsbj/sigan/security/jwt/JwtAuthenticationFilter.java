package com.appsbj.sigan.security.jwt;

import com.appsbj.sigan.security.account.AccountStatusConstants;
import com.appsbj.sigan.security.api.gate.RequestGate;
import com.appsbj.sigan.security.api.user.UserDetailsProvider;
import com.appsbj.sigan.security.session.AuthCookies;
import com.appsbj.sigan.security.session.AuthTokenService;
import com.appsbj.sigan.security.session.SingleSessionChannel;
import com.appsbj.sigan.security.session.SingleSessionService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * JWT认证过滤器
 * 从请求头中提取JWT Token并验证，设置认证信息
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    
    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);
    
    private static final String TOKEN_PREFIX = "Bearer ";
    private static final String HEADER_NAME = "Authorization";
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired(required = false)
    private UserDetailsProvider userDetailsProvider;

    @Autowired(required = false)
    private AuthTokenService authTokenService;

    @Autowired(required = false)
    private SingleSessionService singleSessionService;

    @Autowired(required = false)
    private RequestGate requestGate;

    /**
     * SSE / StreamingResponseBody 会二次异步派发。默认跳过 async dispatch，
     * 无状态 JWT 又不会写入 Session，AuthorizationFilter 会当成未登录。
     */
    @Override
    protected boolean shouldNotFilterAsyncDispatch() {
        return false;
    }
    
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                   HttpServletResponse response, 
                                   FilterChain filterChain) throws ServletException, IOException {

        if (requestGate != null && !requestGate.allow(request, response)) {
            return;
        }

        try {
            String jwt = getJwtFromRequest(request);
            
            if (StringUtils.hasText(jwt) && jwtUtil.validateToken(jwt)) {
                // Refresh Token 不得作为 Access Token 访问受保护 API
                if (Boolean.TRUE.equals(jwtUtil.isRefreshToken(jwt))) {
                    logger.warn("拒绝将 Refresh Token 用作 Access Token");
                    filterChain.doFilter(request, response);
                    return;
                }
                if (authTokenService != null && authTokenService.isAccessRevoked(jwt)) {
                    logger.info("JWT access token 已吊销");
                    filterChain.doFilter(request, response);
                    return;
                }
                if (authTokenService != null && !authTokenService.validateAccessTokenSession(jwt)) {
                    logger.info("JWT 会话已被其他设备挤下线");
                    request.setAttribute(SingleSessionService.KICKED_OUT_ATTRIBUTE, Boolean.TRUE);
                    filterChain.doFilter(request, response);
                    return;
                }
                String username = jwtUtil.getUsernameFromToken(jwt);
                
                // 使用接口加载用户信息
                if (userDetailsProvider != null) {
                    UserDetailsProvider.UserInfo userInfo = userDetailsProvider.findByUsername(username);
                    if (userInfo == null) {
                        logger.debug("JWT 用户不存在: {}", username);
                    } else if (!userInfo.isEnabled()) {
                        logger.info("JWT 账号已被禁用: {}", username);
                        SecurityContextHolder.clearContext();
                        request.setAttribute(AccountStatusConstants.DISABLED_ATTRIBUTE, Boolean.TRUE);
                        if (singleSessionService != null) {
                            singleSessionService.clearSession(username, SingleSessionChannel.API);
                        }
                        filterChain.doFilter(request, response);
                        return;
                    } else {
                        UserDetails userDetails = convertToUserDetails(userInfo);
                        UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(
                                userDetails,
                                null,
                                userDetails.getAuthorities()
                            );
                        authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                        SecurityContext context = SecurityContextHolder.createEmptyContext();
                        context.setAuthentication(authentication);
                        SecurityContextHolder.setContext(context);
                        logger.debug("JWT认证成功，用户: {}", username);
                    }
                }
            }
        } catch (Exception e) {
            logger.error("JWT认证失败: {}", e.getMessage());
            // 不抛出异常，继续执行过滤器链，让后续的认证机制处理
        }
        
        filterChain.doFilter(request, response);
    }
    
    /**
     * 从请求头中提取JWT Token
     */
    private String getJwtFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader(HEADER_NAME);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(TOKEN_PREFIX)) {
            return bearerToken.substring(TOKEN_PREFIX.length());
        }
        return AuthCookies.read(request, AuthCookies.ACCESS);
    }
    
    /**
     * 将 UserInfo 转换为 UserDetails
     * 这是一个简单的适配器，实际项目中可能需要更复杂的转换
     */
    private UserDetails convertToUserDetails(UserDetailsProvider.UserInfo userInfo) {
        return org.springframework.security.core.userdetails.User.builder()
                .username(userInfo.getUsername())
                .password(userInfo.getPassword() != null ? userInfo.getPassword() : "")
                .disabled(!userInfo.isEnabled())
                .authorities(userInfo.getAuthorities().stream()
                        .map(a -> (org.springframework.security.core.GrantedAuthority) () -> a)
                        .collect(java.util.stream.Collectors.toList()))
                .build();
    }
}
