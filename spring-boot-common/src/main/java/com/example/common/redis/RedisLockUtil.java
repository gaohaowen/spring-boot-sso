package com.example.common.redis;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Redis 分布式锁工具类
 * 基于 Redis SETNX 实现的分布式锁
 *
 * @author example
 */
@Component
public class RedisLockUtil {

    private static final Logger log = LoggerFactory.getLogger(RedisLockUtil.class);

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 锁前缀
     */
    private static final String LOCK_PREFIX = "lock:";

    /**
     * 默认锁过期时间（秒）
     */
    private static final long DEFAULT_EXPIRE_TIME = 30L;

    /**
     * 默认等待时间（毫秒）
     */
    private static final long DEFAULT_WAIT_TIME = 3000L;

    /**
     * 尝试获取锁
     * 使用 SETNX 命令实现，具有原子性
     *
     * @param key    锁的键
     * @param value  锁的值（建议使用 UUID，用于标识锁的持有者）
     * @param expire 锁过期时间（秒）
     * @return 是否获取成功
     */
    public Boolean tryLock(String key, String value, long expire) {
        String lockKey = LOCK_PREFIX + key;
        try {
            Boolean result = redisTemplate.opsForValue()
                    .setIfAbsent(lockKey, value, expire, TimeUnit.SECONDS);
            if (Boolean.TRUE.equals(result)) {
                log.debug("获取锁成功，key: {}", lockKey);
                return true;
            }
            log.debug("获取锁失败，key: {}", lockKey);
            return false;
        } catch (Exception e) {
            log.error("获取锁异常，key: {}", lockKey, e);
            return false;
        }
    }

    /**
     * 尝试获取锁（使用默认过期时间）
     *
     * @param key   锁的键
     * @param value 锁的值
     * @return 是否获取成功
     */
    public Boolean tryLock(String key, String value) {
        return tryLock(key, value, DEFAULT_EXPIRE_TIME);
    }

    /**
     * 尝试获取锁（自动生成锁的值）
     *
     * @param key    锁的键
     * @param expire 锁过期时间（秒）
     * @return 锁的值（用于释放锁），获取失败返回 null
     */
    public String tryLock(String key, long expire) {
        String value = UUID.randomUUID().toString();
        if (Boolean.TRUE.equals(tryLock(key, value, expire))) {
            return value;
        }
        return null;
    }

    /**
     * 尝试获取锁（带等待时间）
     * 在等待时间内不断尝试获取锁
     *
     * @param key      锁的键
     * @param value    锁的值
     * @param expire   锁过期时间（秒）
     * @param waitTime 等待时间（毫秒）
     * @return 是否获取成功
     */
    public Boolean tryLock(String key, String value, long expire, long waitTime) {
        String lockKey = LOCK_PREFIX + key;
        long startTime = System.currentTimeMillis();
        long retryInterval = 100L; // 重试间隔（毫秒）

        while (true) {
            try {
                Boolean result = redisTemplate.opsForValue()
                        .setIfAbsent(lockKey, value, expire, TimeUnit.SECONDS);
                if (Boolean.TRUE.equals(result)) {
                    log.debug("获取锁成功，key: {}", lockKey);
                    return true;
                }

                // 检查是否超时
                if (System.currentTimeMillis() - startTime >= waitTime) {
                    log.debug("获取锁超时，key: {}", lockKey);
                    return false;
                }

                // 等待后重试
                Thread.sleep(retryInterval);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                log.error("获取锁被中断，key: {}", lockKey, e);
                return false;
            } catch (Exception e) {
                log.error("获取锁异常，key: {}", lockKey, e);
                return false;
            }
        }
    }

    /**
     * 尝试获取锁（带默认等待时间）
     *
     * @param key   锁的键
     * @param value 锁的值
     * @return 是否获取成功
     */
    public Boolean tryLockWithWait(String key, String value) {
        return tryLock(key, value, DEFAULT_EXPIRE_TIME, DEFAULT_WAIT_TIME);
    }

    /**
     * 释放锁
     * 使用 Lua 脚本保证原子性，只有锁的持有者才能释放锁
     *
     * @param key   锁的键
     * @param value 锁的值
     * @return 是否释放成功
     */
    @SuppressWarnings("unchecked")
    public Boolean releaseLock(String key, String value) {
        String lockKey = LOCK_PREFIX + key;
        String luaScript = "if redis.call('get', KEYS[1]) == ARGV[1] then " +
                "return redis.call('del', KEYS[1]) " +
                "else " +
                "return 0 " +
                "end";

        try {
            // 使用 RedisTemplate 的 execute 方法执行 Lua 脚本
            DefaultRedisScript<Long> redisScript = new DefaultRedisScript<>();
            redisScript.setScriptText(luaScript);
            redisScript.setResultType(Long.class);
            
            Long result = redisTemplate.execute(
                    redisScript,
                    Collections.singletonList(lockKey),
                    value
            );

            if (result != null && result == 1L) {
                log.debug("释放锁成功，key: {}", lockKey);
                return true;
            }
            log.debug("释放锁失败，key: {}，可能已被其他线程释放或已过期", lockKey);
            return false;
        } catch (Exception e) {
            log.error("释放锁异常，key: {}", lockKey, e);
            return false;
        }
    }

    /**
     * 检查锁是否存在
     *
     * @param key 锁的键
     * @return 是否存在
     */
    public Boolean isLocked(String key) {
        String lockKey = LOCK_PREFIX + key;
        try {
            return redisTemplate.hasKey(lockKey);
        } catch (Exception e) {
            log.error("检查锁状态异常，key: {}", lockKey, e);
            return false;
        }
    }

    /**
     * 获取锁的剩余过期时间
     *
     * @param key 锁的键
     * @return 剩余过期时间（秒），-1 表示永不过期，-2 表示不存在
     */
    public Long getLockTTL(String key) {
        String lockKey = LOCK_PREFIX + key;
        try {
            return redisTemplate.getExpire(lockKey, TimeUnit.SECONDS);
        } catch (Exception e) {
            log.error("获取锁TTL异常，key: {}", lockKey, e);
            return -2L;
        }
    }

    /**
     * 强制释放锁（谨慎使用）
     * 不检查锁的持有者，直接删除
     *
     * @param key 锁的键
     * @return 是否释放成功
     */
    public Boolean forceReleaseLock(String key) {
        String lockKey = LOCK_PREFIX + key;
        try {
            Boolean result = redisTemplate.delete(lockKey);
            log.debug("强制释放锁，key: {}，结果: {}", lockKey, result);
            return result;
        } catch (Exception e) {
            log.error("强制释放锁异常，key: {}", lockKey, e);
            return false;
        }
    }
}