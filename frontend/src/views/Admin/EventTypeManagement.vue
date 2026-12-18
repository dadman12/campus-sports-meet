<template>
  <div class="event-type-management">
    <!-- 搜索和筛选 -->
    <el-card class="filter-card">
      <el-row :gutter="16">
        <el-col :span="6">
          <el-input
            v-model="searchText"
            placeholder="搜索类型名称"
            :prefix-icon="Search"
            clearable
            @clear="loadEventTypes"
            @keyup.enter="searchEventTypes"
          />
        </el-col>
        <el-col :span="6">
          <el-button type="primary" @click="searchEventTypes">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </el-col>
        <el-col :span="12" class="create-button-col">
          <el-button type="primary" @click="handleAdd" class="create-button">
            <el-icon><Plus /></el-icon>
            新增类型
          </el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 赛事类型列表 -->
    <el-card class="table-card">
      <!-- 桌面端表格 -->
      <el-table
        v-loading="loading"
        :data="filteredEventTypes"
        style="width: 100%"
        empty-text="暂无数据"
        class="desktop-table"
      >
        <el-table-column prop="name" label="类型名称" min-width="120">
          <template #default="{ row }">
            <el-tag :type="getTagType(row.name)" size="large">
              {{ row.name }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="sortOrder" label="排序" width="80" align="center">
          <template #default="{ row }">
            <span>{{ row.sortOrder || 0 }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center">
          <template #default="{ row }">
            <el-switch
              v-model="row.status"
              :active-value="true"
              :inactive-value="false"
              @change="handleStatusChange(row)"
            />
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="170" fixed="right">
          <template #default="{ row }">
            <div class="action-buttons">
              <el-button size="small" type="warning" @click="handleEdit(row)">
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
              <el-button
                size="small"
                type="danger"
                @click="handleDelete(row)"
                :disabled="checkCanDelete(row)"
              >
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <!-- 移动端表格（折叠显示） -->
      <div class="mobile-table">
        <div v-for="eventType in filteredEventTypes" :key="eventType.id" class="mobile-table-row">
          <div class="mobile-table-header">
            <div class="mobile-table-title">
              <el-tag :type="getTagType(eventType.name)" size="small">
                {{ eventType.name }}
              </el-tag>
              <el-switch
                v-model="eventType.status"
                :active-value="true"
                :inactive-value="false"
                @change="handleStatusChange(eventType)"
                class="mobile-switch"
              />
            </div>
          </div>
          <div class="mobile-table-content">
            <div class="mobile-table-item">
              <span class="mobile-table-label">描述：</span>
              <span class="mobile-table-value">{{ eventType.description || '-' }}</span>
            </div>
            <div class="mobile-table-item">
              <span class="mobile-table-label">排序：</span>
              <span class="mobile-table-value">{{ eventType.sortOrder || 0 }}</span>
            </div>
            <div class="mobile-table-item">
              <span class="mobile-table-label">创建时间：</span>
              <span class="mobile-table-value">{{ formatDateTime(eventType.createdAt) }}</span>
            </div>
            <div class="mobile-table-actions">
              <el-button size="small" type="warning" @click="handleEdit(eventType)" class="mobile-btn">
                <el-icon><Edit /></el-icon>
                编辑
              </el-button>
              <el-button
                size="small"
                type="danger"
                @click="handleDelete(eventType)"
                :disabled="checkCanDelete(eventType)"
                class="mobile-btn"
              >
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      :before-close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="80px"
        label-position="right"
      >
        <el-form-item label="类型名称" prop="name">
          <el-input
            v-model="form.name"
            placeholder="请输入类型名称，如：田径、球类、游泳等"
            maxlength="50"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入类型描述"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number
            v-model="form.sortOrder"
            :min="0"
            :max="999"
            placeholder="数字越小排序越靠前"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="true">启用</el-radio>
            <el-radio :label="false">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
            确定
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox, FormInstance } from 'element-plus'
import { Plus, Search, Edit, Delete } from '@element-plus/icons-vue'
import * as eventTypeApi from '@/api/eventType'
import type { EventType } from '@/api/eventType'

// 响应式数据
const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const searchText = ref('')
const eventTypes = ref<EventType[]>([])

// 表单相关
const formRef = ref<FormInstance>()
const form = reactive<Partial<EventType>>({
  name: '',
  description: '',
  sortOrder: 0,
  status: true
})

// 表单验证规则
const formRules = {
  name: [
    { required: true, message: '请输入类型名称', trigger: 'blur' },
    { min: 1, max: 50, message: '长度在 1 到 50 个字符', trigger: 'blur' }
  ],
  description: [
    { max: 200, message: '描述长度不能超过 200 个字符', trigger: 'blur' }
  ],
  sortOrder: [
    { type: 'number', min: 0, max: 999, message: '排序值范围为 0-999', trigger: 'blur' }
  ]
}

// 计算属性
const dialogTitle = computed(() => isEdit.value ? '编辑赛事类型' : '新增赛事类型')
const filteredEventTypes = computed(() => eventTypes.value)

// 获取标签颜色类型
const getTagType = (name: string) => {
  const tagTypeMap: Record<string, string> = {
    '田径': 'success',
    '球类': 'warning',
    '游泳': 'primary',
    '其他': 'info'
  }
  return tagTypeMap[name] || 'primary'
}

// 格式化日期时间
const formatDateTime = (dateTime: string) => {
  if (!dateTime) return '-'
  return new Date(dateTime).toLocaleString('zh-CN')
}

// 加载赛事类型数据
const loadEventTypes = async () => {
  try {
    loading.value = true
    const response = await eventTypeApi.getAllEventTypes()
    eventTypes.value = response.data || []
  } catch (error) {
    console.error('加载赛事类型失败:', error)
    ElMessage.error('加载赛事类型失败')
  } finally {
    loading.value = false
  }
}

// 搜索赛事类型
const searchEventTypes = async () => {
  try {
    loading.value = true
    const response = await eventTypeApi.searchEventTypes(searchText.value)
    eventTypes.value = response.data || []
  } catch (error) {
    console.error('搜索赛事类型失败:', error)
    ElMessage.error('搜索赛事类型失败')
  } finally {
    loading.value = false
  }
}


// 重置表单
const resetForm = () => {
  Object.assign(form, {
    name: '',
    description: '',
    sortOrder: 0,
    status: true
  })
  formRef.value?.clearValidate()
}

// 处理新增
const handleAdd = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

// 处理编辑
const handleEdit = (row: EventType) => {
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    name: row.name,
    description: row.description,
    sortOrder: row.sortOrder,
    status: row.status
  })
  dialogVisible.value = true
}

