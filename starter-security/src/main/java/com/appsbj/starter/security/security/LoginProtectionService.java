package com.appsbj.starter.security.security;

import com.appsbj.starter.util.redis.RedisUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 登录防护服务：突发/持续限流、失败锁定（配置来自 Provider，计数优先 Redis）
 */
@Service
public class LoginProtectionService {

    private static final Logger logger = LoggerFactory.getLogger(LoginProtectionService.class);
    private static final String REDIS_PREFIX = "login:protect:";

    @Value("${app.security.login.enabled:true}")
    private boolean defaultProtectionEnabled;

    @Autowired(required = false)
    private LoginProtectionConfigProvider configProvider;

    private final ConcurrentMap<String, CounterState> memoryCounters = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Long> memoryBlocks = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, FailureRecord> userFailures = new ConcurrentHashMap<>();

    public boolean isProtectionEnabled() {
        if (configProvider != null) {
            try {
                return configProvider.isProtectionEnabled();
            } catch (Exception e) {
                logger.warn("读取登录限流开关失败，使用默认值: {}", defaultProtectionEnabled, e);
            }
        }
        return defaultProtectionEnabled;
    }

    public LoginProtectionSettings getSettings() {
        if (configProvider != null) {
            try {
                LoginProtectionSettings settings = configProvider.getSettings();
                if (settings != null) {
                    return settings;
                }
            } catch (Exception e) {
                logger.warn("读取登录限流配置失败，使用默认值", e);
            }
        }
        return LoginProtectionSettings.defaults();
    }

    public LoginProtectionResult checkRequest(LoginProtectionChannel channel, String ip, String username) {
        if (!isProtectionEnabled()) {
            return LoginProtectionResult.ALLOWED;
        }

        LoginProtectionSettings settings = getSettings();
        LoginProtectionSettings.ChannelSettings channelSettings = settings.channel(channel);
        if (!channelSettings.isEnabled()) {
            return LoginProtectionResult.ALLOWED;
        }

        if (isAccountLocked(channel, username)) {
            return LoginProtectionResult.ACCOUNT_LOCKED;
        }

        String dimensionKey = buildDimensionKey(channel, ip, username);
        if (isBlocked(dimensionKey, settings)) {
            return LoginProtectionResult.BLOCKED;
        }

        LoginProtectionSettings.RateLimitRule burst = channelSettings.getBurst();
        if (burst != null && burst.isEnabled()) {
            if (!allowRate(dimensionKey + ":burst", burst.getLimit(), burst.getWindowSeconds(), settings)) {
                return LoginProtectionResult.THROTTLED;
            }
        }

        LoginProtectionSettings.RateLimitRule sustained = channelSettings.getSustained();
        if (sustained != null && sustained.isEnabled()) {
            if (!allowRate(dimensionKey + ":sustained", sustained.getLimit(), sustained.getWindowSeconds(), settings)) {
                setBlock(dimensionKey, channelSettings.getBlockSeconds(), settings);
                return LoginProtectionResult.BLOCKED;
            }
        }

        return LoginProtectionResult.ALLOWED;
    }

    public boolean isAccountLocked(LoginProtectionChannel channel, String username) {
        if (username == null || username.isBlank()) {
            return false;
        }

        LoginProtectionSettings.ChannelSettings channelSettings = getSettings().channel(channel);
        FailureRecord record = userFailures.get(username);
        if (record == null) {
            return false;
        }

        long now = System.currentTimeMillis();
        if (record.lockedUntil > 0 && now < record.lockedUntil) {
            return true;
        }

        if (record.lockedUntil > 0 && now >= record.lockedUntil) {
            userFailures.remove(username, record);
        }
        return false;
    }

