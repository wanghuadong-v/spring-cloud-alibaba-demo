<template>
  <div class="order-list">
    <!-- 页面标题和操作按钮 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>订单列表</span>
          <div>
            <el-button type="success" @click="handleTestFeign" style="margin-right: 10px;">
              <el-icon><Connection /></el-icon>测试 Feign 调用
            </el-button>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>创建订单
            </el-button>
          </div>
        </div>
      </template>

      <!-- 数据表格 -->
      <el-table :data="orderList" v-loading="loading" stripe border>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="id" label="订单ID" width="80" />
        <el-table-column prop="userId" label="用户ID" width="80" />
        <el-table-column prop="productName" label="商品名称" min-width="150" />
        <el-table-column prop="amount" label="金额" width="120">
          <template #default="{ row }">
            <span style="color: #f56c6c; font-weight: bold;">
              ¥{{ row.amount }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 空数据提示 -->
      <el-empty v-if="!loading && orderList.length === 0" description="暂无订单数据" />
    </el-card>

    <!-- 创建订单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      title="创建订单"
      width="500px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="用户ID" prop="userId">
          <el-input-number v-model="formData.userId" :min="1" style="width: 100%;" />
          <div class="form-tip">请输入已存在的用户ID</div>
        </el-form-item>
        <el-form-item label="商品名称" prop="productName">
          <el-input v-model="formData.productName" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="金额" prop="amount">
          <el-input-number 
            v-model="formData.amount" 
            :min="0.01" 
            :precision="2" 
            style="width: 100%;" 
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
          创建
        </el-button>
      </template>
    </el-dialog>

    <!-- 订单详情对话框 -->
    <el-dialog
      v-model="detailDialogVisible"
      title="订单详情"
      width="600px"
    >
      <el-descriptions :column="2" border v-if="orderDetail">
        <el-descriptions-item label="订单ID">{{ orderDetail.order?.id }}</el-descriptions-item>
        <el-descriptions-item label="用户ID">{{ orderDetail.order?.userId }}</el-descriptions-item>
        <el-descriptions-item label="商品名称" :span="2">{{ orderDetail.order?.productName }}</el-descriptions-item>
        <el-descriptions-item label="金额">
          <span style="color: #f56c6c; font-weight: bold;">¥{{ orderDetail.order?.amount }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(orderDetail.order?.status)">
            {{ getStatusText(orderDetail.order?.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">{{ orderDetail.order?.createTime }}</el-descriptions-item>
      </el-descriptions>
      
      <el-divider content-position="left">用户信息（通过 Feign 调用获取）</el-divider>
      
      <el-descriptions :column="2" border v-if="orderDetail?.userInfo">
        <el-descriptions-item label="用户名">{{ orderDetail.userInfo?.username }}</el-descriptions-item>
        <el-descriptions-item label="用户ID">{{ orderDetail.userInfo?.id }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ orderDetail.userInfo?.email }}</el-descriptions-item>
        <el-descriptions-item label="年龄">{{ orderDetail.userInfo?.age }}</el-descriptions-item>
        <el-descriptions-item label="数据来源">
          <el-tag :type="orderDetail.userSource === '正常服务' ? 'success' : 'warning'">
            {{ orderDetail.userSource }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- Feign 调用测试结果对话框 -->
    <el-dialog
      v-model="feignDialogVisible"
      title="Feign 调用测试结果"
      width="600px"
    >
      <el-alert
        v-if="feignResult"
        :title="feignResult.success ? '调用成功' : '调用失败'"
        :type="feignResult.success ? 'success' : 'error'"
        :description="feignResult.message"
        show-icon
        :closable="false"
        style="margin-bottom: 20px;"
      />
      <el-descriptions :column="1" border v-if="feignResult?.userServiceInfo">
        <el-descriptions-item label="服务名称">{{ feignResult.userServiceInfo?.serviceName }}</el-descriptions-item>
        <el-descriptions-item label="服务版本">{{ feignResult.userServiceInfo?.serviceVersion }}</el-descriptions-item>
        <el-descriptions-item label="服务端口号">{{ feignResult.userServiceInfo?.port }}</el-descriptions-item>
        <el-descriptions-item label="时间戳">{{ feignResult.userServiceInfo?.timestamp }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 订单管理页面
 * 
 * 功能：
 * 1. 展示订单列表
 * 2. 创建订单（演示 OpenFeign 调用 user-service）
 * 3. 查看订单详情（包含通过 Feign 获取的用户信息）
 * 4. 测试 Feign 调用
 * 
 * 技术要点：
 * - 订单服务通过 OpenFeign 调用用户服务
 * - 展示服务间调用的结果
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Connection } from '@element-plus/icons-vue'
import { orderApi } from '@/api/index.js'

// ==================== 数据定义 ====================

const orderList = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const detailDialogVisible = ref(false)
const feignDialogVisible = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)
const orderDetail = ref(null)
const feignResult = ref(null)

const formData = reactive({
  userId: 1,
  productName: '',
  amount: 99.99
})

const formRules = {
  userId: [{ required: true, message: '请输入用户ID', trigger: 'blur' }],
  productName: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }]
}

// ==================== 方法定义 ====================

/**
 * 获取订单列表
 */
const fetchOrderList = async () => {
  loading.value = true
  try {
    const data = await orderApi.getAllOrders()
    orderList.value = data
  } catch (error) {
    console.error('获取订单列表失败:', error)
  } finally {
    loading.value = false
  }
}

/**
 * 获取状态标签类型
 */
const getStatusType = (status) => {
  const types = { 0: 'info', 1: 'success', 2: 'warning', 3: 'success' }
  return types[status] || 'info'
}

/**
 * 获取状态文本
 */
const getStatusText = (status) => {
  const texts = { 0: '待支付', 1: '已支付', 2: '已发货', 3: '已完成' }
  return texts[status] || '未知'
}

/**
 * 打开创建订单对话框
 */
const handleAdd = () => {
  formData.userId = 1
  formData.productName = ''
  formData.amount = 99.99
  dialogVisible.value = true
}

/**
 * 提交创建订单
 */
const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    const result = await orderApi.createOrder(formData)
    if (result.success) {
      ElMessage.success(result.message)
      dialogVisible.value = false
      fetchOrderList()
    } else {
      ElMessage.error(result.message)
    }
  } catch (error) {
    console.error('创建订单失败:', error)
  } finally {
    submitLoading.value = false
  }
}

/**
 * 查看订单详情
 */
const handleView = async (row) => {
  try {
    const result = await orderApi.getOrderById(row.id)
    if (result.success) {
      orderDetail.value = result
      detailDialogVisible.value = true
    } else {
      ElMessage.error(result.message)
    }
  } catch (error) {
    console.error('获取订单详情失败:', error)
  }
}

/**
 * 测试 Feign 调用
 */
const handleTestFeign = async () => {
  try {
    const result = await orderApi.testFeign()
    feignResult.value = result
    feignDialogVisible.value = true
  } catch (error) {
    console.error('测试 Feign 调用失败:', error)
  }
}

// ==================== 生命周期 ====================

onMounted(() => {
  fetchOrderList()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.table-card {
  margin-bottom: 20px;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}
</style>
