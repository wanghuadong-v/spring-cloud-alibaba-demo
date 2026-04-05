# Spring Cloud Demo 前端项目

基于 Vue 3 + Vite + Element Plus 构建的微服务管理前端。

## 技术栈

- **Vue 3** - 渐进式 JavaScript 框架
- **Vite** - 下一代前端构建工具
- **Element Plus** - 基于 Vue 3 的组件库
- **Vue Router** - 官方路由管理器
- **Axios** - HTTP 客户端

## 项目结构

```
frontend/
├── public/              # 静态资源
├── src/
│   ├── api/             # API 接口封装
│   │   ├── user.js      # 用户服务 API
│   │   ├── order.js     # 订单服务 API
│   │   ├── account.js   # 账户服务 API
│   │   └── index.js     # API 统一导出
│   ├── utils/
│   │   └── request.js   # Axios 请求封装
│   ├── views/
│   │   ├── Layout.vue   # 布局组件
│   │   ├── Home.vue     # 首页
│   │   ├── user/
│   │   │   └── UserList.vue      # 用户管理
│   │   ├── order/
│   │   │   ├── OrderList.vue     # 订单管理
│   │   │   └── DistributedTxDemo.vue  # 分布式事务演示
│   │   └── account/
│   │       └── AccountList.vue   # 账户管理
│   ├── router/
│   │   └── index.js     # 路由配置
│   ├── main.js          # 应用入口
│   └── App.vue          # 根组件
├── index.html           # HTML 模板
├── package.json         # 项目依赖
└── vite.config.js       # Vite 配置
```

## 快速开始

### 1. 安装依赖

```bash
cd frontend
npm install
```

### 2. 启动开发服务器

```bash
npm run dev
```

启动后访问 http://localhost:3000

### 3. 构建生产环境

```bash
npm run build
```

## 后端服务要求

启动前端前，请确保以下服务已启动：

1. **Nacos** (端口: 8848) - 服务注册中心和配置中心
2. **Gateway** (端口: 8080) - API 网关
3. **User Service** (端口: 8081) - 用户服务
4. **Order Service** (端口: 8082) - 订单服务
5. **Account Service** (端口: 8083) - 账户服务
6. **Seata** (端口: 8091) - 分布式事务协调器（可选，用于分布式事务演示）

## 功能说明

### 用户管理
- 用户列表展示
- 新增/编辑/删除用户
- 演示 Nacos 配置中心动态刷新

### 订单管理
- 订单列表展示
- 创建订单（演示 OpenFeign 调用用户服务）
- 查看订单详情（包含 Feign 调用的用户信息）
- 测试 Feign 调用

### 分布式事务演示
- 完整的分布式事务流程演示
- 账户余额查询和初始化
- 创建订单同时扣减余额（Seata 全局事务）
- 事务回滚演示

### 账户管理
- 初始化账户
- 账户充值
- 查询账户信息

## 代理配置

前端通过 Vite 的代理功能将 API 请求转发到网关：

```javascript
// vite.config.js
server: {
  proxy: {
    '/api': {
      target: 'http://localhost:8080',  // 网关地址
      changeOrigin: true
    }
  }
}
```

## 代码注释说明

项目中的关键代码都添加了详细的注释，包括：
- 文件顶部说明该模块的作用
- 函数注释说明参数和返回值
- 复杂逻辑的业务说明
- Vue 3 组合式 API 的使用说明
