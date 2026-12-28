package com.appsbj.starter.util.http;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;

/**
 * HTTP工具类
 * 提供HTTP请求相关的工具方法
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public class HttpUtil {
    
    /**
     * 获取客户端真实IP地址
     * 支持多种代理场景，按照优先级顺序检查以下HTTP头：
     * 1. X-Forwarded-For（最常见的代理头）
     * 2. Proxy-Client-IP（Apache代理）
     * 3. WL-Proxy-Client-IP（WebLogic代理）
     * 4. HTTP_CLIENT_IP（自定义代理头）
     * 5. HTTP_X_FORWARDED_FOR（另一个自定义代理头）
     * 6. request.getRemoteAddr()（直接连接IP）
     * 
     * 如果存在多个IP（用逗号分隔），取第一个IP
     * 
     * @param request HTTP请求对象
     * @return 客户端IP地址，如果无法获取则返回 null
     */
    public static String getClientIpAddress(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        
        String ip = request.getHeader("X-Forwarded-For");
        if (!isValidIp(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (!isValidIp(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (!isValidIp(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (!isValidIp(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (!isValidIp(ip)) {
            ip = request.getRemoteAddr();
        }
        
        // 处理多IP的情况，取第一个IP
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        
        return ip;
    }
    
    /**
     * 判断IP地址是否有效
     * 
     * @param ip IP地址字符串
     * @return 是否有效（不为空且不是"unknown"）
     */
    private static boolean isValidIp(String ip) {
        return StringUtils.hasText(ip) && !"unknown".equalsIgnoreCase(ip);
    }
}
