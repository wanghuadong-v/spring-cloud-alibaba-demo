<template>
  <div class="home">
    <!-- 欢迎区域 -->
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card class="welcome-card">
          <div class="welcome-content">
            <h1>欢迎使用 Spring Cloud 微服务演示平台</h1>
            <p class="subtitle">基于 Spring Cloud Alibaba + Vue 3 构建的微服务架构演示系统</p>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 服务状态卡片 -->
    <el-row :gutter="20" class="mt-20">
      <el-col :span="8">
        <el-card class="service-card" :body-style="{ padding: '20px' }">
          <div class="service-header">
            <el-icon :size="40" color="#67C23A"><UserFilled /></el-icon>
            <div class="service-info">
              <h3>用户服务</h3>
              <el-tag :type="serviceStatus.user ? 'success' : 'danger'">
                {{ serviceStatus.user ? '运行中' : '异常' }}
              </el-tag>
            </div>
          </div>
          <p class="service-desc">提供用户增删改查、Nacos 配置中心演示</p>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="service-card" :body-style="{ padding: '20px' }">
          <div class="service-header">
            <el-icon :size="40" color="#409EFF"><ShoppingCart /></el-icon>
            <div class="service-info">
              <h3>订单服务</h3>
              <el-tag :type="serviceStatus.order ? 'success' : 'danger'">
                {{ serviceStatus.order ? '运行中' : '异常' }}
              </el-tag>
            </div>
          </div>
          <p class="service-desc">提供订单管理、OpenFeign 调用演示</p>
        </el-card>
      </el-col>
      
      <el-col :span="8">
        <el-card class="service-card" :body-style="{ padding: '20px' }">
          <div class="service-header">
            <el-icon :size="40" color="#E6A23C"><WalletFilled /></el-icon>
            <div class="service-info">
              <h3>账户服务</h3>
              <el-tag :type="serviceStatus.account ? 'success' : 'danger'">
                {{ serviceStatus.account ? '运行中' : '异常' }}
              </el-tag>
            </div>
          </div>
          <p class="service-desc">提供账户余额管理、分布式事务演示</p>
        </el-card>
      </el-col>
    </el-row>

    <!-- 功能介绍 -->
    <el-row :gutter="20" class="mt-20">
      <el-col :span="12">
        <el-card title="核心功能">
          <template #header>
            <div class="card-header">
              <span>核心功能</span>
            </div>
          </template>
          <el-timeline>
            <el-timeline-item type="primary">
              <h4>服务注册与发现</h4>
              <p>基于 Nacos 实现服务注册、发现和配置管理</p>
            </el-timeline-item>
            <el-timeline-item type="success">
              <h4>服务间调用</h4>
              <p>基于 OpenFeign 实现声明式服务调用</p>
            </el-timeline-item>
            <el-timeline-item type="warning">
              <h4>API 网关</h4>
              <p>基于 Spring Cloud Gateway 实现统一入口和路由转发</p>
            </el-timeline-item>
            <el-timeline-item type="danger">
              <h4>分布式事务</h4>
              <p>基于 Seata 实现分布式事务管理</p>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>技术栈</span>
            </div>
          </template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="后端框架">Spring Boot 3.x + Spring Cloud Alibaba</el-descriptions-item>
            <el-descriptions-item label="服务注册">Nacos Discovery</el-descriptions-item>
            <el-descriptions-item label="配置中心">Nacos Config</el-descriptions-item>
            <el-descriptions-item label="服务调用">OpenFeign</el-descriptions-item>
            <el-descriptions-item label="API 网关">Spring Cloud Gateway</el-descriptions-item>
            <el-descriptions-item label="分布式事务">Seata</el-descriptions-item>
            <el-descriptions-item label="前端框架">Vue 3 + Element Plus</el-descriptions-item>
            <el-descriptions-item label="构建工具">Vite</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
/**
 * 首页组件
 * 
 * 功能：
 * 1. 展示系统介绍
 * 2. 检查各微服务健康状态
 * 3. 展示技术栈和功能说明
 */
import { ref, onMounted } from 'vue'
import { userApi, orderApi, accountApi } from '@/api/index.js'
import { UserFilled, ShoppingCart, WalletFilled } from '@element-plus/icons-vue'

// 服务状态
const serviceStatus = ref({
  user: false,
  order: false,
  account: false
})

/**
 * 检查服务健康状态
 * 
 * 同时调用三个服务的健康检查接口
 * 任何一个接口返回成功，对应服务状态设为 true
 */
const checkServiceHealth = async () => {
  // 检查用户服务
  try {
    await userApi.healthCheck()
    serviceStatus.value.user = true
  } catch (error) {
    serviceStatus.value.user = false
  }

  // 检查订单服务（通过测试 Feign 接口）
  try {
    await orderApi.testFeign()
    serviceStatus.value.order = true
  } catch (error) {
    serviceStatus.value.order = false
  }

  // 检查账户服务
  try {
    await accountApi.healthCheck()
    serviceStatus.value.account = true
  } catch (error) {
    serviceStatus.value.account = false
  }
}

// 组件挂载时检查服务状态
onMounted(() => {
  checkServiceHealth()
})
</script>

<style scoped>
.welcome-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border: none;
}

.welcome-content {
  text-align: center;
  padding: 40px 0;
}

.welcome-content h1 {
  font-size: 32px;
  margin-bottom: 16px;
}

.subtitle {
  font-size: 16px;
  opacity: 0.9;
}

.service-card {
  transition: transform 0.3s;
}

.service-card:hover {
  transform: translateY(-5px);
}

.service-header {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

.service-info {
  margin-left: 16px;
}

.service-info h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
}

.service-desc {
  color: #606266;
  font-size: 14px;
  margin: 0;
}

.mt-20 {
  margin-top: 20px;
}

.card-header {
  font-weight: bold;
}
</style>
