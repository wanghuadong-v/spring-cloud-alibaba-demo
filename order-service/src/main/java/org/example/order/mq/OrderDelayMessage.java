package org.example.order.mq;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 订单延迟消息对象
 * 
 * 这个消息对象会在 RabbitMQ 中传递，包含订单超时处理所需的信息
 * 
 * 为什么要实现 Serializable？
 * RabbitMQ 发送消息时需要将对象序列化为字节流，网络传输后再反序列化
 * 就像寄快递需要把物品打包，收件人再拆包
 * 
 * @Data：自动生成 getter、setter、toString 等方法
 * @Builder：支持链式构建对象
 * @NoArgsConstructor / @AllArgsConstructor：生成无参和全参构造器
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderDelayMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 订单ID
     * 用于标识哪个订单需要取消
     */
    private Long orderId;

    /**
     * 用户ID
     * 用于记录是哪个用户的订单
     */
    private Long userId;

    /**
     * 订单创建时间
     * 用于计算超时时间
     */
    private LocalDateTime createTime;

    /**
     * 延迟时间（毫秒）
     * 消息在队列中等待的时间，超过这个时间就会被消费
     * 例如：30000 = 30秒，1800000 = 30分钟
     */
    private Long delayTime;

    /**
     * 消息类型
     * ORDER_TIMEOUT：订单超时取消
     * 可以扩展其他类型，如：ORDER_REMIND（订单支付提醒）
     */
    private String messageType;

    /**
     * 消息创建时间
     * 用于追踪消息在队列中的等待时间
     */
    private LocalDateTime messageCreateTime;

    /**
     * 构造消息的便捷方法
     * 
     * @param orderId   订单ID
     * @param userId    用户ID
     * @param delayTime 延迟时间（毫秒）
     * @return 构建好的消息对象
     */
    public static OrderDelayMessage createTimeoutMessage(Long orderId, Long userId, Long delayTime) {
        return OrderDelayMessage.builder()
                .orderId(orderId)
                .userId(userId)
                .createTime(LocalDateTime.now())
                .delayTime(delayTime)
                .messageType("ORDER_TIMEOUT")
                .messageCreateTime(LocalDateTime.now())
                .build();
    }
}
