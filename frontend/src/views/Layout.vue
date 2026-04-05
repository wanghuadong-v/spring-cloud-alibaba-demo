<template>
  <!-- 
    布局组件
    
    整体采用经典的侧边栏 + 头部 + 内容区布局
    类比：就像一个办公室，左侧是部门列表（侧边栏），顶部是公告栏（头部），中间是工作区（内容）
  -->
  <el-container class="layout-container">
    <!-- 侧边栏 -->
    <el-aside width="220px" class="sidebar">
      <div class="logo">
        <el-icon :size="28" color="#409EFF"><Cloudy /></el-icon>
        <span class="logo-text">Spring Cloud</span>
      </div>
      
      <!-- 
        导航菜单
        
        router 属性：启用 Vue Router 模式，点击菜单项自动跳转
        default-active：当前激活的菜单项
        collapse：是否折叠（可用于响应式）
      -->
      <el-menu
        :default-active="$route.path"
        router
        class="sidebar-menu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/home">
          <el-icon><HomeFilled /></el-icon>
          <span>首页</span>
        </el-menu-item>
        
        <el-menu-item index="/user">
          <el-icon><UserFilled /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        
        <el-menu-item index="/order">
          <el-icon><ShoppingCart /></el-icon>
          <span>订单管理</span>
        </el-menu-item>
        
        <el-menu-item index="/distributed-tx">
          <el-icon><Money /></el-icon>
          <span>分布式事务演示</span>
        </el-menu-item>
        
        <el-menu-item index="/account">
          <el-icon><WalletFilled /></el-icon>
          <span>账户管理</span>
        </el-menu-item>
        
        <el-menu-item index="/redis">
          <el-icon><Box /></el-icon>
          <span>Redis 演示</span>
        </el-menu-item>
        
        <el-menu-item index="/redisson">
          <el-icon><Lock /></el-icon>
          <span>Redisson 锁</span>
        </el-menu-item>
        
        <el-menu-item index="/rabbitmq">
          <el-icon><Timer /></el-icon>
          <span>RabbitMQ 延迟队列</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <!-- 顶部导航栏 -->
      <el-header class="header">
        <div class="header-left">
          <h2 class="page-title">{{ $route.meta.title || 'Spring Cloud 微服务演示平台' }}</h2>
        </div>
        <div class="header-right">
          <el-tag type="success" effect="dark">微服务架构演示</el-tag>
        </div>
      </el-header>

      <!-- 主内容区 -->
      <el-main class="main-content">
        <!-- 
          路由出口
          这里会显示当前路由对应的页面组件
        -->
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
/**
 * 布局组件逻辑
 * 
 * 使用 Vue Router 的 $route 对象获取当前路由信息
 * $route.path - 当前路径
 * $route.meta.title - 页面标题（在路由配置中定义）
 */
import { useRoute } from 'vue-router'
import { 
  HomeFilled, 
  UserFilled, 
  ShoppingCart, 
  Money, 
  WalletFilled,
  Cloudy,
  Box,
  Lock,
  Timer
} from '@element-plus/icons-vue'

const $route = useRoute()
</script>

<style scoped>
/* 布局容器 */
.layout-container {
  height: 100vh;
}

/* 侧边栏样式 */
.sidebar {
  background-color: #304156;
  color: #fff;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-bottom: 1px solid #1f2d3d;
}

.logo-text {
  font-size: 18px;
  font-weight: bold;
  margin-left: 10px;
  color: #fff;
}

.sidebar-menu {
  border-right: none;
}

/* 头部样式 */
.header {
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.page-title {
  margin: 0;
  font-size: 20px;
  color: #303133;
}

/* 主内容区样式 */
.main-content {
  background-color: #f5f7fa;
  padding: 20px;
  overflow-y: auto;
}

/* 页面切换动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
