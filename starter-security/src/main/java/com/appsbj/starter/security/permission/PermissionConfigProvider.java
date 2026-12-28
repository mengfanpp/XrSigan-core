package com.appsbj.starter.security.permission;

import java.util.List;
import java.util.Map;

/**
 * 权限配置提供者接口
 * 应用层需要实现此接口，提供应用特定的权限配置
 * 
 * @author XrSigan
 * @version 1.0.0
 */
public interface PermissionConfigProvider {
    
    /**
     * 获取管理后台基础路径
     * 
     * @return 基础路径，如 "/console"，如果不需要路径前缀则返回 null 或空字符串
     */
    String getAdminBasePath();
    
    /**
     * 获取URL路径到资源名称的映射（特殊映射，不遵循默认规则）
     * Key: URL路径前缀（去掉首斜杠）
     * Value: 资源名称
     * 
     * @return URL资源映射，如果不需要特殊映射则返回空 Map
     */
    Map<String, String> getUrlResourceMap();
    
    /**
     * 获取特殊URL路径到权限的映射（不遵循默认推断规则）
     * Key: URL路径模式（支持通配符 * 和 **）
     * Value: 权限数组 {resource, action}
     * 
     * @return 特殊URL权限映射，如果不需要特殊映射则返回空 Map
     */
    Map<String, String[]> getSpecialUrlPermissions();
    
    /**
     * 获取所有权限定义
     * 格式: {name, description, resource, action}
     * 
     * @return 权限定义列表
     */
    List<String[]> getPermissionDefinitions();
    
    /**
     * 获取资源显示名称映射
     * 键：资源代码（resource code）
     * 值：中文显示名称
     * 
     * @return 资源显示名称映射
     */
    Map<String, String> getResourceDisplayNames();
    
    /**
     * 检查URL是否需要权限验证
     * 
     * @param urlPath URL路径
     * @return 是否需要权限验证
     */
    boolean requiresPermission(String urlPath);
}
