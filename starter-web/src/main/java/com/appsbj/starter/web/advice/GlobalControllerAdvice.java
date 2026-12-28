package com.appsbj.starter.web.advice;

import com.appsbj.starter.user.api.UserService;
import com.appsbj.starter.user.service.PermissionService;
import com.appsbj.starter.system.config.SystemConfigKeys;
import com.appsbj.starter.system.service.SystemConfigService;
import com.appsbj.starter.web.menu.MenuPermissionContributor;
import org.flowable.engine.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 全局控制器增强
 * 在所有控制器方法执行前添加通用模型属性
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@ControllerAdvice
public class GlobalControllerAdvice {
    
    @Autowired(required = false)
    private UserService userService;
    
    @Autowired(required = false)
    private PermissionService permissionService;
    
    @Autowired(required = false)
    private TaskService taskService;

    @Autowired(required = false)
    private List<MenuPermissionContributor> menuPermissionContributors = List.of();

    @Autowired(required = false)
    private SystemConfigService systemConfigService;

    @ModelAttribute
    public void addSystemBranding(Model model) {
        String systemName = SystemConfigKeys.DEFAULT_SYSTEM_NAME;
        String systemVersion = SystemConfigKeys.DEFAULT_SYSTEM_VERSION;
        if (systemConfigService != null) {
            systemName = systemConfigService.getConfigValue(SystemConfigKeys.SYSTEM_NAME, systemName);
            systemVersion = systemConfigService.getConfigValue(SystemConfigKeys.SYSTEM_VERSION, systemVersion);
        }
        model.addAttribute("systemName", systemName);
        model.addAttribute("systemVersion", systemVersion);
    }
    
    @ModelAttribute
    public void addCurrentUserInfo(Model model) {
        model.addAttribute("licenseDebugMode", false);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            String username = authentication.getName();
            if (username != null && !username.equals("anonymousUser")) {
                if (userService != null) {
                    com.appsbj.starter.user.api.UserInfo currentUserInfo = userService.findByUsername(username);
                    if (currentUserInfo != null) {
                        // 显示名称：优先使用realName，如果没有则使用username
                        String displayName = (currentUserInfo.getRealName() != null && !currentUserInfo.getRealName().trim().isEmpty()) 
                                ? currentUserInfo.getRealName() 
                                : currentUserInfo.getUsername();
                        model.addAttribute("currentUser", currentUserInfo);
                        model.addAttribute("currentUserDisplayName", displayName);
                        model.addAttribute("currentUsername", username);
                        
                        // 计算当前用户的待办任务数量
                        long taskCount = getTaskCount(authentication);
                        model.addAttribute("taskCount", taskCount);
                        
                        // 检查用户对各个菜单的访问权限
                        Map<String, Boolean> menuPermissions = checkMenuPermissions(username);
                        model.addAttribute("menuPermissions", menuPermissions);
                    }
                }
            }
        }
    }
    
    /**
     * 检查用户对各个菜单的访问权限（核心菜单 + 各模块 {@link MenuPermissionContributor}）
     */
    private Map<String, Boolean> checkMenuPermissions(String username) {
        Map<String, Boolean> permissions = new HashMap<>();

        if (permissionService == null) {
            for (MenuPermissionContributor contributor : menuPermissionContributors) {
                contributor.contributeDefaults(permissions);
            }
            return permissions;
        }

        for (MenuPermissionContributor contributor : menuPermissionContributors) {
            contributor.contribute(username, permissionService, permissions);
        }
        return permissions;
    }
    
    /**
     * 获取当前用户的待办任务数量
     * 
     * @param authentication 认证信息
     * @return 待办任务数量
     */
    private long getTaskCount(Authentication authentication) {
        // 如果 TaskService 不存在（Flowable 未启用），返回0
        if (taskService == null || authentication == null) {
            return 0;
        }
        
        try {
            String username = authentication.getName();
            if (username == null || username.equals("anonymousUser")) {
                return 0;
            }
            
            // 获取用户的角色组
            Set<String> groups = authentication.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .filter(a -> a.startsWith("ROLE_"))
                    .map(a -> a.substring(5))
                    .collect(Collectors.toSet());
            
            // 查询当前用户可处理的任务数量
            // 包括：分配给用户的任务、候选用户、候选组
            return taskService.createTaskQuery()
                    .active()
                    .or()
                        .taskCandidateUser(username)
                        .taskCandidateGroupIn(groups.isEmpty() ? List.of("") : List.copyOf(groups))
                        .taskAssignee(username)
                    .endOr()
                    .count();
        } catch (Exception e) {
            // 如果 Flowable 未启用或出现异常，返回0
            // 可以在这里记录日志，但不影响页面正常显示
            return 0;
        }
    }
}
