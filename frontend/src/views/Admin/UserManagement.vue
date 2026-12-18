<template>
  <div class="user-management">
    <!-- 搜索和筛选 -->
    <el-card class="filter-card">
      <el-row :gutter="16">
        <el-col :span="8">
          <el-input
            v-model="searchQuery"
            placeholder="搜索用户名、姓名或邮箱"
            :prefix-icon="Search"
            clearable
          />
        </el-col>
        <el-col :span="6">
          <el-select v-model="roleFilter" placeholder="角色筛选" clearable>
            <el-option label="全部" value="" />
            <el-option label="管理员" value="admin" />
            <el-option label="裁判员" value="judge" />
            <el-option label="运动员" value="athlete" />
          </el-select>
        </el-col>
        <el-col :span="4">
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </el-col>
        <el-col :span="6" class="create-button-col">
          <el-button type="primary" @click="openCreateDialog" class="create-button">
            <el-icon><Plus /></el-icon>
            添加用户
          </el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 用户列表 -->
    <el-card class="table-card">
      <!-- 桌面端表格 -->
      <el-table :data="paginatedUsers" style="width: 100%" v-loading="loading" class="desktop-table">
        <el-table-column prop="username" label="用户名" min-width="150" />
        <el-table-column prop="name" label="姓名" min-width="120" />
        <el-table-column prop="role" label="角色" width="120">
          <template #default="scope">
            <el-tag :type="getRoleType(scope.row.role)">
              {{ getRoleText(scope.row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="email" label="邮箱" min-width="200" show-overflow-tooltip />
        <el-table-column label="操作" width="190" fixed="right">
          <template #default="scope">
            <el-button size="small" type="warning" @click="editUser(scope.row)">
              编辑
            </el-button>
            <el-button size="small" type="danger" @click="deleteUser(scope.row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 移动端表格（折叠显示） -->
      <div class="mobile-table">
        <div v-for="user in paginatedUsers" :key="user.id" class="mobile-table-row">
          <div class="mobile-table-header">
            <div class="mobile-table-title">
              <span class="user-name">{{ user.name }}</span>
              <el-tag :type="getRoleType(user.role)" size="small">
                {{ getRoleText(user.role) }}
              </el-tag>
            </div>
          </div>
          <div class="mobile-table-content">
            <div class="mobile-table-item">
              <span class="mobile-table-label">用户名：</span>
              <span class="mobile-table-value">{{ user.username }}</span>
            </div>
            <div class="mobile-table-item">
              <span class="mobile-table-label">邮箱：</span>
              <span class="mobile-table-value">{{ user.email }}</span>
            </div>
            <div class="mobile-table-actions">
              <el-button size="small" type="warning" @click="editUser(user)" class="mobile-btn">
                编辑
              </el-button>
              <el-button size="small" type="danger" @click="deleteUser(user)" class="mobile-btn">
                删除
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <div class="pagination">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="filteredUsers.length"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 添加/编辑用户对话框 -->
    <el-dialog
      v-model="showAddDialog"
      :title="editingUser ? '编辑用户' : '添加用户'"
      width="500px"
      @closed="resetForm"
    >
      <el-form :model="userForm" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="userForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!editingUser">
          <el-input v-model="userForm.password" type="password" placeholder="请输入密码" />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input v-model="userForm.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="userForm.role" style="width: 100%" placeholder="请选择角色">
            <el-option label="管理员" value="admin" />
            <el-option label="裁判员" value="judge" />
            <el-option label="运动员" value="athlete" />
          </el-select>
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="userForm.email" placeholder="请输入邮箱" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="showAddDialog = false">取消</el-button>
          <el-button type="primary" @click="saveUser" :loading="saving">
            {{ editingUser ? '更新' : '创建' }}
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, nextTick, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import request from '@/utils/request'

interface User {
  id: number
  username: string
  name: string
  role: string
  email: string
}

// 响应式数据
const loading = ref(false)
const saving = ref(false)
const users = ref<User[]>([])
const showAddDialog = ref(false)
const editingUser = ref<User | null>(null)
const formRef = ref<FormInstance>()

// 搜索和筛选
const searchQuery = ref('')
const roleFilter = ref('')

// 分页
const currentPage = ref(1)
const pageSize = ref(10)

const userForm = reactive({
  username: '',
  password: '',
  name: '',
  role: 'athlete',
  email: ''
})

const rules: FormRules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ]
}

// 过滤后的用户列表
const filteredUsers = computed(() => {
  let filtered = users.value

  // 角色筛选
  if (roleFilter.value) {
    filtered = filtered.filter(user => user.role === roleFilter.value)
  }

  // 搜索筛选
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    filtered = filtered.filter(user =>
      user.username.toLowerCase().includes(query) ||
      user.name.toLowerCase().includes(query) ||
      user.email.toLowerCase().includes(query)
    )
  }

  return filtered
})

