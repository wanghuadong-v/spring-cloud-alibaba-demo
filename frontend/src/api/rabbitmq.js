/**
 * RabbitMQ 测试 API 模块
 * 
 * 对应后端：order-service 的 RabbitMQ 延迟队列测试接口
 * 基础路径：/api/order（通过网关路由）
 * 
 * 功能：
 * 1. 创建订单并发送延迟消息 - 演示订单超时自动取消
 * 2. 模拟支付订单 - 演示支付后订单不会被取消
 * 3. 查询订单状态 - 查看订单当前状态
 * 4. 立即取消订单 - 直接发送取消消息
 * 
 * 学习要点：
 * - RabbitMQ 延迟队列的工作原理
 * - 消息的生产和消费流程
 * - 死信队列（DLX）的使用
 */

import request from '@/utils/request.js'

export default {
  /**
   * 【RabbitMQ 演示】创建订单并发送延迟消息
   * 
   * 对应后端接口：POST /order/mq/create-order-with-delay
   * 
   * 流程说明：
   * 1. 创建一个状态为"待支付"的订单
   * 2. 发送延迟消息到 RabbitMQ（默认延迟10秒，方便测试）
   * 3. 延迟时间到后，消费者检查订单状态
   * 4. 如果未支付，自动取消订单
   * 
   * @param {number} userId 用户ID
   * @param {number} delayTime 延迟时间（毫秒），默认10000（10秒）
   */
  createOrderWithDelay(userId, delayTime = 10000) {
    return request({
      url: '/order/mq/create-order-with-delay',
      method: 'post',
      params: { userId, delayTime }
    })
  },

  /**
   * 【RabbitMQ 演示】模拟支付订单
   * 
   * 对应后端接口：POST /order/mq/pay-order
   * 
   * 使用场景：
   * 在延迟时间内支付订单，验证订单不会被取消
   * 演示消息消费时的状态检查逻辑
   * 
   * @param {number} orderId 订单ID
   */
  payOrder(orderId) {
    return request({
      url: '/order/mq/pay-order',
      method: 'post',
      params: { orderId }
    })
  },

  /**
   * 【RabbitMQ 演示】查询订单状态
   * 
   * 对应后端接口：GET /order/mq/order-status
   * 
   * 用于查看订单当前状态，验证延迟队列是否正常工作
   * 
   * @param {number} orderId 订单ID
   */
  getOrderStatus(orderId) {
    return request({
      url: '/order/mq/order-status',
      method: 'get',
      params: { orderId }
    })
  },

  /**
   * 【RabbitMQ 演示】立即取消订单
   * 
   * 对应后端接口：POST /order/mq/cancel-immediately
   * 
   * 直接发送取消消息，不经过延迟队列
   * 用于测试消息的直接消费
   * 
   * @param {number} orderId 订单ID
   */
  cancelImmediately(orderId) {
    return request({
      url: '/order/mq/cancel-immediately',
      method: 'post',
      params: { orderId }
    })
  }
}
