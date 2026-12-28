package com.appsbj.sigan.util.redis;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import redis.clients.jedis.DefaultJedisClientConfig;
import redis.clients.jedis.HostAndPort;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisCluster;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;
import redis.clients.jedis.JedisSentinelPool;
import redis.clients.jedis.Protocol;
import redis.clients.jedis.params.SetParams;

import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Redis 工具类
 * 提供 Redis 操作的封装，支持单节点、集群和哨兵模式
 *
 * @author XrSigan
 * @version 2.0.0
 */
@Component
public class RedisUtil {
    protected static final Logger logger = LoggerFactory.getLogger(RedisUtil.class);

    private static final String INCR_EXPIRE_LUA =
            "local current = redis.call('INCR', KEYS[1]); "
                    + "if current == 1 then redis.call('EXPIRE', KEYS[1], ARGV[1]); end; "
                    + "return current;";

    private static JedisPool redisPool = null;
    private static JedisCluster redisCluster = null;
    private static JedisSentinelPool redisSentinelPool = null;

    private static String[] host;
    private static boolean enabled;

    @Value("${redis.enabled:false}")
    public void setEnabled(boolean enabled) {
        RedisUtil.enabled = enabled;
    }

    @Value("${redis.main.host}")
    public void setHost(String[] host) {
        RedisUtil.host = host;
    }

    private static int[] port;

    @Value("${redis.main.port}")
    public void setPort(int[] port) {
        RedisUtil.port = port;
    }

    private static String password = null;

    @Value("${redis.main.password}")
    public void setPassword(String password) {
        if (password != null && password.trim().isEmpty()) {
            password = null;
        }
        RedisUtil.password = password;
    }

    private static boolean cluster = false;

    @Value("${redis.main.cluster}")
    public void setCluster(Boolean cluster) {
        if (cluster == null) {
            cluster = false;
        }
        RedisUtil.cluster = cluster;
    }

    private static boolean sentinel = false;

    @Value("${redis.main.sentinel:false}")
    public void setSentinel(Boolean sentinel) {
        if (sentinel == null) {
            sentinel = false;
        }
        RedisUtil.sentinel = sentinel;
    }

    private static String masterName;

    @Value("${redis.sentinel.masterName}")
    public void setMasterName(String masterName) {
        RedisUtil.masterName = masterName;
    }

    private static String keyAlias = null;

    @Value("${redis.keyAlias}")
    public void setKeyAlias(String keyAlias) {
        RedisUtil.keyAlias = keyAlias;
    }

    public static String getKeyAlias(String key) {
        if (!StringUtils.hasText(keyAlias)) {
            return key;
        }
        return keyAlias.concat(key);
    }

    public static boolean isEnabled() {
        return enabled;
    }

    /**
     * Redis 已启用且连接池/集群已初始化（{@link #initPool()} 完成之后）。
     */
    public static boolean isPoolReady() {
        if (!enabled) {
            return false;
        }
        if (cluster) {
            return redisCluster != null;
        }
        if (sentinel) {
            return redisSentinelPool != null;
        }
        return redisPool != null;
    }

    @PostConstruct
    public void initPool() {
        if (!enabled) {
            return;
        }
        JedisPoolConfig jedisPoolConfig = new JedisPoolConfig();
        jedisPoolConfig.setMaxTotal(100);
        jedisPoolConfig.setMaxIdle(20);
        jedisPoolConfig.setMinIdle(5);

        if (cluster) {
            Set<HostAndPort> hostAndPortSet = new HashSet<>(host.length);
            for (int i = 0; i < host.length; i++) {
                hostAndPortSet.add(new HostAndPort(host[i], port[i]));
            }
            DefaultJedisClientConfig.Builder clientConfig = DefaultJedisClientConfig.builder()
                    .timeoutMillis(Protocol.DEFAULT_TIMEOUT);
            if (StringUtils.hasText(password)) {
                clientConfig.password(password);
            }
            redisCluster = new JedisCluster(hostAndPortSet, clientConfig.build());
        } else if (sentinel) {
            Set<String> sentinelSet = new HashSet<>();
            for (int i = 0; i < host.length; i++) {
                sentinelSet.add(host[i] + ":" + port[i]);
            }
            redisSentinelPool = new JedisSentinelPool(masterName, sentinelSet, jedisPoolConfig,
                    Protocol.DEFAULT_TIMEOUT, password);
        } else {
            redisPool = new JedisPool(jedisPoolConfig, host[0], port[0], Protocol.DEFAULT_TIMEOUT, password);
        }
    }

