package com.appsbj.starter.web.interceptor;

import com.appsbj.starter.base.entity.BaseObj;
import com.appsbj.starter.system.entity.OperationLog;
import com.appsbj.starter.system.service.OperationLogService;
import com.appsbj.starter.user.api.UserService;
import com.appsbj.starter.util.http.HttpUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * 操作日志拦截器
 * 自动记录管理端（SSR / Admin API）用户操作，并解析模块与资源 ID。
 *
 * @author XrSigan
 * @version 1.0.0
 */
@Component
public class OperationLogInterceptor implements HandlerInterceptor {

    private static final Pattern UUID_PATTERN =
            Pattern.compile("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$",
                    Pattern.CASE_INSENSITIVE);

    /** 路径中的辅助段，不算业务模块 */
    private static final Set<String> NON_MODULE_SEGMENTS = Set.of(
            "api", "v1", "admin", "meta", "export", "download", "status", "create", "edit", "update", "delete"
    );

    @Autowired(required = false)
    private OperationLogService operationLogService;

    @Autowired(required = false)
    private UserService userService;

    @Value("${app.admin.base-path:/console}")
    private String adminBasePath;

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response,
                          Object handler, ModelAndView modelAndView) throws Exception {

        if (operationLogService == null || userService == null) {
            return;
        }

        String requestURI = request.getRequestURI();
        String contextPath = request.getContextPath();
        if (contextPath != null && !contextPath.isEmpty() && requestURI.startsWith(contextPath)) {
            requestURI = requestURI.substring(contextPath.length());
        }

        if (shouldSkipLogging(requestURI, request.getMethod())) {
            return;
        }

        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null || !authentication.isAuthenticated()) {
                return;
            }

            String username = authentication.getName();
            if (username == null || username.equals("anonymousUser")) {
                return;
            }

            com.appsbj.starter.user.api.UserInfo userInfo = userService.findByUsername(username);
            if (userInfo == null) {
                return;
            }

            String businessPath = toBusinessPath(requestURI);
            String operation = extractOperation(businessPath, request.getMethod());
            String resourceType = extractResourceType(businessPath);
            String resourceId = extractResourceId(businessPath);

            OperationLog log = new OperationLog();
            log.setUserId(UUID.fromString(userInfo.getId()));
            log.setOperation(operation);
            log.setResourceType(resourceType);
            if (resourceId != null && !resourceId.isEmpty()) {
                try {
                    log.setResourceId(UUID.fromString(resourceId));
                } catch (Exception e) {
                    // 忽略无效的UUID
                }
            }

            log.setIpAddress(HttpUtil.getClientIpAddress(request));
            log.setUserAgent(request.getHeader("User-Agent"));
            log.setStatus(BaseObj.ENABLED);

            try {
                operationLogService.save(log);
            } catch (Exception e) {
                org.slf4j.LoggerFactory.getLogger(getClass())
                    .warn("操作日志记录失败: {}", e.getMessage());
            }

        } catch (Exception e) {
            org.slf4j.LoggerFactory.getLogger(getClass())
                .warn("操作日志记录异常: {}", e.getMessage());
        }
    }

    private boolean shouldSkipLogging(String uri, String method) {
        if (uri.startsWith("/css/") || uri.startsWith("/js/") ||
            uri.startsWith("/images/") || uri.startsWith("/favicon.ico") ||
            uri.startsWith("/files/")) {
            return true;
        }

        if (uri.equals(adminBasePath + "/login") ||
            uri.equals(adminBasePath + "/logout") ||
            uri.startsWith(adminBasePath + "/forgot-password") ||
            uri.startsWith("/.well-known/") ||
            uri.equals("/error") ||
            uri.startsWith("/api/v1/auth/") ||
            uri.startsWith("/api/v1/public/") ||
            uri.equals("/api/v1/admin/bootstrap")) {
            return true;
        }

        // 浏览操作日志本身不记，避免刷屏
        if ("GET".equals(method) && (
                uri.equals(adminBasePath + "/operation-logs") ||
                uri.startsWith(adminBasePath + "/operation-logs?") ||
                uri.equals("/api/v1/admin/operation-logs") ||
                uri.startsWith("/api/v1/admin/operation-logs?") ||
                uri.startsWith("/api/v1/admin/operation-logs/meta") ||
                uri.startsWith("/api/v1/admin/operation-logs/export"))) {
            return true;
        }

        return !("GET".equals(method) || "POST".equals(method) ||
                 "PUT".equals(method) || "DELETE".equals(method));
    }

    /**
     * 去掉管理端前缀后的业务路径，例如：
     * /console/users/xxx → users/xxx
     * /api/v1/admin/uploads/xxx → uploads/xxx
     */
    String toBusinessPath(String uri) {
        if (uri == null || uri.isBlank()) {
            return "";
        }
        String normalized = uri.trim();
        int queryIndex = normalized.indexOf('?');
        if (queryIndex >= 0) {
            normalized = normalized.substring(0, queryIndex);
        }
        int hashIndex = normalized.indexOf('#');
        if (hashIndex >= 0) {
            normalized = normalized.substring(0, hashIndex);
        }

        if (normalized.startsWith(adminBasePath)) {
            normalized = normalized.substring(adminBasePath.length());
        } else if (normalized.startsWith("/api/v1/admin")) {
            normalized = normalized.substring("/api/v1/admin".length());
        } else if (normalized.startsWith("/api/v1/")) {
            // 其它 API：去掉 /api/v1，保留后续段
            normalized = normalized.substring("/api/v1".length());
        }

        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        while (normalized.endsWith("/") && normalized.length() > 1) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return normalized;
    }

    private String extractOperation(String businessPath, String method) {
        if (businessPath.isEmpty()) {
            return "访问";
        }
        String[] parts = businessPath.split("/");
        boolean hasUuid = false;
        for (String part : parts) {
            if (UUID_PATTERN.matcher(part).matches()) {
                hasUuid = true;
                break;
            }
        }

        if (businessPath.endsWith("/create") || ("POST".equals(method) && parts.length == 1)) {
            return "创建";
        }
        if (businessPath.contains("/edit") || "PUT".equals(method) || "PATCH".equals(method)) {
            return "更新";
        }
        if ("DELETE".equals(method)) {
            return "删除";
        }
        if (businessPath.contains("/submit")) {
            return "提交审批";
        }
        if (businessPath.contains("/approve")) {
            return "审批";
        }
        if (businessPath.contains("/reject")) {
            return "拒绝";
        }
        if ("GET".equals(method) && hasUuid) {
            return "查看详情";
        }
        return "访问";
    }

    private String extractResourceType(String businessPath) {
        if (businessPath == null || businessPath.isBlank()) {
            return "dashboard";
        }

        String[] parts = businessPath.split("/");
        for (String part : parts) {
            if (part.isEmpty() || UUID_PATTERN.matcher(part).matches() || NON_MODULE_SEGMENTS.contains(part)) {
                continue;
            }
            // cms-articles 等整段即资源码
            return part;
        }
        return "other";
    }

    private String extractResourceId(String businessPath) {
        if (businessPath == null || businessPath.isBlank()) {
            return null;
        }
        for (String part : businessPath.split("/")) {
            if (UUID_PATTERN.matcher(part).matches()) {
                return part;
            }
        }
        return null;
    }
}
