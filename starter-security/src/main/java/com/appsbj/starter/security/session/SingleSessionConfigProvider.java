package com.appsbj.starter.security.session;

/**
 * 单设备登录配置提供者（由应用层桥接 system_configs）
 */
public interface SingleSessionConfigProvider {

    /**
     * 是否启用单设备登录限制
     */
    boolean isSingleSessionEnabled();
}
