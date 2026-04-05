package org.example.user.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * Redis 服务工具类
 * 
 * 作用：封装常用的 Redis 操作，提供更易用的 API
 * 
 * 为什么需要这个类？
 * 1. RedisTemplate 功能强大但 API 较底层，封装后更易用
 * 2. 集中管理 Redis 操作，便于维护和扩展
 * 3. 可以添加日志、异常处理等通用逻辑
 * 
 * 使用场景：
 * - 手动操作 Redis（不使用 @Cacheable 注解时）
 * - 需要更灵活控制缓存逻辑时
 * - 实现分布式锁、计数器等高级功能
 */
@Service
public class RedisService {

    /**
     * 注入 RedisTemplate（操作对象类型数据）
     * 用于存储 Java 对象（自动序列化为 JSON）
     */
    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 注入 StringRedisTemplate（操作字符串类型数据）
     * 专门用于操作 String 类型，性能更好
     */
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    // ============================ String 类型操作 ============================

    /**
     * 设置字符串值
     * 
     * 使用场景：
     * - 存储简单的键值对
     * - 计数器（配合 increment 使用）
     * 
     * @param key   键
     * @param value 值
     */
    public void set(String key, String value) {
        stringRedisTemplate.opsForValue().set(key, value);
    }

    /**
     * 设置字符串值，带过期时间
     * 
     * 使用场景：
     * - 短信验证码（5分钟过期）
     * - 登录 Token（2小时过期）
     * 
     * @param key     键
     * @param value   值
     * @param timeout 过期时间
     * @param unit    时间单位
     */
    public void set(String key, String value, long timeout, TimeUnit unit) {
        stringRedisTemplate.opsForValue().set(key, value, timeout, unit);
    }

    /**
     * 获取字符串值
     * 
     * @param key 键
     * @return 值，如果不存在返回 null
     */
    public String get(String key) {
        return stringRedisTemplate.opsForValue().get(key);
    }

    /**
     * 删除键
     * 
     * @param key 键
     * @return 是否删除成功
     */
    public Boolean delete(String key) {
        return stringRedisTemplate.delete(key);
    }

    /**
     * 批量删除键
     * 
     * @param keys 键集合
     * @return 删除的数量
     */
    public Long delete(Collection<String> keys) {
        return stringRedisTemplate.delete(keys);
    }

    /**
     * 判断键是否存在
     * 
     * @param key 键
     * @return 是否存在
     */
    public Boolean hasKey(String key) {
        return stringRedisTemplate.hasKey(key);
    }

    /**
     * 设置过期时间
     * 
     * @param key     键
     * @param timeout 过期时间
     * @param unit    时间单位
     * @return 是否设置成功
     */
    public Boolean expire(String key, long timeout, TimeUnit unit) {
        return stringRedisTemplate.expire(key, timeout, unit);
    }

    /**
     * 获取过期时间
     * 
     * @param key 键
     * @return 剩余时间（秒），-1 表示永不过期，-2 表示已过期
     */
    public Long getExpire(String key) {
        return stringRedisTemplate.getExpire(key);
    }

    // ============================ 计数器操作 ============================

    /**
     * 递增（原子操作）
     * 
     * 使用场景：
     * - 文章阅读量统计
     * - 接口限流计数
     * - 生成唯一 ID
     * 
     * @param key   键
     * @param delta 增量
     * @return 增加后的值
     */
    public Long increment(String key, long delta) {
        return stringRedisTemplate.opsForValue().increment(key, delta);
    }

    /**
     * 递减（原子操作）
     * 
     * @param key   键
     * @param delta 减量
     * @return 减少后的值
     */
    public Long decrement(String key, long delta) {
        return stringRedisTemplate.opsForValue().decrement(key, delta);
    }

    // ============================ Hash 类型操作 ============================

    /**
     * 设置 Hash 值
     * 
     * 使用场景：
     * - 存储对象（比 JSON 更灵活，可以单独修改某个字段）
     * - 购物车（key=用户ID, field=商品ID, value=数量）
     * 
     * @param key   键
     * @param field 字段
     * @param value 值
     */
    public void hSet(String key, String field, Object value) {
        redisTemplate.opsForHash().put(key, field, value);
    }

    /**
     * 批量设置 Hash 值
     * 
     * @param key 键
     * @param map 字段值映射
     */
    public void hSetAll(String key, Map<String, Object> map) {
        redisTemplate.opsForHash().putAll(key, map);
    }

    /**
     * 获取 Hash 值
     * 
     * @param key   键
     * @param field 字段
     * @return 值
     */
    public Object hGet(String key, String field) {
        return redisTemplate.opsForHash().get(key, field);
    }

    /**
     * 获取整个 Hash
     * 
     * @param key 键
     * @return 字段值映射
     */
    public Map<Object, Object> hGetAll(String key) {
        return redisTemplate.opsForHash().entries(key);
    }

    /**
     * 删除 Hash 字段
     * 
     * @param key    键
     * @param fields 字段数组
     * @return 删除的数量
     */
    public Long hDelete(String key, Object... fields) {
        return redisTemplate.opsForHash().delete(key, fields);
    }

