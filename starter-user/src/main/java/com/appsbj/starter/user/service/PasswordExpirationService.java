package com.appsbj.starter.user.service;

import com.appsbj.starter.user.entity.User;

import java.time.LocalDateTime;

/**
 * 密码过期检查服务接口
 * 用于检查用户密码是否过期，以及获取密码过期时间配置
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public interface PasswordExpirationService {
    
    /**
     * 检查用户密码是否过期
     * 
     * @param user 用户
     * @return true表示密码已过期，false表示未过期
     */
    boolean isPasswordExpired(User user);
    
    /**
     * 获取密码过期剩余天数
     * 
     * @param user 用户
     * @return 剩余天数，如果已过期返回负数，如果未配置过期时间返回null
     */
    Long getPasswordExpirationRemainingDays(User user);
    
    /**
     * 获取密码过期时间配置（天数）
     * 
     * @return 过期天数，如果未配置返回null
     */
    Integer getPasswordExpirationDays();
}