    public static Jedis getConnection() {
        ensureReady("getConnection");
        if (sentinel) {
            return redisSentinelPool.getResource();
        }
        return redisPool.getResource();
    }

    public static void setValue(String key, String value, int timeoutSec) {
        String aliasedKey = getKeyAlias(key);
        execute("setValue",
                clusterClient -> clusterClient.setex(aliasedKey, timeoutSec, value),
                jedis -> jedis.setex(aliasedKey, timeoutSec, value));
    }

    public static void setValue(String key, String value) {
        String aliasedKey = getKeyAlias(key);
        execute("setValue",
                clusterClient -> clusterClient.set(aliasedKey, value),
                jedis -> jedis.set(aliasedKey, value));
    }

    public static String getString(String key) {
        String aliasedKey = getKeyAlias(key);
        return execute("getString",
                clusterClient -> clusterClient.get(aliasedKey),
                jedis -> jedis.get(aliasedKey));
    }

    /**
     * 原子读取并删除 key。key 不存在时返回 {@code null}。
     */
    public static String getAndDelete(String key) {
        String aliasedKey = getKeyAlias(key);
        return execute("getAndDelete",
                clusterClient -> clusterClient.getDel(aliasedKey),
                jedis -> jedis.getDel(aliasedKey));
    }

    public static boolean hasKey(String key) {
        String aliasedKey = getKeyAlias(key);
        return execute("hasKey",
                clusterClient -> clusterClient.exists(aliasedKey),
                jedis -> jedis.exists(aliasedKey));
    }

    public static void deleteKey(String key) {
        String aliasedKey = getKeyAlias(key);
        execute("deleteKey",
                clusterClient -> clusterClient.del(aliasedKey),
                jedis -> jedis.del(aliasedKey));
    }

    public static void setValue(byte[] key, byte[] value, int timeoutSec) {
        byte[] aliasedKey = aliasKey(key);
        execute("setValue",
                clusterClient -> clusterClient.setex(aliasedKey, timeoutSec, value),
                jedis -> jedis.setex(aliasedKey, timeoutSec, value));
    }

    public static boolean setValueIfNotExist(String key, String value) {
        String aliasedKey = getKeyAlias(key);
        Long result = execute("setValueIfNotExist",
                clusterClient -> clusterClient.setnx(aliasedKey, value),
                jedis -> jedis.setnx(aliasedKey, value));
        return result != null && result == 1L;
    }

    /**
     * SET key value NX EX expireSec。
     *
     * @return {@code true} 表示 key 不存在且设置成功；{@code false} 表示 key 已存在
     */
    public static boolean setValueIfNotExist(String key, String value, int expireSec) {
        String aliasedKey = getKeyAlias(key);
        SetParams params = SetParams.setParams().nx().ex(expireSec);
        String result = execute("setValueIfNotExist",
                clusterClient -> clusterClient.set(aliasedKey, value, params),
                jedis -> jedis.set(aliasedKey, value, params));
        return "OK".equalsIgnoreCase(result);
    }

    public static boolean setExpire(String key, int sec) {
        String aliasedKey = getKeyAlias(key);
        Long result = execute("setExpire",
                clusterClient -> clusterClient.expire(aliasedKey, sec),
                jedis -> jedis.expire(aliasedKey, sec));
        return result != null && result == 1L;
    }

    /**
     * @deprecated Java 对象序列化已禁用，请改用字符串或 JSON。
     */
    @Deprecated
    public static Object getObject(byte[] key) {
        byte[] aliasedKey = aliasKey(key);
        byte[] payload = execute("getObject",
                clusterClient -> clusterClient.get(aliasedKey),
                jedis -> jedis.get(aliasedKey));
        return SerializeUtil.unSerialize(payload);
    }

