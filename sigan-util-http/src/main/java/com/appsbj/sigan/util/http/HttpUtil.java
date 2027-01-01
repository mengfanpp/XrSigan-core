package com.appsbj.sigan.util.http;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.util.StringUtils;

/**
 * HTTP工具类
 * 提供HTTP请求相关的工具方法
 *
 * @author XrSigan
 * @version 2.0.0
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
     * 仅当直连地址是回环或内网（请求经过本机反向代理）时才采信转发头。
     * 多个 IP 时取最后一个，因为反向代理会把真实客户端追加在末尾，前面的值可以由调用方伪造。
     * 
     * @param request HTTP请求对象
     * @return 客户端IP地址，如果无法获取则返回 null
     */
    public static String getClientIpAddress(HttpServletRequest request) {
        if (request == null) {
            return null;
        }
        
        String remote = request.getRemoteAddr();
        if (!isTrustedProxy(remote)) {
            return remote;
        }

        String ip = lastForwardedAddress(request.getHeader("X-Forwarded-For"));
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
            ip = lastForwardedAddress(request.getHeader("HTTP_X_FORWARDED_FOR"));
        }
        if (!isValidIp(ip)) {
            ip = remote;
        }
        return ip;
    }

    private static String lastForwardedAddress(String header) {
        if (!isValidIp(header)) {
            return header;
        }
        String[] parts = header.split(",");
        for (int i = parts.length - 1; i >= 0; i--) {
            String candidate = parts[i].trim();
            if (isValidIp(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private static boolean isTrustedProxy(String remoteAddr) {
        if (!StringUtils.hasText(remoteAddr)) {
            return false;
        }
        try {
            java.net.InetAddress address = java.net.InetAddress.getByName(remoteAddr);
            return address.isLoopbackAddress()
                    || address.isSiteLocalAddress()
                    || address.isLinkLocalAddress();
        } catch (Exception e) {
            return false;
        }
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
