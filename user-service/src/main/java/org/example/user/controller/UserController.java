package org.example.user.controller;

import org.example.user.entity.User;
import org.example.user.repository.UserRepository;
import org.example.user.service.RedisService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 用户控制器
 * 
 * 提供用户相关的RESTful API接口
 * @RefreshScope 注解实现配置动态刷新 - 配合Nacos配置中心使用
 */
@RestController
@RequestMapping("/user")
@RefreshScope  // 重要！开启配置自动刷新，Nacos配置修改后无需重启服务
public class UserController {
    
    /**
     * 从Nacos配置中心读取配置
     * 格式：${配置项:默认值}
     * 如果Nacos中有配置，使用Nacos的值；否则使用默认值
     */
    @Value("${user.service.name:默认用户服务}")
    private String serviceName;
    
    @Value("${user.service.version:1.0}")
    private String serviceVersion;
    
    // 注入 MyBatis-Plus Mapper，操作数据库
    @Autowired
    private UserRepository userRepository;
    
    /**
     * 注入 Redis 服务工具类
     * 用于手动操作 Redis（不使用 @Cacheable 注解时）
     */
    @Autowired
    private RedisService redisService;
    
    /**
     * 获取服务信息 - 用于验证Nacos配置中心是否生效
     */
    @GetMapping("/service-info")
    public Map<String, String> getServiceInfo() {
        Map<String, String> info = new HashMap<>();
        info.put("serviceName", serviceName);
        info.put("serviceVersion", serviceVersion);
        info.put("port", System.getProperty("server.port", "8081"));
        info.put("timestamp", new Date().toString());
        return info;
    }
    
    /**
     * 获取所有用户 - 从数据库查询（使用MyBatis-Plus）
     * 
     * 【缓存演示】使用 @Cacheable 注解自动缓存结果
     * 
     * 什么是 @Cacheable？
     * - 先查缓存，如果命中直接返回
     * - 如果未命中，执行方法并将结果存入缓存
     * 
     * 参数说明：
     * - value = "userList"：缓存名称（对应 CacheManager 中的配置）
     * - key = "'all'"：缓存键（SpEL 表达式，'all' 是字符串）
     * - unless = "#result == null"：如果结果为 null 不缓存
     * 
     * 缓存过期时间：3 分钟（在 RedisConfig 中配置）
     */
    @GetMapping("/list")
    @Cacheable(value = "userList", key = "'all'", unless = "#result == null")
    public List<User> getAllUsers() {
        System.out.println("【缓存未命中】从数据库查询所有用户...");
        return userRepository.selectList(null);
    }
    
    /**
     * 根据ID查询用户 - 从数据库查询（使用MyBatis-Plus）
     * 
     * 【缓存演示】使用 @Cacheable 注解自动缓存单个用户
     * 
     * 缓存键生成：user:userInfo:getUserById:1
     * 过期时间：5 分钟（在 RedisConfig 中配置）
     * 
     * 适用场景：
     * - 热点数据（频繁访问的用户信息）
     * - 数据变动不频繁
     */
    @GetMapping("/get-by-id")
    @Cacheable(value = "userInfo", key = "#id", unless = "#result == null")
    public User getUserById(@RequestParam("id") Long id) {
        System.out.println("【缓存未命中】从数据库查询用户，ID: " + id);
        return userRepository.selectById(id);
    }
    
