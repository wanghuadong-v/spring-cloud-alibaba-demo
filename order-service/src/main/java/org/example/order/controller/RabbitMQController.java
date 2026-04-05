package org.example.order.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.order.entity.Order;
import org.example.order.mq.OrderMQProducer;
import org.example.order.repository.OrderRepository;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * RabbitMQ 测试接口
 * 
 * 本控制器提供 RabbitMQ 延迟队列的测试接口
 * 场景：订单超时自动取消
 * 
 * 学习要点：
 * 1. 如何发送延迟消息
 * 2. 消息在队列中的流转过程
 * 3. 消费者如何处理消息
 */
@Slf4j
@RestController
@RequestMapping("/mq")
@RequiredArgsConstructor
@Tag(name = "RabbitMQ测试", description = "RabbitMQ延迟队列测试接口")
public class RabbitMQController {

    private final OrderMQProducer orderMQProducer;
    private final OrderRepository orderRepository;

    /**
     * 创建测试订单并发送延迟消息
     * 
     * 流程：
     * 1. 创建一个新订单，状态为待支付（0）
     * 2. 发送延迟消息到 RabbitMQ
     * 3. 延迟时间到后，消费者自动检查并取消订单
     * 
     * @param userId    用户ID
     * @param delayTime 延迟时间（毫秒），默认10000（10秒）方便测试
     * @return 创建的订单信息
     */
    @PostMapping("/create-order-with-delay")
    @Operation(summary = "创建订单并发送延迟消息", 
               description = "创建待支付订单，发送延迟消息，超时后自动取消")
    public Map<String, Object> createOrderWithDelay(
            @Parameter(description = "用户ID") @RequestParam Long userId,
            @Parameter(description = "延迟时间（毫秒），默认10000") 
            @RequestParam(defaultValue = "10000") Long delayTime) {
        
        log.info("【RabbitMQ测试】创建订单，用户ID：{}，延迟时间：{}毫秒", userId, delayTime);
        
        // 1. 创建订单
        Order order = new Order();
        order.setUserId(userId);
        order.setProductName("测试商品-" + System.currentTimeMillis());
        order.setAmount(new BigDecimal("99.99"));
        order.setStatus(0); // 0-待支付
        order.setCreateTime(LocalDateTime.now());
        
        // 保存订单到数据库
        orderRepository.insert(order);
        log.info("【RabbitMQ测试】订单创建成功，订单ID：{}，状态：待支付", order.getId());
        
        // 2. 发送延迟消息
        orderMQProducer.sendDelayMessage(order.getId(), userId, delayTime);
        
        // 3. 返回结果
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "订单创建成功，已发送延迟消息，" + (delayTime / 1000) + "秒后检查超时");
        result.put("orderId", order.getId());
        result.put("userId", userId);
        result.put("status", "PENDING");
        result.put("delaySeconds", delayTime / 1000);
        result.put("createTime", order.getCreateTime());
        result.put("expectedCancelTime", LocalDateTime.now().plusSeconds(delayTime / 1000));
        
        return result;
    }

    /**
     * 模拟支付订单
     * 
     * 场景：用户在超时前支付了订单，消费者收到消息后会发现已支付，不会取消
     * 
     * @param orderId 订单ID
     * @return 支付结果
     */
    @PostMapping("/pay-order")
    @Operation(summary = "模拟支付订单", 
               description = "支付订单，用于测试在延迟时间内支付，订单不会被取消")
    public Map<String, Object> payOrder(
            @Parameter(description = "订单ID") @RequestParam Long orderId) {
        
        log.info("【RabbitMQ测试】支付订单，订单ID：{}", orderId);
        
        // 查询订单
        Order order = orderRepository.selectById(orderId);
        if (order == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "订单不存在");
            return error;
        }
        
        // 检查订单状态
        if (order.getStatus() != 0) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "订单状态不是待支付，当前状态：" + order.getStatus());
            return error;
        }
        
        // 更新订单状态为已支付
        order.setStatus(1); // 1-已支付
        order.setPayTime(LocalDateTime.now());
        orderRepository.updateById(order);
        
        log.info("【RabbitMQ测试】订单支付成功，订单ID：{}，支付时间：{}", 
                orderId, order.getPayTime());
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "订单支付成功");
        result.put("orderId", orderId);
        result.put("status", "PAID");
        result.put("payTime", order.getPayTime());
        
        return result;
    }

    /**
     * 查询订单状态
     * 
     * @param orderId 订单ID
     * @return 订单信息
     */
    @GetMapping("/order-status")
    @Operation(summary = "查询订单状态", description = "查询订单当前状态")
    public Map<String, Object> getOrderStatus(
            @Parameter(description = "订单ID") @RequestParam Long orderId) {
        
        Order order = orderRepository.selectById(orderId);
        
        Map<String, Object> result = new HashMap<>();
        if (order == null) {
            result.put("success", false);
            result.put("message", "订单不存在");
            return result;
        }
        
        result.put("success", true);
        result.put("orderId", order.getId());
        result.put("userId", order.getUserId());
        result.put("productName", order.getProductName());
        result.put("amount", order.getAmount());
        result.put("status", getStatusText(order.getStatus()));
        result.put("statusCode", order.getStatus());
        result.put("createTime", order.getCreateTime());
        result.put("payTime", order.getPayTime());
        result.put("cancelTime", order.getCancelTime());
        result.put("cancelReason", order.getCancelReason());
        
        return result;
    }

    /**
     * 发送立即取消消息（不经过延迟）
     * 
     * @param orderId 订单ID
     * @return 发送结果
     */
    @PostMapping("/cancel-immediately")
    @Operation(summary = "立即取消订单", 
               description = "直接发送取消消息，不经过延迟队列")
    public Map<String, Object> cancelImmediately(
            @Parameter(description = "订单ID") @RequestParam Long orderId) {
        
        log.info("【RabbitMQ测试】立即取消订单，订单ID：{}", orderId);
        
        Order order = orderRepository.selectById(orderId);
        if (order == null) {
            Map<String, Object> error = new HashMap<>();
            error.put("success", false);
            error.put("message", "订单不存在");
            return error;
        }
        
        // 发送立即取消消息
        orderMQProducer.sendCancelMessageImmediately(orderId, order.getUserId());
        
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "已发送立即取消消息");
        result.put("orderId", orderId);
        
        return result;
    }

    /**
     * 获取状态文字说明
     */
    private String getStatusText(Integer status) {
        switch (status) {
            case 0: return "待支付";
            case 1: return "已支付";
            case 2: return "已发货";
            case 3: return "已完成";
            case 4: return "已取消";
            default: return "未知状态";
        }
    }
}
