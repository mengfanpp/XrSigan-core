package com.appsbj.starter.system.service.impl;

import com.appsbj.starter.base.entity.BaseObj;
import com.appsbj.starter.base.service.impl.BaseServiceImpl;
import com.appsbj.starter.system.config.SystemConfigKeys;
import com.appsbj.starter.system.entity.SystemConfig;
import com.appsbj.starter.system.repository.SystemConfigRepository;
import com.appsbj.starter.system.service.SystemConfigService;
import com.appsbj.starter.util.redis.RedisUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * 系统配置Service实现类
 *
 * @author XrSigan
 * @version 1.0.0
 */
@Service
@Transactional(propagation = Propagation.REQUIRED)
public class SystemConfigServiceImpl extends BaseServiceImpl<SystemConfig, UUID, SystemConfigRepository> implements SystemConfigService {

    private static final String CACHE_MISSING_MARKER = "__MISSING__";
    private static final char CACHE_DELIMITER = '\u0001';

    private final SystemConfigRepository repository;

    public SystemConfigServiceImpl(SystemConfigRepository repository) {
        super(repository);
        this.repository = repository;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SystemConfig> findByConfigKey(String key) {
        if (!StringUtils.hasText(key)) {
            return Optional.empty();
        }
        return resolveSnapshot(key).map(snapshot -> snapshot.toConfig(key));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<SystemConfig> findEntityByConfigKey(String key) {
        if (!StringUtils.hasText(key)) {
            return Optional.empty();
        }
        return repository.findByConfigKey(key);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByConfigKey(String key) {
        return repository.existsByConfigKey(key);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SystemConfig> findActive() {
        return repository.findByStatusNot(BaseObj.DELETED);
    }

    @Override
    @Transactional(readOnly = true)
    public String getConfigValue(String key, String defaultValue) {
        if (!StringUtils.hasText(key)) {
            return defaultValue;
        }
        return resolveSnapshot(key)
                .map(ConfigSnapshot::value)
                .filter(StringUtils::hasText)
                .orElse(defaultValue);
    }

    @Override
    public void evictConfigCache(String key) {
        if (!StringUtils.hasText(key)) {
            return;
        }
        if (RedisUtil.isEnabled()) {
            try {
                RedisUtil.deleteKey(redisCacheKey(key));
            } catch (Exception e) {
                logger.warn("清除 Redis 系统配置缓存失败，key={}", key, e);
            }
        }
    }

    @Override
    public SystemConfig save(SystemConfig entity) {
        SystemConfig saved = super.save(entity);
        if (saved.getConfigKey() != null) {
            evictConfigCache(saved.getConfigKey());
        }
        return saved;
    }

    @Override
    public void deleteById(UUID id) {
        SystemConfig existing = findById(id);
        if (existing != null && existing.getConfigKey() != null) {
            evictConfigCache(existing.getConfigKey());
        }
        super.deleteById(id);
    }

    private Optional<ConfigSnapshot> resolveSnapshot(String key) {
        if (RedisUtil.isEnabled()) {
            try {
                String redisRaw = RedisUtil.getString(redisCacheKey(key));
                if (redisRaw != null) {
                    return decodeSnapshot(redisRaw);
                }
            } catch (Exception e) {
                logger.warn("读取 Redis 系统配置缓存失败，key={}", key, e);
            }
        }

        Optional<ConfigSnapshot> snapshot = repository.findByConfigKey(key)
                .map(ConfigSnapshot::from);
        if (RedisUtil.isEnabled()) {
            try {
                RedisUtil.setValue(
                        redisCacheKey(key),
                        encodeSnapshot(snapshot),
                        SystemConfigKeys.REDIS_CACHE_TTL_SECONDS);
            } catch (Exception e) {
                logger.warn("写入 Redis 系统配置缓存失败，key={}", key, e);
            }
        }
        return snapshot;
    }

    private static String encodeSnapshot(Optional<ConfigSnapshot> snapshot) {
        if (snapshot.isEmpty()) {
            return CACHE_MISSING_MARKER;
        }
        ConfigSnapshot item = snapshot.get();
        SystemConfig.ValueType type = item.valueType() != null ? item.valueType() : SystemConfig.ValueType.TEXT;
        String value = item.value() != null ? item.value() : "";
        return type.name() + CACHE_DELIMITER + value;
    }

    private static Optional<ConfigSnapshot> decodeSnapshot(String raw) {
        if (CACHE_MISSING_MARKER.equals(raw)) {
            return Optional.empty();
        }
        int delimiterIndex = raw.indexOf(CACHE_DELIMITER);
        if (delimiterIndex < 0) {
            return Optional.empty();
        }
        try {
            SystemConfig.ValueType type = SystemConfig.ValueType.valueOf(raw.substring(0, delimiterIndex));
            String value = raw.substring(delimiterIndex + 1);
            return Optional.of(new ConfigSnapshot(value, type));
        } catch (IllegalArgumentException ex) {
            return Optional.empty();
        }
    }

    private static String redisCacheKey(String key) {
        return SystemConfigKeys.REDIS_CACHE_PREFIX + key;
    }

    private record ConfigSnapshot(String value, SystemConfig.ValueType valueType) {
        static ConfigSnapshot from(SystemConfig config) {
            return new ConfigSnapshot(config.getConfigValue(), config.getValueType());
        }

        SystemConfig toConfig(String key) {
            SystemConfig config = new SystemConfig();
            config.setConfigKey(key);
            config.setConfigValue(value);
            config.setValueType(valueType != null ? valueType : SystemConfig.ValueType.TEXT);
            return config;
        }
    }
}
