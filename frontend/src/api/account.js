/**
 * 账户服务 API 模块
 * 
 * 对应后端：account-service
 * 基础路径：/api/account（通过网关路由）
 * 
 * 这个服务专门用于学习分布式事务
 * 核心功能：账户余额的扣减和回滚
 */

import request from '@/utils/request.js'

export default {
  /**
   * 初始化账户
   * 
   * 对应后端接口：POST /account/init
   * 使用场景：新用户注册后，初始化账户余额
   * 
   * @param {number} userId - 用户ID
   * @param {number} initialBalance - 初始余额，默认10000
   */
  initAccount(userId, initialBalance = 10000) {
    return request({
      url: '/account/account/init',
      method: 'post',
      params: { userId, initialBalance }
    })
  },

  /**
   * 查询账户信息
   * 
   * 对应后端接口：GET /account/info
   * @param {number} userId - 用户ID
   */
  getAccountInfo(userId) {
    return request({
      url: '/account/account/info',
      method: 'get',
      params: { userId }
    })
  },

  /**
   * 扣减余额（分布式事务版本）
   * 
   * 对应后端接口：POST /account/deduct
   * 
   * 【重要】此接口参与 Seata 全局事务
   * 如果订单创建失败，扣减操作会自动回滚
   * 
   * @param {number} userId - 用户ID
   * @param {number} amount - 扣减金额
   */
  deductBalance(userId, amount) {
    return request({
      url: '/account/account/deduct',
      method: 'post',
      data: { userId, amount }
    })
  },

  /**
   * 扣减余额（本地事务版本）
   * 
   * 对应后端接口：POST /account/deduct/local
   * 
   * 与分布式事务版本的区别：
   * - 本地事务：只保证 account-service 自己的操作原子性
   * - 分布式事务：参与全局事务，可以被回滚
   * 
   * @param {number} userId - 用户ID
   * @param {number} amount - 扣减金额
   */
  deductBalanceLocal(userId, amount) {
    return request({
      url: '/account/account/deduct/local',
      method: 'post',
      data: { userId, amount }
    })
  },

  /**
   * 充值
   * 
   * 对应后端接口：POST /account/recharge
 * @param {number} userId - 用户ID
   * @param {number} amount - 充值金额
   */
  recharge(userId, amount) {
    return request({
      url: '/account/account/recharge',
      method: 'post',
      data: { userId, amount }
    })
  },

  /**
   * 健康检查
   * 
   * 对应后端接口：GET /account/health
   */
  healthCheck() {
    return request({
      url: '/account/account/health',
      method: 'get'
    })
  }
}
