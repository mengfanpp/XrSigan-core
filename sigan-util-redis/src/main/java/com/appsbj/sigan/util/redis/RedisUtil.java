package com.appsbj.sigan.util.redis;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import redis.clients.jedis.ConnectionPoolConfig;
import redis.clients.jedis.DefaultJedisClientConfig;
import redis.clients.jedis.HostAndPort;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisClientConfig;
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
 * Redis 工具类，支持单节点、集群和哨兵模式。
 *
 * @author XrSigan
 * @version 2.1.0
 */
@Component
public class RedisUtil {
    protected static final Logger logger = LoggerFactory.getLogger(RedisUtil.class);

    /** 原子自增；仅在首次创建 key 时设置过期时间。 */
    private static final String INCR_EXPIRE_LUA =
            "local current = redis.call('INCR', KEYS[1]); "
                    + "if current == 1 then redis.call('EXPIRE', KEYS[1], ARGV[1]); end; "
                    + "return current;";

    /** 单节点模式连接池 */
    private static JedisPool redisPool = null;
    /** 集群模式客户端 */
    private static JedisCluster redisCluster = null;
    /** 哨兵模式连接池 */
    private static JedisSentinelPool redisSentinelPool = null;

    private static String[] host;
    private static boolean enabled;

    @Value("${redis.enabled:false}")
    public void setEnabled(boolean enabled) {
        RedisUtil.enabled = enabled;
    }

    @Value("${redis.main.host:}")
    public void setHost(String[] host) {
        RedisUtil.host = host;
    }

    private static int[] port;

    @Value("${redis.main.port:6379}")
    public void setPort(int[] port) {
        RedisUtil.port = port;
    }

    private static String password = null;

    @Value("${redis.main.password:}")
    public void setPassword(String password) {
        RedisUtil.password = normalizePassword(password);
    }

    private static String sentinelPassword = null;

    /**
     * 哨兵节点密码。未配置时不向哨兵发送 AUTH；哨兵开启 requirepass 时需单独配置。
     */
    @Value("${redis.sentinel.password:}")
    public void setSentinelPassword(String sentinelPassword) {
        RedisUtil.sentinelPassword = normalizePassword(sentinelPassword);
    }

    private static boolean cluster = false;

    @Value("${redis.main.cluster:false}")
    public void setCluster(Boolean cluster) {
        RedisUtil.cluster = cluster != null && cluster;
    }

    private static boolean sentinel = false;

    @Value("${redis.main.sentinel:false}")
    public void setSentinel(Boolean sentinel) {
        RedisUtil.sentinel = sentinel != null && sentinel;
    }

    private static String masterName;

    @Value("${redis.sentinel.masterName:}")
    public void setMasterName(String masterName) {
        RedisUtil.masterName = masterName;
    }

    private static String keyAlias = null;

    @Value("${redis.keyAlias:}")
    public void setKeyAlias(String keyAlias) {
        RedisUtil.keyAlias = keyAlias;
    }

    private static int poolMaxTotal = 100;

    @Value("${redis.pool.maxTotal:100}")
    public void setPoolMaxTotal(int poolMaxTotal) {
        RedisUtil.poolMaxTotal = poolMaxTotal;
    }

    private static int poolMaxIdle = 20;

    @Value("${redis.pool.maxIdle:20}")
    public void setPoolMaxIdle(int poolMaxIdle) {
        RedisUtil.poolMaxIdle = poolMaxIdle;
    }

    private static int poolMinIdle = 5;

    @Value("${redis.pool.minIdle:5}")
    public void setPoolMinIdle(int poolMinIdle) {
        RedisUtil.poolMinIdle = poolMinIdle;
    }

