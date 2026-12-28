package com.appsbj.sigan.security.api.scope;

/**
 * 操作者数据范围模式（与 URL 操作权限 {@code PermissionFilter} 分离）。
 *
 * @author XrSigan
 * @version 2.0.0
 */
public enum OperatorScopeMode {

    /** 超级管理员：全平台数据 */
    SUPER_ADMIN,

    /** 平台操作者：非渠道角色的后台用户，全平台数据 */
    PLATFORM,

    /** 受限操作者：由业务 {@code OperatorScopeResolver} 解析，属性键由各应用自定 */
    SCOPED
}