// 处理删除
const handleDelete = async (row: EventType) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除赛事类型"${row.name}"吗？此操作不可恢复！`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await eventTypeApi.deleteEventType(row.id!)
    ElMessage.success('删除成功')
    if (searchText.value) {
      searchEventTypes()
    } else {
      loadEventTypes()
    }
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error(error.response?.data?.message || '删除失败')
    }
  }
}

// 检查是否可以删除
const checkCanDelete = (row: EventType) => {
  // 这里可以根据业务逻辑判断是否可以删除
  // 例如：如果该类型下还有赛事，则不能删除
  return false // 暂时允许删除所有类型
}


// 处理状态变更
const handleStatusChange = async (row: EventType) => {
  try {
    await eventTypeApi.updateEventType(row.id!, row)
    ElMessage.success(`状态已${row.status ? '启用' : '禁用'}`)
  } catch (error) {
    console.error('更新状态失败:', error)
    ElMessage.error('更新状态失败')
    loadEventTypes() // 重新加载数据
  }
}

// 处理提交
const handleSubmit = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()
    submitLoading.value = true

    if (isEdit.value) {
      await eventTypeApi.updateEventType(form.id!, form)
      ElMessage.success('更新成功')
    } else {
      await eventTypeApi.createEventType(form as Omit<EventType, 'id'>)
      ElMessage.success('创建成功')
    }

    dialogVisible.value = false
    if (searchText.value) {
      searchEventTypes()
    } else {
      loadEventTypes()
    }
  } catch (error: any) {
    console.error('提交失败:', error)
    ElMessage.error(error.response?.data?.message || '提交失败')
  } finally {
    submitLoading.value = false
  }
}

// 处理弹窗关闭
const handleDialogClose = () => {
  dialogVisible.value = false
  resetForm()
}


// 初始化
onMounted(() => {
  loadEventTypes()
})
</script>

<style scoped>
.event-type-management {
  padding: 0;
  background: linear-gradient(135deg, #F8FAFC 0%, #E2E8F0 50%, #CBD5E1 100%);
  min-height: 100vh;
}

.filter-card {
  margin-bottom: 32px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: none;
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
}

.filter-card .el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(100, 116, 139, 0.35);
}

.create-button-col {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 12px;
}

.create-button {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  border: none;
  border-radius: 12px;
  padding: 12px 24px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.create-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(16, 185, 129, 0.35);
}

.table-card {
  margin-bottom: 32px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  border: none;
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
}

.desktop-table :deep(.el-button--small) {
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
  border: none;
  padding: 8px 16px;
  margin: 0;
}

.action-buttons {
  display: flex;
  gap: 8px;
  justify-content: center;
  align-items: center;
  width: 100%;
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

.desktop-table :deep(.el-switch) {
  --el-switch-on-color: #10b981;
  --el-switch-off-color: #6b7280;
}

.desktop-table :deep(.el-switch__core) {
  border-radius: 20px;
  height: 20px;
  min-width: 44px;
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
  flex: 1;
  flex-wrap: wrap;
}

.mobile-switch {
  --el-switch-on-color: #10b981;
  --el-switch-off-color: #6b7280;
}

.mobile-switch :deep(.el-switch__core) {
  border-radius: 20px;
  height: 20px;
  min-width: 44px;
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
  min-width: 90px;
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

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

:deep(.el-dialog) {
  border-radius: 16px;
  overflow: hidden;
}

:deep(.el-dialog__header) {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  color: white;
  padding: 24px 32px;
  margin: 0;
}

:deep(.el-dialog__title) {
  color: white;
  font-weight: 600;
  font-size: 18px;
}

:deep(.el-dialog__headerbtn .el-dialog__close) {
  color: white;
  font-size: 20px;
}

:deep(.el-dialog__body) {
  padding: 32px;
}

:deep(.el-form-item__label) {
  color: #374151;
  font-weight: 600;
  font-size: 14px;
}

:deep(.el-input__wrapper) {
  border-radius: 8px;
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
}

:deep(.el-input__wrapper:hover) {
  border-color: #64748B;
}

:deep(.el-input__wrapper.is-focus) {
  border-color: #64748B;
  box-shadow: 0 0 0 3px rgba(100, 116, 139, 0.1);
}

:deep(.el-textarea__inner) {
  border-radius: 8px;
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
}

:deep(.el-textarea__inner:hover) {
  border-color: #64748B;
}

:deep(.el-textarea__inner:focus) {
  border-color: #64748B;
  box-shadow: 0 0 0 3px rgba(100, 116, 139, 0.1);
}

:deep(.el-input-number) {
  width: 100%;
}

:deep(.el-input-number .el-input__wrapper) {
  border-radius: 8px;
}

:deep(.el-radio-group .el-radio__label) {
  font-weight: 500;
  color: #374151;
}

:deep(.el-button--primary) {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  border: none;
  border-radius: 8px;
  padding: 12px 24px;
  font-weight: 500;
  transition: all 0.3s ease;
}

:deep(.el-button--primary:hover) {
  background: linear-gradient(135deg, #475569 0%, #334155 100%);
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.3);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .event-type-management {
    padding: 16px;
  }

  .filter-card :deep(.el-card__body) {
    padding: 20px;
  }

  .filter-card .el-row {
    flex-direction: column;
    gap: 16px;
  }

  .filter-card .el-col {
    width: 100% !important;
  }

  .create-button-col {
    justify-content: center;
  }

  .create-button {
    width: 100%;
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