package com.appsbj.starter.security.permission;

import java.util.*;
import java.util.regex.Pattern;

/**
 * 权限推断辅助类
 * 提供通用的权限推断逻辑，不包含应用特定的配置
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public class PermissionInferenceHelper {
    
    /**
     * URL路径段到action的映射（用于特殊路径段的推断）
     * 当URL包含这些路径段时，自动映射到对应的action
     */
    private static final Map<String, String> PATH_SEGMENT_TO_ACTION = new HashMap<String, String>() {{
        put("create", "create");
        put("edit", "update");
        put("update", "update");
        put("delete", "delete");
        put("submit", "submit");
        put("approve", "approve");
        put("reject", "reject");
        put("download", "download");
        put("status", "status");
        put("toggle-status", "status");
    }};
    
    /**
     * 根据URL路径和HTTP方法自动推断所需的权限
     * 
     * 推断规则：
     * 1. 先检查特殊映射（通过 provider 提供）
     * 2. 从URL路径提取资源名称（第一段路径）
     * 3. 根据HTTP方法和URL模式推断action
     * 
     * @param urlPath URL路径（例如：/users/123/edit）
     * @param httpMethod HTTP方法（GET, POST, PUT, DELETE等）
     * @param provider 权限配置提供者
     * @return 权限数组 {resource, action}，如果无法推断则返回null
     */
    public static String[] inferPermission(String urlPath, String httpMethod, PermissionConfigProvider provider) {
        if (urlPath == null || urlPath.isEmpty() || provider == null) {
            return null;
        }

        urlPath = normalizeAdminPath(urlPath, provider);
        
        // 标准化路径（移除首尾斜杠，统一格式）
        String normalizedPath = urlPath.startsWith("/") ? urlPath : "/" + urlPath;
        normalizedPath = normalizedPath.endsWith("/") && normalizedPath.length() > 1 
            ? normalizedPath.substring(0, normalizedPath.length() - 1) 
            : normalizedPath;
        
        // 1. 检查特殊映射
        String[] specialPermission = checkSpecialPermissions(normalizedPath, provider);
        if (specialPermission != null) {
            return specialPermission;
        }
        
        // 2. 解析URL路径
        String[] pathSegments = normalizedPath.split("/");
        if (pathSegments.length < 2) {
            // 根路径 "/" 或无效路径
            if (normalizedPath.equals("/")) {
                return new String[]{"dashboard", "read"};
            }
            return null;
        }
        
        // 3. 提取资源名称（第一个路径段）
        String resourceSegment = pathSegments[1];
        
        // 检查是否有特殊资源映射（如果没有特殊映射，直接使用路径段）
        String resource = provider.getUrlResourceMap().getOrDefault(resourceSegment, resourceSegment);
        
        // 4. 推断action
        String action = inferAction(normalizedPath, pathSegments, httpMethod);
        
        if (action == null) {
            return null;
        }
        
        // 5. 验证权限是否存在（通过检查权限定义）
        if (isValidPermission(resource, action, provider)) {
            return new String[]{resource, action};
        }
        
        return null;
    }
    
    /**
     * 检查特殊权限映射
     */
    private static String[] checkSpecialPermissions(String urlPath, PermissionConfigProvider provider) {
        Map<String, String[]> specialPermissions = provider.getSpecialUrlPermissions();
        if (specialPermissions == null) {
            return null;
        }
        
        // 先精确匹配
        if (specialPermissions.containsKey(urlPath)) {
            return specialPermissions.get(urlPath);
        }
        
        // 通配符匹配
        for (Map.Entry<String, String[]> entry : specialPermissions.entrySet()) {
            String pattern = entry.getKey();
            if (matchesPattern(urlPath, pattern)) {
                return entry.getValue();
            }
        }
        
        return null;
    }
    
    /**
     * 推断action
     */
    private static String inferAction(String normalizedPath, String[] pathSegments, String httpMethod) {
        // 检查路径段中是否包含action关键词
        for (String segment : pathSegments) {
            if (PATH_SEGMENT_TO_ACTION.containsKey(segment)) {
                return PATH_SEGMENT_TO_ACTION.get(segment);
            }
        }
        
        // 根据HTTP方法和URL模式推断
        String method = httpMethod != null ? httpMethod.toUpperCase() : "GET";
        
        if (pathSegments.length == 2) {
            // /resource 格式
            if (method.equals("GET")) {
                return "list";
            } else if (method.equals("POST")) {
                return "create";
            }
        } else if (pathSegments.length == 3) {
            // /resource/{id} 格式
            if (method.equals("GET")) {
                // 检查是否是编辑页面
                if (normalizedPath.endsWith("/edit")) {
                    return "update";
                }
                return "read";
            } else if (method.equals("PUT") || method.equals("PATCH") || method.equals("POST")) {
                // POST也可能是更新操作（表单提交）
                if (normalizedPath.endsWith("/edit")) {
                    return "update";
                }
                return "update";
            } else if (method.equals("DELETE")) {
                return "delete";
            }
        } else if (pathSegments.length == 4 && pathSegments[2].equals("edit")) {
            // /resource/{id}/edit 格式
            if (method.equals("GET")) {
                return "update"; // 编辑页面需要update权限查看
            } else if (method.equals("POST") || method.equals("PUT") || method.equals("PATCH")) {
                return "update";
            }
        }
        
        // 默认根据HTTP方法推断
        switch (method) {
            case "GET":
                return "read";
            case "POST":
                return "create";
            case "PUT":
            case "PATCH":
                return "update";
            case "DELETE":
                return "delete";
            default:
                return "read";
        }
    }
    
    /**
     * 验证权限是否在定义中存在
     */
    private static boolean isValidPermission(String resource, String action, PermissionConfigProvider provider) {
        List<String[]> permissionDefinitions = provider.getPermissionDefinitions();
        if (permissionDefinitions == null) {
            return false;
        }
        
        for (String[] def : permissionDefinitions) {
            if (def.length >= 4 && def[2].equals(resource) && def[3].equals(action)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 简单的通配符匹配
     */
    private static boolean matchesPattern(String path, String pattern) {
        if (pattern.equals("**") || pattern.endsWith("/**")) {
            String prefix = pattern.substring(0, pattern.length() - 2);
            return path.startsWith(prefix);
        }
        
        if (pattern.contains("*")) {
            String regex = pattern
                .replace(".", "\\.")
                .replace("*", "[^/]+"); // * 匹配除斜杠外的任意字符
            return Pattern.matches("^" + regex + "$", path);
        }
        
        return false;
    }
    
    /**
     * 标准化管理后台路径
     */
    private static String normalizeAdminPath(String urlPath, PermissionConfigProvider provider) {
        if (urlPath == null) {
            return null;
        }
        String normalized = urlPath;

        // Admin JSON API：/api/v1/admin/users → /users；/api/v1/admin/cms/menus → /cms-menus
        if (normalized.startsWith("/api/v1/admin")) {
            normalized = normalized.substring("/api/v1/admin".length());
            if (normalized.isEmpty()) {
                normalized = "/";
            }
            if (normalized.startsWith("/cms/")) {
                normalized = "/cms-" + normalized.substring("/cms/".length());
            } else if (normalized.equals("/cms") || normalized.startsWith("/cms?")) {
                normalized = "/cms-site-settings";
            }
            return normalized;
        }

        String adminBasePath = provider.getAdminBasePath();
        if (adminBasePath == null || adminBasePath.isEmpty()) {
            return normalized;
        }

        if (normalized.startsWith(adminBasePath)) {
            normalized = normalized.substring(adminBasePath.length());
            if (normalized.isEmpty()) {
                normalized = "/";
            }
        }
        return normalized;
    }
}
