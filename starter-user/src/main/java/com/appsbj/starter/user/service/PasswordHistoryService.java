package com.appsbj.starter.user.service;

import com.appsbj.starter.user.entity.User;

/**
 * 密码历史记录服务接口
 * 用于记录和管理用户密码修改历史，防止使用最近N次修改过的密码
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public interface PasswordHistoryService {
    
    /**
     * 检查密码历史记录的数量（最近N次不能重复使用）
     * 从系统配置中读取，默认3次
     */
    int getHistoryCount();
    
    /**
     * 保存密码历史记录
     * 只保留系统配置的最近N次密码历史记录，超过N次的旧记录会被删除
     * 
     * @param user 用户
     * @param passwordHash 密码哈希值（BCrypt加密后的密码）
     */
    void savePasswordHistory(User user, String passwordHash);
    
    /**
     * 检查密码是否在历史记录中（最近N次）
     * 
     * @param user 用户
     * @param newPassword 新密码（原始密码，未加密）
     * @return true表示密码在历史记录中，false表示不在
     */
    boolean isPasswordInHistory(User user, String newPassword);
}