    /**
     * 根据ID查询用户 - 供其他服务调用（订单服务会用到）
     * 这是OpenFeign调用的目标接口
     */
    @GetMapping("/get-by-id-v2")
    public User getUser(@RequestParam Long id) {
        User user = userRepository.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在: " + id);
        }
        return user;
    }
    
    /**
     * 根据ID查询用户名 - 供其他服务调用
     * 
     * 【缓存演示】使用 RedisService 手动操作缓存
     * 
     * 为什么手动操作？
     * - 更灵活的控制逻辑
     * - 可以实现复杂的缓存策略
     * 
     * 缓存策略：
     * - Key: username:用户ID
     * - 过期时间：10 分钟
     */
    @GetMapping("/get-username")
    public String getUsernameById(@RequestParam Long id) {
        // 1. 先查 Redis 缓存
        String cacheKey = "username:" + id;
        String cachedUsername = redisService.get(cacheKey);
        
        if (cachedUsername != null) {
            System.out.println("【缓存命中】从 Redis 获取用户名，ID: " + id);
            return cachedUsername;
        }
        
        // 2. 缓存未命中，查数据库
        System.out.println("【缓存未命中】从数据库查询用户名，ID: " + id);
        User user = userRepository.selectById(id);
        String username = user != null ? user.getUsername() : "未知用户";
        
        // 3. 存入缓存（10分钟过期）
        redisService.set(cacheKey, username, 10, TimeUnit.MINUTES);
        
        return username;
    }
    
    /**
     * 创建用户 - 保存到数据库（使用MyBatis-Plus）
     * 
     * 【缓存演示】使用 @CacheEvict 清除缓存
     * 
     * 为什么要清除缓存？
     * - 创建新用户后，用户列表缓存应该失效
     * - 否则新用户不会出现在列表中（直到缓存过期）
     * 
     * allEntries = true：清除该缓存名称下的所有条目
     */
    @PostMapping("/create")
    @CacheEvict(value = "userList", allEntries = true)
    public User createUser(@RequestBody User user) {
        System.out.println("【数据变更】创建用户，清除用户列表缓存");
        userRepository.insert(user);
        return user;
    }
    
    /**
     * 更新用户 - 更新数据库（使用MyBatis-Plus）
     * 
     * 【缓存演示】使用 @CachePut 更新缓存
     * 
     * 什么是 @CachePut？
     * - 不检查缓存，直接执行方法
     * - 将方法结果更新到缓存中
     * 
     * 适用场景：
     * - 数据更新后，需要立即更新缓存
     * - 保证缓存和数据库一致
     */
    @PutMapping("/update")
    @CachePut(value = "userInfo", key = "#id")
    @CacheEvict(value = "userList", allEntries = true)
    public User updateUser(@RequestParam Long id, @RequestBody User user) {
        System.out.println("【数据变更】更新用户，更新缓存，ID: " + id);
        User existingUser = userRepository.selectById(id);
        if (existingUser == null) {
            throw new RuntimeException("用户不存在: " + id);
        }
        user.setId(id);
        userRepository.updateById(user);
        
        // 同时清除手动缓存的用户名
        redisService.delete("username:" + id);
        
        return user;
    }
    
    /**
     * 删除用户 - 从数据库删除（使用MyBatis-Plus）
     * 
     * 【缓存演示】删除数据时清除相关缓存
     */
    @DeleteMapping("/delete")
    @CacheEvict(value = {"userInfo", "userList"}, allEntries = true)
    public String deleteUser(@RequestParam Long id) {
        System.out.println("【数据变更】删除用户，清除相关缓存，ID: " + id);
        User existingUser = userRepository.selectById(id);
        if (existingUser == null) {
            throw new RuntimeException("用户不存在: " + id);
        }
        userRepository.deleteById(id);
        
        // 清除手动缓存的用户名
        redisService.delete("username:" + id);
        
        return "删除成功";
    }
    
    /**
     * 【Redis 演示】使用 Hash 存储用户对象
     * 
     * 适用场景：
     * - 需要频繁修改对象的某个字段
     * - Hash 可以单独修改字段，不需要整个对象重新序列化
     * 
     * @param id 用户ID
     * @return 操作结果
     */
    @PostMapping("/cache-hash/{id}")
    public Map<String, Object> cacheUserAsHash(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        
        // 1. 从数据库查询用户
        User user = userRepository.selectById(id);
        if (user == null) {
            result.put("success", false);
            result.put("message", "用户不存在");
            return result;
        }
        
        // 2. 使用 Hash 存储用户
        String hashKey = "user:hash:" + id;
        redisService.hSet(hashKey, "id", String.valueOf(user.getId()));
        redisService.hSet(hashKey, "username", user.getUsername());
        redisService.hSet(hashKey, "email", user.getEmail());
        
        // 3. 设置过期时间
        redisService.expire(hashKey, 10, TimeUnit.MINUTES);
        
        // 4. 读取 Hash 验证
        Map<Object, Object> cachedHash = redisService.hGetAll(hashKey);
        
        result.put("success", true);
        result.put("message", "用户已缓存为 Hash 结构");
        result.put("cachedData", cachedHash);
        return result;
    }
    
    /**
     * 【Redis 演示】计数器功能 - 统计接口访问次数
     * 
     * 使用场景：
     * - 接口限流
     * - 统计 PV/UV
     * - 生成唯一 ID
     * 
     * @param key 计数器键
     * @return 当前计数
     */
    @GetMapping("/counter")
    public Map<String, Object> getCounter(@RequestParam(defaultValue = "visit:count") String key) {
        Map<String, Object> result = new HashMap<>();
        
        // 计数器加 1（原子操作）
        Long count = redisService.increment(key, 1);
        
        result.put("key", key);
        result.put("count", count);
        result.put("message", "计数器已更新");
        return result;
    }
    
    /**
     * 【Redis 演示】分布式锁简单示例
     * 
     * 使用场景：
     * - 防止重复提交
     * - 秒杀库存扣减
     * - 定时任务互斥执行
     * 
     * @param resource 要锁定的资源
     * @return 是否获取锁成功
     */
    @PostMapping("/lock")
    public Map<String, Object> tryLock(@RequestParam String resource) {
        Map<String, Object> result = new HashMap<>();
        
        String lockKey = "lock:" + resource;
        String lockValue = UUID.randomUUID().toString();
        
        // 尝试获取锁（10秒过期）
        boolean locked = redisService.tryLock(lockKey, lockValue, 10);
        
        if (locked) {
            result.put("success", true);
            result.put("message", "获取锁成功");
            result.put("lockValue", lockValue);
            result.put("tip", "请在10秒内调用解锁接口，使用 lockValue 参数");
        } else {
            result.put("success", false);
            result.put("message", "获取锁失败，资源已被占用");
        }
        
        return result;
    }
    
    /**
     * 【Redis 演示】释放分布式锁
     * 
     * @param resource  要解锁的资源
     * @param lockValue 锁的值（获取锁时返回的）
     * @return 是否释放成功
     */
    @PostMapping("/unlock")
    public Map<String, Object> unlock(@RequestParam String resource, 
                                       @RequestParam String lockValue) {
        Map<String, Object> result = new HashMap<>();
        
        String lockKey = "lock:" + resource;
        boolean unlocked = redisService.unlock(lockKey, lockValue);
        
        result.put("success", unlocked);
        result.put("message", unlocked ? "释放锁成功" : "释放锁失败（可能锁已过期或被他人获取）");
        return result;
    }
    
    /**
     * 健康检查接口 - 用于服务注册时检查服务是否健康
     */
    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> health = new HashMap<>();
        health.put("status", "UP");
        health.put("service", "user-service");
        return health;
    }
}