    /**
     * 判断 Hash 字段是否存在
     * 
     * @param key   键
     * @param field 字段
     * @return 是否存在
     */
    public Boolean hHasKey(String key, String field) {
        return redisTemplate.opsForHash().hasKey(key, field);
    }

    // ============================ List 类型操作 ============================

    /**
     * 从左侧推入列表（头部）
     * 
     * 使用场景：
     * - 最新消息列表（新消息在头部）
     * - 任务队列
     * 
     * @param key   键
     * @param value 值
     * @return 列表长度
     */
    public Long lPush(String key, Object value) {
        return redisTemplate.opsForList().leftPush(key, value);
    }

    /**
     * 从右侧推入列表（尾部）
     * 
     * @param key   键
     * @param value 值
     * @return 列表长度
     */
    public Long rPush(String key, Object value) {
        return redisTemplate.opsForList().rightPush(key, value);
    }

    /**
     * 从左侧弹出列表（头部）
     * 
     * @param key 键
     * @return 值
     */
    public Object lPop(String key) {
        return redisTemplate.opsForList().leftPop(key);
    }

    /**
     * 从右侧弹出列表（尾部）
     * 
     * @param key 键
     * @return 值
     */
    public Object rPop(String key) {
        return redisTemplate.opsForList().rightPop(key);
    }

    /**
     * 获取列表范围
     * 
     * @param key   键
     * @param start 开始索引（0 开始）
     * @param end   结束索引（-1 表示到最后）
     * @return 值列表
     */
    public List<Object> lRange(String key, long start, long end) {
        return redisTemplate.opsForList().range(key, start, end);
    }

    /**
     * 获取列表长度
     * 
     * @param key 键
     * @return 长度
     */
    public Long lSize(String key) {
        return redisTemplate.opsForList().size(key);
    }

    // ============================ Set 类型操作 ============================

    /**
     * 添加 Set 成员
     * 
     * 使用场景：
     * - 用户关注列表
     * - IP 黑名单
     * - 标签系统
     * 
     * @param key    键
     * @param values 成员值
     * @return 添加的数量
     */
    public Long sAdd(String key, Object... values) {
        return redisTemplate.opsForSet().add(key, values);
    }

    /**
     * 获取 Set 所有成员
     * 
     * @param key 键
     * @return 成员集合
     */
    public Set<Object> sMembers(String key) {
        return redisTemplate.opsForSet().members(key);
    }

    /**
     * 判断是否是 Set 成员
     * 
     * @param key   键
     * @param value 值
     * @return 是否是成员
     */
    public Boolean sIsMember(String key, Object value) {
        return redisTemplate.opsForSet().isMember(key, value);
    }

    /**
     * 获取 Set 大小
     * 
     * @param key 键
     * @return 大小
     */
    public Long sSize(String key) {
        return redisTemplate.opsForSet().size(key);
    }

    /**
     * 删除 Set 成员
     * 
     * @param key    键
     * @param values 成员值
     * @return 删除的数量
     */
    public Long sRemove(String key, Object... values) {
        return redisTemplate.opsForSet().remove(key, values);
    }

    // ============================ 对象操作 ============================

    /**
     * 存储对象（自动序列化为 JSON）
     * 
     * @param key   键
     * @param value 对象
     */
    public void setObject(String key, Object value) {
        redisTemplate.opsForValue().set(key, value);
    }

    /**
     * 存储对象，带过期时间
     * 
     * @param key     键
     * @param value   对象
     * @param timeout 过期时间
     * @param unit    时间单位
     */
    public void setObject(String key, Object value, long timeout, TimeUnit unit) {
        redisTemplate.opsForValue().set(key, value, timeout, unit);
    }

    /**
     * 获取对象
     * 
     * @param key 键
     * @return 对象
     */
    public Object getObject(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    // ============================ 分布式锁（简单实现） ============================

    /**
     * 尝试获取分布式锁
     * 
     * 原理：使用 setnx（set if not exists）命令
     * 如果 key 不存在则设置成功，返回 true（获取锁成功）
     * 如果 key 已存在则设置失败，返回 false（获取锁失败）
     * 
     * 注意：这是简单实现，生产环境建议使用 Redisson
     * 
     * @param lockKey 锁的键
     * @param value   锁的值（通常用 UUID，用于释放锁时验证）
     * @param expire  过期时间（秒）
     * @return 是否获取成功
     */
    public Boolean tryLock(String lockKey, String value, long expire) {
        Boolean success = stringRedisTemplate.opsForValue()
            .setIfAbsent(lockKey, value, expire, TimeUnit.SECONDS);
        return Boolean.TRUE.equals(success);
    }

    /**
     * 释放分布式锁
     * 
     * @param lockKey 锁的键
     * @param value   锁的值（验证身份，防止误删别人的锁）
     * @return 是否释放成功
     */
    public Boolean unlock(String lockKey, String value) {
        String currentValue = stringRedisTemplate.opsForValue().get(lockKey);
        if (value.equals(currentValue)) {
            return stringRedisTemplate.delete(lockKey);
        }
        return false;
    }
}
