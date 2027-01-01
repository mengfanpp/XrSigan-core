package com.appsbj.sigan.security.security;

import com.appsbj.sigan.util.redis.RedisUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 登录防护服务：突发/持续限流、失败锁定（配置来自 Provider，计数优先 Redis）
 *
 * @author XrSigan
 * @version 2.0.0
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

        FailureRecord record = readFailure(username);
        if (record == null) {
            return false;
        }

        long now = System.currentTimeMillis();
        if (record.lockedUntil > 0 && now < record.lockedUntil) {
            return true;
        }

        if (record.lockedUntil > 0 && now >= record.lockedUntil) {
            clearLoginFailure(username);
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
        FailureRecord current = readFailure(username);
        if (current == null) {
            current = new FailureRecord();
        }
        if (current.lockedUntil > 0 && now < current.lockedUntil) {
            writeFailure(username, current, lockDurationSeconds);
            return;
        }

        current.failedAttempts++;
        current.lockedUntil = 0;
        if (current.failedAttempts >= maxFailedAttempts) {
            current.lockedUntil = now + lockDurationSeconds * 1000L;
            logger.warn("账户 {} 在 {} 渠道连续 {} 次登录失败，锁定 {} 秒",
                    username, channel, maxFailedAttempts, lockDurationSeconds);
        }
        writeFailure(username, current, lockDurationSeconds);
    }

    public void clearLoginFailure(String username) {
        if (username == null || username.isBlank()) {
            return;
        }
        userFailures.remove(username);
        if (redisReady()) {
            try {
                RedisUtil.deleteKey(failureKey(username));
            } catch (Exception e) {
                logger.warn("清除 Redis 登录锁定失败，user={}", username, e);
            }
        }
    }

    private FailureRecord readFailure(String username) {
        if (redisReady()) {
            try {
                String raw = RedisUtil.getString(failureKey(username));
                FailureRecord parsed = parseFailure(raw);
                if (parsed != null) {
                    return parsed;
                }
            } catch (Exception e) {
                logger.warn("读取 Redis 登录锁定失败，user={}", username, e);
                if (!getSettings().isFailOpen()) {
                    FailureRecord locked = new FailureRecord();
                    locked.lockedUntil = System.currentTimeMillis() + 60_000L;
                    return locked;
                }
            }
        }
        return userFailures.get(username);
    }

    private void writeFailure(String username, FailureRecord record, long lockDurationSeconds) {
        userFailures.put(username, record);
        if (!redisReady()) {
            return;
        }
        try {
            int ttl = (int) Math.max(lockDurationSeconds, 60L);
            if (record.lockedUntil > 0) {
                long remain = Math.max(1L, (record.lockedUntil - System.currentTimeMillis() + 999L) / 1000L);
                ttl = (int) Math.max(ttl, remain);
            }
            RedisUtil.setValue(failureKey(username), record.failedAttempts + ":" + record.lockedUntil, ttl);
        } catch (Exception e) {
            logger.warn("写入 Redis 登录锁定失败，user={}", username, e);
        }
    }

    private static FailureRecord parseFailure(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String[] parts = raw.split(":", 2);
        if (parts.length != 2) {
            return null;
        }
        try {
            FailureRecord record = new FailureRecord();
            record.failedAttempts = Integer.parseInt(parts[0]);
            record.lockedUntil = Long.parseLong(parts[1]);
            return record;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static String failureKey(String username) {
        return REDIS_PREFIX + "fail:" + username.trim().toLowerCase();
    }

    private static boolean redisReady() {
        try {
            return RedisUtil.isPoolReady();
        } catch (NoClassDefFoundError | Exception e) {
            return false;
        }
    }

    private boolean allowRate(String key, int limit, int windowSeconds, LoginProtectionSettings settings) {
        if (limit <= 0 || windowSeconds <= 0) {
            return true;
        }

        if (useRedis(settings)) {
            try {
                String redisKey = REDIS_PREFIX + key;
                Long count = RedisUtil.increase(redisKey, windowSeconds);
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
            return RedisUtil.isPoolReady();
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
