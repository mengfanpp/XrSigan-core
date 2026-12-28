package com.appsbj.sigan.user.service.impl;

import com.appsbj.sigan.security.api.user.UserDetailsProvider;
import com.appsbj.sigan.user.entity.Role;
import com.appsbj.sigan.user.entity.User;
import com.appsbj.sigan.user.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * UserDetailsProvider 适配器。
 * 注意：必须在事务内完成 roles 加载，并把权限快照到不可变集合，
 * 避免 JWT Filter 在 Session 关闭后触发 LazyInitializationException。
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Service
public class UserDetailsProviderAdapter implements UserDetailsProvider {

    @Autowired
    private UserRepository userRepository;

    @Override
    @Transactional(readOnly = true)
    public UserInfo findByUsername(String username) {
        User user = userRepository.findByUsernameWithRolesAndPermissions(username).orElse(null);
        if (user == null) {
            return null;
        }
        return UserInfoImpl.from(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Collection<String> getRoles(String username) {
        User user = userRepository.findByUsernameWithRolesAndPermissions(username).orElse(null);
        if (user == null || user.getRoles() == null || user.getRoles().isEmpty()) {
            return Collections.emptyList();
        }
        return user.getRoles().stream()
                .map(this::roleCode)
                .collect(Collectors.toList());
    }

    private String roleCode(Role role) {
        return (role.getCode() != null && !role.getCode().isEmpty())
                ? role.getCode()
                : role.getName();
    }

    private static final class UserInfoImpl implements UserDetailsProvider.UserInfo {
        private final String username;
        private final String password;
        private final boolean enabled;
        private final List<String> authorities;

        private UserInfoImpl(String username, String password, boolean enabled, List<String> authorities) {
            this.username = username;
            this.password = password;
            this.enabled = enabled;
            this.authorities = authorities;
        }

        static UserInfoImpl from(User user) {
            List<String> authorities =
                    (user.getRoles() == null || user.getRoles().isEmpty())
                            ? List.of()
                            : user.getRoles().stream()
                                    .map(role -> {
                                        String roleCode = (role.getCode() != null && !role.getCode().isEmpty())
                                                ? role.getCode()
                                                : role.getName();
                                        return "ROLE_" + roleCode;
                                    })
                                    .collect(Collectors.toUnmodifiableList());
            return new UserInfoImpl(
                    user.getUsername(),
                    user.getPassword(),
                    user.isEnabled(),
                    authorities);
        }

        @Override
        public String getUsername() {
            return username;
        }

        @Override
        public String getPassword() {
            return password;
        }

        @Override
        public boolean isEnabled() {
            return enabled;
        }

        @Override
        public Collection<String> getAuthorities() {
            return authorities;
        }
    }
}
