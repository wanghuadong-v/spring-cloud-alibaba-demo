/**
 * Vue Router 路由配置
 * 
 * 路由的作用：管理页面之间的跳转
 * 类比：就像商场的导览图，告诉你怎么去不同的店铺
 * 
 * 核心概念：
 * 1. path - URL 路径，如 /user
 * 2. component - 对应的页面组件
 * 3. name - 路由名称，用于编程式导航
 * 4. children - 子路由，用于嵌套路由
 */

import { createRouter, createWebHistory } from 'vue-router'

// 导入页面组件
// 使用动态导入（import()）可以实现懒加载，提高首屏加载速度
const Layout = () => import('@/views/Layout.vue')
const Home = () => import('@/views/Home.vue')
const UserList = () => import('@/views/user/UserList.vue')
const OrderList = () => import('@/views/order/OrderList.vue')
const DistributedTxDemo = () => import('@/views/order/DistributedTxDemo.vue')
const AccountList = () => import('@/views/account/AccountList.vue')
const RedisDemo = () => import('@/views/redis/RedisDemo.vue')
const RedissonDemo = () => import('@/views/redisson/RedissonDemo.vue')
const RabbitMQDemo = () => import('@/views/rabbitmq/RabbitMQDemo.vue')

/**
 * 路由配置数组
 * 
 * 每个路由对象包含：
 * - path: URL 路径
 * - name: 路由名称（可选，但建议加上）
 * - component: 页面组件
 * - meta: 额外信息（如页面标题、是否需要登录等）
 */
const routes = [
  {
    path: '/',
    component: Layout,  // 布局组件，包含侧边栏和头部
    redirect: '/home',   // 重定向到首页
    children: [
      {
        path: 'home',
        name: 'Home',
        component: Home,
        meta: { title: '首页', icon: 'HomeFilled' }
      },
      {
        path: 'user',
        name: 'User',
        component: UserList,
        meta: { title: '用户管理', icon: 'UserFilled' }
      },
      {
        path: 'order',
        name: 'Order',
        component: OrderList,
        meta: { title: '订单管理', icon: 'ShoppingCart' }
      },
      {
        path: 'distributed-tx',
        name: 'DistributedTx',
        component: DistributedTxDemo,
        meta: { title: '分布式事务演示', icon: 'Money' }
      },
      {
        path: 'account',
        name: 'Account',
        component: AccountList,
        meta: { title: '账户管理', icon: 'WalletFilled' }
      },
      {
        path: 'redis',
        name: 'Redis',
        component: RedisDemo,
        meta: { title: 'Redis 演示', icon: 'Box' }
      },
      {
        path: 'redisson',
        name: 'Redisson',
        component: RedissonDemo,
        meta: { title: 'Redisson 锁', icon: 'Lock' }
      },
      {
        path: 'rabbitmq',
        name: 'RabbitMQ',
        component: RabbitMQDemo,
        meta: { title: 'RabbitMQ 延迟队列', icon: 'Timer' }
      }
    ]
  }
]

/**
 * 创建路由实例
 * 
 * createWebHistory - 使用 HTML5 History 模式，URL 更美观（没有 #）
 * createWebHashHistory - 使用 Hash 模式，兼容性更好
 */
const router = createRouter({
  history: createWebHistory(),
  routes
})

export default router
