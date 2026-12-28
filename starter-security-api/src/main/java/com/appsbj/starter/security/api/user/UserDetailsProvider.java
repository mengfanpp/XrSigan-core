package com.appsbj.starter.security.api.user;

import java.util.Collection;

/**
 * 用户信息提供接口
 * 用于获取用户详细信息
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public interface UserDetailsProvider {
    
    /**
     * 根据用户名查找用户
     * 
     * @param username 用户名
     * @return 用户信息，如果不存在返回 null
     */
    UserInfo findByUsername(String username);
    
    /**
     * 获取用户的角色列表
     * 
     * @param username 用户名
     * @return 角色列表
     */
    Collection<String> getRoles(String username);
    
    /**
     * 用户信息接口
     */
    interface UserInfo {
        String getUsername();
        String getPassword();
        boolean isEnabled();
        Collection<String> getAuthorities();
    }
}