    public static String getKeyAlias(String key) {
        if (key == null) {
            throw new IllegalArgumentException("redis key must not be null");
        }
        if (!StringUtils.hasText(keyAlias)) {
            return key;
        }
        return keyAlias.concat(key);
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static byte[] getKeyAlias(byte[] key) {
        if (key == null) {
            throw new IllegalArgumentException("redis key must not be null");
        }
        if (!StringUtils.hasText(keyAlias)) {
            return key;
        }
        byte[] prefix = keyAlias.getBytes(StandardCharsets.UTF_8);
        byte[] aliased = new byte[prefix.length + key.length];
        System.arraycopy(prefix, 0, aliased, 0, prefix.length);
        System.arraycopy(key, 0, aliased, prefix.length, key.length);
        return aliased;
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
        validateInitConfig();

        if (cluster) {
            // 集群模式。JedisCluster 会为每个节点单独建池，maxTotal 是单节点上限。
            Set<HostAndPort> hostAndPortSet = new HashSet<>(host.length);
            for (int i = 0; i < host.length; i++) {
                hostAndPortSet.add(new HostAndPort(host[i], port[i]));
            }

            ConnectionPoolConfig clusterPoolConfig = new ConnectionPoolConfig();
            applyPoolSize(clusterPoolConfig);

            JedisClientConfig clientConfig = DefaultJedisClientConfig.builder()
                    .connectionTimeoutMillis(Protocol.DEFAULT_TIMEOUT)
                    .socketTimeoutMillis(Protocol.DEFAULT_TIMEOUT)
                    .password(password)
                    .build();
            redisCluster = new JedisCluster(hostAndPortSet, clientConfig, 5, clusterPoolConfig);
        } else if (sentinel) {
            // 哨兵模式。master 与哨兵节点分别认证：redis.main.password / redis.sentinel.password。
            Set<HostAndPort> sentinelSet = new HashSet<>(host.length);
            for (int i = 0; i < host.length; i++) {
                sentinelSet.add(new HostAndPort(host[i], port[i]));
            }
            JedisClientConfig masterClientConfig = DefaultJedisClientConfig.builder()
                    .connectionTimeoutMillis(Protocol.DEFAULT_TIMEOUT)
                    .socketTimeoutMillis(Protocol.DEFAULT_TIMEOUT)
                    .password(password)
                    .build();
            JedisClientConfig sentinelClientConfig = DefaultJedisClientConfig.builder()
                    .connectionTimeoutMillis(Protocol.DEFAULT_TIMEOUT)
                    .socketTimeoutMillis(Protocol.DEFAULT_TIMEOUT)
                    .password(sentinelPassword)
                    .build();
            redisSentinelPool = new JedisSentinelPool(masterName, sentinelSet, createJedisPoolConfig(),
                    masterClientConfig, sentinelClientConfig);
        } else {
            redisPool = new JedisPool(createJedisPoolConfig(), host[0], port[0], Protocol.DEFAULT_TIMEOUT, password);
        }
    }

    private static void validateInitConfig() {
        if (cluster && sentinel) {
            throw new IllegalStateException("redis.main.cluster and redis.main.sentinel cannot both be true");
        }
        if (host == null || port == null || host.length == 0 || port.length == 0) {
            throw new IllegalStateException("redis.main.host and redis.main.port must be configured");
        }
        if (host.length != port.length) {
            throw new IllegalStateException("redis.main.host and redis.main.port size mismatch: host="
                    + host.length + ", port=" + port.length);
        }
        for (int i = 0; i < host.length; i++) {
            if (!StringUtils.hasText(host[i])) {
                throw new IllegalStateException("redis.main.host contains empty value at index " + i);
            }
        }
        if (sentinel && !StringUtils.hasText(masterName)) {
            throw new IllegalStateException("redis.sentinel.masterName must be configured in sentinel mode");
        }
        if (poolMaxTotal <= 0) {
            throw new IllegalStateException("redis.pool.maxTotal must be > 0");
        }
        if (poolMaxIdle < 0) {
            throw new IllegalStateException("redis.pool.maxIdle must be >= 0");
        }
        if (poolMinIdle < 0) {
            throw new IllegalStateException("redis.pool.minIdle must be >= 0");
        }
        if (poolMinIdle > poolMaxIdle) {
            throw new IllegalStateException("redis.pool.minIdle cannot be greater than redis.pool.maxIdle");
        }
        if (poolMaxIdle > poolMaxTotal) {
            throw new IllegalStateException("redis.pool.maxIdle cannot be greater than redis.pool.maxTotal");
        }
    }

    private static JedisPoolConfig createJedisPoolConfig() {
        JedisPoolConfig jedisPoolConfig = new JedisPoolConfig();
        applyPoolSize(jedisPoolConfig);
        return jedisPoolConfig;
    }

    private static void applyPoolSize(GenericObjectPoolConfig<?> poolConfig) {
        poolConfig.setMaxTotal(poolMaxTotal);
        poolConfig.setMaxIdle(poolMaxIdle);
        poolConfig.setMinIdle(poolMinIdle);
    }

    /**
     * 借出单机/哨兵连接。集群模式请直接走封装方法，不能使用本方法。
     */
    public static Jedis getConnection() {
        ensureReady("getConnection");
        if (cluster) {
            throw new IllegalStateException("getConnection() is not supported in cluster mode");
        }
        if (sentinel) {
            return redisSentinelPool.getResource();
        }
        return redisPool.getResource();
    }

    public static void setValue(String key, String value, int timeoutSec) {
        final String aliasedKey = getKeyAlias(key);
        execute("setex",
                clusterClient -> {
                    clusterClient.setex(aliasedKey, timeoutSec, value);
                    return null;
                },
                jedis -> {
                    jedis.setex(aliasedKey, timeoutSec, value);
                    return null;
                });
    }

    public static void setValue(String key, String value) {
        final String aliasedKey = getKeyAlias(key);
        execute("set",
                clusterClient -> {
                    clusterClient.set(aliasedKey, value);
                    return null;
                },
                jedis -> {
                    jedis.set(aliasedKey, value);
                    return null;
                });
    }

    public static String getString(String key) {
        final String aliasedKey = getKeyAlias(key);
        return execute("get",
                clusterClient -> clusterClient.get(aliasedKey),
                jedis -> jedis.get(aliasedKey));
    }

    /**
     * 原子读取并删除 key。key 不存在时返回 {@code null}。
     * 仅支持 Redis 6.2+（GETDEL）。
     */
    public static String getAndDelete(String key) {
        final String aliasedKey = getKeyAlias(key);
        return execute("getDel",
                clusterClient -> clusterClient.getDel(aliasedKey),
                jedis -> jedis.getDel(aliasedKey));
    }

    public static boolean hasKey(String key) {
        final String aliasedKey = getKeyAlias(key);
        Boolean exists = execute("exists",
                clusterClient -> clusterClient.exists(aliasedKey),
                jedis -> jedis.exists(aliasedKey));
        return Boolean.TRUE.equals(exists);
    }

    public static void deleteKey(String key) {
        final String aliasedKey = getKeyAlias(key);
        execute("del",
                clusterClient -> clusterClient.del(aliasedKey),
                jedis -> jedis.del(aliasedKey));
    }

    public static void setValue(byte[] key, byte[] value, int timeoutSec) {
        final byte[] aliasedKey = getKeyAlias(key);
        execute("setex-bytes",
                clusterClient -> {
                    clusterClient.setex(aliasedKey, timeoutSec, value);
                    return null;
                },
                jedis -> {
                    jedis.setex(aliasedKey, timeoutSec, value);
                    return null;
                });
    }

    public static boolean setValueIfNotExist(String key, String value) {
        final String aliasedKey = getKeyAlias(key);
        Long result = execute("setnx",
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
        final String aliasedKey = getKeyAlias(key);
        SetParams params = SetParams.setParams().nx().ex(expireSec);
        String result = execute("set-nx-ex",
                clusterClient -> clusterClient.set(aliasedKey, value, params),
                jedis -> jedis.set(aliasedKey, value, params));
        return "OK".equalsIgnoreCase(result);
    }

    public static boolean setExpire(String key, int sec) {
        final String aliasedKey = getKeyAlias(key);
        Long result = execute("expire",
                clusterClient -> clusterClient.expire(aliasedKey, sec),
                jedis -> jedis.expire(aliasedKey, sec));
        return result != null && result == 1L;
    }

    /**
     * @deprecated Java 对象序列化已禁用，请改用字符串或 JSON。
     */
    @Deprecated
    public static Object getObject(byte[] key) {
        final byte[] aliasedKey = getKeyAlias(key);
        byte[] payload = execute("get-bytes",
                clusterClient -> clusterClient.get(aliasedKey),
                jedis -> jedis.get(aliasedKey));
        return SerializeUtil.unSerialize(payload);
    }

    public static boolean hasKey(byte[] key) {
        final byte[] aliasedKey = getKeyAlias(key);
        Boolean exists = execute("exists-bytes",
                clusterClient -> clusterClient.exists(aliasedKey),
                jedis -> jedis.exists(aliasedKey));
        return Boolean.TRUE.equals(exists);
    }

    public static boolean deleteKey(byte[] key) {
        final byte[] aliasedKey = getKeyAlias(key);
        Long result = execute("del-bytes",
                clusterClient -> clusterClient.del(aliasedKey),
                jedis -> jedis.del(aliasedKey));
        return result != null && result == 1L;
    }

    public static Long increase(String key) {
        final String aliasedKey = getKeyAlias(key);
        return execute("incr",
                clusterClient -> clusterClient.incr(aliasedKey),
                jedis -> jedis.incr(aliasedKey));
    }

    /**
     * 原子自增；仅在首次创建 key 时设置过期时间。
     * {@code timeoutSec <= 0} 时抛出 {@link IllegalArgumentException}。
     */
    public static Long increase(String key, int timeoutSec) {
        if (timeoutSec <= 0) {
            throw new IllegalArgumentException("timeoutSec must be > 0");
        }
        final String aliasedKey = getKeyAlias(key);
        final List<String> keys = Collections.singletonList(aliasedKey);
        final List<String> args = Collections.singletonList(String.valueOf(timeoutSec));
        Object result = execute("incr-expire",
                clusterClient -> clusterClient.eval(INCR_EXPIRE_LUA, keys, args),
                jedis -> jedis.eval(INCR_EXPIRE_LUA, keys, args));
        if (result instanceof Long) {
            return (Long) result;
        }
        return result == null ? null : Long.valueOf(result.toString());
    }

    public static Long decrease(String key) {
        final String aliasedKey = getKeyAlias(key);
        return execute("decr",
                clusterClient -> clusterClient.decr(aliasedKey),
                jedis -> jedis.decr(aliasedKey));
    }

    public static void zadd(String key, long score, String value) {
        final String aliasedKey = getKeyAlias(key);
        execute("zadd",
                clusterClient -> {
                    clusterClient.zadd(aliasedKey, score, value);
                    return null;
                },
                jedis -> {
                    jedis.zadd(aliasedKey, score, value);
                    return null;
                });
    }

    public static Long zlen(String key) {
        final String aliasedKey = getKeyAlias(key);
        return execute("zcard",
                clusterClient -> clusterClient.zcard(aliasedKey),
                jedis -> jedis.zcard(aliasedKey));
    }

    public static List<String> zrangeByScore(String key, long from, long to) {
        final String aliasedKey = getKeyAlias(key);
        return execute("zrangeByScore",
                clusterClient -> clusterClient.zrangeByScore(aliasedKey, from, to),
                jedis -> jedis.zrangeByScore(aliasedKey, from, to));
    }

    public static long zremrangeByScore(String key, long from, long to) {
        final String aliasedKey = getKeyAlias(key);
        Long count = execute("zremrangeByScore",
                clusterClient -> clusterClient.zremrangeByScore(aliasedKey, from, to),
                jedis -> jedis.zremrangeByScore(aliasedKey, from, to));
        return count == null ? 0L : count;
    }

    public static long zrem(String key, String... items) {
        if (items == null || items.length == 0) {
            return 0;
        }
        final String aliasedKey = getKeyAlias(key);
        Long count = execute("zrem",
                clusterClient -> clusterClient.zrem(aliasedKey, items),
                jedis -> jedis.zrem(aliasedKey, items));
        return count == null ? 0L : count;
    }

    public static long llen(String key) {
        final String aliasedKey = getKeyAlias(key);
        Long count = execute("llen",
                clusterClient -> clusterClient.llen(aliasedKey),
                jedis -> jedis.llen(aliasedKey));
        return count == null ? 0L : count;
    }

    public static long lpush(String key, String... items) {
        final String aliasedKey = getKeyAlias(key);
        Long count = execute("lpush",
                clusterClient -> clusterClient.lpush(aliasedKey, items),
                jedis -> jedis.lpush(aliasedKey, items));
        return count == null ? 0L : count;
    }

    public static long rpush(String key, String... items) {
        final String aliasedKey = getKeyAlias(key);
        Long count = execute("rpush",
                clusterClient -> clusterClient.rpush(aliasedKey, items),
                jedis -> jedis.rpush(aliasedKey, items));
        return count == null ? 0L : count;
    }

    public static String lpop(String key) {
        final String aliasedKey = getKeyAlias(key);
        return execute("lpop",
                clusterClient -> clusterClient.lpop(aliasedKey),
                jedis -> jedis.lpop(aliasedKey));
    }

    public static String rpop(String key) {
        final String aliasedKey = getKeyAlias(key);
        return execute("rpop",
                clusterClient -> clusterClient.rpop(aliasedKey),
                jedis -> jedis.rpop(aliasedKey));
    }

    /**
     * 仅支持 Redis 6.2+（LPOP/RPOP 带 count）。
     */
    public static List<String> rpop(String key, int count) {
        final String aliasedKey = getKeyAlias(key);
        return execute("rpop-count",
                clusterClient -> clusterClient.rpop(aliasedKey, count),
                jedis -> jedis.rpop(aliasedKey, count));
    }

    /**
     * 仅支持 Redis 6.2+（LPOP/RPOP 带 count）。
     */
    public static List<String> lpop(String key, int count) {
        final String aliasedKey = getKeyAlias(key);
        return execute("lpop-count",
                clusterClient -> clusterClient.lpop(aliasedKey, count),
                jedis -> jedis.lpop(aliasedKey, count));
    }

    public static void sadd(String key, String... values) {
        final String aliasedKey = getKeyAlias(key);
        execute("sadd",
                clusterClient -> {
                    clusterClient.sadd(aliasedKey, values);
                    return null;
                },
                jedis -> {
                    jedis.sadd(aliasedKey, values);
                    return null;
                });
    }

    public static Set<String> sgetAll(String key) {
        final String aliasedKey = getKeyAlias(key);
        return execute("smembers",
                clusterClient -> clusterClient.smembers(aliasedKey),
                jedis -> jedis.smembers(aliasedKey));
    }

    public static String sgetRandom(String key) {
        final String aliasedKey = getKeyAlias(key);
        return execute("spop",
                clusterClient -> clusterClient.spop(aliasedKey),
                jedis -> jedis.spop(aliasedKey));
    }

    public static Long slen(String key) {
        final String aliasedKey = getKeyAlias(key);
        return execute("scard",
                clusterClient -> clusterClient.scard(aliasedKey),
                jedis -> jedis.scard(aliasedKey));
    }

    public static Boolean sexist(String key, String item) {
        final String aliasedKey = getKeyAlias(key);
        return execute("sismember",
                clusterClient -> clusterClient.sismember(aliasedKey, item),
                jedis -> jedis.sismember(aliasedKey, item));
    }

    public static Long smove(String keySrc, String keyDst, String item) {
        final String aliasedSrc = getKeyAlias(keySrc);
        final String aliasedDst = getKeyAlias(keyDst);
        return execute("smove",
                clusterClient -> clusterClient.smove(aliasedSrc, aliasedDst, item),
                jedis -> jedis.smove(aliasedSrc, aliasedDst, item));
    }

    /**
     * 集群模式下所有 key 必须落在同一 slot，否则会 CROSSSLOT。
     */
    public static Set<String> sinter(String... key) {
        final String[] aliasedKeys = aliasKeys(key);
        return execute("sinter",
                clusterClient -> clusterClient.sinter(aliasedKeys),
                jedis -> jedis.sinter(aliasedKeys));
    }

    /**
     * 集群模式下目标 key 与源 key 必须落在同一 slot，否则会 CROSSSLOT。
     */
    public static Long sinterAndStore(String dstKey, String... key) {
        final String aliasedDst = getKeyAlias(dstKey);
        final String[] aliasedKeys = aliasKeys(key);
        return execute("sinterstore",
                clusterClient -> clusterClient.sinterstore(aliasedDst, aliasedKeys),
                jedis -> jedis.sinterstore(aliasedDst, aliasedKeys));
    }

    /**
     * 集群模式下所有 key 必须落在同一 slot，否则会 CROSSSLOT。
     */
    public static Set<String> sunion(String... key) {
        final String[] aliasedKeys = aliasKeys(key);
        return execute("sunion",
                clusterClient -> clusterClient.sunion(aliasedKeys),
                jedis -> jedis.sunion(aliasedKeys));
    }

    /**
     * 集群模式下目标 key 与源 key 必须落在同一 slot，否则会 CROSSSLOT。
     */
    public static Long sunionAndStore(String dstKey, String... key) {
        final String aliasedDst = getKeyAlias(dstKey);
        final String[] aliasedKeys = aliasKeys(key);
        return execute("sunionstore",
                clusterClient -> clusterClient.sunionstore(aliasedDst, aliasedKeys),
                jedis -> jedis.sunionstore(aliasedDst, aliasedKeys));
    }

    /**
     * 集群模式下所有 key 必须落在同一 slot，否则会 CROSSSLOT。
     */
    public static Set<String> sdiff(String... key) {
        final String[] aliasedKeys = aliasKeys(key);
        return execute("sdiff",
                clusterClient -> clusterClient.sdiff(aliasedKeys),
                jedis -> jedis.sdiff(aliasedKeys));
    }

    /**
     * 集群模式下目标 key 与源 key 必须落在同一 slot，否则会 CROSSSLOT。
     */
    public static Long sdiffAndStore(String dstKey, String... key) {
        final String aliasedDst = getKeyAlias(dstKey);
        final String[] aliasedKeys = aliasKeys(key);
        return execute("sdiffstore",
                clusterClient -> clusterClient.sdiffstore(aliasedDst, aliasedKeys),
                jedis -> jedis.sdiffstore(aliasedDst, aliasedKeys));
    }

    public static long srem(String key, String... items) {
        if (items == null || items.length == 0) {
            return 0;
        }
        final String aliasedKey = getKeyAlias(key);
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
        try {
            return Long.valueOf(v);
        } catch (NumberFormatException e) {
            logger.error("redis value is not a long, key={}", getKeyAlias(key), e);
            return null;
        }
    }

    public static Integer getInteger(String key) {
        String v = getString(key);
        if (v == null) {
            return null;
        }
        try {
            return Integer.valueOf(v);
        } catch (NumberFormatException e) {
            logger.error("redis value is not an integer, key={}", getKeyAlias(key), e);
            return null;
        }
    }

    public static int getInt(String key) {
        Integer v = getInteger(key);
        return v == null ? 0 : v;
    }

    private static Consumer<Object> onStopCallback;

    public static void setOnStopCallback(Consumer<Object> onStopCallback) {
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

    private static String normalizePassword(String password) {
        if (password == null) {
            return null;
        }
        String trimmed = password.trim();
        return trimmed.isEmpty() ? null : trimmed;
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

    /**
     * 执行 Redis 命令。失败时记录日志并继续抛出，避免把故障伪装成空值。
     */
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