    public static boolean hasKey(byte[] key) {
        byte[] aliasedKey = aliasKey(key);
        return execute("hasKey",
                clusterClient -> clusterClient.exists(aliasedKey),
                jedis -> jedis.exists(aliasedKey));
    }

    public static boolean deleteKey(byte[] key) {
        byte[] aliasedKey = aliasKey(key);
        Long result = execute("deleteKey",
                clusterClient -> clusterClient.del(aliasedKey),
                jedis -> jedis.del(aliasedKey));
        return result != null && result == 1L;
    }

    public static Long increase(String key) {
        String aliasedKey = getKeyAlias(key);
        return execute("increase",
                clusterClient -> clusterClient.incr(aliasedKey),
                jedis -> jedis.incr(aliasedKey));
    }

    /**
     * 原子自增；仅在首次创建 key 时设置过期时间。
     */
    public static Long increase(String key, int timeoutSec) {
        String aliasedKey = getKeyAlias(key);
        Object result = execute("increase",
                clusterClient -> clusterClient.eval(INCR_EXPIRE_LUA,
                        Collections.singletonList(aliasedKey),
                        Collections.singletonList(String.valueOf(timeoutSec))),
                jedis -> jedis.eval(INCR_EXPIRE_LUA,
                        Collections.singletonList(aliasedKey),
                        Collections.singletonList(String.valueOf(timeoutSec))));
        if (result instanceof Long) {
            return (Long) result;
        }
        return result == null ? null : Long.valueOf(result.toString());
    }

    public static Long decrease(String key) {
        String aliasedKey = getKeyAlias(key);
        return execute("decrease",
                clusterClient -> clusterClient.decr(aliasedKey),
                jedis -> jedis.decr(aliasedKey));
    }

    public static void zadd(String key, long score, String value) {
        String aliasedKey = getKeyAlias(key);
        execute("zadd",
                clusterClient -> clusterClient.zadd(aliasedKey, score, value),
                jedis -> jedis.zadd(aliasedKey, score, value));
    }

    public static Long zlen(String key) {
        String aliasedKey = getKeyAlias(key);
        return execute("zlen",
                clusterClient -> clusterClient.zcard(aliasedKey),
                jedis -> jedis.zcard(aliasedKey));
    }

    public static List<String> zrangeByScore(String key, long from, long to) {
        String aliasedKey = getKeyAlias(key);
        return execute("zrangeByScore",
                clusterClient -> clusterClient.zrangeByScore(aliasedKey, from, to),
                jedis -> jedis.zrangeByScore(aliasedKey, from, to));
    }

    public static long zremrangeByScore(String key, long from, long to) {
        String aliasedKey = getKeyAlias(key);
        Long count = execute("zremrangeByScore",
                clusterClient -> clusterClient.zremrangeByScore(aliasedKey, from, to),
                jedis -> jedis.zremrangeByScore(aliasedKey, from, to));
        return count == null ? 0L : count;
    }

    public static long zrem(String key, String... items) {
        if (items == null || items.length == 0) {
            return 0;
        }
        String aliasedKey = getKeyAlias(key);
        Long count = execute("zrem",
                clusterClient -> clusterClient.zrem(aliasedKey, items),
                jedis -> jedis.zrem(aliasedKey, items));
        return count == null ? 0L : count;
    }

    public static long llen(String key) {
        String aliasedKey = getKeyAlias(key);
        Long count = execute("llen",
                clusterClient -> clusterClient.llen(aliasedKey),
                jedis -> jedis.llen(aliasedKey));
        return count == null ? 0L : count;
    }

    public static long lpush(String key, String... items) {
        String aliasedKey = getKeyAlias(key);
        Long count = execute("lpush",
                clusterClient -> clusterClient.lpush(aliasedKey, items),
                jedis -> jedis.lpush(aliasedKey, items));
        return count == null ? 0L : count;
    }

