<template>
  <div class="sports-meet-management">
    <!-- 搜索和筛选 -->
    <el-card class="filter-card">
      <el-row :gutter="16">
        <el-col :span="6">
          <el-input
            v-model="searchQuery"
            placeholder="搜索运动会名称"
            :prefix-icon="Search"
            clearable
          />
        </el-col>
        <el-col :span="6">
          <el-select v-model="statusFilter" placeholder="状态筛选" clearable>
            <el-option label="全部" value="" />
            <el-option label="筹备中" value="preparing" />
            <el-option label="报名中" value="registering" />
            <el-option label="进行中" value="ongoing" />
            <el-option label="已结束" value="finished" />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-button type="primary" @click="loadSportsMeets">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </el-col>
        <el-col :span="6" class="create-button-col">
          <el-button type="primary" @click="openCreateDialog" class="create-button">
            <el-icon><Plus /></el-icon>
            创建运动会
          </el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 运动会列表 -->
    <el-card class="table-card">
      <!-- 桌面端表格 -->
      <el-table :data="sportsMeets" style="width: 100%" v-loading="loading" class="desktop-table">
        <el-table-column prop="name" label="运动会名称" min-width="200" />
        <el-table-column prop="description" label="描述" min-width="250" show-overflow-tooltip />
        <el-table-column prop="startTime" label="开始时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="endTime" label="结束时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="190" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="warning" @click="editSportsMeet(row)">
              编辑
            </el-button>
            <el-button size="small" type="danger" @click="deleteSportsMeetAction(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 移动端表格（折叠显示） -->
      <div class="mobile-table">
        <div v-for="sportsMeet in sportsMeets" :key="sportsMeet.id" class="mobile-table-row">
          <div class="mobile-table-header">
            <div class="mobile-table-title">
              <span class="sports-meet-name">{{ sportsMeet.name }}</span>
              <el-tag :type="getStatusType(sportsMeet.status)" size="small">
                {{ getStatusText(sportsMeet.status) }}
              </el-tag>
            </div>
          </div>
          <div class="mobile-table-content">
            <div class="mobile-table-item">
              <span class="mobile-table-label">描述：</span>
              <span class="mobile-table-value">{{ sportsMeet.description || '-' }}</span>
            </div>
            <div class="mobile-table-item">
              <span class="mobile-table-label">开始时间：</span>
              <span class="mobile-table-value">{{ formatDate(sportsMeet.startTime) }}</span>
            </div>
            <div class="mobile-table-item">
              <span class="mobile-table-label">结束时间：</span>
              <span class="mobile-table-value">{{ formatDate(sportsMeet.endTime) }}</span>
            </div>
            <div class="mobile-table-actions">
              <el-button size="small" type="warning" @click="editSportsMeet(sportsMeet)" class="mobile-btn">
                编辑
              </el-button>
              <el-button size="small" type="danger" @click="deleteSportsMeetAction(sportsMeet)" class="mobile-btn">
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
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadSportsMeets"
          @current-change="loadSportsMeets"
        />
      </div>
    </el-card>

    <!-- 创建/编辑对话框 -->
    <el-dialog
      v-model="showCreateDialog"
      :title="editingSportsMeet ? '编辑运动会' : '创建运动会'"
      width="600px"
      @closed="resetForm"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="运动会名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入运动会名称" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入运动会描述"
          />
        </el-form-item>
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="formData.startTime"
            type="datetime"
            placeholder="选择开始时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="formData.endTime"
            type="datetime"
            placeholder="选择结束时间"
            format="YYYY-MM-DD HH:mm"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="formData.status" style="width: 100%">
            <el-option label="筹备中" value="preparing" />
            <el-option label="报名中" value="registering" />
            <el-option label="进行中" value="ongoing" />
            <el-option label="已结束" value="finished" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="saveSportsMeet" :loading="saving">
          {{ editingSportsMeet ? '更新' : '创建' }}
        </el-button>
      </template>
    </el-dialog>

    <!-- 详情对话框 -->
    <el-dialog
      v-model="showDetailsDialog"
      title="运动会详情"
      width="600px"
    >
      <div v-if="selectedSportsMeet" class="sports-meet-details">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="运动会名称">
            {{ selectedSportsMeet.name }}
          </el-descriptions-item>
          <el-descriptions-item label="描述">
            {{ selectedSportsMeet.description || '暂无描述' }}
          </el-descriptions-item>
          <el-descriptions-item label="开始时间">
            {{ formatDate(selectedSportsMeet.startTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="结束时间">
            {{ formatDate(selectedSportsMeet.endTime) }}
          </el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="getStatusType(selectedSportsMeet.status)">
              {{ getStatusText(selectedSportsMeet.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="创建时间">
            {{ formatDate(selectedSportsMeet.createdAt) }}
          </el-descriptions-item>
          <el-descriptions-item label="更新时间">
            {{ formatDate(selectedSportsMeet.updatedAt) }}
          </el-descriptions-item>
        </el-descriptions>
      </div>
      <template #footer>
        <el-button @click="showDetailsDialog = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, reactive, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { Plus, Search } from '@element-plus/icons-vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import {
  getAllSportsMeets,
  createSportsMeet,
  updateSportsMeet,
  deleteSportsMeet,
  getSportsMeetsByStatus,
  type SportsMeet,
  type SportsMeetCreateRequest,
  type SportsMeetUpdateRequest,
  type PageResponse
} from '@/api/sportsMeet'

const router = useRouter()

// 响应式数据
const loading = ref(false)
const saving = ref(false)
const showCreateDialog = ref(false)
const showDetailsDialog = ref(false)
const selectedSportsMeet = ref<SportsMeet | null>(null)

// 搜索和筛选
const searchQuery = ref('')
const statusFilter = ref('')

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 注意：Element Plus的分页组件从1开始，而后端分页从0开始
const getPageIndex = () => currentPage.value - 1

// 表单数据
const formData = reactive({
  name: '',
  description: '',
  startTime: null,
  endTime: null,
  status: 'preparing'
})

// 表单规则
const formRules: FormRules = {
  name: [
    { required: true, message: '请输入运动会名称', trigger: 'blur' }
  ],
  startTime: [
    { required: true, message: '请选择开始时间', trigger: 'change' }
  ],
  endTime: [
    { required: true, message: '请选择结束时间', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

const formRef = ref<FormInstance>()

// 运动会列表
const sportsMeets = ref<SportsMeet[]>([])
const editingSportsMeet = ref<SportsMeet | null>(null)

// 获取状态类型
const getStatusType = (status: string) => {
  const typeMap: Record<string, string> = {
    'preparing': 'info',
    'registering': 'warning',
    'ongoing': 'success',
    'finished': 'danger'
  }
  return typeMap[status] || 'info'
}

// 获取状态文本
const getStatusText = (status: string) => {
  const textMap: Record<string, string> = {
    'preparing': '筹备中',
    'registering': '报名中',
    'ongoing': '进行中',
    'finished': '已结束'
  }
  return textMap[status] || '未知'
}

// 格式化日期
const formatDate = (dateString: string) => {
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN')
}

// 加载运动会列表
const loadSportsMeets = async () => {
  loading.value = true
  try {
    let response

    if (statusFilter.value) {
      // 如果有状态筛选，使用状态筛选接口（暂不支持分页）
      response = await getSportsMeetsByStatus(statusFilter.value)
      // 从响应中提取data字段
      let data = response.data
      sportsMeets.value = data
      total.value = data.length

      // 如果有搜索关键词，进行客户端筛选
      if (searchQuery.value) {
        const filtered = data.filter(item =>
          item.name.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
          (item.description && item.description.toLowerCase().includes(searchQuery.value.toLowerCase()))
        )
        sportsMeets.value = filtered
        total.value = filtered.length
      }
    } else {
      // 使用分页接口获取所有运动会
      response = await getAllSportsMeets(getPageIndex(), pageSize.value)
      const pageData: PageResponse<SportsMeet> = response.data

      // 如果有搜索关键词，进行客户端筛选
      if (searchQuery.value) {
        const filtered = pageData.content.filter(item =>
          item.name.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
          (item.description && item.description.toLowerCase().includes(searchQuery.value.toLowerCase()))
        )
        sportsMeets.value = filtered
        total.value = filtered.length
      } else {
        sportsMeets.value = pageData.content
        total.value = pageData.totalElements
      }
    }
  } catch (error) {
    console.error('加载运动会列表失败:', error)
    ElMessage.error('加载运动会列表失败')
  } finally {
    loading.value = false
  }
}

// 查看详情
const viewDetails = (sportsMeet: any) => {
  selectedSportsMeet.value = sportsMeet
  showDetailsDialog.value = true
}

// 管理项目
const manageEvents = (sportsMeet: any) => {
  router.push(`/admin/events?meetId=${sportsMeet.id}`)
}

// 编辑运动会
const editSportsMeet = (sportsMeet: any) => {
  editingSportsMeet.value = sportsMeet
  formData.name = sportsMeet.name
  formData.description = sportsMeet.description
  formData.startTime = sportsMeet.startTime
  formData.endTime = sportsMeet.endTime
  formData.status = sportsMeet.status
  
  // 等待下一个tick确保DOM更新后再重置表单验证状态
  nextTick().then(() => {
    if (formRef.value) {
      formRef.value.clearValidate()
    }
  })
  
  showCreateDialog.value = true
}

// 删除运动会
const deleteSportsMeetAction = async (sportsMeet: SportsMeet) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除运动会 "${sportsMeet.name}" 吗？此操作不可恢复。`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const response = await deleteSportsMeet(sportsMeet.id!)
    ElMessage.success(response.message || '删除成功')
    loadSportsMeets()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 保存运动会
const saveSportsMeet = async () => {
  if (!formRef.value) return

  const valid = await formRef.value.validate()
  if (!valid) return

  saving.value = true
  try {
    if (editingSportsMeet.value) {
      // 编辑
      const updateData: SportsMeetUpdateRequest = {
        name: formData.name,
        description: formData.description,
        startTime: formData.startTime,
        endTime: formData.endTime,
        status: formData.status
      }
      const response = await updateSportsMeet(editingSportsMeet.value.id!, updateData)
      ElMessage.success(response.message || '更新成功')
    } else {
      // 创建
      const createData: SportsMeetCreateRequest = {
        name: formData.name,
        description: formData.description,
        startTime: formData.startTime,
        endTime: formData.endTime,
        status: formData.status
      }
      const response = await createSportsMeet(createData)
      ElMessage.success(response.message || '创建成功')
    }

    showCreateDialog.value = false
    resetForm()
    loadSportsMeets()
  } catch (error: any) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

// 打开创建对话框
const openCreateDialog = async () => {
  editingSportsMeet.value = null

  // 先关闭弹窗以确保重置状态
  showCreateDialog.value = false

  // 等待DOM更新
  await nextTick()

  // 重置所有字段
  Object.assign(formData, {
    name: '',
    description: '',
    startTime: null,
    endTime: null,
    status: 'preparing'
  })

  // 再次等待DOM更新
  await nextTick()

  // 重置表单验证状态
  if (formRef.value) {
    formRef.value.resetFields()
    formRef.value.clearValidate()
  }

  // 最后打开弹窗
  showCreateDialog.value = true
}

// 重置表单
const resetForm = async () => {
  editingSportsMeet.value = null

  // 使用Object.assign确保完全重置所有字段
  Object.assign(formData, {
    name: '',
    description: '',
    startTime: null,
    endTime: null,
    status: 'preparing'
  })

  // 等待DOM更新
  await nextTick()

  // 重置表单验证状态
  if (formRef.value) {
    formRef.value.resetFields()
    formRef.value.clearValidate()
  }
}

onMounted(() => {
  loadSportsMeets()
})
</script>

<style scoped>
.sports-meet-management {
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
  flex: 1;
  flex-wrap: wrap;
}

.sports-meet-name {
  font-size: 16px;
  font-weight: 600;
  color: white;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.3);
  flex: 1;
  word-break: break-word;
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

.mobile-table :deep(.el-tag--info) {
  background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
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

.mobile-table :deep(.el-tag--danger) {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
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

:deep(.el-textarea__inner) {
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
  padding: 12px 16px;
}

:deep(.el-textarea__inner:hover) {
  border-color: #64748B;
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.15);
}

:deep(.el-textarea__inner:focus) {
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

/* 详情弹窗特殊样式 */
.sports-meet-details :deep(.el-descriptions) {
  border-radius: 12px;
  overflow: hidden;
}

.sports-meet-details :deep(.el-descriptions__header) {
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  margin: -16px -16px 16px -16px;
  padding: 16px;
}

.sports-meet-details :deep(.el-descriptions__body) {
  background: white;
}

.sports-meet-details :deep(.el-descriptions-item__cell) {
  padding: 16px;
  border-bottom: 1px solid #f0f2f5;
}

.sports-meet-details :deep(.el-descriptions-item__label) {
  background: #f8fafc;
  font-weight: 600;
  color: #1F2937;
  border-right: 1px solid #e4e7ed;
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