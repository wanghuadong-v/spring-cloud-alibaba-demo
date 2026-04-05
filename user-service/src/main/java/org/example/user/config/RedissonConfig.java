package org.example.user.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.config.Config;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Redisson 配置类
 * 
 * 什么是 Redisson？
 * Redisson 是一个基于 Redis 的 Java 驻内存数据网格（In-Memory Data Grid）。
 * 它不仅提供了对 Redis 的完整封装，还提供了许多分布式 Java 常用对象和服务，
 * 如：分布式锁、分布式集合、分布式对象、分布式服务等。
 * 
 * 与 Spring Data Redis 的区别：
 * - Spring Data Redis：基础 Redis 操作，提供 RedisTemplate
 * - Redisson：高级功能，特别是分布式锁、分布式对象等
 * 
 * 为什么需要 Redisson？
 * 1. 分布式锁功能强大：支持可重入锁、公平锁、联锁、红锁等
 * 2. 自动续期：看门狗机制自动延长锁的过期时间
 * 3. 使用简单：像使用本地锁一样使用分布式锁
 * 4. 功能丰富：除了锁，还有分布式队列、延迟队列、发布订阅等
 */
@Configuration
public class RedissonConfig {

    /**
     * Redis 服务器地址，从配置文件读取
     */
    @Value("${spring.data.redis.host:127.0.0.1}")
    private String redisHost;

    @Value("${spring.data.redis.port:6379}")
    private int redisPort;

    @Value("${spring.data.redis.password:}")
    private String redisPassword;

    @Value("${spring.data.redis.database:0}")
    private int database;

    /**
     * 创建 RedissonClient Bean
     * 
     * RedissonClient 是 Redisson 的核心接口，提供：
     * 1. 各种分布式锁（可重入锁、公平锁、读写锁等）
     * 2. 分布式集合（Map、Set、List、Queue 等）
     * 3. 分布式对象（Object、Bucket、AtomicLong 等）
     * 4. 分布式服务（远程服务、实时对象服务、执行器服务、调度器服务）
     * 
     * @return RedissonClient 实例
     */
    @Bean
    public RedissonClient redissonClient() {
        Config config = new Config();
        
        // 使用单节点模式（单机 Redis）
        // 如果是集群模式，使用 config.useClusterServers()
        // 如果是哨兵模式，使用 config.useSentinelServers()
        config.useSingleServer()
            // Redis 服务器地址，格式：redis://host:port
            .setAddress("redis://" + redisHost + ":" + redisPort)
            // 使用的数据库索引
            .setDatabase(database)
            // 密码（如果没有密码设为空）
            .setPassword(redisPassword.isEmpty() ? null : redisPassword)
            // 连接超时时间（毫秒）
            .setConnectTimeout(10000)
            // 命令等待超时时间（毫秒）
            .setTimeout(3000)
            // 连接池大小
            .setConnectionPoolSize(64)
            // 最小空闲连接数
            .setConnectionMinimumIdleSize(10);
        
        return Redisson.create(config);
    }
}
