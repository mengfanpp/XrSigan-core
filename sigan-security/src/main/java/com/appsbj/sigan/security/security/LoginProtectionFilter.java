package com.appsbj.sigan.security.security;

import com.appsbj.sigan.security.web.RepeatedlyReadableRequestWrapper;
import com.appsbj.sigan.util.http.HttpUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 登录防护过滤器：Web / API 登录均按系统配置限流
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Component
public class LoginProtectionFilter extends OncePerRequestFilter {

    private static final Logger logger = LoggerFactory.getLogger(LoginProtectionFilter.class);
    private static final String API_LOGIN_PATH = "/api/v1/auth/login";
    private static final ObjectMapper OBJECT_MAPPER = JsonMapper.shared();

    @Autowired
    private LoginProtectionService loginProtectionService;

    @Value("${app.security.admin-base-path:/console}")
    private String adminBasePath;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String loginPath = adminBasePath + "/login";
        String requestUri = request.getRequestURI();
        boolean isWebLogin = "POST".equalsIgnoreCase(request.getMethod()) && loginPath.equals(requestUri);
        boolean isApiLogin = "POST".equalsIgnoreCase(request.getMethod()) && API_LOGIN_PATH.equals(requestUri);

        if (!isWebLogin && !isApiLogin) {
            filterChain.doFilter(request, response);
            return;
        }

        HttpServletRequest effectiveRequest = request;
        String username;
        if (isApiLogin) {
            // ContentCachingRequestWrapper 读完流后不可再读，会导致 Controller 报 body missing
            if (!(request instanceof RepeatedlyReadableRequestWrapper)) {
                effectiveRequest = new RepeatedlyReadableRequestWrapper(request);
            }
            username = extractApiUsername((RepeatedlyReadableRequestWrapper) effectiveRequest);
        } else {
            username = effectiveRequest.getParameter("username");
        }

        String clientIp = HttpUtil.getClientIpAddress(effectiveRequest);
        LoginProtectionChannel channel = isApiLogin ? LoginProtectionChannel.API : LoginProtectionChannel.WEB;

        LoginProtectionResult result = loginProtectionService.checkRequest(channel, clientIp, username);
        if (result != LoginProtectionResult.ALLOWED) {
            logger.warn("登录被拦截 - 渠道: {}, 原因: {}, IP: {}, 用户: {}, URI: {}",
                    channel, result, clientIp, username, requestUri);
            rejectRequest(response, isApiLogin, loginPath, result);
            return;
        }

        filterChain.doFilter(effectiveRequest, response);
    }

    private String extractApiUsername(RepeatedlyReadableRequestWrapper request) {
        try {
            byte[] content = request.getCachedBody();
            if (content == null || content.length == 0) {
                return null;
            }
            JsonNode root = OBJECT_MAPPER.readTree(new String(content, StandardCharsets.UTF_8));
            JsonNode usernameNode = root.get("username");
            return usernameNode != null && !usernameNode.isNull() ? usernameNode.asText() : null;
        } catch (Exception e) {
            logger.debug("解析 API 登录用户名失败", e);
            return null;
        }
    }

    private void rejectRequest(HttpServletResponse response,
                               boolean isApiLogin,
                               String loginPath,
                               LoginProtectionResult result) throws IOException {
        if (isApiLogin) {
            response.setStatus(429);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.setCharacterEncoding("UTF-8");

            String message;
            String code;
            switch (result) {
                case ACCOUNT_LOCKED -> {
                    message = "登录失败次数过多，账户已锁定，请稍后再试";
                    code = "AccountLocked";
                }
                case BLOCKED -> {
                    message = "登录尝试次数过多，请稍后再试";
                    code = "LoginBlocked";
                }
                default -> {
                    message = "登录请求过于频繁，请稍后再试";
                    code = "TooManyRequests";
                }
            }

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("success", false);
            body.put("message", message);
            body.put("code", code);
            response.getWriter().write(OBJECT_MAPPER.writeValueAsString(body));
            return;
        }

        String redirectUrl = loginPath + "?error=true";
        switch (result) {
            case ACCOUNT_LOCKED -> redirectUrl += "&locked=true";
            case BLOCKED -> redirectUrl += "&blocked=true";
            default -> redirectUrl += "&throttleError=true";
        }
        response.sendRedirect(redirectUrl);
    }
}
