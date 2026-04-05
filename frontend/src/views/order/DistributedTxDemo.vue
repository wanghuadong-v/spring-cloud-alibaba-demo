<template>
  <div class="distributed-tx-demo">
    <!-- 说明卡片 -->
    <el-alert
      title="分布式事务演示（Seata）"
      type="info"
      description="本页面演示分布式事务的核心流程：创建订单时，同时扣减账户余额。如果订单创建失败，扣减的余额会自动回滚。"
      show-icon
      :closable="false"
      style="margin-bottom: 20px;"
    />

    <!-- 步骤说明 -->
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <el-card class="step-card">
          <div class="step-number">1</div>
          <h4>验证用户</h4>
          <p>调用 user-service 验证用户是否存在</p>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="step-card">
          <div class="step-number">2</div>
          <h4>扣减余额</h4>
          <p>调用 account-service 扣减账户余额</p>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="step-card">
          <div class="step-number">3</div>
          <h4>创建订单</h4>
          <p>在 order-service 本地数据库创建订单</p>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="step-card">
          <div class="step-number">4</div>
          <h4>事务提交/回滚</h4>
          <p>Seata 协调全局事务，失败时自动回滚</p>
        </el-card>
      </el-col>
    </el-row>

    <!-- 账户信息查询 -->
    <el-card style="margin-bottom: 20px;">
      <template #header>
        <div class="card-header">
          <span>账户信息查询</span>
        </div>
      </template>
      <el-form :inline="true" :model="queryForm">
        <el-form-item label="用户ID">
          <el-input-number v-model="queryForm.userId" :min="1" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="queryAccount">查询账户</el-button>
          <el-button type="success" @click="initAccount">初始化账户（充值10000）</el-button>
        </el-form-item>
      </el-form>

      <!-- 账户信息展示 -->
      <el-descriptions :column="3" border v-if="accountInfo" style="margin-top: 20px;">
        <el-descriptions-item label="账户ID">{{ accountInfo.account?.id }}</el-descriptions-item>
        <el-descriptions-item label="用户ID">{{ accountInfo.account?.userId }}</el-descriptions-item>
        <el-descriptions-item label="当前余额">
          <span style="color: #67C23A; font-weight: bold; font-size: 18px;">
            ¥{{ accountInfo.account?.balance }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="冻结金额">¥{{ accountInfo.account?.frozenBalance }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ accountInfo.account?.createTime }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ accountInfo.account?.updateTime }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <!-- 创建订单（分布式事务） -->
    <el-card>
      <template #header>
        <div class="card-header">
          <span>创建订单（分布式事务）</span>
          <el-tag type="danger">核心演示</el-tag>
        </div>
      </template>
      
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
        style="max-width: 600px;"
      >
        <el-form-item label="用户ID" prop="userId">
          <el-input-number v-model="formData.userId" :min="1" style="width: 100%;" />
          <div class="form-tip">请确保该用户已初始化账户</div>
        </el-form-item>
        <el-form-item label="商品名称" prop="productName">
          <el-input v-model="formData.productName" placeholder="请输入商品名称" />
        </el-form-item>
        <el-form-item label="订单金额" prop="amount">
          <el-input-number 
            v-model="formData.amount" 
            :min="0.01" 
            :precision="2" 
            style="width: 100%;" 
          />
          <div class="form-tip">如果金额超过5000，后端会模拟异常触发事务回滚</div>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
            创建订单（启用分布式事务）
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 执行结果 -->
    <el-dialog v-model="resultDialogVisible" title="执行结果" width="600px">
      <el-result
        :icon="resultData?.success ? 'success' : 'error'"
        :title="resultData?.success ? '订单创建成功' : '订单创建失败'"
        :sub-title="resultData?.message"
      >
        <template #extra>
          <el-descriptions :column="1" border v-if="resultData?.success">
            <el-descriptions-item label="订单ID">{{ resultData.order?.id }}</el-descriptions-item>
            <el-descriptions-item label="商品名称">{{ resultData.order?.productName }}</el-descriptions-item>
            <el-descriptions-item label="订单金额">¥{{ resultData.order?.amount }}</el-descriptions-item>
            <el-descriptions-item label="扣减后余额">¥{{ resultData.deductInfo?.balance }}</el-descriptions-item>
          </el-descriptions>
        </template>
      </el-result>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 分布式事务演示页面
 * 
 * 【核心演示功能】
 * 本页面演示 Spring Cloud + Seata 实现分布式事务的完整流程
 * 
 * 业务场景：
 * 用户下单购买商品，需要同时完成：
 * 1. 验证用户存在（user-service）
 * 2. 扣减账户余额（account-service）
 * 3. 创建订单记录（order-service）
 * 
 * 分布式事务保证：
 * - 如果步骤3失败，步骤2扣减的余额会自动回滚
 * - 使用 @GlobalTransactional 注解开启全局事务
 * 
 * 测试方法：
 * 1. 先初始化账户（给用户充值）
 * 2. 创建小额订单（<5000），应该成功
 * 3. 创建大额订单（>5000），会触发异常，观察余额是否回滚
 */
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { orderApi, accountApi } from '@/api/index.js'

