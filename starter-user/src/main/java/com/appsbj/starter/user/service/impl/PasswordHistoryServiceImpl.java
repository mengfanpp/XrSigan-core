package com.appsbj.starter.user.service.impl;

import com.appsbj.starter.user.entity.PasswordHistory;
import com.appsbj.starter.user.entity.User;
import com.appsbj.starter.user.repository.PasswordHistoryRepository;
import com.appsbj.starter.user.service.PasswordHistoryService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * 密码历史记录服务实现类
 * 用于记录和管理用户密码修改历史，防止使用最近N次修改过的密码
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Service
public class PasswordHistoryServiceImpl implements PasswordHistoryService {
    
    private static final Logger logger = LoggerFactory.getLogger(PasswordHistoryServiceImpl.class);
    
    @Autowired
    private PasswordHistoryRepository passwordHistoryRepository;
    
    @Autowired
    @org.springframework.context.annotation.Lazy
    private PasswordEncoder passwordEncoder;
    
    @Autowired(required = false)
    private com.appsbj.starter.system.service.SystemConfigService systemConfigService;
    
    /**
     * 检查密码历史记录的数量（最近N次不能重复使用）
     * 从系统配置中读取，默认3次
     */
    @Override
    public int getHistoryCount() {
        if (systemConfigService == null) {
            return 3; // 默认3次
        }
        try {
            java.util.Optional<com.appsbj.starter.system.entity.SystemConfig> configOpt = 
                systemConfigService.findByConfigKey("password.history.count");
            if (configOpt.isPresent() && configOpt.get().getConfigValue() != null) {
                com.appsbj.starter.system.entity.SystemConfig config = configOpt.get();
                if (config.getValueType() == com.appsbj.starter.system.entity.SystemConfig.ValueType.NUMBER) {
                    try {
                        return Integer.parseInt(config.getConfigValue());
                    } catch (NumberFormatException e) {
                        logger.warn("密码历史记录数量配置格式错误: {}", config.getConfigValue());
                    }
                }
            }
        } catch (Exception e) {
            logger.error("读取密码历史记录数量配置失败", e);
        }
        return 3; // 默认3次
    }
    
    /**
     * 保存密码历史记录
     * 只保留系统配置的最近N次密码历史记录，超过N次的旧记录会被删除
     * 
     * @param user 用户
     * @param passwordHash 密码哈希值（BCrypt加密后的密码）
     */
    @Override
    @Transactional
    public void savePasswordHistory(User user, String passwordHash) {
        try {
            // 1. 保存新的密码历史记录
            PasswordHistory history = new PasswordHistory(user.getId(), passwordHash);
            passwordHistoryRepository.save(history);
            logger.debug("保存密码历史记录 - 用户: {}", user.getUsername());
            
            // 2. 获取系统配置的保留数量
            int historyCount = getHistoryCount();
            
            // 3. 查找超过保留数量的旧记录并删除（只保留最新的N条）
            List<PasswordHistory> histories = passwordHistoryRepository.findAllByUserId(user.getId());
            if (histories.size() > historyCount) {
                List<UUID> oldRecordIds = histories.subList(historyCount, histories.size()).stream()
                        .map(PasswordHistory::getId)
                        .toList();
                passwordHistoryRepository.deleteAllById(oldRecordIds);
                logger.debug("删除旧密码历史记录 - 用户: {}, 删除数量: {}", user.getUsername(), oldRecordIds.size());
            }
        } catch (Exception e) {
            logger.error("保存密码历史记录失败 - 用户: {}", user.getUsername(), e);
        }
    }
    
    /**
     * 检查密码是否在历史记录中（最近N次）
     * 
     * @param user 用户
     * @param newPassword 新密码（原始密码，未加密）
     * @return true表示密码在历史记录中，false表示不在
     */
    @Override
    public boolean isPasswordInHistory(User user, String newPassword) {
        try {
            int historyCount = getHistoryCount();
            // 获取最近N次密码历史记录
            Pageable pageable = PageRequest.of(0, historyCount);
            List<PasswordHistory> histories = passwordHistoryRepository.findRecentByUserId(user.getId(), pageable);
            
            // 检查新密码是否与历史记录中的任何密码匹配
            for (PasswordHistory history : histories) {
                if (passwordEncoder.matches(newPassword, history.getPasswordHash())) {
                    logger.debug("密码在历史记录中 - 用户: {}", user.getUsername());
                    return true;
                }
            }
            
            return false;
        } catch (Exception e) {
            logger.error("检查密码历史记录失败 - 用户: {}", user.getUsername(), e);
            // 如果检查失败，为了安全起见，返回true（不允许使用）
            return true;
        }
    }
    
}
