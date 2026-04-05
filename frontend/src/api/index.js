/**
 * API 统一导出模块
 * 
 * 作用：把分散的 API 模块集中管理，方便使用
 * 
 * 使用方式：
 * import { userApi, orderApi, accountApi, redisApi } from '@/api/index.js'
 * 
 * 或者：
 * import api from '@/api/index.js'
 * api.userApi.getAllUsers()
 */

import userApi from './user.js'
import orderApi from './order.js'
import accountApi from './account.js'
import redisApi from './redis.js'
import redissonApi from './redisson.js'

export { userApi, orderApi, accountApi, redisApi, redissonApi }

export default {
  userApi,
  orderApi,
  accountApi,
  redisApi,
  redissonApi
}
