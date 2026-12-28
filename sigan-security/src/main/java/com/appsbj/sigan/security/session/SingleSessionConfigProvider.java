package com.appsbj.sigan.security.session;

/**
 * 单设备登录配置提供者（由应用层桥接 system_configs）
 *
 * @author XrSigan
 * @version 2.0.0
 */
public interface SingleSessionConfigProvider {

    /**
     * 是否启用单设备登录限制
     */
    boolean isSingleSessionEnabled();
}
