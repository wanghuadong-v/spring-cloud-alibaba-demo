/**
 * 订单服务 API 模块
 * 
 * 对应后端：order-service
 * 基础路径：/api/order（通过网关路由）
 * 
 * 这个服务演示了：
 * 1. OpenFeign 调用其他服务
 * 2. 分布式事务（Seata）
 */

import request from '@/utils/request.js'

export default {
  /**
   * 获取所有订单列表
   * 
   * 对应后端接口：GET /order/list
   */
  getAllOrders() {
    return request({
      url: '/order/order/list',
      method: 'get'
    })
  },

  /**
   * 根据 ID 查询订单详情
   * 
   * 对应后端接口：GET /order/get-by-id
   * 特点：会通过 Feign 调用 user-service 获取用户信息
   * 
   * @param {number} id - 订单ID
   */
  getOrderById(id) {
    return request({
      url: '/order/order/get-by-id',
      method: 'get',
      params: { id }
    })
  },

  /**
   * 创建订单（普通版本）
   * 
   * 对应后端接口：POST /order/create
   * 流程：
   * 1. 通过 Feign 调用 user-service 验证用户
   * 2. 保存订单到数据库
   * 
   * @param {Object} order - 订单信息 {userId, productName, amount}
   */
  createOrder(order) {
    return request({
      url: '/order/order/create',
      method: 'post',
      data: order
    })
  },

  /**
   * 创建订单（分布式事务版本）
   * 
   * 对应后端接口：POST /order/create-with-dtx
   * 
   * 【核心演示】分布式事务流程：
   * 1. 验证用户存在（调用 user-service）
   * 2. 扣减账户余额（调用 account-service）
   * 3. 创建订单（本地数据库）
   * 
   * 如果第3步失败，第2步扣减的余额会自动回滚
   * 
   * @param {Object} order - 订单信息 {userId, productName, amount}
   */
  createOrderWithDistributedTx(order) {
    return request({
      url: '/order/order/create-with-dtx',
      method: 'post',
      data: order
    })
  },

  /**
   * 查询用户的所有订单
   * 
   * 对应后端接口：GET /order/get-by-user
   * @param {number} userId - 用户ID
   */
  getOrdersByUserId(userId) {
    return request({
      url: '/order/order/get-by-user',
      method: 'get',
      params: { userId }
    })
  },

  /**
   * 测试 Feign 调用
   * 
   * 对应后端接口：GET /order/test-feign
   * 用于验证 order-service 调用 user-service 是否正常
   */
  testFeign() {
    return request({
      url: '/order/order/test-feign',
      method: 'get'
    })
  },

  /**
   * 测试获取用户信息（通过 Feign）
   * 
   * 对应后端接口：GET /order/test-user
   * @param {number} userId - 用户ID
   */
  testGetUser(userId) {
    return request({
      url: '/order/order/test-user',
      method: 'get',
      params: { userId }
    })
  },

  /**
   * 初始化用户账户（用于测试分布式事务）
   * 
   * 对应后端接口：GET /order/init-account
   * @param {string} userId - 用户ID
   * @param {number} balance - 初始余额，默认10000
   */
  initAccount(userId, balance = 10000) {
    return request({
      url: '/order/order/init-account',
      method: 'get',
      params: { userId, balance }
    })
  },

  /**
   * 查询账户信息
   * 
   * 对应后端接口：GET /order/account-info
   * @param {number} userId - 用户ID
   */
  getAccountInfo(userId) {
    return request({
      url: '/order/order/account-info',
      method: 'get',
      params: { userId }
    })
  }
}
