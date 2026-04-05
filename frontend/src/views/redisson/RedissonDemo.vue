<template>
  <div class="redisson-demo">
    <!-- 页面标题 -->
    <el-alert
      title="Redisson 分布式锁演示"
      type="info"
      description="Redisson 是一个基于 Redis 的 Java 驻内存数据网格，提供了比原生 Redis 更强大的分布式锁功能"
      show-icon
      :closable="false"
      style="margin-bottom: 20px;"
    />

    <!-- Redisson vs 原生 Redis 对比 -->
    <el-card style="margin-bottom: 20px;">
      <template #header>
        <div class="card-header">
          <span>Redisson 优势</span>
          <el-tag type="success">功能对比</el-tag>
        </div>
      </template>
      <el-row :gutter="20">
        <el-col :span="12">
          <h4>原生 Redis 分布式锁</h4>
          <el-timeline>
            <el-timeline-item type="info">需要手动实现锁的获取逻辑</el-timeline-item>
            <el-timeline-item type="info">需要手动释放锁，容易忘记</el-timeline-item>
            <el-timeline-item type="info">锁过期时间固定，业务执行时间长会出问题</el-timeline-item>
            <el-timeline-item type="info">不支持锁的续期</el-timeline-item>
            <el-timeline-item type="info">代码复杂，容易出错</el-timeline-item>
          </el-timeline>
        </el-col>
        <el-col :span="12">
          <h4>Redisson 分布式锁</h4>
          <el-timeline>
            <el-timeline-item type="success">封装完善，一行代码获取锁</el-timeline-item>
            <el-timeline-item type="success">自动释放锁，支持 try-finally</el-timeline-item>
            <el-timeline-item type="success">看门狗自动续期，业务执行期间锁不会过期</el-timeline-item>
            <el-timeline-item type="success">支持可重入、公平锁、读写锁等多种类型</el-timeline-item>
            <el-timeline-item type="success">使用简单，像使用本地锁一样</el-timeline-item>
          </el-timeline>
        </el-col>
      </el-row>
    </el-card>

    <!-- ==================== 可重入锁 - 秒杀示例 ==================== -->
    <el-card style="margin-bottom: 20px;">
      <template #header>
        <div class="card-header">
          <span>
            <el-icon><ShoppingCart /></el-icon>
            可重入锁 - 秒杀扣减库存
          </span>
          <el-tag type="danger">最常用</el-tag>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="10">
          <el-form :model="seckillForm" label-width="100px">
            <el-form-item label="商品ID">
              <el-input v-model="seckillForm.productId" placeholder="如: SKU1001" />
            </el-form-item>
            <el-form-item label="购买数量">
              <el-input-number v-model="seckillForm.quantity" :min="1" :max="10" style="width: 100%;" />
            </el-form-item>
            <el-form-item>
              <el-button type="danger" @click="handleSeckill" :loading="loading.seckill">
                立即秒杀
              </el-button>
            </el-form-item>
          </el-form>
        </el-col>
        <el-col :span="14">
          <el-result
            v-if="seckillResult"
            :icon="seckillResult.success ? 'success' : 'error'"
            :title="seckillResult.success ? '秒杀成功' : '秒杀失败'"
            :sub-title="seckillResult.message"
          >
            <template #extra>
              <el-descriptions :column="2" border v-if="seckillResult.success">
                <el-descriptions-item label="商品ID">{{ seckillResult.productId }}</el-descriptions-item>
                <el-descriptions-item label="购买数量">{{ seckillResult.quantity }}</el-descriptions-item>
                <el-descriptions-item label="剩余库存" :span="2">{{ seckillResult.remainStock }}</el-descriptions-item>
              </el-descriptions>
              <el-alert
                v-else
                :title="seckillResult.reason || '库存不足或系统繁忙'"
                type="warning"
                :closable="false"
              />
            </template>
          </el-result>
          <el-empty v-else description="输入商品信息开始秒杀" />
        </el-col>
      </el-row>

      <el-divider content-position="left">代码示例</el-divider>
      <el-alert
        title="Redisson 可重入锁使用方式"
        type="info"
        :closable="false"
      >
        <pre class="code-block">RLock lock = redissonClient.getLock("seckill:stock:" + productId);
