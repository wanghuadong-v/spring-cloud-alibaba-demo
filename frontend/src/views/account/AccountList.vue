<template>
  <div class="account-list">
    <!-- 说明卡片 -->
    <el-alert
      title="账户管理"
      type="info"
      description="账户服务是分布式事务演示的核心组件，负责管理用户余额。当订单服务创建订单时，会调用此服务扣减余额。"
      show-icon
      :closable="false"
      style="margin-bottom: 20px;"
    />

    <!-- 操作区域 -->
    <el-card style="margin-bottom: 20px;">
      <template #header>
        <div class="card-header">
          <span>账户操作</span>
        </div>
      </template>
      
      <el-row :gutter="20">
        <el-col :span="8">
          <el-card shadow="hover">
            <h4>初始化账户</h4>
            <p class="desc">为新用户创建账户并设置初始余额</p>
            <el-form :model="initForm" label-width="80px">
              <el-form-item label="用户ID">
                <el-input-number v-model="initForm.userId" :min="1" style="width: 100%;" />
              </el-form-item>
              <el-form-item label="初始余额">
                <el-input-number v-model="initForm.balance" :min="0" :precision="2" style="width: 100%;" />
              </el-form-item>
              <el-button type="primary" @click="handleInit" :loading="loading.init">
                初始化账户
              </el-button>
            </el-form>
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card shadow="hover">
            <h4>账户充值</h4>
            <p class="desc">为已有账户充值</p>
            <el-form :model="rechargeForm" label-width="80px">
              <el-form-item label="用户ID">
                <el-input-number v-model="rechargeForm.userId" :min="1" style="width: 100%;" />
              </el-form-item>
              <el-form-item label="充值金额">
                <el-input-number v-model="rechargeForm.amount" :min="0.01" :precision="2" style="width: 100%;" />
              </el-form-item>
              <el-button type="success" @click="handleRecharge" :loading="loading.recharge">
                充值
              </el-button>
            </el-form>
          </el-card>
        </el-col>
        
        <el-col :span="8">
          <el-card shadow="hover">
            <h4>查询账户</h4>
            <p class="desc">查询账户余额和详细信息</p>
            <el-form :model="queryForm" label-width="80px">
              <el-form-item label="用户ID">
                <el-input-number v-model="queryForm.userId" :min="1" style="width: 100%;" />
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleQuery" :loading="loading.query">
                  查询
                </el-button>
                <el-button @click="clearResult">清空</el-button>
              </el-form-item>
            </el-form>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <!-- 查询结果 -->
    <el-card v-if="accountInfo">
      <template #header>
        <div class="card-header">
          <span>账户详情</span>
          <el-tag :type="accountInfo.success ? 'success' : 'danger'">
            {{ accountInfo.success ? '查询成功' : '查询失败' }}
          </el-tag>
        </div>
      </template>
      
      <el-descriptions :column="3" border v-if="accountInfo.success">
        <el-descriptions-item label="账户ID">{{ accountInfo.account?.id }}</el-descriptions-item>
        <el-descriptions-item label="用户ID">{{ accountInfo.account?.userId }}</el-descriptions-item>
        <el-descriptions-item label="当前余额">
          <span style="color: #67C23A; font-weight: bold; font-size: 20px;">
            ¥{{ accountInfo.account?.balance }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="冻结金额">
          <span style="color: #E6A23C;">¥{{ accountInfo.account?.frozenBalance }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ accountInfo.account?.createTime }}</el-descriptions-item>
        <el-descriptions-item label="更新时间">{{ accountInfo.account?.updateTime }}</el-descriptions-item>
      </el-descriptions>
      
      <el-alert
        v-else
        :title="accountInfo.message"
        type="error"
        show-icon
        :closable="false"
      />
    </el-card>

    <!-- 操作说明 -->
    <el-card style="margin-top: 20px;">
      <template #header>
        <div class="card-header">
          <span>功能说明</span>
        </div>
      </template>
      
      <el-collapse>
        <el-collapse-item title="初始化账户" name="1">
          <p>为新用户创建账户并设置初始余额。通常在用户注册后调用，给用户赠送初始资金用于测试。</p>
          <p>对应后端接口：<code>POST /account/init</code></p>
        </el-collapse-item>
        <el-collapse-item title="账户充值" name="2">
          <p>为已有账户增加余额。这是一个本地事务操作，不涉及分布式事务。</p>
          <p>对应后端接口：<code>POST /account/recharge</code></p>
        </el-collapse-item>
        <el-collapse-item title="扣减余额（分布式事务）" name="3">
          <p>扣减账户余额，参与分布式事务。当订单服务调用此接口时，扣减操作会被纳入 Seata 全局事务管理。</p>
          <p>如果订单创建失败，扣减的余额会自动回滚。</p>
          <p>对应后端接口：<code>POST /account/deduct</code></p>
        </el-collapse-item>
      </el-collapse>
    </el-card>
  </div>
</template>

<script setup>
/**
 * 账户管理页面
 * 
 * 功能：
 * 1. 初始化账户（创建账户并设置余额）
 * 2. 账户充值
 * 3. 查询账户信息
 * 
 * 技术要点：
 * - 账户服务是分布式事务的参与者
 * - 扣减余额操作可以被 Seata 全局事务回滚
 */
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { accountApi } from '@/api/index.js'

// ==================== 数据定义 ====================

const initForm = reactive({
  userId: 1,
  balance: 10000
})

const rechargeForm = reactive({
  userId: 1,
  amount: 1000
})

const queryForm = reactive({
  userId: 1
})

const loading = reactive({
  init: false,
  recharge: false,
  query: false
})

const accountInfo = ref(null)

// ==================== 方法定义 ====================

/**
 * 初始化账户
 */
const handleInit = async () => {
  loading.init = true
  try {
    const result = await accountApi.initAccount(initForm.userId, initForm.balance)
    if (result.success) {
      ElMessage.success(`账户初始化成功，初始余额：¥${initForm.balance}`)
      // 自动查询
      queryForm.userId = initForm.userId
      handleQuery()
    } else {
      ElMessage.error(result.message)
    }
  } catch (error) {
    console.error('初始化账户失败:', error)
  } finally {
    loading.init = false
  }
}

/**
 * 账户充值
 */
const handleRecharge = async () => {
  loading.recharge = true
  try {
    const result = await accountApi.recharge(rechargeForm.userId, rechargeForm.amount)
    if (result.success) {
      ElMessage.success(`充值成功，充值金额：¥${rechargeForm.amount}`)
      // 自动查询
      queryForm.userId = rechargeForm.userId
      handleQuery()
    } else {
      ElMessage.error(result.message)
    }
  } catch (error) {
    console.error('充值失败:', error)
  } finally {
    loading.recharge = false
  }
}

/**
 * 查询账户
 */
const handleQuery = async () => {
  loading.query = true
  try {
    const result = await accountApi.getAccountInfo(queryForm.userId)
    accountInfo.value = result
    if (result.success) {
      ElMessage.success('查询成功')
    }
  } catch (error) {
    console.error('查询账户失败:', error)
  } finally {
    loading.query = false
  }
}

/**
 * 清空查询结果
 */
const clearResult = () => {
  accountInfo.value = null
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.desc {
  font-size: 12px;
  color: #909399;
  margin-bottom: 15px;
}

h4 {
  margin: 0 0 10px 0;
  color: #303133;
}

code {
  background-color: #f4f4f5;
  padding: 2px 6px;
  border-radius: 4px;
  font-family: monospace;
  color: #409EFF;
}
</style>
