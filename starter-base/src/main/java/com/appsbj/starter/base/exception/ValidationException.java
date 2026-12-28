package com.appsbj.starter.base.exception;

import com.appsbj.starter.base.util.MessageUtil;

/**
 * 验证异常
 * 当数据验证失败时抛出此异常
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public class ValidationException extends RuntimeException {
    
    public ValidationException(String message) {
        super(message);
    }
    
    public ValidationException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * 使用占位符格式化异常消息
     * 支持 {} 占位符，会自动转换为 {0}, {1}, {2} 等格式
     * 
     * @param template 消息模板，支持 {} 占位符
     * @param args 占位符参数
     * @return ValidationException 实例
     * 
     * @example
     * throw ValidationException.format("用户ID格式错误: {}", id);
     * throw ValidationException.format("无效的角色ID: {}", roleId);
     * throw ValidationException.format("用户 {} 的ID {} 格式错误", username, id);
     */
    public static ValidationException format(String template, Object... args) {
        return new ValidationException(MessageUtil.format(template, args));
    }
}