// ==================== 数据定义 ====================

const queryForm = reactive({
  userId: 1
})

const formData = reactive({
  userId: 1,
  productName: '',
  amount: 1000
})

const formRules = {
  userId: [{ required: true, message: '请输入用户ID', trigger: 'blur' }],
  productName: [{ required: true, message: '请输入商品名称', trigger: 'blur' }],
  amount: [{ required: true, message: '请输入金额', trigger: 'blur' }]
}

const formRef = ref(null)
const submitLoading = ref(false)
const accountInfo = ref(null)
const resultDialogVisible = ref(false)
const resultData = ref(null)

// ==================== 方法定义 ====================

/**
 * 查询账户信息
 * 
 * 用于查看当前余额，验证分布式事务是否回滚成功
 */
const queryAccount = async () => {
  try {
    const result = await accountApi.getAccountInfo(queryForm.userId)
    if (result.success) {
      accountInfo.value = result
      ElMessage.success('查询成功')
    } else {
      ElMessage.warning(result.message)
      accountInfo.value = null
    }
  } catch (error) {
    console.error('查询账户失败:', error)
  }
}

/**
 * 初始化账户
 * 
 * 给指定用户创建账户并充值（默认10000元）
 * 用于测试前的准备工作
 */
const initAccount = async () => {
  try {
    const result = await accountApi.initAccount(queryForm.userId, 10000)
    if (result.success) {
      ElMessage.success('账户初始化成功，充值10000元')
      queryAccount()
    } else {
      ElMessage.error(result.message)
    }
  } catch (error) {
    console.error('初始化账户失败:', error)
  }
}

/**
 * 提交创建订单（分布式事务版本）
 * 
 * 关键流程：
 * 1. 前端调用 orderApi.createOrderWithDistributedTx()
 * 2. order-service 开启 Seata 全局事务
 * 3. order-service 调用 user-service 验证用户
 * 4. order-service 调用 account-service 扣减余额
 * 5. order-service 本地创建订单
 * 6. 如果第5步失败，Seata 会通知 account-service 回滚余额
 */
const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    const result = await orderApi.createOrderWithDistributedTx(formData)
    resultData.value = result
    resultDialogVisible.value = true
    
    if (result.success) {
      ElMessage.success('订单创建成功')
    } else {
      ElMessage.error(result.message)
    }
  } catch (error) {
    // 异常情况下，可能是事务回滚触发的错误
    resultData.value = {
      success: false,
      message: '订单创建失败，分布式事务已回滚：' + error.message
    }
    resultDialogVisible.value = true
    console.error('创建订单失败:', error)
  } finally {
    submitLoading.value = false
  }
}
</script>

<style scoped>
.step-card {
  text-align: center;
  height: 150px;
  position: relative;
}

.step-number {
  width: 40px;
  height: 40px;
  line-height: 40px;
  border-radius: 50%;
  background: #409EFF;
  color: #fff;
  font-size: 20px;
  font-weight: bold;
  margin: 0 auto 10px;
}

.step-card h4 {
  margin: 10px 0;
  color: #303133;
}

.step-card p {
  font-size: 12px;
  color: #606266;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}
</style>
