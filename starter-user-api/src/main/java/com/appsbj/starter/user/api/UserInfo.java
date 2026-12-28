package com.appsbj.starter.user.api;

import java.util.Collection;

/**
 * 用户信息接口
 * 用于工作流等模块获取用户信息
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public interface UserInfo {
    
    /**
     * 获取用户ID
     */
    String getId();
    
    /**
     * 获取用户名
     */
    String getUsername();
    
    /**
     * 获取真实姓名
     */
    String getRealName();
    
    /**
     * 获取邮箱
     */
    String getEmail();
    
    /**
     * 获取角色列表
     */
    Collection<String> getRoles();
    
    /**
     * 获取部门ID
     */
    String getOrganizationId();
    
    /**
     * 获取部门名称
     */
    String getOrganizationName();
    
    /**
     * 是否启用
     */
    boolean isEnabled();
}