    public static long rpush(String key, String... items) {
        String aliasedKey = getKeyAlias(key);
        Long count = execute("rpush",
                clusterClient -> clusterClient.rpush(aliasedKey, items),
                jedis -> jedis.rpush(aliasedKey, items));
        return count == null ? 0L : count;
    }

    public static String lpop(String key) {
        String aliasedKey = getKeyAlias(key);
        return execute("lpop",
                clusterClient -> clusterClient.lpop(aliasedKey),
                jedis -> jedis.lpop(aliasedKey));
    }

    public static String rpop(String key) {
        String aliasedKey = getKeyAlias(key);
        return execute("rpop",
                clusterClient -> clusterClient.rpop(aliasedKey),
                jedis -> jedis.rpop(aliasedKey));
    }

    public static List<String> rpop(String key, int count) {
        String aliasedKey = getKeyAlias(key);
        return execute("rpop",
                clusterClient -> clusterClient.rpop(aliasedKey, count),
                jedis -> jedis.rpop(aliasedKey, count));
    }

    public static List<String> lpop(String key, int count) {
        String aliasedKey = getKeyAlias(key);
        return execute("lpop",
                clusterClient -> clusterClient.lpop(aliasedKey, count),
                jedis -> jedis.lpop(aliasedKey, count));
    }

    public static void sadd(String key, String... values) {
        String aliasedKey = getKeyAlias(key);
        execute("sadd",
                clusterClient -> clusterClient.sadd(aliasedKey, values),
                jedis -> jedis.sadd(aliasedKey, values));
    }

    public static Set<String> sgetAll(String key) {
        String aliasedKey = getKeyAlias(key);
        return execute("sgetAll",
                clusterClient -> clusterClient.smembers(aliasedKey),
                jedis -> jedis.smembers(aliasedKey));
    }

    public static String sgetRandom(String key) {
        String aliasedKey = getKeyAlias(key);
        return execute("sgetRandom",
                clusterClient -> clusterClient.spop(aliasedKey),
                jedis -> jedis.spop(aliasedKey));
    }

    public static Long slen(String key) {
        String aliasedKey = getKeyAlias(key);
        return execute("slen",
                clusterClient -> clusterClient.scard(aliasedKey),
                jedis -> jedis.scard(aliasedKey));
    }

    public static Boolean sexist(String key, String item) {
        String aliasedKey = getKeyAlias(key);
        return execute("sexist",
                clusterClient -> clusterClient.sismember(aliasedKey, item),
                jedis -> jedis.sismember(aliasedKey, item));
    }

    public static Long smove(String keySrc, String keyDst, String item) {
        String aliasedSrc = getKeyAlias(keySrc);
        String aliasedDst = getKeyAlias(keyDst);
        return execute("smove",
                clusterClient -> clusterClient.smove(aliasedSrc, aliasedDst, item),
                jedis -> jedis.smove(aliasedSrc, aliasedDst, item));
    }

    public static Set<String> sinter(String... key) {
        String[] aliasedKeys = aliasKeys(key);
        return execute("sinter",
                clusterClient -> clusterClient.sinter(aliasedKeys),
                jedis -> jedis.sinter(aliasedKeys));
    }

    public static Long sinterAndStore(String dstKey, String... key) {
        String aliasedDst = getKeyAlias(dstKey);
        String[] aliasedKeys = aliasKeys(key);
        return execute("sinterAndStore",
                clusterClient -> clusterClient.sinterstore(aliasedDst, aliasedKeys),
                jedis -> jedis.sinterstore(aliasedDst, aliasedKeys));
    }

    public static Set<String> sunion(String... key) {
        String[] aliasedKeys = aliasKeys(key);
        return execute("sunion",
                clusterClient -> clusterClient.sunion(aliasedKeys),
                jedis -> jedis.sunion(aliasedKeys));
    }

    public static Long sunionAndStore(String dstKey, String... key) {
        String aliasedDst = getKeyAlias(dstKey);
        String[] aliasedKeys = aliasKeys(key);
        return execute("sunionAndStore",
                clusterClient -> clusterClient.sunionstore(aliasedDst, aliasedKeys),
                jedis -> jedis.sunionstore(aliasedDst, aliasedKeys));
    }

