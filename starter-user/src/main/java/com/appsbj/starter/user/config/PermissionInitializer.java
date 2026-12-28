package com.appsbj.starter.user.config;

import com.appsbj.starter.base.entity.BaseObj;
import com.appsbj.starter.security.permission.PermissionConfigProvider;
import com.appsbj.starter.user.entity.Permission;
import com.appsbj.starter.user.entity.Role;
import com.appsbj.starter.user.repository.PermissionRepository;
import com.appsbj.starter.user.repository.RoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 权限初始化器
 * 系统启动时自动刷新权限数据
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Component
@Order(1) // 确保在系统启动早期执行
public class PermissionInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(PermissionInitializer.class);

    @Autowired
    private PermissionRepository permissionRepository;

    @Autowired(required = false)
    private RoleRepository roleRepository;
    
    @Autowired(required = false)
    private PermissionConfigProvider permissionConfigProvider;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        logger.info("开始初始化权限数据...");
        
        // 如果 PermissionConfigProvider 未配置，跳过权限初始化
        if (permissionConfigProvider == null) {
            logger.warn("PermissionConfigProvider 未配置，跳过权限初始化");
            return;
        }
        
        try {
            int createdCount = 0;
            int updatedCount = 0;
            
            // 获取权限定义（从配置提供者）
            List<String[]> permissionDefinitions = permissionConfigProvider.getPermissionDefinitions();
            
            // 遍历权限定义，创建或更新权限
            for (String[] def : permissionDefinitions) {
                String name = def[0];
                String description = def[1];
                String resource = def[2];
                String action = def[3];
                
                // 查找是否已存在该权限
                Optional<Permission> existing = permissionRepository.findByName(name);
                
                if (existing.isPresent()) {
                    // 更新现有权限
                    Permission permission = existing.get();
                    permission.setDescription(description);
                    permission.setResource(resource);
                    permission.setAction(action);
                    permission.setStatus(BaseObj.ENABLED); // 确保状态为启用
                    permissionRepository.save(permission);
                    updatedCount++;
                } else {
                    // 创建新权限
                    Permission permission = new Permission(name, description, resource, action);
                    permission.setStatus(BaseObj.ENABLED);
                    permissionRepository.save(permission);
                    createdCount++;
                }
            }
            
            // 为 ADMIN 角色分配所有权限（使用 code 字段查找）
            if (roleRepository != null) {
                Optional<Role> adminRoleOpt = roleRepository.findByCode("ADMIN");
                
                if (adminRoleOpt.isPresent()) {
                    List<Permission> allPermissions = permissionRepository.findAll().stream()
                        .filter(p -> p.getStatus() != null && p.getStatus() != BaseObj.DELETED)
                        .toList();
                    
                    Role adminRole = adminRoleOpt.get();
                    
                    // 确保 permissions 集合已初始化
                    if (adminRole.getPermissions() == null) {
                        adminRole.setPermissions(new HashSet<>());
                    }
                    
                    // 检查是否需要更新权限
                    Set<UUID> currentPermissionIds = new HashSet<>();
                    if (adminRole.getPermissions() != null) {
                        adminRole.getPermissions().forEach(p -> currentPermissionIds.add(p.getId()));
                    }
                    
                    Set<UUID> allPermissionIds = new HashSet<>();
                    allPermissions.forEach(p -> allPermissionIds.add(p.getId()));
                    
                    if (!currentPermissionIds.equals(allPermissionIds)) {
                        adminRole.getPermissions().clear();
                        adminRole.getPermissions().addAll(allPermissions);
                        roleRepository.save(adminRole);
                        logger.info("已为 ADMIN 角色分配所有权限（共 {} 个）", allPermissions.size());
                    } else {
                        logger.debug("ADMIN 角色已拥有所有权限，无需更新");
                    }
                } else {
                    logger.warn("未找到 ADMIN 角色，跳过权限分配");
                }
            }
            
            logger.info("权限初始化完成！创建: {} 个，更新: {} 个，总计: {} 个", 
                    createdCount, updatedCount, permissionDefinitions.size());
            
        } catch (Exception e) {
            logger.error("权限初始化失败", e);
            // 不抛出异常，避免影响应用启动
        }
    }
}
