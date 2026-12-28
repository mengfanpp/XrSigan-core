package com.appsbj.sigan.web.menu;

import com.appsbj.sigan.user.service.PermissionService;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * XrSigan 内置后台菜单权限（仪表盘、系统管理等）。
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Component
@Order(0)
public class CoreMenuPermissionContributor implements MenuPermissionContributor {

    @Override
    public void contributeDefaults(Map<String, Boolean> target) {
        putAllTrue(target);
    }

    @Override
    public void contribute(String username, PermissionService permissionService, Map<String, Boolean> target) {
        target.put("dashboard", permissionService.hasPermission(username, "dashboard", "read"));
        target.put("reports", permissionService.hasPermission(username, "reports", "list"));
        target.put("users", permissionService.hasPermission(username, "users", "list"));
        target.put("roles", permissionService.hasPermission(username, "roles", "list"));
        target.put("tags", permissionService.hasPermission(username, "tags", "list"));
        target.put("terms-rules", permissionService.hasPermission(username, "terms-rules", "list"));
        target.put("regions", permissionService.hasPermission(username, "regions", "list"));
        target.put("organizations", permissionService.hasPermission(username, "organizations", "list"));
        target.put("operation-logs", permissionService.hasPermission(username, "operation-logs", "list"));
        target.put("settings", permissionService.hasPermission(username, "settings", "list"));
        target.put("uploads", permissionService.hasPermission(username, "uploads", "list"));
    }

    private static void putAllTrue(Map<String, Boolean> target) {
        target.put("dashboard", true);
        target.put("reports", true);
        target.put("users", true);
        target.put("roles", true);
        target.put("tags", true);
        target.put("terms-rules", true);
        target.put("regions", true);
        target.put("organizations", true);
        target.put("operation-logs", true);
        target.put("settings", true);
        target.put("uploads", true);
    }
}
