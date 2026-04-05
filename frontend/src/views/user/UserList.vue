<template>
  <div class="user-list">
    <!-- 页面标题和操作按钮 -->
    <el-card class="table-card">
      <template #header>
        <div class="card-header">
          <span>用户列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>新增用户
          </el-button>
        </div>
      </template>

      <!-- 数据表格 -->
      <el-table :data="userList" v-loading="loading" stripe border>
        <el-table-column type="index" label="序号" width="60" align="center" />
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" min-width="120" />
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column prop="age" label="年龄" width="80" align="center" />
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">
              编辑
            </el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 空数据提示 -->
      <el-empty v-if="!loading && userList.length === 0" description="暂无数据" />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      destroy-on-close
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="80px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="formData.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="formData.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="年龄" prop="age">
          <el-input-number v-model="formData.age" :min="1" :max="150" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
/**
 * 用户管理页面
 * 
 * 功能：
 * 1. 展示用户列表（从 user-service 获取）
 * 2. 新增用户
 * 3. 编辑用户
 * 4. 删除用户
 * 
 * 技术要点：
 * - 使用 Element Plus 的表格组件展示数据
 * - 使用对话框组件进行表单编辑
 * - 使用表单验证确保数据合法性
 */
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import { userApi } from '@/api/index.js'

// ==================== 数据定义 ====================

// 用户列表数据
const userList = ref([])

// 加载状态
const loading = ref(false)

// 对话框显示状态
const dialogVisible = ref(false)

// 对话框标题
const dialogTitle = ref('')

// 提交按钮加载状态
const submitLoading = ref(false)

// 表单引用（用于表单验证）
const formRef = ref(null)

// 当前编辑的用户ID（新增时为 null）
const currentId = ref(null)

// 表单数据
const formData = reactive({
  username: '',
  email: '',
  age: 18
})

// 表单验证规则
const formRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  age: [
    { required: true, message: '请输入年龄', trigger: 'blur' }
  ]
}

// ==================== 方法定义 ====================

/**
 * 获取用户列表
 * 
 * 调用 userApi.getAllUsers() 从后端获取数据
 * 使用 try-catch 处理可能的错误
 */
const fetchUserList = async () => {
  loading.value = true
  try {
    const data = await userApi.getAllUsers()
    userList.value = data
  } catch (error) {
    console.error('获取用户列表失败:', error)
  } finally {
    loading.value = false
  }
}

/**
 * 打开新增对话框
 */
const handleAdd = () => {
  dialogTitle.value = '新增用户'
  currentId.value = null
  // 重置表单数据
  formData.username = ''
  formData.email = ''
  formData.age = 18
  dialogVisible.value = true
}

/**
 * 打开编辑对话框
 * 
 * @param {Object} row - 当前行的用户数据
 */
const handleEdit = (row) => {
  dialogTitle.value = '编辑用户'
  currentId.value = row.id
  // 填充表单数据
  formData.username = row.username
  formData.email = row.email
  formData.age = row.age
  dialogVisible.value = true
}

/**
 * 提交表单
 * 
 * 根据 currentId 判断是新增还是编辑
 */
const handleSubmit = async () => {
  // 表单验证
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitLoading.value = true
  try {
    if (currentId.value) {
      // 编辑用户
      await userApi.updateUser(currentId.value, formData)
      ElMessage.success('更新成功')
    } else {
      // 新增用户
      await userApi.createUser(formData)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    // 刷新列表
    fetchUserList()
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitLoading.value = false
  }
}

/**
 * 删除用户
 * 
 * @param {Object} row - 当前行的用户数据
 */
const handleDelete = (row) => {
  ElMessageBox.confirm(
    `确定要删除用户 "${row.username}" 吗？`,
    '确认删除',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  )
    .then(async () => {
      await userApi.deleteUser(row.id)
      ElMessage.success('删除成功')
      fetchUserList()
    })
    .catch(() => {
      // 用户取消删除，不做处理
    })
}

// ==================== 生命周期 ====================

// 组件挂载时获取用户列表
onMounted(() => {
  fetchUserList()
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
</style>