    public static Set<String> sdiff(String... key) {
        String[] aliasedKeys = aliasKeys(key);
        return execute("sdiff",
                clusterClient -> clusterClient.sdiff(aliasedKeys),
                jedis -> jedis.sdiff(aliasedKeys));
    }

    public static Long sdiffAndStore(String dstKey, String... key) {
        String aliasedDst = getKeyAlias(dstKey);
        String[] aliasedKeys = aliasKeys(key);
        return execute("sdiffAndStore",
                clusterClient -> clusterClient.sdiffstore(aliasedDst, aliasedKeys),
                jedis -> jedis.sdiffstore(aliasedDst, aliasedKeys));
    }

    public static long srem(String key, String... items) {
        if (items == null || items.length == 0) {
            return 0;
        }
        String aliasedKey = getKeyAlias(key);
        Long count = execute("srem",
                clusterClient -> clusterClient.srem(aliasedKey, items),
                jedis -> jedis.srem(aliasedKey, items));
        return count == null ? 0L : count;
    }

    public static Long getLong(String key) {
        String v = getString(key);
        if (v == null) {
            return null;
        }
        return Long.valueOf(v);
    }

    public static Integer getInteger(String key) {
        String v = getString(key);
        if (v == null) {
            return null;
        }
        return Integer.valueOf(v);
    }

    public static int getInt(String key) {
        Integer v = getInteger(key);
        if (v == null) {
            return 0;
        }
        return v;
    }

    private static Consumer onStopCallback;

    public static void setOnStopCallback(Consumer onStopCallback) {
        RedisUtil.onStopCallback = onStopCallback;
    }

    @PreDestroy
    public void shutdown() {
        onStop();
    }

    public static void onStop() {
        if (!enabled) {
            return;
        }
        try {
            if (onStopCallback != null) {
                onStopCallback.accept(null);
            }
        } catch (Exception ex) {
            logger.error("Error in onStopCallback: ", ex);
        }
        try {
            if (cluster && redisCluster != null) {
                redisCluster.close();
                redisCluster = null;
            } else if (sentinel && redisSentinelPool != null) {
                redisSentinelPool.close();
                redisSentinelPool = null;
            } else if (redisPool != null) {
                redisPool.close();
                redisPool = null;
            }
        } catch (Exception e) {
            logger.error("Error closing Redis connections: ", e);
        }
    }

    private static byte[] aliasKey(byte[] key) {
        if (key == null || !StringUtils.hasText(keyAlias)) {
            return key;
        }
        byte[] prefix = keyAlias.getBytes(StandardCharsets.UTF_8);
        byte[] aliased = new byte[prefix.length + key.length];
        System.arraycopy(prefix, 0, aliased, 0, prefix.length);
        System.arraycopy(key, 0, aliased, prefix.length, key.length);
        return aliased;
    }

    private static String[] aliasKeys(String... keys) {
        if (keys == null) {
            return new String[0];
        }
        String[] aliased = new String[keys.length];
        for (int i = 0; i < keys.length; i++) {
            aliased[i] = getKeyAlias(keys[i]);
        }
        return aliased;
    }

    private static void ensureReady(String op) {
        if (!isPoolReady()) {
            throw new IllegalStateException("Redis is not ready for " + op);
        }
    }

    private static <T> T execute(String op, ClusterOp<T> clusterOp, PoolOp<T> poolOp) {
        ensureReady(op);
        try {
            if (cluster) {
                return clusterOp.run(redisCluster);
            }
            try (Jedis jedis = getConnection()) {
                return poolOp.run(jedis);
            }
        } catch (RuntimeException e) {
            logger.error("Redis {} failed", op, e);
            throw e;
        }
    }

    @FunctionalInterface
    private interface ClusterOp<T> {
        T run(JedisCluster cluster);
    }

    @FunctionalInterface
    private interface PoolOp<T> {
        T run(Jedis jedis);
    }
}
