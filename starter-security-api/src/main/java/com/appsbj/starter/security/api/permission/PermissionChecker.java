package com.appsbj.starter.security.api.permission;

/**
 * 权限检查接口
 * 用于检查用户是否拥有指定权限
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public interface PermissionChecker {
    
    /**
     * 检查用户是否拥有指定权限
     * 
     * @param username 用户名
     * @param resource 资源名称
     * @param action 操作名称
     * @return 是否有权限
     */
    boolean hasPermission(String username, String resource, String action);
}
