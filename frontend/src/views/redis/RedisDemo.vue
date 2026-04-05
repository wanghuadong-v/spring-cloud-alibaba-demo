<template>
  <div class="redis-demo">
    <!-- 页面标题 -->
    <el-alert
      title="Redis 功能演示"
      type="info"
      description="本页面演示 Redis 在微服务中的常见应用场景：Hash 存储、计数器、分布式锁"
      show-icon
      :closable="false"
      style="margin-bottom: 20px;"
    />

    <!-- ==================== Hash 存储演示 ==================== -->
    <el-card style="margin-bottom: 20px;">
      <template #header>
        <div class="card-header">
          <span>
            <el-icon><Box /></el-icon>
            Hash 存储演示
          </span>
          <el-tag type="success">数据结构</el-tag>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form :model="hashForm" label-width="100px">
            <el-form-item label="用户ID">
              <el-input-number v-model="hashForm.userId" :min="1" style="width: 100%;" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleCacheHash" :loading="loading.hash">
                缓存为 Hash
              </el-button>
            </el-form-item>
          </el-form>
        </el-col>
        <el-col :span="12">
          <el-descriptions :column="1" border v-if="hashResult" title="缓存结果">
            <el-descriptions-item label="状态">
              <el-tag :type="hashResult.success ? 'success' : 'danger'">
                {{ hashResult.success ? '成功' : '失败' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="消息">{{ hashResult.message }}</el-descriptions-item>
            <el-descriptions-item label="缓存数据" v-if="hashResult.cachedData">
              <pre>{{ JSON.stringify(hashResult.cachedData, null, 2) }}</pre>
            </el-descriptions-item>
          </el-descriptions>
        </el-col>
      </el-row>

      <el-divider content-position="left">使用说明</el-divider>
      <el-row>
        <el-col :span="24">
          <el-timeline>
            <el-timeline-item type="primary">
              <h4>什么是 Hash？</h4>
              <p>Redis Hash 是一个键值对集合，适合存储对象。与 String 存储整个对象 JSON 不同，Hash 可以单独修改某个字段。</p>
            </el-timeline-item>
            <el-timeline-item type="success">
              <h4>适用场景</h4>
              <p>• 用户信息缓存（需要频繁修改某个字段，如积分、等级）</p>
              <p>• 商品库存（单独修改库存数量，不影响其他字段）</p>
              <p>• 配置信息（按字段存储，方便读取单个配置）</p>
            </el-timeline-item>
          </el-timeline>
        </el-col>
      </el-row>
    </el-card>

    <!-- ==================== 计数器演示 ==================== -->
    <el-card style="margin-bottom: 20px;">
      <template #header>
        <div class="card-header">
          <span>
            <el-icon><TrendCharts /></el-icon>
            计数器演示
          </span>
          <el-tag type="warning">原子操作</el-tag>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form :model="counterForm" label-width="100px">
            <el-form-item label="计数器键">
              <el-input v-model="counterForm.key" placeholder="默认: visit:count" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleGetCounter" :loading="loading.counter">
                访问计数 +1
              </el-button>
              <el-button @click="counterForm.key = 'visit:count'; counterResult = null">
                重置
              </el-button>
            </el-form-item>
          </el-form>
        </el-col>
        <el-col :span="12">
          <div v-if="counterResult" class="counter-display">
            <h3>当前计数</h3>
            <div class="counter-number">{{ counterResult.count }}</div>
            <p class="counter-key">键: {{ counterResult.key }}</p>
            <p class="counter-message">{{ counterResult.message }}</p>
          </div>
          <el-empty v-else description="点击按钮开始计数" />
        </el-col>
      </el-row>

      <el-divider content-position="left">使用说明</el-divider>
      <el-row>
        <el-col :span="24">
          <el-timeline>
            <el-timeline-item type="primary">
              <h4>原子递增</h4>
              <p>Redis 的 INCR 命令是原子操作，即使多个客户端同时执行，也不会出现并发问题。</p>
            </el-timeline-item>
            <el-timeline-item type="success">
              <h4>适用场景</h4>
              <p>• 接口限流（统计单位时间内的访问次数）</p>
              <p>• 生成唯一 ID（全局递增序列号）</p>
              <p>• 统计 PV/UV（页面访问量统计）</p>
              <p>• 点赞/收藏计数</p>
            </el-timeline-item>
          </el-timeline>
        </el-col>
      </el-row>
    </el-card>

    <!-- ==================== 分布式锁演示 ==================== -->
    <el-card>
      <template #header>
        <div class="card-header">
          <span>
            <el-icon><Lock /></el-icon>
            分布式锁演示
          </span>
          <el-tag type="danger">并发控制</el-tag>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="12">
          <el-form :model="lockForm" label-width="100px">
            <el-form-item label="资源名称">
              <el-input v-model="lockForm.resource" placeholder="如: order:123" />
            </el-form-item>
            <el-form-item label="锁值">
              <el-input v-model="lockForm.lockValue" disabled placeholder="获取锁后自动填充">
                <template #append>
                  <el-button @click="copyLockValue" v-if="lockForm.lockValue">
                    复制
                  </el-button>
                </template>
              </el-input>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleTryLock" :loading="loading.lock" :disabled="!!lockForm.lockValue">
                获取锁
              </el-button>
              <el-button type="danger" @click="handleUnlock" :disabled="!lockForm.lockValue" :loading="loading.unlock">
                释放锁
              </el-button>
            </el-form-item>
          </el-form>
        </el-col>
        <el-col :span="12">
          <el-descriptions :column="1" border v-if="lockResult" title="操作结果">
            <el-descriptions-item label="状态">
              <el-tag :type="lockResult.success ? 'success' : 'danger'">
                {{ lockResult.success ? '成功' : '失败' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="消息">{{ lockResult.message }}</el-descriptions-item>
            <el-descriptions-item label="提示" v-if="lockResult.tip">
              <el-alert :title="lockResult.tip" type="info" :closable="false" />
            </el-descriptions-item>
          </el-descriptions>
        </el-col>
      </el-row>

      <el-divider content-position="left">使用说明</el-divider>
      <el-row>
        <el-col :span="24">
          <el-timeline>
            <el-timeline-item type="primary">
              <h4>什么是分布式锁？</h4>
              <p>在分布式系统中，多个服务实例可能同时操作同一资源。分布式锁保证同一时间只有一个实例能操作该资源。</p>
            </el-timeline-item>
            <el-timeline-item type="success">
              <h4>实现原理</h4>
              <p>• 使用 SET key value NX EX seconds 命令</p>
              <p>• NX：只有 key 不存在时才设置（保证互斥）</p>
              <p>• EX：设置过期时间（防止死锁）</p>
              <p>• 释放锁时使用 Lua 脚本保证原子性</p>
            </el-timeline-item>
            <el-timeline-item type="warning">
              <h4>适用场景</h4>
              <p>• 防止重复提交（订单创建、支付）</p>
              <p>• 秒杀库存扣减（防止超卖）</p>
              <p>• 定时任务互斥执行（集群环境下只执行一次）</p>
              <p>• 分布式事务中的资源锁定</p>
            </el-timeline-item>
          </el-timeline>
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
/**
 * Redis 功能演示页面
 * 
 * 功能：
 * 1. Hash 存储 - 将用户对象存储为 Hash 结构
 * 2. 计数器 - 原子递增操作演示
 * 3. 分布式锁 - 获取锁和释放锁演示
 * 
 * 技术要点：
 * - 展示 Redis 在不同场景下的应用
 * - 每个功能都有详细的说明和适用场景
 */
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { Box, TrendCharts, Lock } from '@element-plus/icons-vue'
import { redisApi } from '@/api/index.js'

// ==================== 数据定义 ====================

const loading = reactive({
  hash: false,
  counter: false,
  lock: false,
  unlock: false
})

// Hash 表单
const hashForm = reactive({
  userId: 1
})
const hashResult = ref(null)

// 计数器表单
const counterForm = reactive({
  key: 'visit:count'
})
const counterResult = ref(null)

// 分布式锁表单
const lockForm = reactive({
  resource: 'demo:resource',
  lockValue: ''
})
const lockResult = ref(null)

// ==================== 方法定义 ====================

/**
 * Hash 缓存操作
 * 
 * 将用户对象存储为 Redis Hash 结构
 * 优点：可以单独修改某个字段，不需要整个对象重新序列化
 */
const handleCacheHash = async () => {
  loading.hash = true
  try {
    const result = await redisApi.cacheUserAsHash(hashForm.userId)
    hashResult.value = result
    if (result.success) {
      ElMessage.success('用户已缓存为 Hash 结构')
    } else {
      ElMessage.error(result.message)
    }
  } catch (error) {
    console.error('Hash 缓存失败:', error)
  } finally {
    loading.hash = false
  }
}

/**
 * 获取计数器值
 * 
 * 每次调用计数器加 1，使用 Redis 原子递增命令
 * 适用场景：接口限流、生成唯一 ID、统计 PV/UV
 */
const handleGetCounter = async () => {
  loading.counter = true
  try {
    const result = await redisApi.getCounter(counterForm.key || 'visit:count')
    counterResult.value = result
    ElMessage.success(`计数器已更新: ${result.count}`)
  } catch (error) {
    console.error('获取计数器失败:', error)
  } finally {
    loading.counter = false
  }
}

/**
 * 尝试获取分布式锁
 * 
 * 使用 Redis SET NX EX 命令实现
 * - 成功：返回 lockValue，用于后续释放锁
 * - 失败：说明资源已被其他客户端锁定
 */
const handleTryLock = async () => {
  if (!lockForm.resource) {
    ElMessage.warning('请输入资源名称')
    return
  }
  
  loading.lock = true
  try {
    const result = await redisApi.tryLock(lockForm.resource)
    lockResult.value = result
    
    if (result.success) {
      lockForm.lockValue = result.lockValue
      ElMessage.success('获取锁成功，请在10秒内释放')
    } else {
      ElMessage.warning(result.message)
    }
  } catch (error) {
    console.error('获取锁失败:', error)
  } finally {
    loading.lock = false
  }
}

/**
 * 释放分布式锁
 * 
 * 使用 Lua 脚本保证原子性：
 * - 先判断锁的值是否匹配（防止误删他人锁）
 * - 匹配则删除，不匹配则返回失败
 */
const handleUnlock = async () => {
  if (!lockForm.lockValue) {
    ElMessage.warning('没有可释放的锁')
    return
  }
  
  loading.unlock = true
  try {
    const result = await redisApi.unlock(lockForm.resource, lockForm.lockValue)
    lockResult.value = result
    
    if (result.success) {
      lockForm.lockValue = ''
      ElMessage.success('释放锁成功')
    } else {
      ElMessage.warning(result.message)
    }
  } catch (error) {
    console.error('释放锁失败:', error)
  } finally {
    loading.unlock = false
  }
}

/**
 * 复制锁值到剪贴板
 */
const copyLockValue = () => {
  navigator.clipboard.writeText(lockForm.lockValue).then(() => {
    ElMessage.success('已复制到剪贴板')
  })
}
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-weight: bold;
}

.card-header .el-icon {
  margin-right: 8px;
  vertical-align: middle;
}

.counter-display {
  text-align: center;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
  color: #fff;
}

.counter-display h3 {
  margin: 0 0 10px 0;
  font-size: 16px;
  opacity: 0.9;
}

.counter-number {
  font-size: 48px;
  font-weight: bold;
  margin: 10px 0;
  text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.2);
}

.counter-key {
  font-size: 14px;
  opacity: 0.8;
  margin: 5px 0;
}

.counter-message {
  font-size: 12px;
  opacity: 0.7;
  margin: 5px 0 0 0;
}

pre {
  background-color: #f5f7fa;
  padding: 10px;
  border-radius: 4px;
  margin: 0;
  font-size: 12px;
  overflow-x: auto;
}
</style>
