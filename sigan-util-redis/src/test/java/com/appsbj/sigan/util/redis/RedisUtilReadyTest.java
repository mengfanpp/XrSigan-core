package com.appsbj.sigan.util.redis;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RedisUtilReadyTest {

    private final RedisUtil redisUtil = new RedisUtil();

    @AfterEach
    void resetStaticConfig() {
        redisUtil.setEnabled(false);
        redisUtil.setHost(new String[]{""});
        redisUtil.setPort(new int[]{6379});
        redisUtil.setPassword("");
        redisUtil.setSentinelPassword("");
        redisUtil.setCluster(false);
        redisUtil.setSentinel(false);
        redisUtil.setMasterName("");
        redisUtil.setKeyAlias("");
        redisUtil.setPoolMaxTotal(100);
        redisUtil.setPoolMaxIdle(20);
        redisUtil.setPoolMinIdle(5);
        RedisUtil.onStop();
    }

    @Test
    void poolIsNotReadyBeforeInitialization() {
        assertFalse(RedisUtil.isPoolReady());
    }

    @Test
    void getKeyAliasRejectsNullKey() {
        assertThrows(IllegalArgumentException.class, () -> RedisUtil.getKeyAlias((String) null));
        assertThrows(IllegalArgumentException.class, () -> RedisUtil.getKeyAlias((byte[]) null));
    }

    @Test
    void getKeyAliasAppliesPrefix() {
        redisUtil.setKeyAlias("XRSIGAN_");
        assertEquals("XRSIGAN_user:1", RedisUtil.getKeyAlias("user:1"));
        assertArrayEquals("XRSIGAN_user:1".getBytes(StandardCharsets.UTF_8),
                RedisUtil.getKeyAlias("user:1".getBytes(StandardCharsets.UTF_8)));
    }

    @Test
    void increaseRejectsNonPositiveTimeout() {
        assertThrows(IllegalArgumentException.class, () -> RedisUtil.increase("counter", 0));
        assertThrows(IllegalArgumentException.class, () -> RedisUtil.increase("counter", -1));
    }

    @Test
    void commandsFailWhenPoolIsNotReady() {
        assertThrows(IllegalStateException.class, () -> RedisUtil.getString("missing"));
    }

    @Test
    void initRejectsClusterAndSentinelTogether() {
        enableStandalone();
        redisUtil.setCluster(true);
        redisUtil.setSentinel(true);
        redisUtil.setMasterName("mymaster");
        IllegalStateException ex = assertThrows(IllegalStateException.class, redisUtil::initPool);
        assertEquals("redis.main.cluster and redis.main.sentinel cannot both be true", ex.getMessage());
        assertFalse(RedisUtil.isPoolReady());
    }

    @Test
    void initRejectsHostPortSizeMismatch() {
        redisUtil.setEnabled(true);
        redisUtil.setHost(new String[]{"127.0.0.1", "127.0.0.2"});
        redisUtil.setPort(new int[]{6379});
        redisUtil.setCluster(false);
        redisUtil.setSentinel(false);
        IllegalStateException ex = assertThrows(IllegalStateException.class, redisUtil::initPool);
        assertEquals("redis.main.host and redis.main.port size mismatch: host=2, port=1", ex.getMessage());
    }

    @Test
    void initRejectsEmptyHost() {
        redisUtil.setEnabled(true);
        redisUtil.setHost(new String[]{" "});
        redisUtil.setPort(new int[]{6379});
        IllegalStateException ex = assertThrows(IllegalStateException.class, redisUtil::initPool);
        assertEquals("redis.main.host contains empty value at index 0", ex.getMessage());
    }

    @Test
    void initRejectsSentinelWithoutMasterName() {
        enableStandalone();
        redisUtil.setSentinel(true);
        redisUtil.setMasterName(" ");
        IllegalStateException ex = assertThrows(IllegalStateException.class, redisUtil::initPool);
        assertEquals("redis.sentinel.masterName must be configured in sentinel mode", ex.getMessage());
    }

    @Test
    void initRejectsInvalidPoolSize() {
        enableStandalone();
        redisUtil.setPoolMaxTotal(10);
        redisUtil.setPoolMaxIdle(20);
        redisUtil.setPoolMinIdle(5);
        IllegalStateException ex = assertThrows(IllegalStateException.class, redisUtil::initPool);
        assertEquals("redis.pool.maxIdle cannot be greater than redis.pool.maxTotal", ex.getMessage());
    }

    private void enableStandalone() {
        redisUtil.setEnabled(true);
        redisUtil.setHost(new String[]{"127.0.0.1"});
        redisUtil.setPort(new int[]{6379});
        redisUtil.setPassword("");
        redisUtil.setCluster(false);
        redisUtil.setSentinel(false);
        redisUtil.setMasterName("mymaster");
        redisUtil.setKeyAlias("");
        redisUtil.setPoolMaxTotal(100);
        redisUtil.setPoolMaxIdle(20);
        redisUtil.setPoolMinIdle(5);
    }
}
