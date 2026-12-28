package com.appsbj.starter.user.api;

import java.util.Collection;
import java.util.List;

/**
 * 用户服务接口
 * 用于其他模块（如工作流）获取用户信息
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public interface UserService {
    
    /**
     * 根据用户名查找用户信息
     * 
     * @param username 用户名
     * @return 用户信息，如果不存在返回 null
     */
    UserInfo findByUsername(String username);
    
    /**
     * 根据用户ID查找用户信息
     * 
     * @param userId 用户ID
     * @return 用户信息，如果不存在返回 null
     */
    UserInfo findById(String userId);
    
    /**
     * 根据角色代码查找用户列表
     * 
     * @param roleCode 角色代码
     * @return 用户列表
     */
    List<UserInfo> findByRole(String roleCode);
    
    /**
     * 根据部门ID查找用户列表
     * 
     * @param organizationId 部门ID
     * @return 用户列表
     */
    List<UserInfo> findByOrganization(String organizationId);
    
    /**
     * 根据用户名列表查找用户信息列表
     * 
     * @param usernames 用户名列表
     * @return 用户信息列表
     */
    List<UserInfo> findByUsernames(Collection<String> usernames);
}