    public void recordLoginFailure(LoginProtectionChannel channel, String username) {
        if (username == null || username.isBlank()) {
            return;
        }

        LoginProtectionSettings.ChannelSettings channelSettings = getSettings().channel(channel);
        int maxFailedAttempts = Math.max(1, channelSettings.getMaxFailedAttempts());
        long lockDurationSeconds = Math.max(1, channelSettings.getLockDurationSeconds());

        long now = System.currentTimeMillis();
        userFailures.compute(username, (key, existing) -> {
            FailureRecord current = existing != null ? existing : new FailureRecord();
            if (current.lockedUntil > 0 && now < current.lockedUntil) {
                return current;
            }

            current.failedAttempts++;
            current.lockedUntil = 0;
            if (current.failedAttempts >= maxFailedAttempts) {
                current.lockedUntil = now + lockDurationSeconds * 1000L;
                logger.warn("账户 {} 在 {} 渠道连续 {} 次登录失败，锁定 {} 秒",
                        key, channel, maxFailedAttempts, lockDurationSeconds);
            }
            return current;
        });
    }

    public void clearLoginFailure(String username) {
        if (username == null || username.isBlank()) {
            return;
        }
        userFailures.remove(username);
    }

    private boolean allowRate(String key, int limit, int windowSeconds, LoginProtectionSettings settings) {
        if (limit <= 0 || windowSeconds <= 0) {
            return true;
        }

        if (useRedis(settings)) {
            try {
                String redisKey = REDIS_PREFIX + key;
                Long count = RedisUtil.increase(redisKey);
                if (count != null && count == 1L) {
                    RedisUtil.setExpire(redisKey, windowSeconds);
                }
                return count != null && count <= limit;
            } catch (Exception e) {
                logger.warn("Redis 登录限流计数失败，key={}", key, e);
                if (settings.isFailOpen()) {
                    return true;
                }
            }
        }

        return allowRateInMemory(key, limit, windowSeconds);
    }

    private boolean allowRateInMemory(String key, int limit, int windowSeconds) {
        long now = System.currentTimeMillis();
        long windowMillis = windowSeconds * 1000L;
        CounterState state = memoryCounters.compute(key, (k, existing) -> {
            CounterState current = existing != null ? existing : new CounterState();
            if (now - current.windowStart >= windowMillis) {
                current.windowStart = now;
                current.count = 0;
            }
            current.count++;
            return current;
        });
        return state.count <= limit;
    }

    private boolean isBlocked(String dimensionKey, LoginProtectionSettings settings) {
        String blockKey = dimensionKey + ":block";
        if (useRedis(settings)) {
            try {
                return RedisUtil.hasKey(REDIS_PREFIX + blockKey);
            } catch (Exception e) {
                logger.warn("Redis 登录冷却状态读取失败，key={}", blockKey, e);
                if (settings.isFailOpen()) {
                    return false;
                }
            }
        }

        Long blockedUntil = memoryBlocks.get(blockKey);
        if (blockedUntil == null) {
            return false;
        }
        if (System.currentTimeMillis() >= blockedUntil) {
            memoryBlocks.remove(blockKey, blockedUntil);
            return false;
        }
        return true;
    }

    private void setBlock(String dimensionKey, int blockSeconds, LoginProtectionSettings settings) {
        if (blockSeconds <= 0) {
            return;
        }

        String blockKey = dimensionKey + ":block";
        if (useRedis(settings)) {
            try {
                RedisUtil.setValue(REDIS_PREFIX + blockKey, "1", blockSeconds);
                return;
            } catch (Exception e) {
                logger.warn("Redis 登录冷却写入失败，key={}", blockKey, e);
                if (settings.isFailOpen()) {
                    return;
                }
            }
        }

        memoryBlocks.put(blockKey, System.currentTimeMillis() + blockSeconds * 1000L);
    }

    private static boolean useRedis(LoginProtectionSettings settings) {
        try {
            return RedisUtil.isEnabled();
        } catch (NoClassDefFoundError | Exception e) {
            return false;
        }
    }

    private static String buildDimensionKey(LoginProtectionChannel channel, String ip, String username) {
        String safeIp = ip == null || ip.isBlank() ? "unknown" : ip.trim();
        String safeUser = username == null || username.isBlank() ? "-" : username.trim().toLowerCase();
        return channel.name().toLowerCase() + ":ip:" + safeIp + ":user:" + safeUser;
    }

    private static final class CounterState {
        private long windowStart;
        private int count;
    }

    private static final class FailureRecord {
        private int failedAttempts;
        private long lockedUntil;
    }
}
