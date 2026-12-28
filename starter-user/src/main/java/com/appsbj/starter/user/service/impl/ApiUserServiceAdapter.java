package com.appsbj.starter.user.service.impl;

import com.appsbj.starter.user.api.UserInfo;
import com.appsbj.starter.user.entity.User;
import com.appsbj.starter.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * UserService API 适配器
 * 将 UserService 实体服务适配为 API 接口
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Service
public class ApiUserServiceAdapter implements com.appsbj.starter.user.api.UserService {
    
    @Autowired
    private UserService userService;
    
    @Override
    @Transactional(readOnly = true)
    public UserInfo findByUsername(String username) {
        User user = userService.findByUsername(username);
        return user != null ? new UserInfoAdapter(user) : null;
    }
    
    @Override
    @Transactional(readOnly = true)
    public UserInfo findById(String userId) {
        try {
            UUID uuid = UUID.fromString(userId);
            User user = userService.findById(uuid);
            return user != null ? new UserInfoAdapter(user) : null;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UserInfo> findByRole(String roleCode) {
        // 需要 RoleService 支持，暂时返回空列表
        // TODO: 实现根据角色查找用户
        return java.util.Collections.emptyList();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UserInfo> findByOrganization(String organizationId) {
        // 需要 OrganizationService 支持，暂时返回空列表
        // TODO: 实现根据部门查找用户
        return java.util.Collections.emptyList();
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UserInfo> findByUsernames(Collection<String> usernames) {
        if (usernames == null || usernames.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        List<User> users = new java.util.ArrayList<>();
        for (String username : usernames) {
            User user = userService.findByUsername(username);
            if (user != null) {
                users.add(user);
            }
        }
        return users.stream()
                .map(UserInfoAdapter::new)
                .collect(Collectors.toList());
    }
}
