package com.appsbj.sigan.security.security;

/**
 * 登录限流配置提供者（由应用层从 system_configs 注入）
 *
 * @author XrSigan
 * @version 2.0.0
 */
public interface LoginProtectionConfigProvider {

    /**
     * 总开关
     */
    boolean isProtectionEnabled();

    /**
     * 详细限流参数
     */
    LoginProtectionSettings getSettings();
}
