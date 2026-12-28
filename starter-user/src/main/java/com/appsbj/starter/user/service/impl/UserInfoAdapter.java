package com.appsbj.starter.user.service.impl;

import com.appsbj.starter.user.api.UserInfo;
import com.appsbj.starter.user.entity.Organization;
import com.appsbj.starter.user.entity.Role;
import com.appsbj.starter.user.entity.User;

import java.util.Collection;
import java.util.stream.Collectors;

/**
 * UserInfo 适配器类
 * 将 User 实体转换为 UserInfo 接口实现
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public class UserInfoAdapter implements UserInfo {
    
    private final User user;
    
    public UserInfoAdapter(User user) {
        this.user = user;
    }
    
    @Override
    public String getId() {
        return user.getId() != null ? user.getId().toString() : null;
    }
    
    @Override
    public String getUsername() {
        return user.getUsername();
    }
    
    @Override
    public String getRealName() {
        return user.getRealName();
    }
    
    @Override
    public String getEmail() {
        return user.getEmail();
    }
    
    @Override
    public Collection<String> getRoles() {
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            return java.util.Collections.emptyList();
        }
        return user.getRoles().stream()
                .map(role -> {
                    // 优先使用 code，如果没有 code 则使用 name
                    return (role.getCode() != null && !role.getCode().isEmpty())
                            ? role.getCode()
                            : role.getName();
                })
                .collect(Collectors.toList());
    }
    
    @Override
    public String getOrganizationId() {
        // 使用 orgCode 作为部门ID
        return user.getOrgCode();
    }
    
    @Override
    public String getOrganizationName() {
        // 优先使用 orgName，如果没有则使用 orgCode
        return user.getOrgName() != null ? user.getOrgName() : user.getOrgCode();
    }
    
    @Override
    public boolean isEnabled() {
        return user.isEnabled();
    }
}
