package com.appsbj.starter.user.service.impl;

import com.appsbj.starter.base.entity.BaseObj;
import com.appsbj.starter.base.service.impl.BaseServiceImpl;
import com.appsbj.starter.security.api.permission.PermissionChecker;
import com.appsbj.starter.user.entity.Permission;
import com.appsbj.starter.user.entity.User;
import com.appsbj.starter.user.repository.PermissionRepository;
import com.appsbj.starter.user.repository.UserRepository;
import com.appsbj.starter.user.service.PermissionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 权限服务实现类
 * 提供基于数据库的权限检查功能
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Service
public class PermissionServiceImpl extends BaseServiceImpl<Permission, UUID, PermissionRepository> 
        implements PermissionService {
    
    private static final Logger logger = LoggerFactory.getLogger(PermissionServiceImpl.class);
    
    @Autowired
    private PermissionRepository permissionRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    public PermissionServiceImpl(PermissionRepository permissionRepository) {
        super(permissionRepository);
    }
    
    /**
     * 检查用户是否拥有指定权限
     * 
     * @param username 用户名
     * @param resource 资源名称
     * @param action 操作名称
     * @return 是否有权限
     */
    @Override
    @Transactional(readOnly = true)
    public boolean hasPermission(String username, String resource, String action) {
        try {
            // 使用 JOIN FETCH 查询，避免懒加载异常
            Optional<User> userOpt = userRepository.findByUsernameWithRolesAndPermissions(username);
            if (userOpt.isEmpty()) {
                logger.warn("用户不存在: username={}", username);
                return false;
            }
            
            User user = userOpt.get();
            
            // 超级管理员拥有所有权限，直接返回 true
            if (user.isSuperAdmin()) {
                return true;
            }
            
            // 检查用户状态：只有 status == 0（启用）的用户才有权限
            // status == -10（禁用）的用户没有权限
            // 注意：已删除的用户（status == -1）在查询时已经被过滤，不会到达这里
            if (user.getStatus() == null || user.getStatus() != BaseObj.ENABLED) {
                return false;
            }
            
            // 如果用户没有角色，返回false
            if (user.getRoles() == null || user.getRoles().isEmpty()) {
                return false;
            }
            
            // 使用高效的查询方法，直接根据 resource 和 action 查找权限
            Optional<Permission> permissionOpt = permissionRepository.findByResourceAndAction(resource, action);
            
            if (permissionOpt.isEmpty()) {
                // 权限不存在，列出该资源下的所有可用权限以便调试
                List<String> availablePermissions = permissionRepository.findByResource(resource).stream()
                    .map(p -> p.getResource() + "." + p.getAction())
                    .toList();
                logger.warn("权限不存在: resource={}, action={}，该资源下可用的权限: {}", 
                    resource, action, availablePermissions.isEmpty() ? "无" : availablePermissions);
                return false;
            }
            
            Permission permission = permissionOpt.get();
            UUID permissionId = permission.getId();

            // 检查用户的角色是否拥有该权限
            // 使用流式操作简化代码，一旦找到匹配的权限就返回 true
            boolean hasPermission = user.getRoles().stream()
                .filter(role -> role.getPermissions() != null && !role.getPermissions().isEmpty())
                .flatMap(role -> role.getPermissions().stream())
                .anyMatch(p -> permissionId.equals(p.getId()));
            
            if (!hasPermission) {
                // 延迟构建用户角色列表，只在需要记录错误日志时使用
                List<String> userRoles = user.getRoles().stream()
                    .map(r -> r.getName() + "(" + (r.getCode() != null ? r.getCode() : "无code") + ")")
                    .toList();
                logger.debug("用户 {} 没有权限 {}.{}，用户角色: {}", username, resource, action, userRoles);
            }
            
            return hasPermission;
                
        } catch (Exception e) {
            logger.error("检查权限时发生错误: username={}, resource={}, action={}", username, resource, action, e);
            return false;
        }
    }
    
    /**
     * 检查当前认证用户是否拥有指定权限
     * 
     * @param authentication Spring Security认证对象
     * @param resource 资源名称
     * @param action 操作名称
     * @return 是否有权限
     */
    @Override
    public boolean hasPermission(Authentication authentication, String resource, String action) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        
        Object principal = authentication.getPrincipal();
        String username = null;
        
        if (principal instanceof UserDetails) {
            username = ((UserDetails) principal).getUsername();
        } else if (principal instanceof String) {
            username = (String) principal;
        } else {
            return false;
        }
        
        return hasPermission(username, resource, action);
    }

}
