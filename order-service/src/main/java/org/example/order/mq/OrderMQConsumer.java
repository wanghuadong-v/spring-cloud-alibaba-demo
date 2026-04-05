package org.example.order.mq;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.order.config.RabbitMQConfig;
import org.example.order.entity.Order;
import org.example.order.repository.OrderRepository;
import org.springframework.amqp.rabbit.annotation.RabbitHandler;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * 订单 MQ 消费者
 * 
 * 消费者的作用：监听队列，处理消息
 * 就像快递员，一直等在快递站，有包裹来就派送
 * 
 * 本消费者处理订单超时取消逻辑：
 * 1. 监听 order.cancel.queue 队列
 * 2. 收到消息后，检查订单状态
 * 3. 如果订单未支付，则取消订单
 * 4. 如果订单已支付，则忽略（说明用户在超时前支付了）
 * 
 * @RabbitListener 注解：标记这是一个消息监听器
 * queues 属性：指定要监听的队列名称
 */
@Slf4j
@Component
@RequiredArgsConstructor
@RabbitListener(queues = RabbitMQConfig.ORDER_CANCEL_QUEUE)
public class OrderMQConsumer {

    /**
     * 订单数据访问层
     * 用于查询和更新订单状态
     */
    private final OrderRepository orderRepository;

    /**
     * 处理订单超时消息
     * 
     * @RabbitHandler 注解：标记这是消息处理方法
     * @Payload 注解：表示方法参数是消息体，Spring 会自动反序列化
     * 
     * 消息处理流程：
     * 1. 收到消息（消息从延迟队列过期后转发到这里）
     * 2. 根据订单ID查询订单
     * 3. 检查订单状态
     * 4. 未支付则取消，已支付则记录日志
     * 
     * @param message 订单延迟消息对象
     */
    @RabbitHandler
    public void handleOrderTimeout(@Payload OrderDelayMessage message) {
        log.info("【MQ消费者】收到订单超时消息，订单ID：{}，用户ID：{}，消息创建时间：{}",
                message.getOrderId(), message.getUserId(), message.getMessageCreateTime());

        try {
            // 1. 查询订单
            Order order = orderRepository.selectById(message.getOrderId());

            // 2. 订单不存在，可能是已经被删除
            if (order == null) {
                log.warn("【MQ消费者】订单不存在，订单ID：{}，可能已被删除", message.getOrderId());
                return;
            }

            // 3. 计算消息在队列中等待的时间
            long waitSeconds = ChronoUnit.SECONDS.between(
                    message.getMessageCreateTime(), LocalDateTime.now());
            log.info("【MQ消费者】消息在队列中等待了 {} 秒，订单ID：{}", waitSeconds, message.getOrderId());

            // 4. 根据订单状态处理
            // 状态：0-待支付, 1-已支付, 2-已发货, 3-已完成, 4-已取消
            switch (order.getStatus()) {
                case 0: // PENDING - 待支付状态
                    // 订单未支付，执行取消操作
                    cancelOrder(order, message);
                    break;
                    
                case 1: // PAID - 已支付状态
                    log.info("【MQ消费者】订单已支付，无需取消，订单ID：{}", order.getId());
                    break;
                    
                case 4: // CANCELLED - 已取消状态
                    log.info("【MQ消费者】订单已被取消，无需重复处理，订单ID：{}", order.getId());
                    break;
                    
                case 2: // SHIPPED - 已发货
                case 3: // COMPLETED - 已完成
                    log.info("【MQ消费者】订单已发货/完成，无需取消，订单ID：{}，状态：{}", 
                            order.getId(), order.getStatus());
                    break;
                    
                default:
                    log.warn("【MQ消费者】未知订单状态：{}，订单ID：{}", order.getStatus(), order.getId());
            }

        } catch (Exception e) {
            // 消费异常，记录错误日志
            // 注意：默认情况下，消费异常消息会重新入队，可能导致无限循环
            // 生产环境需要配置死信队列或最大重试次数
            log.error("【MQ消费者】处理订单超时消息异常，订单ID：{}，错误：{}",
                    message.getOrderId(), e.getMessage(), e);
            // 抛出异常让 Spring AMQP 处理重试或进入死信队列
            throw new RuntimeException("订单超时处理失败", e);
        }
    }

    /**
     * 取消订单
     * 
     * @param order   订单对象
     * @param message 消息对象
     */
    private void cancelOrder(Order order, OrderDelayMessage message) {
        log.info("【MQ消费者】开始取消订单，订单ID：{}，用户ID：{}", order.getId(), order.getUserId());

        // 更新订单状态为已取消（4-已取消）
        order.setStatus(4);
        order.setCancelTime(LocalDateTime.now());
        order.setCancelReason("订单超时未支付，系统自动取消");

        // 保存到数据库
        orderRepository.updateById(order);

        log.info("【MQ消费者】订单取消成功，订单ID：{}，取消时间：{}",
                order.getId(), order.getCancelTime());

        // 这里可以扩展其他操作：
        // 1. 恢复库存
        // 2. 发送取消通知给用户（短信/邮件）
        // 3. 记录操作日志
        // 4. 发送消息给其他服务（如积分服务回退预扣积分）
    }
}
