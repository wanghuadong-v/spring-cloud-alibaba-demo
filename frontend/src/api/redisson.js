/**
 * Redisson 分布式锁 API 模块
 * 
 * 对应后端：user-service 的 Redisson 锁演示接口
 * 基础路径：/api/user（通过网关路由）
 * 
 * Redisson 是什么？
 * Redisson 是一个基于 Redis 的 Java 驻内存数据网格，提供了比 Spring Data Redis
 * 更强大的功能，特别是分布式锁方面：
 * - 可重入锁：同一线程可多次获取同一锁
 * - 公平锁：按请求顺序获取锁
 * - 读写锁：读共享、写独占
 * - 看门狗：自动续期锁的有效期
 * 
 * 与原生 Redis 分布式锁的区别：
 * - 原生 Redis：需要手动实现锁的获取、释放、续期
 * - Redisson：封装完善，使用简单，功能强大
 */

import request from '@/utils/request.js'

export default {
  /**
   * 【Redisson 演示】可重入锁 - 秒杀扣减库存
   * 
   * 对应后端接口：POST /redisson/seckill
   * 
   * 业务场景：
   * 秒杀活动中，多个用户同时抢购同一件商品，需要保证库存扣减的原子性。
   * 
   * 锁的特点：
   * - 可重入：同一线程可以多次获取同一个锁
   * - 自动释放：锁有有效期，超时自动释放
   * - 阻塞获取：可以设置等待时间，超时放弃
   * 
   * @param {string} productId 商品ID
   * @param {number} quantity  购买数量，默认1
   */
  seckill(productId, quantity = 1) {
    return request({
      url: '/user/redisson/seckill',
      method: 'post',
      params: { productId, quantity }
    })
  },

  /**
   * 【Redisson 演示】公平锁 - 按请求顺序获取锁
   * 
   * 对应后端接口：POST /redisson/fair-lock
   * 
   * 与可重入锁的区别：
   * - 可重入锁：多个线程同时抢锁，谁抢到谁执行（不公平）
   * - 公平锁：按请求锁的顺序依次获取（公平）
   * 
   * 适用场景：
   * - 需要保证请求的处理顺序
   * - 防止某些请求长时间等待（饥饿）
   * 
   * @param {string} taskId 任务ID
   */
  fairLock(taskId) {
    return request({
      url: '/user/redisson/fair-lock',
      method: 'post',
      params: { taskId }
    })
  },

  /**
   * 【Redisson 演示】读写锁 - 读共享、写独占
   * 
   * 对应后端接口：POST /redisson/rw-lock
   * 
   * 读写锁特点：
   * - 读锁（Read Lock）：多个线程可以同时获取，用于读取数据
   * - 写锁（Write Lock）：独占锁，用于修改数据
   * - 读写互斥：读的时候不能写，写的时候不能读
   * 
   * 适用场景：
   * - 读多写少的业务场景
   * - 缓存数据的读写控制
   * 
   * @param {string} resource 资源名称
   * @param {string} lockType 锁类型：read 或 write
   */
  readWriteLock(resource, lockType = 'read') {
    return request({
      url: '/user/redisson/rw-lock',
      method: 'post',
      params: { resource, lockType }
    })
  },

  /**
   * 【Redisson 演示】看门狗自动续期机制
   * 
   * 对应后端接口：POST /redisson/watchdog
   * 
   * 看门狗机制：
   * - 不指定锁的过期时间时，Redisson 自动启用看门狗
   * - 看门狗默认每 10 秒检查一次锁的持有情况
   * - 如果业务还在执行，自动续期锁的有效期（默认续期 30 秒）
   * - 业务执行完成后，锁自动释放
   * 
   * 适用场景：
   * - 业务执行时间不确定的场景
   * - 防止业务执行过程中锁过期
   * 
   * @param {string} taskName    任务名称
   * @param {number} executeTime 执行时间（秒）
   */
  watchDog(taskName, executeTime = 5) {
    return request({
      url: '/user/redisson/watchdog',
      method: 'post',
      params: { taskName, executeTime }
    })
  },

  /**
   * 【Redisson 演示】获取锁信息
   * 
   * 对应后端接口：GET /redisson/lock-info
   * 
   * 用于查看锁的状态信息
   * 
   * @param {string} lockKey 锁的 key
   */
  getLockInfo(lockKey) {
    return request({
      url: '/user/redisson/lock-info',
      method: 'get',
      params: { lockKey }
    })
  }
}
