package com.appsbj.starter.base.exception;

import com.appsbj.starter.base.util.MessageUtil;

/**
 * 实体不存在异常
 * 当查询的实体不存在时抛出此异常
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public class EntityNotFoundException extends RuntimeException {
    
    public EntityNotFoundException(String message) {
        super(message);
    }
    
    public EntityNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
    
    /**
     * 使用占位符格式化异常消息
     * 支持 {} 占位符，会自动转换为 {0}, {1}, {2} 等格式
     * 
     * @param template 消息模板，支持 {} 占位符
     * @param args 占位符参数
     * @return EntityNotFoundException 实例
     * 
     * @example
     * throw EntityNotFoundException.format("用户不存在，ID: {}", id);
     * throw EntityNotFoundException.format("角色不存在，ID: {}", roleId);
     * throw EntityNotFoundException.format("用户 {} 不存在，ID: {}", username, id);
     */
    public static EntityNotFoundException format(String template, Object... args) {
        return new EntityNotFoundException(MessageUtil.format(template, args));
    }
}