// 分页后的用户列表
const paginatedUsers = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredUsers.value.slice(start, end)
})

// 获取角色标签类型
const getRoleType = (role: string) => {
  const typeMap: Record<string, string> = {
    'admin': 'danger',
    'judge': 'warning',
    'athlete': 'success'
  }
  return typeMap[role] || 'info'
}

// 获取角色文本
const getRoleText = (role: string) => {
  const textMap: Record<string, string> = {
    'admin': '管理员',
    'judge': '裁判员',
    'athlete': '运动员'
  }
  return textMap[role] || '未知'
}

const loadUsers = async () => {
  loading.value = true
  try {
    const response = await request.get('/api/admin/users')
    users.value = response.data
    // 重置到第一页
    currentPage.value = 1
  } catch (error) {
    ElMessage.error('加载用户列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索处理
const handleSearch = () => {
  currentPage.value = 1
}

// 分页事件处理
const handleSizeChange = (newSize: number) => {
  pageSize.value = newSize
  currentPage.value = 1
}

const handleCurrentChange = (newPage: number) => {
  currentPage.value = newPage
}

const editUser = (user: User) => {
  editingUser.value = user
  Object.assign(userForm, user)

  // 等待下一个tick确保DOM更新后再重置表单验证状态
  nextTick().then(() => {
    if (formRef.value) {
      formRef.value.clearValidate()
    }
  })

  showAddDialog.value = true
}

const saveUser = async () => {
  if (!formRef.value) return

  const valid = await formRef.value.validate()
  if (!valid) return

  saving.value = true
  try {
    if (editingUser.value) {
      await request.put(`/api/admin/users/${editingUser.value.id}`, userForm)
      ElMessage.success('用户更新成功')
    } else {
      await request.post('/api/admin/users', userForm)
      ElMessage.success('用户添加成功')
    }
    showAddDialog.value = false
    resetForm()
    loadUsers()
  } catch (error) {
    ElMessage.error('操作失败')
  } finally {
    saving.value = false
  }
}

const deleteUser = async (user: User) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除用户 "${user.name}" 吗？此操作不可恢复。`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await request.delete(`/api/admin/users/${user.id}`)
    ElMessage.success('用户删除成功')
    loadUsers()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

// 打开创建对话框
const openCreateDialog = async () => {
  editingUser.value = null

  // 先关闭弹窗以确保重置状态
  showAddDialog.value = false

  // 等待DOM更新
  await nextTick()

  // 重置所有字段
  Object.assign(userForm, {
    username: '',
    password: '',
    name: '',
    role: 'athlete',
    email: ''
  })

  // 再次等待DOM更新
  await nextTick()

  // 重置表单验证状态
  if (formRef.value) {
    formRef.value.resetFields()
    formRef.value.clearValidate()
  }

  // 最后打开弹窗
  showAddDialog.value = true
}

// 重置表单
const resetForm = async () => {
  editingUser.value = null

  // 使用Object.assign确保完全重置所有字段
  Object.assign(userForm, {
    username: '',
    password: '',
    name: '',
    role: 'athlete',
    email: ''
  })

  // 等待DOM更新
  await nextTick()

  // 重置表单验证状态
  if (formRef.value) {
    formRef.value.resetFields()
    formRef.value.clearValidate()
  }
}

// 监听角色筛选变化
watch(roleFilter, () => {
  currentPage.value = 1
})

onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
.user-management {
  padding: 0;
  background: linear-gradient(135deg, #F8FAFC 0%, #E2E8F0 50%, #CBD5E1 100%);
  min-height: 100vh;
}

.create-button-col {
  display: flex;
  justify-content: flex-end;
  align-items: center;
}

.create-button {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  border: none;
  border-radius: 12px;
  padding: 12px 20px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.25);
  width: auto;
  min-width: 140px;
}

.create-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(100, 116, 139, 0.35);
}

.filter-card {
  margin-bottom: 32px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: none;
  overflow: hidden;
  backdrop-filter: blur(10px);
}

.filter-card :deep(.el-card__body) {
  padding: 32px;
}

.filter-card .el-row {
  align-items: center;
}

.filter-card .el-input,
.filter-card .el-select {
  border-radius: 12px;
}

.filter-card .el-input :deep(.el-input__wrapper),
.filter-card .el-select :deep(.el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
}

.filter-card .el-input :deep(.el-input__wrapper:hover),
.filter-card .el-select :deep(.el-input__wrapper:hover) {
  border-color: #64748B;
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.15);
}

.filter-card .el-button {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  border: none;
  border-radius: 12px;
  padding: 12px 24px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.25);
}

.filter-card .el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(100, 116, 139, 0.35);
}

.table-card {
  margin-bottom: 32px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: none;
  overflow: hidden;
  backdrop-filter: blur(10px);
}

.table-card :deep(.el-card__body) {
  padding: 0;
}

/* 桌面端表格 */
.desktop-table {
  border-radius: 16px;
  overflow: hidden;
}

.desktop-table :deep(.el-table__header) {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
}

.desktop-table :deep(.el-table__header th) {
  background: transparent;
  color: #1F2937;
  font-weight: 600;
  font-size: 14px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  border: none;
  padding: 20px 16px;
}

.desktop-table :deep(.el-table__body tr) {
  transition: all 0.3s ease;
}

.desktop-table :deep(.el-table__body tr:hover > td) {
  background-color: #f8fafc !important;
  transform: scale(1.01);
}

.desktop-table :deep(.el-table__body td) {
  padding: 16px;
  border-bottom: 1px solid #f0f2f5;
  transition: all 0.3s ease;
}

.desktop-table :deep(.el-tag) {
  border-radius: 20px;
  padding: 6px 12px;
  font-weight: 500;
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.desktop-table :deep(.el-tag--danger) {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
}

.desktop-table :deep(.el-tag--warning) {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  color: white;
}

.desktop-table :deep(.el-tag--success) {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: white;
}

.desktop-table :deep(.el-tag--info) {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: white;
}

.desktop-table :deep(.el-button--small) {
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
  border: none;
  padding: 8px 16px;
  margin: 0 4px;
}

.desktop-table :deep(.el-button--small:hover) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.desktop-table :deep(.el-button--warning) {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  color: white;
  border: none;
}

.desktop-table :deep(.el-button--warning:hover) {
  background: linear-gradient(135deg, #475569 0%, #334155 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.3);
}

.desktop-table :deep(.el-button--danger) {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
  border: none;
}

.desktop-table :deep(.el-button--danger:hover) {
  background: linear-gradient(135deg, #dc2626 0%, #b91c1c 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.3);
}

/* 移动端表格 */
.mobile-table {
  display: none;
  padding: 16px;
}

.mobile-table-row {
  background: white;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  margin-bottom: 16px;
  overflow: hidden;
  transition: all 0.3s ease;
  border: 1px solid #f0f2f5;
}

.mobile-table-row:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
}

.mobile-table-header {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  padding: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.mobile-table-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-name {
  font-size: 16px;
  font-weight: 600;
  color: white;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.3);
}

.mobile-table-content {
  padding: 16px;
}

.mobile-table-item {
  display: flex;
  margin-bottom: 12px;
  align-items: flex-start;
}

.mobile-table-label {
  font-size: 14px;
  font-weight: 600;
  color: #475569;
  min-width: 80px;
  flex-shrink: 0;
}

.mobile-table-value {
  font-size: 14px;
  color: #64748B;
  flex: 1;
  word-break: break-word;
}

.mobile-table-actions {
  display: flex;
  gap: 12px;
  margin-top: 16px;
  justify-content: flex-end;
  flex-wrap: wrap;
}

.mobile-btn {
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
  border: none;
  padding: 8px 16px;
  flex: 1;
  min-width: 80px;
  text-align: center;
}

.mobile-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.mobile-table :deep(.el-tag) {
  border-radius: 16px;
  padding: 4px 10px;
  font-weight: 500;
  font-size: 11px;
  border: none;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.mobile-table :deep(.el-tag--danger) {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
}

.mobile-table :deep(.el-tag--warning) {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  color: white;
}

.mobile-table :deep(.el-tag--success) {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: white;
}

.mobile-table :deep(.el-tag--info) {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
  color: white;
}

.mobile-table :deep(.el-button--warning) {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  color: white;
  border: none;
}

.mobile-table :deep(.el-button--warning:hover) {
  background: linear-gradient(135deg, #475569 0%, #334155 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.3);
}

.mobile-table :deep(.el-button--danger) {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
  border: none;
}

.mobile-table :deep(.el-button--danger:hover) {
  background: linear-gradient(135deg, #dc2626 0%, #b91c1c 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.3);
}

/* 弹窗样式 */
:deep(.el-dialog) {
  border-radius: 20px;
  overflow: hidden;
  backdrop-filter: blur(20px);
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

:deep(.el-dialog__header) {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  padding: 24px 32px;
  color: white;
}

:deep(.el-dialog__title) {
  color: white;
  font-size: 20px;
  font-weight: 600;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

:deep(.el-dialog__headerbtn .el-dialog__close) {
  color: white;
  font-size: 20px;
  transition: all 0.3s ease;
}

:deep(.el-dialog__headerbtn .el-dialog__close:hover) {
  transform: rotate(90deg) scale(1.1);
}

:deep(.el-dialog__body) {
  padding: 32px;
  background: white;
}

:deep(.el-form-item__label) {
  color: #303133;
  font-weight: 600;
  font-size: 14px;
}

:deep(.el-input__wrapper),
:deep(.el-select .el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
}

:deep(.el-input__wrapper:hover),
:deep(.el-select .el-input__wrapper:hover) {
  border-color: #64748B;
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.15);
}

:deep(.el-input__wrapper.is-focus),
:deep(.el-select .el-input__wrapper.is-focus) {
  border-color: #64748B;
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.2);
}

:deep(.el-dialog__footer) {
  padding: 24px 32px 32px;
  background: #f8fafc;
  text-align: right;
}

:deep(.el-dialog__footer .el-button) {
  border-radius: 12px;
  padding: 12px 24px;
  font-weight: 500;
  transition: all 0.3s ease;
  margin-left: 12px;
}

:deep(.el-dialog__footer .el-button:not(.el-button--primary)) {
  background: white;
  border: 1px solid #e4e7ed;
  color: #606266;
}

:deep(.el-dialog__footer .el-button:not(.el-button--primary):hover) {
  border-color: #64748B;
  color: #64748B;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.15);
}

:deep(.el-dialog__footer .el-button--primary) {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  border: none;
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.25);
}

:deep(.el-dialog__footer .el-button--primary:hover) {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(100, 116, 139, 0.35);
}

.pagination {
  margin-top: 32px;
  text-align: center;
  padding: 24px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.pagination :deep(.el-pagination) {
  justify-content: center;
}

.pagination :deep(.el-pagination .el-pager li) {
  border-radius: 8px;
  margin: 0 4px;
  transition: all 0.3s ease;
  border: 1px solid #e4e7ed;
}

.pagination :deep(.el-pagination .el-pager li:hover) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.2);
  border-color: #64748B;
}

.pagination :deep(.el-pagination .el-pager li.is-active) {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  color: white;
  border: none;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.25);
}

.pagination :deep(.el-pagination .btn-prev),
.pagination :deep(.el-pagination .btn-next) {
  border-radius: 8px;
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
}

.pagination :deep(.el-pagination .btn-prev:hover),
.pagination :deep(.el-pagination .btn-next:hover) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.2);
  border-color: #64748B;
}

.pagination :deep(.el-pagination .el-select .el-input) {
  border-radius: 8px;
}

.pagination :deep(.el-pagination .el-select .el-input .el-input__wrapper) {
  border-radius: 8px;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .filter-card :deep(.el-card__body) {
    padding: 16px;
  }

  .filter-card .el-row {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
  }

  .filter-card .el-col {
    width: 100% !important;
  }

  .create-button-col {
    justify-content: center;
  }

  .create-button {
    width: 100%;
    min-width: unset;
  }

  .desktop-table {
    display: none;
  }

  .mobile-table {
    display: block;
  }

  .mobile-table-row {
    margin-bottom: 12px;
  }

  .mobile-table-header {
    padding: 12px 16px;
  }

  .mobile-table-content {
    padding: 12px 16px;
  }

  .mobile-table-item {
    margin-bottom: 8px;
  }

  .mobile-table-actions {
    margin-top: 12px;
    gap: 8px;
  }

  .mobile-btn {
    padding: 6px 12px;
    font-size: 12px;
  }

  .pagination {
    padding: 16px;
    margin-top: 24px;
  }

  :deep(.el-dialog) {
    width: 90% !important;
    margin: 20px auto !important;
  }

  :deep(.el-dialog__header) {
    padding: 16px 20px;
  }

  :deep(.el-dialog__body) {
    padding: 20px;
  }

  :deep(.el-dialog__footer) {
    padding: 16px 20px 20px;
  }

  :deep(.el-dialog__footer .el-button) {
    padding: 8px 16px;
    font-size: 14px;
    margin-left: 8px;
  }
}
</style>