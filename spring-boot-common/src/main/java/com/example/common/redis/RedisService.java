package com.example.common.redis;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * Redis 服务类
 * 封装 Redis 常用操作
 *
 * @author example
 */
@Service
public class RedisService {

    private static final Logger log = LoggerFactory.getLogger(RedisService.class);

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    // ============================== 通用操作 ==============================

    /**
     * 设置过期时间
     *
     * @param key  键
     * @param time 过期时间（秒）
     * @return 是否成功
     */
    public Boolean expire(String key, long time) {
        try {
            if (time > 0) {
                redisTemplate.expire(key, time, TimeUnit.SECONDS);
            }
            return true;
        } catch (Exception e) {
            log.error("设置过期时间失败，key: {}", key, e);
            return false;
        }
    }

    /**
     * 获取过期时间
     *
     * @param key 键
     * @return 过期时间（秒）
     */
    public Long getExpire(String key) {
        return redisTemplate.getExpire(key, TimeUnit.SECONDS);
    }

    /**
     * 判断 key 是否存在
     *
     * @param key 键
     * @return 是否存在
     */
    public Boolean hasKey(String key) {
        try {
            return redisTemplate.hasKey(key);
        } catch (Exception e) {
            log.error("判断key是否存在失败，key: {}", key, e);
            return false;
        }
    }

    /**
     * 删除缓存
     *
     * @param key 键，可以传多个
     */
    public void delete(String... key) {
        if (key != null && key.length > 0) {
            if (key.length == 1) {
                redisTemplate.delete(key[0]);
            } else {
                redisTemplate.delete(Arrays.asList(key));
            }
        }
    }

    // ============================== String 操作 ==============================

    /**
     * 获取缓存
     *
     * @param key 键
     * @return 值
     */
    public Object get(String key) {
        return key == null ? null : redisTemplate.opsForValue().get(key);
    }

    /**
     * 设置缓存
     *
     * @param key   键
     * @param value 值
     * @return 是否成功
     */
    public Boolean set(String key, Object value) {
        try {
            redisTemplate.opsForValue().set(key, value);
            return true;
        } catch (Exception e) {
            log.error("设置缓存失败，key: {}", key, e);
            return false;
        }
    }

    /**
     * 设置缓存并设置过期时间
     *
     * @param key   键
     * @param value 值
     * @param time  过期时间（秒），time <= 0 表示永不过期
     * @return 是否成功
     */
    public Boolean set(String key, Object value, long time) {
        try {
            if (time > 0) {
                redisTemplate.opsForValue().set(key, value, time, TimeUnit.SECONDS);
            } else {
                set(key, value);
            }
            return true;
        } catch (Exception e) {
            log.error("设置缓存失败，key: {}", key, e);
            return false;
        }
    }

    /**
     * 递增
     *
     * @param key   键
     * @param delta 递增因子（大于0）
     * @return 递增后的值
     */
    public Long increment(String key, long delta) {
        if (delta < 0) {
            throw new IllegalArgumentException("递增因子必须大于0");
        }
        return redisTemplate.opsForValue().increment(key, delta);
    }

    /**
     * 递减
     *
     * @param key   键
     * @param delta 递减因子（大于0）
     * @return 递减后的值
     */
    public Long decrement(String key, long delta) {
        if (delta < 0) {
            throw new IllegalArgumentException("递减因子必须大于0");
        }
        return redisTemplate.opsForValue().decrement(key, delta);
    }

    // ============================== Hash 操作 ==============================

    /**
     * 获取 Hash 中的值
     *
     * @param key  键
     * @param item 项
     * @return 值
     */
    public Object hGet(String key, String item) {
        return redisTemplate.opsForHash().get(key, item);
    }

    /**
     * 获取 Hash 中所有键值对
     *
     * @param key 键
     * @return 对应的多个键值
     */
    public Map<Object, Object> hGetAll(String key) {
        return redisTemplate.opsForHash().entries(key);
    }

    /**
     * 设置 Hash
     *
     * @param key 键
     * @param map 对应多个键值
     * @return 是否成功
     */
    public Boolean hSetAll(String key, Map<String, Object> map) {
        try {
            redisTemplate.opsForHash().putAll(key, map);
            return true;
        } catch (Exception e) {
            log.error("设置Hash失败，key: {}", key, e);
            return false;
        }
    }

