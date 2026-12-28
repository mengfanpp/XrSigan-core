package com.appsbj.starter.base.util;

import java.text.MessageFormat;

/**
 * 消息格式化工具类
 * 提供消息格式化等工具方法
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public class MessageUtil {
    
    /**
     * 格式化消息，将 {} 占位符转换为 MessageFormat 需要的格式
     * 支持 {} 占位符，会自动转换为 {0}, {1}, {2} 等格式
     * 
     * @param template 消息模板，支持 {} 占位符
     * @param args 占位符参数
     * @return 格式化后的消息
     * 
     * @example
     * MessageUtil.format("用户不存在，ID: {}", id);
     * MessageUtil.format("用户 {} 不存在，ID: {}", username, id);
     */
    public static String format(String template, Object... args) {
        if (template == null) {
            return null;
        }
        if (args == null || args.length == 0) {
            return template;
        }
        
        // 将 {} 替换为 {0}, {1}, {2} 等
        int index = 0;
        int pos = 0;
        StringBuilder result = new StringBuilder();
        
        while (pos < template.length()) {
            int openBrace = template.indexOf("{}", pos);
            if (openBrace == -1) {
                result.append(template.substring(pos));
                break;
            }
            
            result.append(template.substring(pos, openBrace));
            result.append("{").append(index).append("}");
            index++;
            pos = openBrace + 2;
        }
        
        return MessageFormat.format(result.toString(), args);
    }
}
