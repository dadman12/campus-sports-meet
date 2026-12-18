<template>
  <div class="event-management">
    <!-- 搜索和筛选 -->
    <el-card class="filter-card">
      <el-row :gutter="16">
        <el-col :span="6">
          <el-input
            v-model="searchQuery"
            placeholder="搜索赛事名称"
            :prefix-icon="Search"
            clearable
          />
        </el-col>
        <el-col :span="6">
          <el-select v-model="typeFilter" placeholder="类型筛选" clearable>
            <el-option label="全部" value="" />
            <el-option
              v-for="eventType in eventTypes"
              :key="eventType.id"
              :label="eventType.name"
              :value="eventType.name"
            />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-button type="primary" @click="loadEvents">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </el-col>
        <el-col :span="6" class="create-button-col">
          <el-button type="primary" @click="openCreateDialog" class="create-button">
            <el-icon><Plus /></el-icon>
            添加赛事
          </el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 赛事列表 -->
    <el-card class="table-card">
      <!-- 桌面端表格 -->
      <el-table :data="paginatedEvents" style="width: 100%" v-loading="loading" class="desktop-table">
        <el-table-column prop="name" label="赛事名称" min-width="200" />
        <el-table-column prop="type" label="类型" width="100" />
        <el-table-column prop="genderLimit" label="性别限制" width="100" />
        <el-table-column prop="maxParticipants" label="最大人数" width="100" />
        <el-table-column prop="location" label="比赛地点" width="120" />
        <el-table-column prop="judgeName" label="裁判员" width="120">
          <template #default="{ row }">
            {{ row.judge?.name || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="eventTime" label="比赛时间" width="180">
          <template #default="{ row }">
            {{ row.eventTime ? formatDate(row.eventTime) : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="registrationEnd" label="报名截止" width="180">
          <template #default="{ row }">
            {{ row.registrationEnd ? formatDate(row.registrationEnd) : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="rules" label="规则" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column prop="updatedAt" label="更新时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.updatedAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="190" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="warning" @click="editEvent(row)">
              编辑
            </el-button>
            <el-button size="small" type="danger" @click="deleteEventAction(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 移动端表格（折叠显示） -->
      <div class="mobile-table">
        <div v-for="event in paginatedEvents" :key="event.id" class="mobile-table-row">
          <div class="mobile-table-header">
            <div class="mobile-table-title">
              <span class="event-name">{{ event.name }}</span>
              <el-tag size="small">{{ event.type }}</el-tag>
            </div>
          </div>
          <div class="mobile-table-content">
            <div class="mobile-table-item">
              <span class="mobile-table-label">性别限制：</span>
              <span class="mobile-table-value">{{ event.genderLimit }}</span>
            </div>
            <div class="mobile-table-item">
              <span class="mobile-table-label">最大人数：</span>
              <span class="mobile-table-value">{{ event.maxParticipants }}</span>
            </div>
            <div class="mobile-table-item">
              <span class="mobile-table-label">比赛地点：</span>
              <span class="mobile-table-value">{{ event.location || '-' }}</span>
            </div>
            <div class="mobile-table-item">
              <span class="mobile-table-label">裁判员：</span>
              <span class="mobile-table-value">{{ event.judge?.name || '-' }}</span>
            </div>
            <div class="mobile-table-item">
              <span class="mobile-table-label">比赛时间：</span>
              <span class="mobile-table-value">{{ event.eventTime ? formatDate(event.eventTime) : '-' }}</span>
            </div>
            <div class="mobile-table-item">
              <span class="mobile-table-label">报名截止：</span>
              <span class="mobile-table-value">{{ event.registrationEnd ? formatDate(event.registrationEnd) : '-' }}</span>
            </div>
            <div class="mobile-table-item">
              <span class="mobile-table-label">规则：</span>
              <span class="mobile-table-value">{{ event.rules || '-' }}</span>
            </div>
            <div class="mobile-table-actions">
              <el-button size="small" type="warning" @click="editEvent(event)" class="mobile-btn">
                编辑
              </el-button>
              <el-button size="small" type="danger" @click="deleteEventAction(event)" class="mobile-btn">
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
          :total="filteredEvents.length"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 创建/编辑对话框 -->
    <el-dialog
      v-model="showCreateDialog"
      :title="editingEvent ? '编辑赛事' : '创建赛事'"
      width="600px"
      @closed="resetForm"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="赛事名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入赛事名称" />
        </el-form-item>
        <el-form-item label="赛事类型" prop="type">
          <el-select v-model="formData.type" style="width: 100%">
            <el-option
              v-for="eventType in eventTypes"
              :key="eventType.id"
              :label="eventType.name"
              :value="eventType.name"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="性别限制" prop="genderLimit">
          <el-select v-model="formData.genderLimit" style="width: 100%">
            <el-option label="男子" value="男子" />
            <el-option label="女子" value="女子" />
            <el-option label="混合" value="混合" />
          </el-select>
        </el-form-item>
        <el-form-item label="最大人数" prop="maxParticipants">
          <el-input-number
            v-model="formData.maxParticipants"
            :min="1"
            :max="1000"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="所属运动会" prop="sportsMeetId">
          <el-select v-model="formData.sportsMeetId" style="width: 100%" placeholder="请选择所属运动会">
            <el-option
              v-for="meet in sportsMeets"
              :key="meet.id"
              :label="meet.name"
              :value="meet.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="比赛时间" prop="eventTime">
          <el-date-picker
            v-model="formData.eventTime"
            type="datetime"
            placeholder="请选择比赛时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="报名截止时间" prop="registrationEnd">
          <el-date-picker
            v-model="formData.registrationEnd"
            type="datetime"
            placeholder="请选择报名截止时间"
            format="YYYY-MM-DD HH:mm:ss"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="比赛地点" prop="location">
          <el-input v-model="formData.location" placeholder="请输入比赛地点" />
        </el-form-item>
        <el-form-item label="裁判员" prop="judgeId">
          <el-select v-model="formData.judgeId" style="width: 100%" placeholder="请选择裁判员" clearable>
            <el-option
              v-for="judge in judges"
              :key="judge.id"
              :label="judge.name"
              :value="judge.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="规则" prop="rules">
          <el-input
            v-model="formData.rules"
            type="textarea"
            :rows="4"
            placeholder="请输入赛事规则"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="saveEvent" :loading="saving">
          {{ editingEvent ? '更新' : '创建' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, nextTick, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { Plus, Search } from '@element-plus/icons-vue'
import request from '@/utils/request'
import {
  getAllEvents,
  createEvent,
  updateEvent,
  deleteEvent,
  type Event,
  type EventCreateRequest,
  type EventUpdateRequest
} from '@/api/event'
import {
  getAllSportsMeetsForSelect,
  type SportsMeet
} from '@/api/sportsMeet'
import {
  getActiveEventTypes,
  type EventType
} from '@/api/eventType'

// 响应式数据
const loading = ref(false)
const saving = ref(false)
const showCreateDialog = ref(false)
const editingEvent = ref<Event | null>(null)

// 搜索和筛选
const searchQuery = ref('')
const typeFilter = ref('')

// 分页
const currentPage = ref(1)
const pageSize = ref(10)
const filteredEvents = ref<Event[]>([])

// 表单数据
const formData = reactive({
  name: '',
  type: '',
  genderLimit: '男子',
  maxParticipants: 50,
  sportsMeetId: null as number | null,
  eventTime: '',
  registrationEnd: '',
  location: '',
  judgeId: null as number | null,
  rules: ''
})

// 表单规则
const formRules: FormRules = {
  name: [
    { required: true, message: '请输入赛事名称', trigger: 'blur' }
  ],
  type: [
    { required: true, message: '请选择赛事类型', trigger: 'change' }
  ],
  genderLimit: [
    { required: true, message: '请选择性别限制', trigger: 'change' }
  ],
  maxParticipants: [
    { required: true, message: '请输入最大人数', trigger: 'blur' }
  ],
  sportsMeetId: [
    { required: true, message: '请选择所属运动会', trigger: 'change' }
  ]
}

const formRef = ref<FormInstance>()

// 赛事列表
const events = ref<Event[]>([])

// 运动会列表
const sportsMeets = ref<SportsMeet[]>([])

// 赛事类型列表
const eventTypes = ref<EventType[]>([])

// 裁判员列表
const judges = ref<any[]>([])

// 分页计算属性
const paginatedEvents = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredEvents.value.slice(start, end)
})

// 分页事件处理
const handleSizeChange = (newSize: number) => {
  pageSize.value = newSize
  currentPage.value = 1
}

const handleCurrentChange = (newPage: number) => {
  currentPage.value = newPage
}

// 格式化日期
const formatDate = (dateString: string) => {
  const date = new Date(dateString)
  return date.toLocaleString('zh-CN')
}

// 加载赛事列表
const loadEvents = async () => {
  loading.value = true
  try {
    const response = await getAllEvents()
    let data = response.data
    let filteredData = data

    // 如果有搜索关键词，进行客户端筛选
    if (searchQuery.value) {
      filteredData = filteredData.filter(item =>
        item.name.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
        (item.rules && item.rules.toLowerCase().includes(searchQuery.value.toLowerCase()))
      )
    }

    // 类型筛选
    if (typeFilter.value) {
      filteredData = filteredData.filter(item => item.type === typeFilter.value)
    }

    filteredEvents.value = filteredData
    currentPage.value = 1 // 重置到第一页
  } catch (error) {
    console.error('加载赛事列表失败:', error)
    ElMessage.error('加载赛事列表失败')
  } finally {
    loading.value = false
  }
}

// 加载运动会列表
const loadSportsMeets = async () => {
  try {
    const response = await getAllSportsMeetsForSelect()
    sportsMeets.value = response.data
  } catch (error) {
    console.error('加载运动会列表失败:', error)
    ElMessage.error('加载运动会列表失败')
  }
}

// 加载赛事类型列表
const loadEventTypes = async () => {
  try {
    const response = await getActiveEventTypes()
    eventTypes.value = response.data
  } catch (error) {
    console.error('加载赛事类型列表失败:', error)
    ElMessage.error('加载赛事类型列表失败')
  }
}

// 加载裁判员列表
const loadJudges = async () => {
  try {
    const response = await request.get('/api/admin/judges')
    if (response.success) {
      judges.value = response.data
    }
  } catch (error) {
    console.error('加载裁判员列表失败:', error)
    ElMessage.error('加载裁判员列表失败')
  }
}

// 编辑赛事
const editEvent = (event: Event) => {
  editingEvent.value = event
  formData.name = event.name
  formData.type = event.type
  formData.genderLimit = event.genderLimit
  formData.maxParticipants = event.maxParticipants
  formData.rules = event.rules || ''
  formData.location = event.location || ''
  formData.eventTime = event.eventTime || ''
  formData.registrationEnd = event.registrationEnd || ''
  formData.sportsMeetId = event.sportsMeet?.id || null
  formData.judgeId = event.judge?.id || null

  nextTick().then(() => {
    if (formRef.value) {
      formRef.value.clearValidate()
    }
  })

  showCreateDialog.value = true
}

// 保存赛事
const saveEvent = async () => {
  if (!formRef.value) return

  try {
    const valid = await formRef.value.validate()
    if (!valid) return
  } catch (validationError: any) {
    console.warn('表单验证失败:', validationError)
    return
  }

  saving.value = true
  try {
    if (editingEvent.value) {
      // 编辑
      const updateData: EventUpdateRequest = {
        name: formData.name,
        type: formData.type,
        genderLimit: formData.genderLimit,
        maxParticipants: formData.maxParticipants,
        rules: formData.rules,
        eventTime: formData.eventTime || undefined,
        registrationEnd: formData.registrationEnd || undefined,
        location: formData.location || undefined,
        sportsMeetId: formData.sportsMeetId || undefined,
        judgeId: formData.judgeId || undefined
      }
      const response = await updateEvent(editingEvent.value.id!, updateData)
      ElMessage.success(response.message || '更新成功')
    } else {
      // 创建
      const createData: EventCreateRequest = {
        name: formData.name,
        type: formData.type,
        genderLimit: formData.genderLimit,
        maxParticipants: formData.maxParticipants,
        rules: formData.rules,
        eventTime: formData.eventTime || undefined,
        registrationEnd: formData.registrationEnd || undefined,
        location: formData.location || undefined,
        sportsMeetId: formData.sportsMeetId!,
        judgeId: formData.judgeId || undefined
      }
      const response = await createEvent(createData)
      ElMessage.success(response.message || '创建成功')
    }

    showCreateDialog.value = false
    resetForm()
    loadEvents()
  } catch (error: any) {
    console.error('保存失败:', error)
    // 显示更详细的错误信息
    const errorMessage = error?.response?.data?.message || error?.message || '保存失败'
    ElMessage.error(errorMessage)
  } finally {
    saving.value = false
  }
}

// 删除赛事
const deleteEventAction = async (event: Event) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除赛事 "${event.name}" 吗？此操作不可恢复。`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const response = await deleteEvent(event.id!)
    ElMessage.success(response.message || '删除成功')
    loadEvents()
  } catch (error: any) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 打开创建对话框
const openCreateDialog = async () => {
  editingEvent.value = null

  // 先关闭弹窗以确保重置状态
  showCreateDialog.value = false

  // 等待DOM更新
  await nextTick()

  // 重置所有字段
  Object.assign(formData, {
    name: '',
    type: '',
    genderLimit: '男子',
    maxParticipants: 50,
    sportsMeetId: null,
    eventTime: '',
    registrationEnd: '',
    location: '',
    judgeId: null,
    rules: ''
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
  editingEvent.value = null

  // 使用Object.assign确保完全重置所有字段
  Object.assign(formData, {
    name: '',
    type: '',
    genderLimit: '男子',
    maxParticipants: 50,
    sportsMeetId: null,
    eventTime: '',
    registrationEnd: '',
    location: '',
    judgeId: null,
    rules: ''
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
  loadEvents()
  loadSportsMeets()
  loadEventTypes()
  loadJudges()
})
</script>

<style scoped>
.event-management {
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

.event-name {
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