try {
    // 尝试获取锁，等待3秒，锁有效期10秒
    boolean locked = lock.tryLock(3, 10, TimeUnit.SECONDS);
    if (locked) {
        try {
            // 执行业务逻辑：查询库存、扣减库存
        } finally {
            lock.unlock(); // 释放锁
        }
    }
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}</pre>
      </el-alert>
    </el-card>

    <!-- ==================== 公平锁 ==================== -->
    <el-card style="margin-bottom: 20px;">
      <template #header>
        <div class="card-header">
          <span>
            <el-icon><Sort /></el-icon>
            公平锁 - 按顺序执行
          </span>
          <el-tag type="warning">防止饥饿</el-tag>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="10">
          <el-form :model="fairLockForm" label-width="100px">
            <el-form-item label="任务ID">
              <el-input v-model="fairLockForm.taskId" placeholder="如: task-001" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleFairLock" :loading="loading.fairLock">
                提交任务
              </el-button>
            </el-form-item>
          </el-form>
          <div class="tip-box">
            <el-alert
              title="提示"
              type="info"
              :closable="false"
              description="快速点击多次按钮，观察任务是否按顺序执行"
            />
          </div>
        </el-col>
        <el-col :span="14">
          <el-descriptions :column="1" border v-if="fairLockResult" title="执行结果">
            <el-descriptions-item label="状态">
              <el-tag :type="fairLockResult.success ? 'success' : 'danger'">
                {{ fairLockResult.success ? '成功' : '失败' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="任务ID">{{ fairLockResult.taskId }}</el-descriptions-item>
            <el-descriptions-item label="锁类型">{{ fairLockResult.lockType }}</el-descriptions-item>
            <el-descriptions-item label="特点">{{ fairLockResult.feature }}</el-descriptions-item>
          </el-descriptions>
          <el-empty v-else description="提交任务查看公平锁效果" />
        </el-col>
      </el-row>
    </el-card>

    <!-- ==================== 读写锁 ==================== -->
    <el-card style="margin-bottom: 20px;">
      <template #header>
        <div class="card-header">
          <span>
            <el-icon><Reading /></el-icon>
            读写锁 - 读共享写独占
          </span>
          <el-tag type="primary">读多写少</el-tag>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="10">
          <el-form :model="rwLockForm" label-width="100px">
            <el-form-item label="资源名称">
              <el-input v-model="rwLockForm.resource" placeholder="如: config" />
            </el-form-item>
            <el-form-item label="锁类型">
              <el-radio-group v-model="rwLockForm.lockType">
                <el-radio label="read">读锁（共享）</el-radio>
                <el-radio label="write">写锁（独占）</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleRwLock" :loading="loading.rwLock">
                获取锁
              </el-button>
            </el-form-item>
          </el-form>
        </el-col>
        <el-col :span="14">
          <el-descriptions :column="1" border v-if="rwLockResult" title="操作结果">
            <el-descriptions-item label="状态">
              <el-tag :type="rwLockResult.success ? 'success' : 'danger'">
                {{ rwLockResult.success ? '成功' : '失败' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="资源">{{ rwLockResult.resource }}</el-descriptions-item>
            <el-descriptions-item label="锁类型">
              <el-tag :type="rwLockResult.lockType === 'write' ? 'danger' : 'success'">
                {{ rwLockResult.lockType === 'write' ? '写锁' : '读锁' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="说明">{{ rwLockResult.feature }}</el-descriptions-item>
          </el-descriptions>
          <el-empty v-else description="选择锁类型进行测试" />
        </el-col>
      </el-row>

      <el-divider content-position="left">读写锁规则</el-divider>
      <el-row>
        <el-col :span="24">
          <el-table :data="rwRules" border style="width: 100%">
            <el-table-column prop="scenario" label="场景" width="200" />
            <el-table-column prop="readLock" label="读锁" width="150" />
            <el-table-column prop="writeLock" label="写锁" width="150" />
            <el-table-column prop="result" label="结果" />
          </el-table>
        </el-col>
      </el-row>
    </el-card>

    <!-- ==================== 看门狗机制 ==================== -->
    <el-card style="margin-bottom: 20px;">
      <template #header>
        <div class="card-header">
          <span>
            <el-icon><Timer /></el-icon>
            看门狗自动续期
          </span>
          <el-tag type="success">自动续期</el-tag>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="10">
          <el-form :model="watchdogForm" label-width="100px">
            <el-form-item label="任务名称">
              <el-input v-model="watchdogForm.taskName" placeholder="如: data-import" />
            </el-form-item>
            <el-form-item label="执行时间">
              <el-slider v-model="watchdogForm.executeTime" :min="3" :max="20" show-stops />
              <span>{{ watchdogForm.executeTime }} 秒</span>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleWatchdog" :loading="loading.watchdog">
                执行任务
              </el-button>
            </el-form-item>
          </el-form>
        </el-col>
        <el-col :span="14">
          <el-descriptions :column="1" border v-if="watchdogResult" title="执行结果">
            <el-descriptions-item label="状态">
              <el-tag :type="watchdogResult.success ? 'success' : 'danger'">
                {{ watchdogResult.success ? '成功' : '失败' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="任务">{{ watchdogResult.taskName }}</el-descriptions-item>
            <el-descriptions-item label="执行时间">{{ watchdogResult.executeTime }}</el-descriptions-item>
            <el-descriptions-item label="看门狗">{{ watchdogResult.watchdog }}</el-descriptions-item>
          </el-descriptions>
          <div v-else class="watchdog-intro">
            <h4>什么是看门狗？</h4>
            <p>看门狗是 Redisson 的自动续期机制：</p>
            <ul>
              <li>不指定锁过期时间时，Redisson 自动启用看门狗</li>
              <li>看门狗每 10 秒检查一次锁的持有情况</li>
              <li>如果业务还在执行，自动续期锁的有效期</li>
              <li>业务执行完成后，锁自动释放</li>
            </ul>
          </div>
        </el-col>
      </el-row>
    </el-card>

    <!-- ==================== 锁信息查询 ==================== -->
    <el-card>
      <template #header>
        <div class="card-header">
          <span>
            <el-icon><InfoFilled /></el-icon>
            锁信息查询
          </span>
        </div>
      </template>

      <el-row :gutter="20">
        <el-col :span="10">
          <el-form :model="lockInfoForm" label-width="100px">
            <el-form-item label="锁Key">
              <el-input v-model="lockInfoForm.lockKey" placeholder="如: seckill:stock:SKU1001" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleGetLockInfo" :loading="loading.lockInfo">
                查询
              </el-button>
            </el-form-item>
          </el-form>
        </el-col>
        <el-col :span="14">
          <el-descriptions :column="1" border v-if="lockInfoResult" title="锁状态">
            <el-descriptions-item label="锁Key">{{ lockInfoResult.lockKey }}</el-descriptions-item>
            <el-descriptions-item label="是否被锁定">
              <el-tag :type="lockInfoResult.isLocked ? 'danger' : 'success'">
                {{ lockInfoResult.isLocked ? '已锁定' : '未锁定' }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="当前线程持有">
              {{ lockInfoResult.isHeldByCurrentThread ? '是' : '否' }}
            </el-descriptions-item>
            <el-descriptions-item label="剩余存活时间">
              {{ lockInfoResult.remainTimeToLive > 0 ? lockInfoResult.remainTimeToLive + ' ms' : '已过期' }}
            </el-descriptions-item>
          </el-descriptions>
          <el-empty v-else description="输入锁Key查询状态" />
        </el-col>
      </el-row>
    </el-card>
  </div>
</template>

<script setup>
/**
 * Redisson 分布式锁演示页面
 * 
 * 功能：
 * 1. 可重入锁 - 秒杀扣减库存示例
 * 2. 公平锁 - 按请求顺序获取锁
 * 3. 读写锁 - 读共享、写独占
 * 4. 看门狗 - 自动续期机制
 * 5. 锁信息查询
 * 
 * Redisson 优势：
 * - 使用简单，像使用本地锁一样
 * - 功能强大，支持多种锁类型
 * - 自动续期，防止业务执行中锁过期
 */
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { ShoppingCart, Sort, Reading, Timer, InfoFilled } from '@element-plus/icons-vue'
import { redissonApi } from '@/api/index.js'

// ==================== 数据定义 ====================

const loading = reactive({
  seckill: false,
  fairLock: false,
  rwLock: false,
  watchdog: false,
  lockInfo: false
})

// 秒杀表单
const seckillForm = reactive({
  productId: 'SKU1001',
  quantity: 1
})
const seckillResult = ref(null)

// 公平锁表单
const fairLockForm = reactive({
  taskId: 'task-001'
})
const fairLockResult = ref(null)

// 读写锁表单
const rwLockForm = reactive({
  resource: 'config',
  lockType: 'read'
})
const rwLockResult = ref(null)

// 读写锁规则说明
const rwRules = [
  { scenario: '读锁 + 读锁', readLock: '允许', writeLock: '-', result: '多个读锁可同时持有，共享读' },
  { scenario: '读锁 + 写锁', readLock: '持有中', writeLock: '等待', result: '写锁等待读锁释放（读写互斥）' },
  { scenario: '写锁 + 读锁', readLock: '等待', writeLock: '持有中', result: '读锁等待写锁释放（读写互斥）' },
  { scenario: '写锁 + 写锁', readLock: '-', writeLock: '等待', result: '第二个写锁等待第一个写锁释放（写写互斥）' }
]

// 看门狗表单
const watchdogForm = reactive({
  taskName: 'data-import',
  executeTime: 5
})
const watchdogResult = ref(null)

// 锁信息查询表单
const lockInfoForm = reactive({
  lockKey: 'seckill:stock:SKU1001'
})
const lockInfoResult = ref(null)

// ==================== 方法定义 ====================

/**
 * 秒杀扣减库存
 * 
 * 使用 Redisson 可重入锁保证库存扣减的原子性
 * 防止超卖问题
 */
const handleSeckill = async () => {
  if (!seckillForm.productId) {
    ElMessage.warning('请输入商品ID')
    return
  }
  
  loading.seckill = true
  try {
    const result = await redissonApi.seckill(seckillForm.productId, seckillForm.quantity)
    seckillResult.value = result
    
    if (result.success) {
      ElMessage.success('秒杀成功！')
    } else {
      ElMessage.warning(result.message)
    }
  } catch (error) {
    console.error('秒杀失败:', error)
  } finally {
    loading.seckill = false
  }
}

/**
 * 公平锁演示
 * 
 * 按请求顺序获取锁，防止某些请求长时间等待（饥饿）
 */
const handleFairLock = async () => {
  if (!fairLockForm.taskId) {
    ElMessage.warning('请输入任务ID')
    return
  }
  
  loading.fairLock = true
  try {
    const result = await redissonApi.fairLock(fairLockForm.taskId)
    fairLockResult.value = result
    
    if (result.success) {
      ElMessage.success('任务执行成功')
    } else {
      ElMessage.warning(result.message)
    }
  } catch (error) {
    console.error('任务执行失败:', error)
  } finally {
    loading.fairLock = false
  }
}

/**
 * 读写锁演示
 * 
 * 读锁共享：多个线程可以同时获取读锁
 * 写锁独占：写锁独占资源，其他读写都要等待
 */
const handleRwLock = async () => {
  if (!rwLockForm.resource) {
    ElMessage.warning('请输入资源名称')
    return
  }
  
  loading.rwLock = true
  try {
    const result = await redissonApi.readWriteLock(rwLockForm.resource, rwLockForm.lockType)
    rwLockResult.value = result
    
    if (result.success) {
      ElMessage.success(`${result.lockType === 'write' ? '写' : '读'}操作成功`)
    } else {
      ElMessage.warning('获取锁失败')
    }
  } catch (error) {
    console.error('读写锁操作失败:', error)
  } finally {
    loading.rwLock = false
  }
}

/**
 * 看门狗演示
 * 
 * 不指定锁过期时间时，Redisson 自动启用看门狗
 * 看门狗会自动续期锁的有效期，直到业务执行完成
 */
const handleWatchdog = async () => {
  if (!watchdogForm.taskName) {
    ElMessage.warning('请输入任务名称')
    return
  }
  
  loading.watchdog = true
  try {
    const result = await redissonApi.watchDog(watchdogForm.taskName, watchdogForm.executeTime)
    watchdogResult.value = result
    
    if (result.success) {
      ElMessage.success('任务执行完成，看门狗正常工作')
    } else {
      ElMessage.warning('任务执行失败')
    }
  } catch (error) {
    console.error('任务执行失败:', error)
  } finally {
    loading.watchdog = false
  }
}

/**
 * 查询锁信息
 * 
 * 查看锁的状态：是否被锁定、剩余存活时间等
 */
const handleGetLockInfo = async () => {
  if (!lockInfoForm.lockKey) {
    ElMessage.warning('请输入锁Key')
    return
  }
  
  loading.lockInfo = true
  try {
    const result = await redissonApi.getLockInfo(lockInfoForm.lockKey)
    lockInfoResult.value = result
    ElMessage.success('查询成功')
  } catch (error) {
    console.error('查询失败:', error)
  } finally {
    loading.lockInfo = false
  }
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

.code-block {
  background-color: #f5f7fa;
  padding: 15px;
  border-radius: 4px;
  font-family: 'Courier New', monospace;
  font-size: 13px;
  line-height: 1.6;
  overflow-x: auto;
  margin: 10px 0 0 0;
}

.tip-box {
  margin-top: 15px;
}

.watchdog-intro {
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.watchdog-intro h4 {
  margin: 0 0 10px 0;
  color: #303133;
}

.watchdog-intro p {
  margin: 5px 0;
  color: #606266;
}

.watchdog-intro ul {
  margin: 10px 0;
  padding-left: 20px;
  color: #606266;
}

.watchdog-intro li {
  margin: 5px 0;
}
</style>
