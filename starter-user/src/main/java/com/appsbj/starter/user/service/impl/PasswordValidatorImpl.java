package com.appsbj.starter.user.service.impl;

import com.appsbj.starter.user.dto.PasswordRuleConfig;
import com.appsbj.starter.user.service.PasswordValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * 密码验证器实现类
 * 根据系统配置的密码规则验证密码
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Service
public class PasswordValidatorImpl implements PasswordValidator {
    
    private static final Logger logger = LoggerFactory.getLogger(PasswordValidatorImpl.class);
    
    private static final String CONFIG_KEY = "password.rule";
    
    @Autowired(required = false)
    private com.appsbj.starter.system.service.SystemConfigService systemConfigService;
    
    @Autowired(required = false)
    private tools.jackson.databind.json.JsonMapper objectMapper;
    
    /**
     * 验证密码是否符合规则
     * 
     * @param password 原始密码（未加密）
     * @return 验证结果，如果验证通过返回null，否则返回错误信息
     */
    @Override
    public String validate(String password) {
        if (password == null || password.isEmpty()) {
            return "密码不能为空";
        }
        
        PasswordRuleConfig rule = getPasswordRule();
        if (rule == null) {
            // 如果没有配置规则，使用默认规则（至少6位）
            if (password.length() < 6) {
                return "密码长度至少6位";
            }
            return null;
        }
        
        List<String> errors = new ArrayList<>();
        
        // 验证长度
        if (password.length() < rule.getMinLength()) {
            errors.add("密码长度至少" + rule.getMinLength() + "位");
        }
        if (password.length() > rule.getMaxLength()) {
            errors.add("密码长度不能超过" + rule.getMaxLength() + "位");
        }
        
        // 验证必须包含数字
        if (rule.getRequireDigit() && !Pattern.compile("\\d").matcher(password).find()) {
            errors.add("密码必须包含数字");
        }
        
        // 验证必须包含小写字母
        if (rule.getRequireLowercase() && !Pattern.compile("[a-z]").matcher(password).find()) {
            errors.add("密码必须包含小写字母");
        }
        
        // 验证必须包含大写字母
        if (rule.getRequireUppercase() && !Pattern.compile("[A-Z]").matcher(password).find()) {
            errors.add("密码必须包含大写字母");
        }
        
        // 验证必须包含特殊字符
        if (rule.getRequireSpecialChar() && !Pattern.compile("[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]").matcher(password).find()) {
            errors.add("密码必须包含特殊字符");
        }
        
        if (errors.isEmpty()) {
            return null;
        }
        
        // 如果有自定义的验证消息，使用它；否则使用生成的错误信息
        if (rule.getValidationMessage() != null && !rule.getValidationMessage().isEmpty()) {
            return rule.getValidationMessage() + "：" + String.join("，", errors);
        }
        
        return String.join("，", errors);
    }
    
    /**
     * 获取密码规则配置
     */
    @Override
    public PasswordRuleConfig getPasswordRule() {
        if (systemConfigService == null || objectMapper == null) {
            return null;
        }
        try {
            Optional<com.appsbj.starter.system.entity.SystemConfig> configOpt = 
                systemConfigService.findByConfigKey(CONFIG_KEY);
            if (configOpt.isPresent() && configOpt.get().getConfigValue() != null) {
                com.appsbj.starter.system.entity.SystemConfig config = configOpt.get();
                if (config.getValueType() == com.appsbj.starter.system.entity.SystemConfig.ValueType.JSON) {
                    return objectMapper.readValue(config.getConfigValue(), PasswordRuleConfig.class);
                }
            }
        } catch (Exception e) {
            logger.error("读取密码规则配置失败", e);
        }
        return null;
    }
    
    /**
     * 获取密码提示信息
     */
    @Override
    public String getPasswordHint() {
        PasswordRuleConfig rule = getPasswordRule();
        if (rule != null && rule.getHint() != null && !rule.getHint().isEmpty()) {
            return rule.getHint();
        }
        if (rule != null) {
            return rule.generateHint();
        }
        return "密码长度至少6位";
    }
}
