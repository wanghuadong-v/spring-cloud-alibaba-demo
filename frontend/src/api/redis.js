/**
 * Redis 测试 API 模块
 * 
 * 对应后端：user-service 的 Redis 测试接口
 * 基础路径：/api/user（通过网关路由）
 * 
 * 功能：
 * 1. Hash 缓存操作 - 存储用户为 Hash 结构
 * 2. 计数器 - 原子递增操作
 * 3. 分布式锁 - 获取锁和释放锁
 */

import request from '@/utils/request.js'

export default {
  /**
   * 【Redis 演示】使用 Hash 存储用户对象
   * 
   * 对应后端接口：POST /user/cache-hash/{id}
   * 
   * 适用场景：
   * - 需要频繁修改对象的某个字段
   * - Hash 可以单独修改字段，不需要整个对象重新序列化
   * 
   * @param {number} id - 用户ID
   */
  cacheUserAsHash(id) {
    return request({
      url: `/user/user/cache-hash/${id}`,
      method: 'post'
    })
  },

  /**
   * 【Redis 演示】计数器功能 - 统计接口访问次数
   * 
   * 对应后端接口：GET /user/counter
   * 
   * 使用场景：
   * - 接口限流
   * - 统计 PV/UV
   * - 生成唯一 ID
   * 
   * @param {string} key - 计数器键，默认 'visit:count'
   */
  getCounter(key = 'visit:count') {
    return request({
      url: '/user/user/counter',
      method: 'get',
      params: { key }
    })
  },

  /**
   * 【Redis 演示】分布式锁 - 获取锁
   * 
   * 对应后端接口：POST /user/lock
   * 
   * 使用场景：
   * - 防止重复提交
   * - 秒杀库存扣减
   * - 定时任务互斥执行
   * 
   * @param {string} resource - 要锁定的资源名称
   */
  tryLock(resource) {
    return request({
      url: '/user/user/lock',
      method: 'post',
      params: { resource }
    })
  },

  /**
   * 【Redis 演示】分布式锁 - 释放锁
   * 
   * 对应后端接口：POST /user/unlock
   * 
   * @param {string} resource - 要解锁的资源名称
   * @param {string} lockValue - 锁的值（获取锁时返回的）
   */
  unlock(resource, lockValue) {
    return request({
      url: '/user/user/unlock',
      method: 'post',
      params: { resource, lockValue }
    })
  }
}