    /**
     * 设置 Hash 并设置过期时间
     *
     * @param key  键
     * @param map  对应多个键值
     * @param time 过期时间（秒）
     * @return 是否成功
     */
    public Boolean hSetAll(String key, Map<String, Object> map, long time) {
        try {
            redisTemplate.opsForHash().putAll(key, map);
            if (time > 0) {
                expire(key, time);
            }
            return true;
        } catch (Exception e) {
            log.error("设置Hash失败，key: {}", key, e);
            return false;
        }
    }

    /**
     * 向 Hash 中放入数据
     *
     * @param key   键
     * @param item  项
     * @param value 值
     * @return 是否成功
     */
    public Boolean hSet(String key, String item, Object value) {
        try {
            redisTemplate.opsForHash().put(key, item, value);
            return true;
        } catch (Exception e) {
            log.error("设置Hash项失败，key: {}, item: {}", key, item, e);
            return false;
        }
    }

    /**
     * 向 Hash 中放入数据并设置过期时间
     *
     * @param key   键
     * @param item  项
     * @param value 值
     * @param time  过期时间（秒）
     * @return 是否成功
     */
    public Boolean hSet(String key, String item, Object value, long time) {
        try {
            redisTemplate.opsForHash().put(key, item, value);
            if (time > 0) {
                expire(key, time);
            }
            return true;
        } catch (Exception e) {
            log.error("设置Hash项失败，key: {}, item: {}", key, item, e);
            return false;
        }
    }

    /**
     * 删除 Hash 中的值
     *
     * @param key  键
     * @param item 项，可以传多个
     */
    public void hDelete(String key, Object... item) {
        redisTemplate.opsForHash().delete(key, item);
    }

    /**
     * 判断 Hash 中是否有该项的值
     *
     * @param key  键
     * @param item 项
     * @return 是否存在
     */
    public Boolean hHasKey(String key, String item) {
        return redisTemplate.opsForHash().hasKey(key, item);
    }

    /**
     * Hash 递增
     *
     * @param key   键
     * @param item  项
     * @param delta 递增因子（大于0）
     * @return 递增后的值
     */
    public Double hIncrement(String key, String item, double delta) {
        return redisTemplate.opsForHash().increment(key, item, delta);
    }

    // ============================== Set 操作 ==============================

    /**
     * 根据 key 获取 Set 中的所有值
     *
     * @param key 键
     * @return Set 集合
     */
    public Set<Object> sGet(String key) {
        try {
            return redisTemplate.opsForSet().members(key);
        } catch (Exception e) {
            log.error("获取Set失败，key: {}", key, e);
            return null;
        }
    }

    /**
     * 根据 value 从 Set 中查询是否存在
     *
     * @param key   键
     * @param value 值
     * @return 是否存在
     */
    public Boolean sHasKey(String key, Object value) {
        try {
            return redisTemplate.opsForSet().isMember(key, value);
        } catch (Exception e) {
            log.error("判断Set是否存在失败，key: {}", key, e);
            return false;
        }
    }

    /**
     * 将数据放入 Set 缓存
     *
     * @param key    键
     * @param values 值，可以传多个
     * @return 成功个数
     */
    public Long sSet(String key, Object... values) {
        try {
            return redisTemplate.opsForSet().add(key, values);
        } catch (Exception e) {
            log.error("设置Set失败，key: {}", key, e);
            return 0L;
        }
    }

    /**
     * 将数据放入 Set 缓存并设置过期时间
     *
     * @param key    键
     * @param time   过期时间（秒）
     * @param values 值，可以传多个
     * @return 是否成功
     */
    public Boolean sSetAndTime(String key, long time, Object... values) {
        try {
            redisTemplate.opsForSet().add(key, values);
            if (time > 0) {
                expire(key, time);
            }
            return true;
        } catch (Exception e) {
            log.error("设置Set失败，key: {}", key, e);
            return false;
        }
    }

    /**
     * 获取 Set 缓存的长度
     *
     * @param key 键
     * @return 长度
     */
    public Long sGetSetSize(String key) {
        try {
            return redisTemplate.opsForSet().size(key);
        } catch (Exception e) {
            log.error("获取Set长度失败，key: {}", key, e);
            return 0L;
        }
    }

