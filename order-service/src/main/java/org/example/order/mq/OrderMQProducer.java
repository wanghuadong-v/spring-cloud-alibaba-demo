package org.example.order.mq;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.order.config.RabbitMQConfig;
import org.springframework.amqp.core.MessagePostProcessor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

/**
 * 订单 MQ 生产者
 * 
 * 生产者的作用：发送消息到 RabbitMQ
 * 就像寄快递的人，把包裹交给快递公司（RabbitMQ）
 * 
 * 使用场景：
 * 1. 用户下单后，发送延迟消息，用于超时取消
 * 2. 可以扩展：订单支付成功通知、订单发货通知等
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OrderMQProducer {

    /**
     * RabbitTemplate 是 Spring 提供的 RabbitMQ 操作模板
     * 封装了发送消息的各种方法，就像快递下单APP
     */
    private final RabbitTemplate rabbitTemplate;

    /**
     * 发送订单延迟消息（使用队列默认TTL）
     * 
     * 场景：用户下单后调用此方法，消息在延迟队列中等待30分钟后
     * 自动转发到取消队列，消费者检查订单是否支付，未支付则取消
     * 
     * @param orderId 订单ID
     * @param userId  用户ID
     */
    public void sendDelayMessage(Long orderId, Long userId) {
        // 创建消息对象，使用队列默认的30分钟延迟
        OrderDelayMessage message = OrderDelayMessage.createTimeoutMessage(orderId, userId, null);
        
        log.info("【MQ生产者】发送订单延迟消息，订单ID：{}，用户ID：{}，使用默认延迟时间", orderId, userId);
        
        // 发送消息到交换机
        // 参数1：交换机名称
        // 参数2：路由键（决定消息进入哪个队列）
        // 参数3：消息对象（会被自动序列化）
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDER_EXCHANGE,
                RabbitMQConfig.ORDER_DELAY_ROUTING_KEY,
                message
        );
        
        log.info("【MQ生产者】订单延迟消息发送成功，订单ID：{}，将在30分钟后检查超时", orderId);
    }

    /**
     * 发送订单延迟消息（自定义延迟时间）
     * 
     * 场景：测试时使用较短的延迟（如10秒），方便快速验证功能
     * 生产环境建议使用固定延迟，避免混乱
     * 
     * @param orderId   订单ID
     * @param userId    用户ID
     * @param delayTime 自定义延迟时间（毫秒）
     */
    public void sendDelayMessage(Long orderId, Long userId, Long delayTime) {
        // 创建消息对象
        OrderDelayMessage message = OrderDelayMessage.createTimeoutMessage(orderId, userId, delayTime);
        
        log.info("【MQ生产者】发送订单延迟消息，订单ID：{}，用户ID：{}，延迟：{}毫秒", 
                orderId, userId, delayTime);
        
        // 设置消息的过期时间（TTL）
        // 这种方式可以为每条消息设置不同的过期时间
        MessagePostProcessor messagePostProcessor = msg -> {
            // 设置消息过期时间（单位：毫秒）
            msg.getMessageProperties().setExpiration(String.valueOf(delayTime));
            return msg;
        };
        
        // 发送消息，附带消息处理器
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDER_EXCHANGE,
                RabbitMQConfig.ORDER_DELAY_ROUTING_KEY,
                message,
                messagePostProcessor
        );
        
        log.info("【MQ生产者】订单延迟消息发送成功，订单ID：{}，将在{}毫秒后检查超时", 
                orderId, delayTime);
    }

    /**
     * 发送立即取消订单消息（不延迟）
     * 
     * 场景：用户主动取消订单，需要立即处理
     * 直接发送到取消队列，不经过延迟队列
     * 
     * @param orderId 订单ID
     * @param userId  用户ID
     */
    public void sendCancelMessageImmediately(Long orderId, Long userId) {
        OrderDelayMessage message = OrderDelayMessage.createTimeoutMessage(orderId, userId, 0L);
        
        log.info("【MQ生产者】发送立即取消订单消息，订单ID：{}，用户ID：{}", orderId, userId);
        
        // 直接发送到取消队列，不经过延迟
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.ORDER_EXCHANGE,
                RabbitMQConfig.ORDER_CANCEL_ROUTING_KEY,
                message
        );
        
        log.info("【MQ生产者】立即取消消息发送成功，订单ID：{}", orderId);
    }
}
