package com.appsbj.starter.user.entity;

/**
 * 角色常量类
 * 定义系统预定义角色的代码常量
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public class RoleConstants {
    
    /**
     * 系统管理员角色代码
     * 此角色不允许删除，具有系统最高权限
     */
    public static final String ADMIN_CODE = "ADMIN";
    
    /**
     * 私有构造函数，防止实例化
     */
    private RoleConstants() {
        throw new UnsupportedOperationException("常量类不允许实例化");
    }
}
