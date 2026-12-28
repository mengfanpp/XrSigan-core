package com.appsbj.sigan.web.menu;

import com.appsbj.sigan.user.service.PermissionService;

import java.util.Map;

/**
 * 扩展后台侧边栏菜单权限。各应用模块实现此接口并注册为 Spring Bean，
 * 无需修改 XrSigan Core 即可增加菜单项。
 *
 * @author XrSigan
 * @version 2.0.0
 */
public interface MenuPermissionContributor {

    /** PermissionService 可用时，向 target 写入各菜单是否可见 */
    void contribute(String username, PermissionService permissionService, Map<String, Boolean> target);

    /** PermissionService 未启用时的兜底（通常全部可见） */
    default void contributeDefaults(Map<String, Boolean> target) {
    }
}
