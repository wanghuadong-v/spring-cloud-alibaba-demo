<template>
  <div class="rabbitmq-demo">
    <!-- 页面标题 -->
    <el-card class="header-card">
      <template #header>
        <div class="header-title">
          <el-icon><Timer /></el-icon>
          <span>RabbitMQ 延迟队列演示</span>
        </div>
      </template>
      <div class="header-desc">
        <p>本页面演示 RabbitMQ 的延迟队列功能，实现订单超时自动取消</p>
        <el-tag type="info">场景：用户下单后，如果在指定时间内未支付，系统自动取消订单</el-tag>
      </div>
    </el-card>

    <!-- 核心概念说明 -->
    <el-card class="concept-card">
      <template #header>
        <span>核心概念</span>
      </template>
      <el-row :gutter="20">
        <el-col :span="6">
          <div class="concept-item">
            <el-icon class="icon-exchange"><Switch /></el-icon>
            <h4>Exchange（交换机）</h4>
            <p>接收消息，决定消息路由到哪个队列</p>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="concept-item">
            <el-icon class="icon-queue"><Collection /></el-icon>
            <h4>Queue（队列）</h4>
            <p>存储消息的缓冲区，延迟队列让消息等待指定时间</p>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="concept-item">
            <el-icon class="icon-binding"><Link /></el-icon>
            <h4>Binding（绑定）</h4>
            <p>交换机和队列之间的关联规则</p>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="concept-item">
            <el-icon class="icon-dlx"><Warning /></el-icon>
            <h4>DLX（死信交换机）</h4>
            <p>消息过期后转发的目标交换机</p>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- 消息流转流程 -->
    <el-card class="flow-card">
      <template #header>
        <span>消息流转流程</span>
      </template>
      <div class="flow-steps">
        <div class="flow-step">
          <div class="step-num">1</div>
          <div class="step-content">
            <h4>创建订单</h4>
            <p>用户下单，订单状态：待支付</p>
          </div>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
        <div class="flow-step">
          <div class="step-num">2</div>
          <div class="step-content">
            <h4>发送延迟消息</h4>
            <p>消息进入延迟队列，设置TTL</p>
          </div>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
        <div class="flow-step">
          <div class="step-num">3</div>
          <div class="step-content">
            <h4>等待过期</h4>
            <p>消息在队列中等待指定时间</p>
          </div>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
        <div class="flow-step">
          <div class="step-num">4</div>
          <div class="step-content">
            <h4>转发到死信队列</h4>
            <p>消息过期，自动转发</p>
          </div>
          <el-icon class="arrow"><ArrowRight /></el-icon>
        </div>
        <div class="flow-step">
          <div class="step-num">5</div>
          <div class="step-content">
            <h4>消费者处理</h4>
            <p>检查订单状态，未支付则取消</p>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 操作区域 -->
    <el-card class="operation-card">
      <template #header>
        <span>操作演示</span>
      </template>
      
      <!-- 创建订单 -->
      <div class="operation-section">
        <h3>1. 创建订单并发送延迟消息</h3>
        <el-form :inline="true" :model="createForm">
          <el-form-item label="用户ID">
            <el-input-number v-model="createForm.userId" :min="1" />
          </el-form-item>
          <el-form-item label="延迟时间（秒）">
            <el-input-number v-model="createForm.delaySeconds" :min="5" :max="300" />
            <span class="unit">秒</span>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="createOrder" :loading="loading.create">
              <el-icon><Plus /></el-icon>创建订单
            </el-button>
          </el-form-item>
        </el-form>
        <el-alert v-if="createResult" :title="createResult.message" :type="createResult.success ? 'success' : 'error'" show-icon />
      </div>

      <el-divider />

      <!-- 查询和支付 -->
      <div class="operation-section">
        <h3>2. 查询订单状态 / 模拟支付</h3>
        <el-form :inline="true" :model="queryForm">
          <el-form-item label="订单ID">
            <el-input-number v-model="queryForm.orderId" :min="1" />
          </el-form-item>
          <el-form-item>
            <el-button type="info" @click="queryOrder" :loading="loading.query">
              <el-icon><Search /></el-icon>查询状态
            </el-button>
            <el-button type="success" @click="payOrder" :loading="loading.pay">
              <el-icon><Money /></el-icon>模拟支付
            </el-button>
            <el-button type="danger" @click="cancelOrder" :loading="loading.cancel">
              <el-icon><CircleClose /></el-icon>立即取消
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 订单信息展示 -->
      <el-card v-if="orderInfo" class="order-info-card" shadow="hover">
        <template #header>
          <span>订单信息</span>
          <el-tag :type="getStatusType(orderInfo.statusCode)">{{ orderInfo.status }}</el-tag>
        </template>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单ID">{{ orderInfo.orderId }}</el-descriptions-item>
          <el-descriptions-item label="用户ID">{{ orderInfo.userId }}</el-descriptions-item>
          <el-descriptions-item label="商品名称">{{ orderInfo.productName }}</el-descriptions-item>
          <el-descriptions-item label="金额">¥{{ orderInfo.amount }}</el-descriptions-item>
          <el-descriptions-item label="创建时间">{{ formatTime(orderInfo.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="支付时间">{{ formatTime(orderInfo.payTime) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="取消时间">{{ formatTime(orderInfo.cancelTime) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="取消原因">{{ orderInfo.cancelReason || '-' }}</el-descriptions-item>
        </el-descriptions>
      </el-card>
    </el-card>

    <!-- 测试场景说明 -->
    <el-card class="test-scenario-card">
      <template #header>
        <span>推荐测试场景</span>
      </template>
      <el-timeline>
        <el-timeline-item type="primary" :hollow="true">
          <h4>场景一：订单超时自动取消</h4>
          <p>1. 创建订单，延迟时间设为10秒</p>
          <p>2. 等待10秒（可以多次查询观察状态）</p>
          <p>3. 订单状态自动变为"已取消"</p>
        </el-timeline-item>
        <el-timeline-item type="success" :hollow="true">
          <h4>场景二：支付后不被取消</h4>
          <p>1. 创建订单，延迟时间设为30秒</p>
          <p>2. 在30秒内点击"模拟支付"</p>
          <p>3. 等待30秒后查询，订单状态仍为"已支付"</p>
        </el-timeline-item>
        <el-timeline-item type="warning" :hollow="true">
          <h4>场景三：立即取消</h4>
          <p>1. 创建订单</p>
          <p>2. 点击"立即取消"</p>
          <p>3. 订单立即被取消，不经过延迟</p>
        </el-timeline-item>
      </el-timeline>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import rabbitmqApi from '@/api/rabbitmq.js'
import { 
  Timer, Switch, Collection, Link, Warning, 
  ArrowRight, Plus, Search, Money, CircleClose 
} from '@element-plus/icons-vue'

// 加载状态
const loading = reactive({
  create: false,
  query: false,
  pay: false,
  cancel: false
})

// 表单数据
const createForm = reactive({
  userId: 1,
  delaySeconds: 10
})

const queryForm = reactive({
  orderId: null
})

// 结果数据
const createResult = ref(null)
const orderInfo = ref(null)

/**
 * 创建订单并发送延迟消息
 */
const createOrder = async () => {
  loading.create = true
  try {
    const delayTime = createForm.delaySeconds * 1000 // 转换为毫秒
    const res = await rabbitmqApi.createOrderWithDelay(createForm.userId, delayTime)
    createResult.value = res
    
    if (res.success) {
      ElMessage.success(`订单创建成功，ID：${res.orderId}`)
      // 自动填充查询表单
      queryForm.orderId = res.orderId
      // 自动查询一次
      await queryOrder()
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    ElMessage.error('创建订单失败：' + error.message)
  } finally {
    loading.create = false
  }
}

/**
 * 查询订单状态
 */
const queryOrder = async () => {
  if (!queryForm.orderId) {
    ElMessage.warning('请输入订单ID')
    return
  }
  
  loading.query = true
  try {
    const res = await rabbitmqApi.getOrderStatus(queryForm.orderId)
    if (res.success) {
      orderInfo.value = res
      ElMessage.success('查询成功')
    } else {
      ElMessage.error(res.message)
      orderInfo.value = null
    }
  } catch (error) {
    ElMessage.error('查询失败：' + error.message)
    orderInfo.value = null
  } finally {
    loading.query = false
  }
}

/**
 * 模拟支付订单
 */
const payOrder = async () => {
  if (!queryForm.orderId) {
    ElMessage.warning('请输入订单ID')
    return
  }
  
  loading.pay = true
  try {
    const res = await rabbitmqApi.payOrder(queryForm.orderId)
    if (res.success) {
      ElMessage.success('支付成功')
      await queryOrder() // 刷新订单状态
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    ElMessage.error('支付失败：' + error.message)
  } finally {
    loading.pay = false
  }
}

/**
 * 立即取消订单
 */
const cancelOrder = async () => {
  if (!queryForm.orderId) {
    ElMessage.warning('请输入订单ID')
    return
  }
  
  loading.cancel = true
  try {
    const res = await rabbitmqApi.cancelImmediately(queryForm.orderId)
    if (res.success) {
      ElMessage.success('取消消息已发送')
      // 等待1秒后查询，让消费者有时间处理
      setTimeout(() => queryOrder(), 1000)
    } else {
      ElMessage.error(res.message)
    }
  } catch (error) {
    ElMessage.error('取消失败：' + error.message)
  } finally {
    loading.cancel = false
  }
}

/**
 * 获取状态标签类型
 */
const getStatusType = (statusCode) => {
  const types = {
    0: 'warning',   // 待支付
    1: 'success',   // 已支付
    2: 'primary',   // 已发货
    3: 'info',      // 已完成
    4: 'danger'     // 已取消
  }
  return types[statusCode] || 'info'
}

/**
 * 格式化时间
 */
const formatTime = (time) => {
  if (!time) return null
  return new Date(time).toLocaleString()
}
</script>

<style scoped>
.rabbitmq-demo {
  padding: 20px;
}

.header-card {
  margin-bottom: 20px;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 20px;
  font-weight: bold;
}

.header-title .el-icon {
  font-size: 24px;
  color: #409eff;
}

.header-desc {
  color: #666;
  line-height: 1.8;
}

.header-desc p {
  margin: 0 0 10px 0;
}

.concept-card,
.flow-card,
.operation-card,
.test-scenario-card {
  margin-bottom: 20px;
}

.concept-item {
  text-align: center;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
  transition: all 0.3s;
}

.concept-item:hover {
  background: #e6f2ff;
  transform: translateY(-2px);
}

.concept-item h4 {
  margin: 10px 0;
  color: #303133;
}

.concept-item p {
  margin: 0;
  font-size: 12px;
  color: #666;
}

.icon-exchange,
.icon-queue,
.icon-binding,
.icon-dlx {
  font-size: 40px;
  color: #409eff;
}

.flow-steps {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px;
}

.flow-step {
  display: flex;
  align-items: center;
  flex: 1;
}

.step-num {
  width: 36px;
  height: 36px;
  line-height: 36px;
  text-align: center;
  background: #409eff;
  color: white;
  border-radius: 50%;
  font-weight: bold;
  margin-right: 10px;
  flex-shrink: 0;
}

.step-content h4 {
  margin: 0 0 5px 0;
  font-size: 14px;
  color: #303133;
}

.step-content p {
  margin: 0;
  font-size: 12px;
  color: #666;
}

.arrow {
  font-size: 20px;
  color: #c0c4cc;
  margin: 0 15px;
}

.operation-section {
  margin-bottom: 20px;
}

.operation-section h3 {
  margin: 0 0 15px 0;
  color: #303133;
  font-size: 16px;
}

.unit {
  margin-left: 5px;
  color: #666;
}

.order-info-card {
  margin-top: 20px;
  background: #f5f7fa;
}

.test-scenario-card h4 {
  margin: 0 0 10px 0;
  color: #303133;
}

.test-scenario-card p {
  margin: 5px 0;
  color: #666;
  font-size: 14px;
}
</style>
