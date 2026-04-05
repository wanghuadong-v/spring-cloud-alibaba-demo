package org.example.user.config;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.KeyGenerator;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;

/**
 * Redis 配置类
 * 
 * 作用：配置 Redis 连接、序列化方式、缓存管理器等
 * 
 * 核心概念：
 * 1. RedisTemplate - Redis 操作的模板类，封装了各种 Redis 命令
 * 2. CacheManager - Spring 缓存抽象的管理器，用于 @Cacheable 等注解
 * 3. 序列化 - Java 对象需要序列化成字节才能存入 Redis
 * 
 * 为什么需要配置：
 * - 默认使用 JDK 序列化，存储的是二进制，不方便查看
 * - 配置 JSON 序列化，存储的是可读字符串，便于调试
 */
@Configuration
@EnableCaching  // 开启 Spring 声明式缓存支持（使用 @Cacheable 等注解）
public class RedisConfig implements CachingConfigurer {

    /**
     * 配置 RedisTemplate
     * 
     * 什么是 RedisTemplate？
     * 就像 JDBC 的 JdbcTemplate 一样，RedisTemplate 是 Spring 提供的 Redis 操作工具
     * 它封装了 Redis 的各种命令（String、Hash、List、Set、ZSet 等）
     * 
     * 为什么需要自定义？
     * 默认的 RedisTemplate 使用 JDK 序列化，存储的是二进制数据
     * 我们改为 JSON 序列化，方便在 Redis 客户端查看数据
     * 
     * @param connectionFactory Redis 连接工厂（由 Spring Boot 自动配置）
     * @return 配置好的 RedisTemplate
     */
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        
        // 设置连接工厂
        template.setConnectionFactory(connectionFactory);
        
        // 创建 JSON 序列化器
        // 使用 GenericJackson2JsonRedisSerializer 可以将 Java 对象序列化为 JSON 字符串
        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer();
        
        // 创建 String 序列化器（用于 Key）
        // Redis 的 Key 通常使用字符串，所以用 StringRedisSerializer
        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        
        // 设置 Key 的序列化方式 - 使用字符串
        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);
        
        // 设置 Value 的序列化方式 - 使用 JSON
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);
        
        // 初始化配置
        template.afterPropertiesSet();
        
        return template;
    }

    /**
     * 配置缓存管理器（用于 @Cacheable 等注解）
     * 
     * 什么是 CacheManager？
     * Spring 提供了缓存抽象，可以统一使用 @Cacheable、@CachePut、@CacheEvict 等注解
     * CacheManager 是这些注解背后的实现，决定缓存数据存到哪里（Redis、内存等）
     * 
     * 配置说明：
     * - 使用 Redis 作为缓存存储
     * - 默认过期时间 10 分钟
     * - 使用 JSON 序列化存储缓存值
     * 
     * @param connectionFactory Redis 连接工厂
     * @return 配置好的 CacheManager
     */
    @Bean
    public CacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        // 配置 JSON 序列化
        GenericJackson2JsonRedisSerializer jsonSerializer = new GenericJackson2JsonRedisSerializer();
        
        // 配置缓存序列化对
        RedisSerializationContext.SerializationPair<Object> valuePair = 
            RedisSerializationContext.SerializationPair.fromSerializer(jsonSerializer);
        
        // 配置默认缓存设置
        RedisCacheConfiguration defaultConfig = RedisCacheConfiguration.defaultCacheConfig()
            // 设置 Key 的前缀（避免不同服务缓存冲突）
            .prefixCacheNameWith("user:")
            // 设置缓存过期时间（10 分钟）
            // 为什么设置过期？防止缓存数据一直不更新，保证最终一致性
            .entryTtl(Duration.ofMinutes(10))
            // 设置 Key 的序列化方式
            .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
            // 设置 Value 的序列化方式
            .serializeValuesWith(valuePair)
            // 不允许缓存 null 值（防止缓存穿透）
            .disableCachingNullValues();
        
        // 构建 CacheManager
        return RedisCacheManager.builder(connectionFactory)
            .cacheDefaults(defaultConfig)
            // 可以为特定缓存设置不同配置
            .withCacheConfiguration("userInfo", defaultConfig.entryTtl(Duration.ofMinutes(5)))
            .withCacheConfiguration("userList", defaultConfig.entryTtl(Duration.ofMinutes(3)))
            .build();
    }

    /**
     * 自定义缓存 Key 生成器
     * 
     * 什么是 KeyGenerator？
     * 使用 @Cacheable 时不指定 key，Spring 会自动生成 key
     * 默认生成器可能不够灵活，这里自定义生成规则
     * 
     * 生成规则：类名:方法名:参数列表
     * 例如：UserController:getUserById:1
     * 
     * @return 自定义 Key 生成器
     */
    @Bean
    @Override
    public KeyGenerator keyGenerator() {
        return (target, method, params) -> {
            StringBuilder sb = new StringBuilder();
            sb.append(target.getClass().getSimpleName()).append(":");
            sb.append(method.getName()).append(":");
            for (Object param : params) {
                sb.append(param != null ? param.toString() : "null").append("-");
            }
            // 去掉最后一个 "-"
            if (sb.charAt(sb.length() - 1) == '-') {
                sb.deleteCharAt(sb.length() - 1);
            }
            return sb.toString();
        };
    }
}
