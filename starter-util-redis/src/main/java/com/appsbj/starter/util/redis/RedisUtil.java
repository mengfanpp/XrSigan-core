package com.appsbj.starter.util.redis;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import redis.clients.jedis.*;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * Redis 工具类
 * 提供 Redis 操作的封装，支持单节点、集群和哨兵模式
 * 
 * @author XrSigan
 * @version 1.0.0
 */
@Component
public class RedisUtil {
    protected static final Logger logger = LoggerFactory.getLogger(RedisUtil.class);

    private static JedisPool redisPool = null;
    private static JedisCluster redisCluster = null;
    private static JedisSentinelPool redisSentinelPool = null;

    private static String[] host;
    private static boolean enabled;

    @Value( "${redis.enabled:false}" )
    public void setEnabled(boolean enabled) {
        RedisUtil.enabled = enabled;
    }

    @Value( "${redis.main.host}" )
    public void setHost(String[] host) {
        RedisUtil.host = host;
    }

    private static int[] port;

    @Value( "${redis.main.port}" )
    public void setPort(int[] port) {
        RedisUtil.port = port;
    }

    private static String password = null;

    @Value( "${redis.main.password}" )
    public void setPassword(String password) {
        if(password != null && password.trim().isEmpty()){
            password = null;
        }
        RedisUtil.password = password;
    }

    private static boolean cluster = false;

    @Value( "${redis.main.cluster}" )
    public void setCluster(Boolean cluster) {
        if(cluster == null){
            cluster = false;
        }
        RedisUtil.cluster = cluster;
    }

    private static boolean sentinel = false;

    @Value( "${redis.main.sentinel:false}" )
    public void setSentinel(Boolean sentinel) {
        if(sentinel == null){
            sentinel = false;
        }
        RedisUtil.sentinel = sentinel;
    }

    private static String masterName;

    @Value( "${redis.sentinel.masterName}" )
    public void setMasterName(String masterName) {
        RedisUtil.masterName = masterName;
    }

    private static String keyAlias = null;

    @Value("${redis.keyAlias}")
    public void setKeyAlias(String keyAlias) {
        RedisUtil.keyAlias = keyAlias;
    }

    public static String getKeyAlias(String key){
        if(!StringUtils.hasText(keyAlias)){
            return key;
        }else{
            return keyAlias.concat(key);
        }
    }

    public static boolean isEnabled() {
        return enabled;
    }

    @PostConstruct
    public void initPool(){
        if(!enabled){
            return;
        }
        JedisPoolConfig jedisPoolConfig = new JedisPoolConfig();
        jedisPoolConfig.setMaxTotal(100);  // 最大连接数
        jedisPoolConfig.setMaxIdle(20);    // 最大空闲连接
        jedisPoolConfig.setMinIdle(5);     // 最小空闲连接

        if(cluster){
            // 集群模式（携带密码，避免 AUTH 被静默丢弃）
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
        }else if(sentinel){
            // 哨兵模式
            Set<String> sentinelSet = new HashSet<>();
            for (int i = 0; i < host.length; i++) {
                sentinelSet.add(host[i] + ":" + port[i]);
            }
            redisSentinelPool = new JedisSentinelPool(masterName, sentinelSet, jedisPoolConfig, Protocol.DEFAULT_TIMEOUT, password);
        }else{
            // 单节点模式
            redisPool = new JedisPool(jedisPoolConfig, host[0], port[0], Protocol.DEFAULT_TIMEOUT, password);
        }
    }

    public static Jedis getConnection() {
        if(sentinel){
            return redisSentinelPool.getResource();
        }else{
            return redisPool.getResource();
        }
    }

    public static void setValue(String key, String value, int timeoutSec){
        key = getKeyAlias(key);
        if(cluster){
            try{
                redisCluster.setex(key, timeoutSec, value);
            }catch(Exception e){
                logger.error("redisCluster setValue StrWExp: ", e);
            }
        }else{
            try (Jedis jedis = getConnection()) {
                jedis.setex(key, timeoutSec, value);
            }catch(Exception e){
                logger.error("redisPool setValue StrWExp: ", e);
            }
        }
    }

