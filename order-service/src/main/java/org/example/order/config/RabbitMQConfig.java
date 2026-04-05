package org.example.order.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.amqp.support.converter.SimpleMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * RabbitMQ 配置类
 * 
 * 什么是 RabbitMQ？
 * 就像一个快递中转站：
 * - 发件人（生产者）把包裹交给中转站
 * - 中转站根据地址（路由键）分发到不同区域
 * - 快递员（消费者）按区域取件派送
 * 
 * 核心概念：
 * 1. Exchange（交换机）：接收消息，决定消息路由到哪个队列
 * 2. Queue（队列）：存储消息的缓冲区
 * 3. Binding（绑定）：交换机和队列之间的关联规则
 * 4. Routing Key（路由键）：消息的路由标识
 * 
 * 本配置实现：订单延迟队列
 * 场景：用户下单后，如果30分钟未支付，自动取消订单
 */
@Configuration
public class RabbitMQConfig {

    /**
     * 订单相关常量定义
     */
    public static final String ORDER_EXCHANGE = "order.exchange";           // 订单交换机
    public static final String ORDER_DELAY_QUEUE = "order.delay.queue";     // 延迟队列（消息暂存）
    public static final String ORDER_DELAY_ROUTING_KEY = "order.delay";     // 延迟路由键
    public static final String ORDER_CANCEL_QUEUE = "order.cancel.queue";   // 取消队列（实际处理）
    public static final String ORDER_CANCEL_ROUTING_KEY = "order.cancel";   // 取消路由键



    /**
     * 配置消息转换器，添加允许的类到白名单
     *
     * Spring AMQP 3.1+ 默认禁止反序列化任意类，防止安全漏洞
     * 需要将自定义消息类添加到允许列表
     *
     * 就像快递公司的安检白名单：
     * - 只有白名单上的包裹才能通过安检
     * - OrderDelayMessage 必须在白名单上才能被接收
     */
    @Bean
    public MessageConverter messageConverter() {
        SimpleMessageConverter converter = new SimpleMessageConverter();
        // 添加 org.example.order.mq 包下的所有类到允许列表
        // 使用通配符 * 匹配包下所有类
        converter.setAllowedListPatterns(List.of(
                "org.example.order.mq.*",
                "java.time.*",
                "java.math.*"
        ));
        return converter;
    }

    /**
     * 创建订单交换机（Direct类型）
     * 
     * Direct 交换机：精确匹配路由键
     * 就像快递按精确地址派送，必须完全匹配才送达
     * 
     * 其他类型交换机：
     * - Fanout：广播，所有绑定的队列都收到（像群发消息）
     * - Topic：模式匹配，支持通配符（像按区号派送）
     * - Headers：按消息头属性匹配（较少用）
     */
    @Bean
    public DirectExchange orderExchange() {
        return new DirectExchange(ORDER_EXCHANGE, true, false);
        // durable=true: 持久化，RabbitMQ重启后交换机还在
        // autoDelete=false: 没有队列绑定时不自动删除
    }

    /**
     * 创建延迟队列（消息在这里等待指定时间）
     * 
     * 延迟队列原理：
     * 1. 消息发送到延迟队列，设置 TTL（存活时间）
     * 2. 消息过期后，自动转发到死信交换机
     * 3. 死信交换机路由到取消队列，消费者处理取消逻辑
     * 
     * 就像医院的候诊区：
     * - 患者（消息）在候诊区等待叫号（TTL）
     * - 时间到了，转到诊室（死信队列）看病
     */
    @Bean
    public Queue orderDelayQueue() {
        Map<String, Object> args = new HashMap<>();
        
        // 设置死信交换机：消息过期后转发的目标
        args.put("x-dead-letter-exchange", ORDER_EXCHANGE);
        
        // 设置死信路由键：消息过期后使用的路由键
        args.put("x-dead-letter-routing-key", ORDER_CANCEL_ROUTING_KEY);
        
        // 设置队列消息默认过期时间：30分钟（单位：毫秒）
        // 注意：这是默认值，发送消息时可以单独设置不同的过期时间
        args.put("x-message-ttl", 30 * 60 * 1000);
        
        return QueueBuilder.durable(ORDER_DELAY_QUEUE).withArguments(args).build();
    }

    /**
     * 创建订单取消队列（实际处理超时订单）
     * 
     * 消费者监听这个队列，收到消息就执行取消订单逻辑
     */
    @Bean
    public Queue orderCancelQueue() {
        return QueueBuilder.durable(ORDER_CANCEL_QUEUE).build();
    }

    /**
     * 绑定延迟队列到交换机
     * 
     * 生产者发送消息时：
     * exchange = "order.exchange"
     * routingKey = "order.delay"
     * 消息就会进入 order.delay.queue
     */
    @Bean
    public Binding orderDelayBinding() {
        return BindingBuilder
                .bind(orderDelayQueue())
                .to(orderExchange())
                .with(ORDER_DELAY_ROUTING_KEY);
    }

    /**
     * 绑定取消队列到交换机
     * 
     * 延迟队列中的消息过期后：
     * 自动发送到 exchange = "order.exchange", routingKey = "order.cancel"
     * 消息就会进入 order.cancel.queue，被消费者处理
     */
    @Bean
    public Binding orderCancelBinding() {
        return BindingBuilder
                .bind(orderCancelQueue())
                .to(orderExchange())
                .with(ORDER_CANCEL_ROUTING_KEY);
    }
}
