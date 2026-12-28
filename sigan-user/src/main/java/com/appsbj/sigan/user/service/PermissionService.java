package com.appsbj.sigan.user.service;

import com.appsbj.sigan.base.service.BaseService;
import com.appsbj.sigan.security.api.permission.PermissionChecker;
import com.appsbj.sigan.user.entity.Permission;
import org.springframework.security.core.Authentication;

import java.util.UUID;

/**
 * 权限服务接口
 * 提供基于数据库的权限检查功能
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public interface PermissionService extends BaseService<Permission, UUID>, PermissionChecker {
    
    /**
     * 检查当前认证用户是否拥有指定权限
     * 
     * @param authentication Spring Security认证对象
     * @param resource 资源名称
     * @param action 操作名称
     * @return 是否有权限
     */
    boolean hasPermission(Authentication authentication, String resource, String action);
}
