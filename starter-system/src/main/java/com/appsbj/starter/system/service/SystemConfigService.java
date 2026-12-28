package com.appsbj.starter.system.service;

import com.appsbj.starter.base.service.BaseService;
import com.appsbj.starter.system.entity.SystemConfig;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 系统配置服务接口
 *
 * @author XrSigan
 * @version 1.0.0
 */
public interface SystemConfigService extends BaseService<SystemConfig, UUID> {
    /** 按 key 读取配置，走 Redis 缓存，未命中时查库并回填。 */
    Optional<SystemConfig> findByConfigKey(String key);

    /**
     * 按 key 从数据库加载完整实体（含 id），供更新场景使用。
     * 不走 Redis 负缓存，避免误判为新建。
     */
    Optional<SystemConfig> findEntityByConfigKey(String key);
    boolean existsByConfigKey(String key);
    List<SystemConfig> findActive();

    /**
     * 读取配置值，优先 Redis 缓存，未命中时查库并回填。
     */
    String getConfigValue(String key, String defaultValue);

    /**
     * 清除指定配置键的缓存（保存/删除后调用）。
     */
    void evictConfigCache(String key);
}
