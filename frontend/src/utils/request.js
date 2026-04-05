/**
 * Axios 请求封装模块
 * 
 * 为什么要封装？
 * 就像你去餐厅吃饭，不需要每次都自己买菜、洗菜、做饭
 * 封装好的请求工具就像餐厅服务员，你只需要点菜（调用接口），其他事情它帮你处理
 * 
 * 封装的好处：
 * 1. 统一配置 - 所有请求使用相同的基础配置
 * 2. 统一处理错误 - 一个地方处理所有接口错误
 * 3. 添加通用逻辑 - 如 loading、token 验证等
 */

import axios from 'axios'
import { ElMessage } from 'element-plus'

/**
 * 创建 axios 实例
 * 
 * 类比：就像创建一个专属服务员，专门为你服务
 * baseURL 是基础地址，所有请求都会自动加上这个前缀
 */
const request = axios.create({
  baseURL: '/api',  // 请求前缀，配合 vite.config.js 的代理配置
  timeout: 10000,   // 请求超时时间，10秒没响应就报错
  headers: {
    'Content-Type': 'application/json'  // 默认发送 JSON 格式数据
  }
})

/**
 * 请求拦截器
 * 
 * 作用：在请求发送之前做一些处理
 * 类比：就像你点菜前，服务员先确认你有座位、菜单是最新的
 * 
 * 常见用途：
 * 1. 添加 token 认证信息
 * 2. 显示 loading 动画
 * 3. 修改请求参数格式
 */
request.interceptors.request.use(
  (config) => {
    // 这里可以添加 token
    // config.headers.Authorization = 'Bearer ' + getToken()
    
    // 显示 loading（可选）
    // showLoading()
    
    return config
  },
  (error) => {
    // 请求发送失败
    console.error('请求发送失败:', error)
    return Promise.reject(error)
  }
)

/**
 * 响应拦截器
 * 
 * 作用：在收到响应后做一些统一处理
 * 类比：就像服务员把菜端上来前，先检查一下菜有没有问题
 * 
 * 常见用途：
 * 1. 统一处理错误提示
 * 2. 隐藏 loading 动画
 * 3. 处理 token 过期
 * 4. 格式化响应数据
 */
request.interceptors.response.use(
  (response) => {
    // 隐藏 loading（可选）
    // hideLoading()
    
    // 直接返回响应数据
    // 后端返回的数据在 response.data 中
    return response.data
  },
  (error) => {
    // 隐藏 loading（可选）
    // hideLoading()
    
    // 统一处理错误
    let message = '请求失败'
    
    if (error.response) {
      // 服务器返回了错误状态码
      switch (error.response.status) {
        case 400:
          message = '请求参数错误'
          break
        case 401:
          message = '未登录或登录已过期'
          break
        case 403:
          message = '没有权限访问'
          break
        case 404:
          message = '请求的资源不存在'
          break
        case 500:
          message = '服务器内部错误'
          break
        default:
          message = `请求失败: ${error.response.status}`
      }
    } else if (error.request) {
      // 请求发送了但没有收到响应
      message = '服务器无响应，请检查网络'
    } else {
      // 请求配置出错
      message = error.message
    }
    
    // 使用 Element Plus 显示错误提示
    ElMessage.error(message)
    
    return Promise.reject(error)
  }
)

export default request
