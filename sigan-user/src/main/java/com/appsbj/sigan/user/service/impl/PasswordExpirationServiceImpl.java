package com.appsbj.sigan.user.service.impl;

import com.appsbj.sigan.user.api.PasswordExpirationChecker;
import com.appsbj.sigan.user.entity.User;
import com.appsbj.sigan.user.repository.UserRepository;
import com.appsbj.sigan.user.service.PasswordExpirationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.appsbj.sigan.security.password.EnhancedPasswordEncoder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;

/**
 * 密码过期检查服务实现类
 * 用于检查用户密码是否过期，以及获取密码过期时间配置
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Service
public class PasswordExpirationServiceImpl implements PasswordExpirationService, PasswordExpirationChecker {
    
    private static final Logger logger = LoggerFactory.getLogger(PasswordExpirationServiceImpl.class);
    
    private static final String CONFIG_KEY_EXPIRATION_DAYS = "password.expiration.days";
    private static final String DEFAULT_DEMO_PASSWORD = "aaaaaa";
    
    @Autowired(required = false)
    private com.appsbj.sigan.system.service.SystemConfigService systemConfigService;

    @Autowired
    private UserRepository userRepository;

    /** 不用注入 PasswordEncoder，避免和 SecurityConfig 形成循环依赖。 */
    private PasswordEncoder passwordEncoder = new EnhancedPasswordEncoder();

    @Override
    @Transactional(readOnly = true)
    public boolean isPasswordExpired(String username) {
        if (username == null || username.isBlank()) {
            return false;
        }
        return userRepository.findByUsername(username)
                .map(this::isPasswordExpired)
                .orElse(false);
    }
    
    /**
     * 检查用户密码是否过期
     * 
     * @param user 用户
     * @return true表示密码已过期，false表示未过期
     */
    @Override
    public boolean isPasswordExpired(User user) {
        if (user == null || user.getPasswordChangedAt() == null) {
            // 如果没有密码修改时间，认为密码已过期（需要首次设置）
            return true;
        }

        if (passwordEncoder != null && user.getPassword() != null
                && passwordEncoder.matches(DEFAULT_DEMO_PASSWORD, user.getPassword())) {
            return true;
        }
        
        Integer expirationDays = getPasswordExpirationDays();
        if (expirationDays == null || expirationDays <= 0) {
            // 如果未配置过期时间或设置为0，表示密码永不过期
            return false;
        }
        
        LocalDateTime expirationDate = user.getPasswordChangedAt().plusDays(expirationDays);
        boolean expired = LocalDateTime.now().isAfter(expirationDate);
        
        if (expired) {
            logger.debug("密码已过期 - 用户: {}, 最后修改时间: {}, 过期天数: {}", 
                        user.getUsername(), user.getPasswordChangedAt(), expirationDays);
        }
        
        return expired;
    }
    
    /**
     * 获取密码过期剩余天数
     * 
     * @param user 用户
     * @return 剩余天数，如果已过期返回负数，如果未配置过期时间返回null
     */
    @Override
    public Long getPasswordExpirationRemainingDays(User user) {
        if (user == null || user.getPasswordChangedAt() == null) {
            return null;
        }
        
        Integer expirationDays = getPasswordExpirationDays();
        if (expirationDays == null || expirationDays <= 0) {
            return null;
        }
        
        LocalDateTime expirationDate = user.getPasswordChangedAt().plusDays(expirationDays);
        return ChronoUnit.DAYS.between(LocalDateTime.now(), expirationDate);
    }
    
    /**
     * 获取密码过期时间配置（天数）
     * 
     * @return 过期天数，如果未配置返回null
     */
    @Override
    public Integer getPasswordExpirationDays() {
        if (systemConfigService == null) {
            return null;
        }
        try {
            Optional<com.appsbj.sigan.system.entity.SystemConfig> configOpt = 
                systemConfigService.findByConfigKey(CONFIG_KEY_EXPIRATION_DAYS);
            if (configOpt.isPresent() && configOpt.get().getConfigValue() != null) {
                com.appsbj.sigan.system.entity.SystemConfig config = configOpt.get();
                if (config.getValueType() == com.appsbj.sigan.system.entity.SystemConfig.ValueType.NUMBER) {
                    try {
                        return Integer.parseInt(config.getConfigValue());
                    } catch (NumberFormatException e) {
                        logger.warn("密码过期天数配置格式错误: {}", config.getConfigValue());
                    }
                }
            }
        } catch (Exception e) {
            logger.error("读取密码过期天数配置失败", e);
        }
        return null; // 未配置表示永不过期
    }
}
