package com.appsbj.sigan.user.service.impl;

import com.appsbj.sigan.user.api.UserInfo;
import com.appsbj.sigan.user.entity.Organization;
import com.appsbj.sigan.user.entity.User;
import com.appsbj.sigan.user.repository.OrganizationRepository;
import com.appsbj.sigan.user.repository.UserRepository;
import com.appsbj.sigan.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * UserService API 适配器
 * 将 UserService 实体服务适配为 API 接口
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Service
public class ApiUserServiceAdapter implements com.appsbj.sigan.user.api.UserService {
    
    @Autowired
    private UserService userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired(required = false)
    private OrganizationRepository organizationRepository;
    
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
        if (roleCode == null || roleCode.isBlank()) {
            return Collections.emptyList();
        }
        return toUserInfoList(userRepository.findByRoleCode(roleCode.trim()));
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<UserInfo> findByOrganization(String organizationId) {
        String orgCode = resolveOrgCode(organizationId);
        if (orgCode == null) {
            return Collections.emptyList();
        }
        return toUserInfoList(userRepository.findByOrganizationCode(orgCode));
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

    private List<UserInfo> toUserInfoList(List<User> users) {
        if (users == null || users.isEmpty()) {
            return Collections.emptyList();
        }
        userService.fillOrganizationNames(users);
        return users.stream()
                .map(UserInfoAdapter::new)
                .collect(Collectors.toList());
    }

    private String resolveOrgCode(String organizationId) {
        if (organizationId == null || organizationId.isBlank()) {
            return null;
        }
        String value = organizationId.trim();
        if (organizationRepository == null) {
            return value;
        }
        try {
            UUID uuid = UUID.fromString(value);
            return organizationRepository.findById(uuid)
                    .map(Organization::getOrgCode)
                    .filter(code -> code != null && !code.isBlank())
                    .orElse(null);
        } catch (IllegalArgumentException ignored) {
            return organizationRepository.findByOrgCode(value)
                    .map(Organization::getOrgCode)
                    .orElse(value);
        }
    }
}