    /**
     * 移除 Set 中的值
     *
     * @param key    键
     * @param values 值，可以传多个
     * @return 移除个数
     */
    public Long sRemove(String key, Object... values) {
        try {
            return redisTemplate.opsForSet().remove(key, values);
        } catch (Exception e) {
            log.error("移除Set值失败，key: {}", key, e);
            return 0L;
        }
    }

    // ============================== List 操作 ==============================

    /**
     * 获取 List 缓存的内容
     *
     * @param key   键
     * @param start 开始位置
     * @param end   结束位置，0 到 -1 表示所有值
     * @return List 集合
     */
    public List<Object> lGet(String key, long start, long end) {
        try {
            return redisTemplate.opsForList().range(key, start, end);
        } catch (Exception e) {
            log.error("获取List失败，key: {}", key, e);
            return null;
        }
    }

    /**
     * 获取 List 缓存的长度
     *
     * @param key 键
     * @return 长度
     */
    public Long lGetListSize(String key) {
        try {
            return redisTemplate.opsForList().size(key);
        } catch (Exception e) {
            log.error("获取List长度失败，key: {}", key, e);
            return 0L;
        }
    }

    /**
     * 通过索引获取 List 中的值
     *
     * @param key   键
     * @param index 索引，index >= 0 时，0 表示第一个元素，1 表示第二个元素；index < 0 时，-1 表示最后一个元素
     * @return 值
     */
    public Object lGetIndex(String key, long index) {
        try {
            return redisTemplate.opsForList().index(key, index);
        } catch (Exception e) {
            log.error("获取List索引值失败，key: {}", key, e);
            return null;
        }
    }

    /**
     * 将数据放入 List 缓存
     *
     * @param key   键
     * @param value 值
     * @return 是否成功
     */
    public Boolean lSet(String key, Object value) {
        try {
            redisTemplate.opsForList().rightPush(key, value);
            return true;
        } catch (Exception e) {
            log.error("设置List失败，key: {}", key, e);
            return false;
        }
    }

    /**
     * 将数据放入 List 缓存并设置过期时间
     *
     * @param key   键
     * @param value 值
     * @param time  过期时间（秒）
     * @return 是否成功
     */
    public Boolean lSet(String key, Object value, long time) {
        try {
            redisTemplate.opsForList().rightPush(key, value);
            if (time > 0) {
                expire(key, time);
            }
            return true;
        } catch (Exception e) {
            log.error("设置List失败，key: {}", key, e);
            return false;
        }
    }

    /**
     * 将 List 放入缓存
     *
     * @param key   键
     * @param value List 集合
     * @return 是否成功
     */
    public Boolean lSet(String key, List<Object> value) {
        try {
            redisTemplate.opsForList().rightPushAll(key, value);
            return true;
        } catch (Exception e) {
            log.error("设置List失败，key: {}", key, e);
            return false;
        }
    }

    /**
     * 将 List 放入缓存并设置过期时间
     *
     * @param key   键
     * @param value List 集合
     * @param time  过期时间（秒）
     * @return 是否成功
     */
    public Boolean lSet(String key, List<Object> value, long time) {
        try {
            redisTemplate.opsForList().rightPushAll(key, value);
            if (time > 0) {
                expire(key, time);
            }
            return true;
        } catch (Exception e) {
            log.error("设置List失败，key: {}", key, e);
            return false;
        }
    }

    /**
     * 根据索引修改 List 中的某条数据
     *
     * @param key   键
     * @param index 索引
     * @param value 值
     * @return 是否成功
     */
    public Boolean lUpdateIndex(String key, long index, Object value) {
        try {
            redisTemplate.opsForList().set(key, index, value);
            return true;
        } catch (Exception e) {
            log.error("更新List索引值失败，key: {}", key, e);
            return false;
        }
    }

    /**
     * 移除 List 中 N 个值为 value 的元素
     *
     * @param key   键
     * @param count 移除个数
     * @param value 值
     * @return 移除个数
     */
    public Long lRemove(String key, long count, Object value) {
        try {
            return redisTemplate.opsForList().remove(key, count, value);
        } catch (Exception e) {
            log.error("移除List值失败，key: {}", key, e);
            return 0L;
        }
    }
}