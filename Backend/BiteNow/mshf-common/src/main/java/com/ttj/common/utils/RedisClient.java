package com.ttj.common.utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.ttj.common.redisClass.RedisData;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class RedisClient {

    private final StringRedisTemplate stringRedisTemplate;

    public RedisClient(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    // ====================== String 基础 ======================
    public void set(String key, Object value, Long time, TimeUnit unit) {
        stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(value), time, unit);
    }

    // 不带过期
    public void set(String key, Object value) {
        stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(value));
    }

    // 获取，自动转对象
    public <T> T get(String key, Class<T> clazz) {
        String json = stringRedisTemplate.opsForValue().get(key);
        if (StrUtil.isBlank(json)) {
            return null;
        }
        return JSONUtil.toBean(json, clazz);
    }

    // 获取，转 List
    public <T> List<T> getList(String key, Class<T> clazz) {
        String json = stringRedisTemplate.opsForValue().get(key);
        if (StrUtil.isBlank(json)) {
            return new ArrayList<>();
        }
        return JSONUtil.toList(json, clazz);
    }

    // 逻辑过期
    public void setWithLogicalExpire(String key, Object value, Long time, TimeUnit unit) {
        RedisData redisData = new RedisData();
        redisData.setData(value);
        redisData.setExpireTime(LocalDateTime.now().plusSeconds(unit.toSeconds(time)));
        stringRedisTemplate.opsForValue().set(key, JSONUtil.toJsonStr(redisData), time, unit);
    }

    // ====================== 删除、存在判断、过期 ======================
    /**
     * 删除key（你之前调用的就是这个，方法名是 delete，不是 del）
     */
    public Boolean delete(String key) {
        if (StrUtil.isBlank(key)) {
            return false;
        }
        return stringRedisTemplate.delete(key);
    }

    /**
     * 兼容简写别名 del，方便你写代码，可选
     */
    public Boolean del(String key) {
        return delete(key);
    }

    public Boolean hasKey(String key) {
        if (StrUtil.isBlank(key)) {
            return false;
        }
        return stringRedisTemplate.hasKey(key);
    }

    // 设置过期
    public Boolean expire(String key, Long time, TimeUnit unit) {
        if (StrUtil.isBlank(key) || time == null || time <= 0) {
            return false;
        }
        return stringRedisTemplate.expire(key, time, unit);
    }

    // 获取剩余过期时间
    public Long getExpire(String key, TimeUnit unit) {
        if (StrUtil.isBlank(key)) {
            return -1L;
        }
        return stringRedisTemplate.getExpire(key, unit);
    }

    // ====================== 自增自减（计数器） ======================
    public Long incr(String key) {
        return stringRedisTemplate.opsForValue().increment(key);
    }

    public Long incr(String key, long delta) {
        return stringRedisTemplate.opsForValue().increment(key, delta);
    }

    public Long decr(String key) {
        return stringRedisTemplate.opsForValue().decrement(key);
    }

    public Long decr(String key, long delta) {
        return stringRedisTemplate.opsForValue().decrement(key, delta);
    }

    // ====================== Hash（正好适配你的购物车） ======================
    // hset：单个 field
    public void hSet(String key, String field, Object value) {
        stringRedisTemplate.opsForHash().put(key, field, JSONUtil.toJsonStr(value));
    }

    // hset + 设置过期
    public void hSet(String key, String field, Object value, Long time, TimeUnit unit) {
        hSet(key, field, value);
        stringRedisTemplate.expire(key, time, unit);
    }

    // hget，自动转对象
    public <T> T hGet(String key, String field, Class<T> clazz) {
        Object obj = stringRedisTemplate.opsForHash().get(key, field);
        if (obj == null) {
            return null;
        }
        return JSONUtil.toBean((String) obj, clazz);
    }

    // 批量 put hash
    public void hPutAll(String key, Map<String, Object> map) {
        if (map == null || map.isEmpty()) {
            return;
        }
        Map<String, String> jsonMap = new HashMap<>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            jsonMap.put(entry.getKey(), JSONUtil.toJsonStr(entry.getValue()));
        }
        stringRedisTemplate.opsForHash().putAll(key, jsonMap);
    }

    public void hPutAll(String key, Map<String, Object> map, Long time, TimeUnit unit) {
        hPutAll(key, map);
        stringRedisTemplate.expire(key, time, unit);
    }

    // 获取整个 hash，返回 value list
    public <T> List<T> hGetAllValues(String key, Class<T> clazz) {
        List<Object> values = stringRedisTemplate.opsForHash().values(key);
        List<T> res = new ArrayList<>();
        if (values == null || values.isEmpty()) {
            return res;
        }
        for (Object val : values) {
            res.add(JSONUtil.toBean((String) val, clazz));
        }
        return res;
    }

    // 删除 hash 的某个 field
    public Long hDel(String key, Object... fields) {
        if (StrUtil.isBlank(key) || fields == null || fields.length == 0) {
            return 0L;
        }
        return stringRedisTemplate.opsForHash().delete(key, fields);
    }

    // 判断 hash 里面有没有 field
    public Boolean hHasKey(String key, String field) {
        if (StrUtil.isBlank(key) || StrUtil.isBlank(field)) {
            return false;
        }
        return stringRedisTemplate.opsForHash().hasKey(key, field);
    }

    // hash 自增（购物车数量增减很适合）
    public Long hIncr(String key, String field, long delta) {
        return stringRedisTemplate.opsForHash().increment(key, field, delta);
    }

    // ====================== List ======================
    public void lPush(String key, Object value) {
        stringRedisTemplate.opsForList().leftPush(key, JSONUtil.toJsonStr(value));
    }

    public void rPush(String key, Object value) {
        stringRedisTemplate.opsForList().rightPush(key, JSONUtil.toJsonStr(value));
    }

    public <T> T lPop(String key, Class<T> clazz) {
        String json = stringRedisTemplate.opsForList().leftPop(key);
        if (StrUtil.isBlank(json)) return null;
        return JSONUtil.toBean(json, clazz);
    }

    public <T> T rPop(String key, Class<T> clazz) {
        String json = stringRedisTemplate.opsForList().rightPop(key);
        if (StrUtil.isBlank(json)) return null;
        return JSONUtil.toBean(json, clazz);
    }

    // ====================== Set ======================
    public void sAdd(String key, Object... values) {
        for (Object v : values) {
            stringRedisTemplate.opsForSet().add(key, JSONUtil.toJsonStr(v));
        }
    }

    public Long sRemove(String key, Object... values) {
        long count = 0;
        for (Object v : values) {
            count += stringRedisTemplate.opsForSet().remove(key, JSONUtil.toJsonStr(v));
        }
        return count;
    }
}
