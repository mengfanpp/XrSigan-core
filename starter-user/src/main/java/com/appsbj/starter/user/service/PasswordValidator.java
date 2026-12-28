package com.appsbj.starter.user.service;

/**
 * 密码验证器接口
 * 根据系统配置的密码规则验证密码
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public interface PasswordValidator {
    
    /**
     * 验证密码是否符合规则
     * 
     * @param password 原始密码（未加密）
     * @return 验证结果，如果验证通过返回null，否则返回错误信息
     */
    String validate(String password);
    
    /**
     * 获取密码规则配置
     */
    com.appsbj.starter.user.dto.PasswordRuleConfig getPasswordRule();
    
    /**
     * 获取密码提示信息
     */
    String getPasswordHint();
}
