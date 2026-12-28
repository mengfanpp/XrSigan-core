package com.appsbj.starter.user.service.impl;

import com.appsbj.starter.base.entity.BaseObj;
import com.appsbj.starter.base.service.impl.BaseServiceImpl;
import com.appsbj.starter.user.entity.Organization;
import com.appsbj.starter.user.entity.User;
import com.appsbj.starter.user.repository.OrganizationRepository;
import com.appsbj.starter.user.repository.UserRepository;
import com.appsbj.starter.user.service.PasswordHistoryService;
import com.appsbj.starter.user.service.PasswordValidator;
import com.appsbj.starter.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 * 实现 UserService、ApiUserService 和 UserDetailsProvider 接口
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class UserServiceImpl extends BaseServiceImpl<User, UUID, UserRepository> 
        implements UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired(required = false)
    private OrganizationRepository organizationRepository;
    
    private PasswordEncoder passwordEncoder;
    
    @Autowired
    public void setPasswordEncoder(@Lazy PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }
    
    @Autowired(required = false)
    private PasswordHistoryService passwordHistoryService;
    
    @Autowired(required = false)
    private PasswordValidator passwordValidator;
    
    public UserServiceImpl(UserRepository userRepository) {
        super(userRepository);
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        // 只返回未删除的用户
        List<User> users = userRepository.findAllNotDeleted();
        fillOrganizationNames(users);
        return users;
    }
    
    @Override
    @Transactional(readOnly = true)
    public User findById(UUID id) {
        Optional<User> userOpt = userRepository.findById(id);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            // 如果用户已删除，返回 null
            if (user.getStatus() != null && user.getStatus() == BaseObj.DELETED) {
                return null;
            }
            fillOrganizationNamesForUser(user);
            return user;
        }
        return null;
    }
    
    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public User save(User user) {
        // 检查密码是否被修改
        boolean passwordChanged = false;
        String originalPasswordHash = null;
        
        // 如果是更新现有用户，获取原始密码哈希
        if (user.getId() != null) {
            User existingUser = userRepository.findById(user.getId()).orElse(null);
            if (existingUser != null) {
                originalPasswordHash = existingUser.getPassword();
            }
        }
        
        // 如果密码未加密（不是BCrypt格式），则加密密码
        // EnhancedPasswordEncoder会自动识别SHA-256格式并正确处理
        if (user.getPassword() != null && 
            !user.getPassword().startsWith("$2a$") && 
            !user.getPassword().startsWith("$2b$") && 
            !user.getPassword().startsWith("$2y$")) {
            
            // 检查密码是否真的改变了
            String newPasswordHash = passwordEncoder.encode(user.getPassword());
            if (originalPasswordHash == null || !originalPasswordHash.equals(newPasswordHash)) {
                passwordChanged = true;
            }
            
            user.setPassword(newPasswordHash);
        } else if (user.getPassword() != null && originalPasswordHash != null && 
                   !user.getPassword().equals(originalPasswordHash)) {
            // 如果密码已经是BCrypt格式，但和原来的不同，说明密码被修改了
            passwordChanged = true;
        }
        
        // 如果密码被修改，更新密码修改时间并记录历史
        if (passwordChanged) {
            // 在更新密码前，保存旧密码到历史记录
            if (passwordHistoryService != null && user.getId() != null && originalPasswordHash != null) {
                passwordHistoryService.savePasswordHistory(user, originalPasswordHash);
            }
            
            user.setPasswordChangedAt(java.time.LocalDateTime.now());
        }
        
        return super.save(user);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByIdOptional(String id) {
        try {
            UUID uuid = UUID.fromString(id);
            Optional<User> userOpt = userRepository.findById(uuid);
            // 如果用户已删除，返回空
            if (userOpt.isPresent() && userOpt.get().getStatus() != null && 
                userOpt.get().getStatus() == BaseObj.DELETED) {
                return Optional.empty();
            }
            userOpt.ifPresent(this::fillOrganizationNamesForUser);
            return userOpt;
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        userOpt.ifPresent(this::fillOrganizationNamesForUser);
        return userOpt.orElse(null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        Optional<User> userOpt = userRepository.findByEmail(email);
        userOpt.ifPresent(this::fillOrganizationNamesForUser);
        return userOpt.orElse(null);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Page<User> findUsers(String keyword, String department, Integer status, Pageable pageable) {
        String normalizedKeyword = keyword != null ? keyword.trim() : null;
        String normalizedDepartment = department != null ? department.trim() : null;
        String orgCode = null;
        
        if (normalizedDepartment != null && !normalizedDepartment.isEmpty()) {
            if (organizationRepository == null) {
                logger.warn("OrganizationRepository 未注入，无法根据部门名称筛选用户");
            } else {
                Organization org = organizationRepository.findByName(normalizedDepartment).orElse(null);
                if (org == null || org.getOrgCode() == null) {
                    logger.warn("未找到名称为 {} 的组织机构，返回空结果", normalizedDepartment);
                    return Page.empty(pageable);
                }
                orgCode = org.getOrgCode();
            }
        }
        
        Page<User> users;
        if (orgCode != null) {
            if (status != null) {
                users = userRepository.findByKeywordAndOrgCodeAndStatus(normalizedKeyword, orgCode, status, pageable);
            } else {
                users = userRepository.findByKeywordAndOrgCode(normalizedKeyword, orgCode, pageable);
            }
        } else if (normalizedKeyword != null && !normalizedKeyword.isEmpty()) {
            if (status != null) {
                users = userRepository.findByKeywordAndOrgCodeAndStatus(normalizedKeyword, null, status, pageable);
            } else {
                users = userRepository.findByKeyword(normalizedKeyword, pageable);
            }
        } else if (status != null) {
            users = userRepository.findByStatus(status, pageable);
        } else {
            users = userRepository.findAllNotDeleted(pageable);
        }
        
        if (users != null && !users.getContent().isEmpty()) {
            fillOrganizationNames(users.getContent());
        }
        
        return users;
    }
    
    @Override
    @Transactional(readOnly = true)
    public void fillOrganizationNames(List<User> users) {
        if (users == null || users.isEmpty() || organizationRepository == null) {
            return;
        }
        
        // 收集所有需要查询的 orgCode
        java.util.Set<String> orgCodes = new java.util.HashSet<>();
        for (User user : users) {
            if (user.getOrgCode() != null && !user.getOrgCode().trim().isEmpty()) {
                orgCodes.add(user.getOrgCode());
            }
            if (user.getOrgCode1() != null && !user.getOrgCode1().trim().isEmpty()) {
                orgCodes.add(user.getOrgCode1());
            }
            if (user.getOrgCode2() != null && !user.getOrgCode2().trim().isEmpty()) {
                orgCodes.add(user.getOrgCode2());
            }
        }
        
        // 批量查询组织机构
        java.util.Map<String, String> orgCodeToNameMap = new java.util.HashMap<>();
        for (String code : orgCodes) {
            organizationRepository.findByOrgCode(code).ifPresent(org -> {
                orgCodeToNameMap.put(code, org.getName());
            });
        }
        
        // 填充用户的部门名称
        for (User user : users) {
            if (user.getOrgCode() != null && orgCodeToNameMap.containsKey(user.getOrgCode())) {
                user.setOrgName(orgCodeToNameMap.get(user.getOrgCode()));
            }
            if (user.getOrgCode1() != null && orgCodeToNameMap.containsKey(user.getOrgCode1())) {
                user.setOrgName1(orgCodeToNameMap.get(user.getOrgCode1()));
            }
            if (user.getOrgCode2() != null && orgCodeToNameMap.containsKey(user.getOrgCode2())) {
                user.setOrgName2(orgCodeToNameMap.get(user.getOrgCode2()));
            }
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return userRepository.existsByUsername(username);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsByUsernameAndIdNot(String username, String id) {
        try {
            UUID uuid = UUID.fromString(id);
            return userRepository.existsByUsernameAndIdNot(username, uuid);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userRepository.existsByEmail(email);
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmailAndIdNot(String email, String id) {
        try {
            UUID uuid = UUID.fromString(id);
            return userRepository.existsByEmailAndIdNot(email, uuid);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
    
    
    @Override
    @Transactional(readOnly = true)
    public long countByStatus(Integer status) {
        return userRepository.countByStatus(status);
    }
    
    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public void updatePassword(String userId, String newPassword) {
        User user = findById(UUID.fromString(userId));
        if (user != null) {
            user.setPassword(passwordEncoder.encode(newPassword));
            save(user);
        }
    }
    
    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public void updateStatus(String userId, Integer status) {
        User user = findById(UUID.fromString(userId));
        if (user != null) {
            user.setStatus(status);
            save(user);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }
        
        // 组装角色权限：ROLE_前缀
        // 优先使用 code 字段（系统内部标识），如果没有 code 则使用 name
        // 注意：如果用户没有角色，则不赋予任何权限（包括ROLE_USER）
        // 这样可以确保用户必须明确分配角色才能访问系统
        java.util.List<SimpleGrantedAuthority> authorities =
            (user.getRoles() == null || user.getRoles().isEmpty())
                ? java.util.Collections.emptyList()
                : user.getRoles().stream()
                    .map(r -> {
                        // 优先使用 code，如果没有 code 则使用 name（兼容旧数据）
                        String roleCode = (r.getCode() != null && !r.getCode().isEmpty())
                            ? r.getCode()
                            : r.getName();
                        return new SimpleGrantedAuthority("ROLE_" + roleCode);
                    })
                    .collect(Collectors.toList());

        return org.springframework.security.core.userdetails.User.builder()
            .username(user.getUsername())
            .password(user.getPassword())
                .authorities(authorities)
            .accountExpired(false)
            .accountLocked(false)
            .credentialsExpired(false)
                .disabled(user.isDisabled())
            .build();
    }

    @Override
    @Transactional(propagation = Propagation.REQUIRED)
    public String updatePassword(User user, String newPassword, boolean skipHistoryCheck) {
        if (user == null) {
            return "用户不存在";
        }
        
        if (newPassword == null || newPassword.isEmpty()) {
            return "新密码不能为空";
        }
        
        // 1. 验证密码规则
        // 注意：如果密码是SHA-256格式（64位十六进制），说明是前端加密后的密码
        // 此时无法验证原始密码规则，需要在前端验证，后端只做基本检查
        if (passwordValidator != null) {
            // 检查是否是SHA-256格式（64位十六进制字符串）
            boolean isSha256Hash = newPassword != null && newPassword.matches("^[a-f0-9]{64}$");
            
            if (!isSha256Hash) {
                // 如果不是SHA-256格式，说明是明文密码，可以验证规则
                String validationError = passwordValidator.validate(newPassword);
                if (validationError != null) {
                    return validationError;
                }
            }
            // 如果是SHA-256格式，说明前端已经加密，规则验证应该在前端完成
            // 这里只做基本检查：SHA-256格式应该是64位
            if (isSha256Hash && newPassword.length() != 64) {
                return "密码格式错误";
            }
        }
        
        // 2. 检查密码历史（最近N次不能重复使用）
        // 注意：只有已存在的用户才需要检查历史（新建用户时user.getId()为null）
        if (!skipHistoryCheck && passwordHistoryService != null && user.getId() != null) {
            if (passwordHistoryService.isPasswordInHistory(user, newPassword)) {
                int historyCount = passwordHistoryService.getHistoryCount();
                return "不能使用最近" + historyCount + "次修改过的密码";
            }
        }
        
        // 3. 更新密码
        try {
            // 保存当前密码到历史记录（在更新前，只有已存在的用户才需要）
            if (passwordHistoryService != null && user.getId() != null && user.getPassword() != null) {
                passwordHistoryService.savePasswordHistory(user, user.getPassword());
            }
            
            // 加密新密码
            // 注意：newPassword 可能是前端 SHA-256 加密后的密码
            // EnhancedPasswordEncoder 会自动处理 SHA-256 + BCrypt 的双重加密
            String encodedPassword = passwordEncoder.encode(newPassword);
            user.setPassword(encodedPassword);
            user.setPasswordChangedAt(java.time.LocalDateTime.now());
            
            // 注意：不在这里保存用户，由调用者负责保存
            // 这样可以确保在保存用户时，其他字段也能一起保存
            
            logger.info("密码更新成功 - 用户: {}", user.getUsername());
            return null; // 成功
            
        } catch (Exception e) {
            logger.error("更新密码失败 - 用户: {}", user.getUsername(), e);
            return "密码更新失败，请稍后重试";
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public boolean checkPassword(User user, String rawPassword) {
        //logger.debug("验证用户密码，用户：{}", user.getUsername());
        return passwordEncoder.matches(rawPassword, user.getPassword());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<User> findAllById(java.util.Set<UUID> ids) {
        if (ids == null || ids.isEmpty()) {
            return java.util.Collections.emptyList();
        }
        // 只返回未删除的用户
        return userRepository.findAllByIdAndStatusNotDeleted(ids);
    }
    
    /**
     * 为单个用户填充组织机构名称
     *
     * @param user 用户
     */
    private void fillOrganizationNamesForUser(User user) {
        if (user == null || organizationRepository == null) {
            return;
        }
        fillOrganizationNames(java.util.Collections.singletonList(user));
    }
    
    /**
     * 内部方法：根据用户名查找用户（避免与接口方法冲突）
     */
    private User findByUsernameInternal(String username) {
        Optional<User> userOpt = userRepository.findByUsername(username);
        userOpt.ifPresent(this::fillOrganizationNamesForUser);
        return userOpt.orElse(null);
    }
}
