/**
 * 用户服务 API 模块
 * 
 * 对应后端：user-service
 * 基础路径：/api/user（通过网关路由）
 * 
 * 为什么要按模块拆分 API？
 * 就像超市把商品分类摆放，找东西更方便
 * 每个服务一个文件，维护起来更清晰
 */

import request from '@/utils/request.js'

/**
 * 用户服务 API 对象
 * 
 * 使用方式：
 * import userApi from '@/api/user.js'
 * const users = await userApi.getAllUsers()
 */
export default {
  /**
   * 获取所有用户列表
   * 
   * 对应后端接口：GET /user/list
   * 返回：用户数组
   */
  getAllUsers() {
    return request({
      url: '/user/user/list',
      method: 'get'
    })
  },

  /**
   * 根据 ID 查询用户
   * 
   * 对应后端接口：GET /user/get-by-id
   * @param {number} id - 用户ID
   */
  getUserById(id) {
    return request({
      url: '/user/user/get-by-id',
      method: 'get',
      params: { id }
    })
  },

  /**
   * 创建用户
   * 
   * 对应后端接口：POST /user/create
   * @param {Object} user - 用户信息对象 {username, email, age}
   */
  createUser(user) {
    return request({
      url: '/user/user/create',
      method: 'post',
      data: user
    })
  },

  /**
   * 更新用户
   * 
   * 对应后端接口：PUT /user/update
   * @param {number} id - 用户ID
   * @param {Object} user - 用户信息对象
   */
  updateUser(id, user) {
    return request({
      url: '/user/user/update',
      method: 'put',
      params: { id },
      data: user
    })
  },

  /**
   * 删除用户
   * 
   * 对应后端接口：DELETE /user/delete
   * @param {number} id - 用户ID
   */
  deleteUser(id) {
    return request({
      url: '/user/user/delete',
      method: 'delete',
      params: { id }
    })
  },

  /**
   * 获取服务信息（用于验证 Nacos 配置中心）
   * 
   * 对应后端接口：GET /user/service-info
   */
  getServiceInfo() {
    return request({
      url: '/user/user/service-info',
      method: 'get'
    })
  },

  /**
   * 健康检查
   * 
   * 对应后端接口：GET /user/health
   */
  healthCheck() {
    return request({
      url: '/user/user/health',
      method: 'get'
    })
  }
}