    public static void setValue(String key, String value){
        key = getKeyAlias(key);
        if(cluster){
            try{
                redisCluster.set(key, value);
            }catch(Exception e){
                logger.error("redisCluster setValue Str: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                jedis.set(key, value);
            } catch (Exception e) {
                logger.error("redisPool setValue Str: ", e);
            }
        }
    }

    public static String getString(String key){
        key = getKeyAlias(key);
        if(cluster){
            try{
                return redisCluster.get(key);
            }catch(Exception e){
                logger.error("redisCluster getValue Str: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                return jedis.get(key);
            } catch (Exception e) {
                logger.error("redisPool getValue Str: ", e);
            }
        }
        return null;
    }

    public static boolean hasKey(String key){
        key = getKeyAlias(key);
        if(cluster){
            try{
                return redisCluster.exists(key);
            }catch(Exception e){
                logger.error("redisCluster exists: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                return jedis.exists(key);
            } catch (Exception e) {
                logger.error("redisPool exists: ", e);
            }
        }
        return false;
    }

    public static void deleteKey(String key){
        key = getKeyAlias(key);
        if(cluster){
            try{
                redisCluster.del(key);
            }catch(Exception e){
                logger.error("redisCluster del: ", e);
                throw e;
            }
        }else {
            try (Jedis jedis = getConnection()) {
                jedis.del(key);
            } catch (Exception e) {
                logger.error("redisPool del: ", e);
                throw e;
            }
        }
    }

    public static void setValue(byte[] key, byte[] value, int timeoutSec){
        if(cluster){
            try{
                redisCluster.setex(key, timeoutSec, value);
            }catch(Exception e){
                logger.error("redisCluster setValue byte: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                jedis.setex(key, timeoutSec, value);
            } catch (Exception e) {
                logger.error("redisPool setValue byte: ", e);
            }
        }
    }

    public static boolean setValueIfNotExist(String key, String value){
        Long result = 0L;
        key = getKeyAlias(key);
        if(cluster){
            try{
                result = redisCluster.setnx(key, value);
            }catch(Exception e){
                logger.error("redisCluster setValueIfNotExist str: ", e);
                throw e;
            }
        }else {
            try (Jedis jedis = getConnection()) {
                result = jedis.setnx(key, value);
            } catch (Exception e) {
                logger.error("redisPool setValueIfNotExist str: ", e);
                throw e;
            }
        }
        return result == 1;
    }
    public static boolean setExpire(String key, int sec){
        Long result = 0L;
        key = getKeyAlias(key);
        if(cluster){
            try{
                result = redisCluster.expire(key, sec);
            }catch(Exception e){
                logger.error("redisCluster setExpire: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                result = jedis.expire(key, sec);
            } catch (Exception e) {
                logger.error("redisPool setExpire: ", e);
            }
        }
        return result == 1;
    }

    public static Object getObject(byte[] key){
        if(cluster){
            try{
                return SerializeUtil.unSerialize(redisCluster.get(key));
            }catch(Exception e){
                logger.error("redisCluster getObject: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                return SerializeUtil.unSerialize(jedis.get(key));
            } catch (Exception e) {
                logger.error("redisPool getObject: ", e);
            }
        }
        return null;
    }

    public static boolean hasKey(byte[] key){
        if(cluster){
            try{
                return redisCluster.exists(key);
            }catch(Exception e){
                logger.error("redisCluster exists byte: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                return jedis.exists(key);
            } catch (Exception e) {
                logger.error("redisPool exists byte: ", e);
            }
        }
        return false;
    }

    public static boolean deleteKey(byte[] key){
        Long result = 0L;
        if(cluster){
            try{
                result = redisCluster.del(key);
            }catch(Exception e){
                logger.error("redisCluster del byte: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                result = jedis.del(key);
            } catch (Exception e) {
                logger.error("redisPool del byte: ", e);
            }
        }
        return result == 1;
    }

    public static Long increase(String key){
        Long result = 0L;
        key = getKeyAlias(key);
        if(cluster){
            try{
                result = redisCluster.incr(key);
            }catch(Exception e){
                logger.error("redisCluster increase: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                result = jedis.incr(key);
            } catch (Exception e) {
                logger.error("redisPool increase: ", e);
            }
        }
        return result;
    }

    public static Long decrease(String key){
        Long result = 0L;
        key = getKeyAlias(key);
        if(cluster){
            try{
                result = redisCluster.decr(key);
            }catch(Exception e){
                logger.error("redisCluster decrease: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                result = jedis.decr(key);
            } catch (Exception e) {
                logger.error("redisPool decrease: ", e);
            }
        }
        return result;
    }

    public static void zadd(String key, long score, String value){
        key = getKeyAlias(key);
        if(cluster){
            try{
                redisCluster.zadd(key, score, value);
            }catch(Exception e){
                logger.error("redisCluster zadd: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                jedis.zadd(key, score, value);
            } catch (Exception e) {
                logger.error("redisPool zadd: ", e);
            }
        }
    }

    public static Long zlen(String key){
        key = getKeyAlias(key);
        if(cluster){
            try{
                return redisCluster.zcard(key);
            }catch(Exception e){
                logger.error("redisCluster zlen: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                return jedis.zcard(key);
            } catch (Exception e) {
                logger.error("redisPool zlen: ", e);
            }
        }
        return null;
    }

    public static List<String> zrangeByScore(String key, long from, long to){
        List<String> result = null;
        key = getKeyAlias(key);
        if(cluster){
            try{
                result = redisCluster.zrangeByScore(key, from, to);
            }catch(Exception e){
                logger.error("redisCluster zrangeByScore: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                result = jedis.zrangeByScore(key, from, to);
            } catch (Exception e) {
                logger.error("redisPool zrangeByScore: ", e);
            }
        }
        return result;
    }

    public static long zremrangeByScore(String key, long from, long to){
        long count = 0;
        key = getKeyAlias(key);
        if(cluster){
            try{
                count = redisCluster.zremrangeByScore(key, from, to);
            }catch(Exception e){
                logger.error("redisCluster zremrangeByScore: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                count = jedis.zremrangeByScore(key, from, to);
            } catch (Exception e) {
                logger.error("redisPool zremrangeByScore: ", e);
            }
        }
        return count;
    }

    public static long zrem(String key, String ...items){
        if(items == null || items.length == 0){
            return 0;
        }
        long count = 0;
        key = getKeyAlias(key);
        if(cluster){
            try{
                count = redisCluster.zrem(key, items);
            }catch(Exception e){
                logger.error("redisCluster zrem: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                count = jedis.zrem(key, items);
            } catch (Exception e) {
                logger.error("redisPool zrem: ", e);
            }
        }
        return count;
    }

    public static long llen(String key){
        long count = 0;
        key = getKeyAlias(key);
        if(cluster){
            try{
                count = redisCluster.llen(key);
            }catch(Exception e){
                logger.error("redisCluster llen: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                count = jedis.llen(key);
            } catch (Exception e) {
                logger.error("redisPool llen: ", e);
            }
        }
        return count;
    }

    public static long lpush(String key, String ...items){
        long count = 0;
        key = getKeyAlias(key);
        if(cluster){
            try{
                count = redisCluster.lpush(key, items);
            }catch(Exception e){
                logger.error("redisCluster lpush: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                count = jedis.lpush(key, items);
            } catch (Exception e) {
                logger.error("redisPool lpush: ", e);
            }
        }
        return count;
    }

    public static long rpush(String key, String ...items){
        long count = 0;
        key = getKeyAlias(key);
        if(cluster){
            try{
                count = redisCluster.rpush(key, items);
            }catch(Exception e){
                logger.error("redisCluster rpush: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                count = jedis.rpush(key, items);
            } catch (Exception e) {
                logger.error("redisPool rpush: ", e);
            }
        }
        return count;
    }

    public static String lpop(String key){
        key = getKeyAlias(key);
        if(cluster){
            try{
                return redisCluster.lpop(key);
            }catch(Exception e){
                logger.error("redisCluster lpop: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                return jedis.lpop(key);
            } catch (Exception e) {
                logger.error("redisPool lpop: ", e);
            }
        }
        return null;
    }

    public static String rpop(String key){
        key = getKeyAlias(key);
        if(cluster){
            try{
                return redisCluster.rpop(key);
            }catch(Exception e){
                logger.error("redisCluster rpop: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                return jedis.rpop(key);
            } catch (Exception e) {
                logger.error("redisPool rpop: ", e);
            }
        }
        return null;
    }

    public static List<String> rpop(String key, int count){
        key = getKeyAlias(key);
        if(cluster){
            try{
                return redisCluster.rpop(key, count);
            }catch(Exception e){
                logger.error("redisCluster rpop count: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                return jedis.rpop(key, count);
            } catch (Exception e) {
                logger.error("redisPool rpop count: ", e);
            }
        }
        return null;
    }

    public static List<String> lpop(String key, int count){
        key = getKeyAlias(key);
        if(cluster){
            try{
                return redisCluster.lpop(key, count);
            }catch(Exception e){
                logger.error("redisCluster lpop count: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                return jedis.lpop(key, count);
            } catch (Exception e) {
                logger.error("redisPool lpop count: ", e);
            }
        }
        return null;
    }

    public static void sadd(String key, String ...values){
        key = getKeyAlias(key);
        if(cluster){
            try{
                redisCluster.sadd(key, values);
            }catch(Exception e){
                logger.error("redisCluster sadd: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                jedis.sadd(key, values);
            } catch (Exception e) {
                logger.error("redisPool sadd: ", e);
            }
        }
    }

    public static Set<String> sgetAll(String key){
        key = getKeyAlias(key);
        if(cluster){
            try{
                return redisCluster.smembers(key);
            }catch(Exception e){
                logger.error("redisCluster sgetAll: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                return jedis.smembers(key);
            } catch (Exception e) {
                logger.error("redisPool sgetAll: ", e);
            }
        }
        return null;
    }

    public static String sgetRandom(String key){
        key = getKeyAlias(key);
        if(cluster){
            try{
                return redisCluster.spop(key);
            }catch(Exception e){
                logger.error("redisCluster sgetRandom: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                return jedis.spop(key);
            } catch (Exception e) {
                logger.error("redisPool sgetRandom: ", e);
            }
        }
        return null;
    }

    public static Long slen(String key){
        key = getKeyAlias(key);
        if(cluster){
            try{
                return redisCluster.scard(key);
            }catch(Exception e){
                logger.error("redisCluster slen: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                return jedis.scard(key);
            } catch (Exception e) {
                logger.error("redisPool slen: ", e);
            }
        }
        return null;
    }

    public static Boolean sexist(String key, String item){
        key = getKeyAlias(key);
        if(cluster){
            try{
                return redisCluster.sismember(key, item);
            }catch(Exception e){
                logger.error("redisCluster sexist: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                return jedis.sismember(key, item);
            } catch (Exception e) {
                logger.error("redisPool sexist: ", e);
            }
        }
        return null;
    }

    public static Long smove(String keySrc, String keyDst, String item){
        keySrc = getKeyAlias(keySrc);
        keyDst = getKeyAlias(keyDst);
        if(cluster){
            try{
                return redisCluster.smove(keySrc, keyDst, item);
            }catch(Exception e){
                logger.error("redisCluster smove: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                return jedis.smove(keySrc, keyDst, item);
            } catch (Exception e) {
                logger.error("redisPool smove: ", e);
            }
        }
        return null;
    }

    public static Set<String> sinter(String ...key){
        if(cluster){
            try{
                return redisCluster.sinter(key);
            }catch(Exception e){
                logger.error("redisCluster sinter: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                return jedis.sinter(key);
            } catch (Exception e) {
                logger.error("redisPool sinter: ", e);
            }
        }
        return null;
    }

    public static Long sinterAndStore(String dstKey, String ...key){
        dstKey = getKeyAlias(dstKey);
        if(cluster){
            try{
                return redisCluster.sinterstore(dstKey, key);
           }catch(Exception e){
                logger.error("redisCluster sinterAndStore: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                return jedis.sinterstore(dstKey, key);
            } catch (Exception e) {
                logger.error("redisPool sinterAndStore: ", e);
            }
        }
        return null;
    }

    public static Set<String> sunion(String ...key){
        if(cluster){
            try{
                return redisCluster.sunion(key);
            }catch(Exception e){
                logger.error("redisCluster sunion: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                return jedis.sunion(key);
            } catch (Exception e) {
                logger.error("redisPool sunion: ", e);
            }
        }
        return null;
    }

    public static Long sunionAndStore(String dstKey, String ...key){
        dstKey = getKeyAlias(dstKey);
        if(cluster){
            try{
                return redisCluster.sunionstore(dstKey, key);
            }catch(Exception e){
                logger.error("redisCluster sunionAndStore: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                return jedis.sunionstore(dstKey, key);
            } catch (Exception e) {
                logger.error("redisPool sunionAndStore: ", e);
            }
        }
        return null;
    }

    public static Set<String> sdiff(String ...key){
        if(cluster){
            try{
                return redisCluster.sdiff(key);
            }catch(Exception e){
                logger.error("redisCluster sdiff: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                return jedis.sdiff(key);
            } catch (Exception e) {
                logger.error("redisPool sdiff: ", e);
            }
        }
        return null;
    }

    public static Long sdiffAndStore(String dstKey, String ...key){
        dstKey = getKeyAlias(dstKey);
        if(cluster){
            try{
                return redisCluster.sdiffstore(dstKey, key);
            }catch(Exception e){
                logger.error("redisCluster sdiffAndStore: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                return jedis.sdiffstore(dstKey, key);
            } catch (Exception e) {
                logger.error("redisPool sdiffAndStore: ", e);
            }
        }
        return null;
    }

    public static long srem(String key, String ...items){
        if(items == null || items.length == 0){
            return 0;
        }
        long count = 0;
        key = getKeyAlias(key);
        if(cluster){
            try{
                count = redisCluster.srem(key, items);
            }catch(Exception e){
                logger.error("redisCluster srem: ", e);
            }
        }else {
            try (Jedis jedis = getConnection()) {
                count = jedis.srem(key, items);
            } catch (Exception e) {
                logger.error("redisPool srem: ", e);
            }
        }
        return count;
    }

    public static Long getLong(String key){
        String v = getString(key);
        if(v == null){
            return null;
        }else{
            return Long.valueOf(v);
        }
    }

    public static Integer getInteger(String key){
        String v = getString(key);
        if(v == null){
            return null;
        }else{
            return Integer.valueOf(v);
        }
    }

    public static int getInt(String key){
        Integer v = getInteger(key);
        if(v == null){
            return 0;
        }else{
            return v;
        }
    }

    private static Consumer onStopCallback;
    public static void setOnStopCallback(Consumer onStopCallback){
        RedisUtil.onStopCallback = onStopCallback;
    }

    @PreDestroy
    public static void onStop(){
        if(!enabled){
            return;
        }
        try {
            if(onStopCallback != null){
                onStopCallback.accept(null);
            }
        }catch (Exception ex){
            logger.error("Error in onStopCallback: ", ex);
        }
        try {
            if (cluster && redisCluster != null){
                redisCluster.close();
                redisCluster = null;
            }else if(sentinel && redisSentinelPool != null){
                redisSentinelPool.close();
                redisSentinelPool = null;
            }else if(redisPool != null){
                redisPool.close();
                redisPool = null;
            }
        } catch (Exception e) {
            logger.error("Error closing Redis connections: ", e);
        }
    }
}
