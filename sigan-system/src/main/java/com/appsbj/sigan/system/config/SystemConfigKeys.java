package com.appsbj.sigan.system.config;

/**
 * 系统配置常用键名
 *
 * @author XrSigan
 * @version 2.0.0
 */
public final class SystemConfigKeys {

    public static final String SYSTEM_NAME = "system.name";
    public static final String SYSTEM_VERSION = "system.version";

    public static final String DEFAULT_SYSTEM_NAME = "XrSigan";
    public static final String DEFAULT_SYSTEM_VERSION = "2.0.0";

    public static final String REDIS_CACHE_PREFIX = "system:config:";

    /** Redis 缓存过期时间（秒），保存时会主动失效，此处作为兜底 TTL */
    public static final int REDIS_CACHE_TTL_SECONDS = 86400;

    private SystemConfigKeys() {
    }
}
