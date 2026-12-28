package com.appsbj.sigan.security.session;

import com.appsbj.sigan.util.redis.RedisUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 单设备登录会话管理：按渠道（Web / API）各自保留一个有效会话凭证，渠道之间互不影响。
 * 计数优先 Redis，不可用时回退内存（单节点有效）。
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Service
public class SingleSessionService {

    private static final Logger logger = LoggerFactory.getLogger(SingleSessionService.class);

    /** JWT claim 与会话属性名 */
    public static final String SESSION_CLAIM = "sid";
    /** HttpSession 中存储 sid 的属性名 */
    public static final String SESSION_ATTR = "sigan.auth.sid";
    /** 请求属性：被其他设备挤下线 */
    public static final String KICKED_OUT_ATTRIBUTE = "sigan.auth.kickedOut";
    /** API 错误码 */
    public static final String KICKED_OUT_ERROR_CODE = "SessionKicked";

    private static final String REDIS_PREFIX = "login:session:";

    @Value("${app.security.single-session.enabled:false}")
    private boolean defaultEnabled;

    @Value("${jwt.refresh-expiration:604800000}")
    private Long refreshExpirationMs;

    @Autowired(required = false)
    private SingleSessionConfigProvider configProvider;

    private final ConcurrentMap<String, String> memorySessions = new ConcurrentHashMap<>();

    public boolean isEnabled() {
        if (configProvider != null) {
            try {
                return configProvider.isSingleSessionEnabled();
            } catch (Exception e) {
                logger.warn("读取单设备登录开关失败，使用默认值: {}", defaultEnabled, e);
            }
        }
        return defaultEnabled;
    }

    /**
     * 注册新登录会话，返回 sid；关闭功能时返回 null。
     */
    public String registerSession(String subject, SingleSessionChannel channel) {
        if (!isEnabled() || subject == null || subject.isBlank() || channel == null) {
            return null;
        }
        String sid = UUID.randomUUID().toString();
        storeActiveSession(subject, channel, sid);
        purgeLegacySessionKey(subject);
        logger.debug("注册单设备会话 subject={}, channel={}, sid={}", subject, channel, sid);
        return sid;
    }

    /**
     * 指定渠道是否已有活跃 sid（Redis 或内存）。
     */
    public boolean hasActiveSession(String subject, SingleSessionChannel channel) {
        if (subject == null || subject.isBlank() || channel == null) {
            return false;
        }
        String active = loadActiveSession(subject, channel);
        return active != null && !active.isBlank();
    }

    /**
     * 校验 sid 是否为当前有效会话。
     */
    public boolean validateSession(String subject, String sid, SingleSessionChannel channel) {
        if (!isEnabled()) {
            return true;
        }
        if (subject == null || subject.isBlank() || channel == null) {
            return false;
        }
        if (sid == null || sid.isBlank()) {
            return false;
        }
        String active = loadActiveSession(subject, channel);
        return sid.equals(active);
    }

    /**
     * 清除指定渠道的活跃会话（登出时调用）。
     */
    public void clearSession(String subject, SingleSessionChannel channel) {
        if (subject == null || subject.isBlank() || channel == null) {
            return;
        }
        String memoryKey = memoryKey(subject, channel);
        memorySessions.remove(memoryKey);
        if (useRedis()) {
            try {
                RedisUtil.deleteKey(redisKey(subject, channel));
            } catch (Exception e) {
                logger.warn("清除 Redis 单设备会话失败 subject={}, channel={}", subject, channel, e);
            }
        }
    }

    private void storeActiveSession(String subject, SingleSessionChannel channel, String sid) {
        memorySessions.put(memoryKey(subject, channel), sid);
        if (useRedis()) {
            int ttlSec = Math.max(60, (int) (refreshExpirationMs / 1000));
            try {
                RedisUtil.setValue(redisKey(subject, channel), sid, ttlSec);
            } catch (Exception e) {
                logger.warn("写入 Redis 单设备会话失败 subject={}, channel={}，已回退内存", subject, channel, e);
            }
        }
    }

    private String loadActiveSession(String subject, SingleSessionChannel channel) {
        if (useRedis()) {
            try {
                String sid = RedisUtil.getString(redisKey(subject, channel));
                if (sid != null) {
                    return sid;
                }
            } catch (Exception e) {
                logger.warn("读取 Redis 单设备会话失败 subject={}, channel={}，回退内存", subject, channel, e);
            }
        }
        return memorySessions.get(memoryKey(subject, channel));
    }

    private String redisKey(String subject, SingleSessionChannel channel) {
        return REDIS_PREFIX + channel.redisKeySegment() + ":" + subject;
    }

    private String memoryKey(String subject, SingleSessionChannel channel) {
        return channel.redisKeySegment() + ":" + subject;
    }

    private boolean useRedis() {
        return RedisUtil.isPoolReady();
    }

    /** 清除 1.0.5 及更早版本的全局单槽 Redis 键，避免与分渠道键冲突。 */
    private void purgeLegacySessionKey(String subject) {
        if (!useRedis()) {
            return;
        }
        try {
            RedisUtil.deleteKey(REDIS_PREFIX + subject);
        } catch (Exception e) {
            logger.debug("清除旧版单设备 Redis 键失败 subject={}", subject, e);
        }
    }
}
