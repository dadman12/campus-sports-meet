<template>
  <div class="event-management">
    <!-- 查询条件区域 -->
    <div class="search-area">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="项目名称">
          <el-input
            v-model="searchForm.eventName"
            placeholder="请输入项目名称"
            clearable
            @clear="handleSearch"
            @keyup.enter="handleSearch"
          />
        </el-form-item>
        <el-form-item label="运动会">
          <el-select
            v-model="searchForm.sportsMeetId"
            placeholder="请选择运动会"
            clearable
            style="width: 200px"
          >
            <el-option
              v-for="meet in sportsMeets"
              :key="meet.id"
              :label="meet.name"
              :value="meet.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 数据表格区域 -->
    <div class="table-container">
      <el-table
      v-loading="loading"
      :data="currentPageEvents"
      style="width: 100%"
      border
    >
      <el-table-column prop="name" label="项目名称" width="150" />
      <el-table-column prop="sportsMeetName" label="运动会" width="150" />
      <el-table-column prop="eventType" label="项目类型" width="100" />
      <el-table-column prop="location" label="比赛地点" width="120" />
      <el-table-column prop="eventTime" label="比赛时间" width="180">
        <template #default="{ row }">
          {{ formatDateTime(row.eventTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="maxParticipants" label="最大人数" width="100" />
      <el-table-column prop="currentRegistrations" label="已通过" width="100" />
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <div class="action-buttons">
            <el-button type="primary" size="small" @click="viewRegistrations(row)">
              查看报名
            </el-button>
            <el-button type="info" size="small" @click="viewResults(row)">
              查看成绩
            </el-button>
          </div>
        </template>
      </el-table-column>
      </el-table>
    </div>

    <!-- 分页组件 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="events.length"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>

    <!-- 报名列表对话框 -->
    <el-dialog v-model="registrationsDialogVisible" title="参赛名单" width="70%">
      <el-table :data="selectedEventRegistrations" border>
        <el-table-column prop="athleteName" label="运动员" width="120" />
        <el-table-column prop="student" label="学号" width="150" />
        <el-table-column prop="department" label="学院" width="120" />
        <el-table-column prop="phone" label="联系电话" width="150" />
        <el-table-column prop="registrationTime" label="报名时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.registrationTime) }}
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

  
    <!-- 成绩查看对话框 -->
    <el-dialog v-model="viewResultsDialogVisible" title="成绩列表" width="70%">
      <el-table :data="eventResults" border>
        <el-table-column prop="rank" label="排名" width="80" />
        <el-table-column prop="athleteName" label="运动员" width="120" />
        <el-table-column prop="student" label="学号" width="150" />
        <el-table-column prop="department" label="学院" width="120" />
        <el-table-column prop="score" label="成绩" width="120" />
        <el-table-column prop="recordTime" label="录入时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.recordTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="remarks" label="备注" show-overflow-tooltip />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'

const loading = ref(false)
const events = ref([])
const filteredEvents = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const registrationsDialogVisible = ref(false)
const viewResultsDialogVisible = ref(false)
const selectedEventRegistrations = ref([])
const eventResults = ref([])
const selectedEvent = ref(null)
const sportsMeets = ref([])
const userStore = useUserStore()

// 查询表单
const searchForm = reactive({
  eventName: '',
  sportsMeetId: null
})

// 计算当前页显示的数据
const currentPageEvents = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  return filteredEvents.value.slice(start, end)
})

async function withCounts(rows) {
  const counts = new Map()
  const response = await request.get('/api/user/judge/registrations')
  if (response.code !== 200 || !Array.isArray(response.data)) throw new Error('报名数据不可用')
  for (const reg of response.data) {
    const id = reg.event?.id
    if (id != null && reg.status === 'APPROVED') counts.set(id, (counts.get(id) || 0) + 1)
  }
  return rows.map(event => ({
    ...event,
    currentRegistrations: counts.get(event.id) ?? 0,
    sportsMeetName: event.sportsMeet?.name ?? '未提供',
    sportsMeetId: event.sportsMeet?.id,
    eventType: event.eventType?.name ?? event.type ?? '未提供',
    status: event.status ?? '未提供'
  }))
}

const loadEvents = async () => {
  loading.value = true
  try {
    // 使用裁判员专用接口获取负责的项目
    const currentUser = userStore.user
    if (!currentUser) {
      ElMessage.error('用户未登录')
      return
    }

    const response = await request.get(`/api/user/judge/events?judgeId=${currentUser.id}`)
    if (response.code === 200) {
      events.value = await withCounts(response.data)
      // 初始化过滤数据
      filteredEvents.value = [...events.value]
    } else {
      ElMessage.error(response.message || '加载项目列表失败')
    }
  } catch (error) {
    console.error('加载项目列表失败:', error)
    ElMessage.error('加载项目列表失败')
    events.value = []
    // 初始化过滤数据
    filteredEvents.value = [...events.value]
  } finally {
    loading.value = false
  }
}

// 加载运动会列表
const loadSportsMeets = async () => {
  try {
    // 使用管理员接口获取运动会数据（临时方案）
    const response = await request.get('/api/admin/sports-meets/list')
    if (response.code === 200) {
      sportsMeets.value = response.data
      console.log('运动会列表加载成功:', response.data)
    } else {
      console.error('运动会列表接口返回错误:', response.message)
      sportsMeets.value = []
    }
  } catch (error) {
    console.error('加载运动会列表失败:', error)
    sportsMeets.value = []
  }
}

const viewRegistrations = async (event) => {
  try {
    // 获取该项目的报名列表（使用裁判员专用接口）
    const response = await request.get(`/api/user/judge/registrations?eventId=${event.id}`)
    if (response.code === 200) {
      // 确保response.data是数组
      const registrationsData = Array.isArray(response.data) ? response.data : []
      selectedEventRegistrations.value = registrationsData.map(reg => ({
        ...reg,
        athleteName: reg.user?.name || '未知',
        student: reg.user?.student || '未知',
        department: reg.user?.college || '未知',
        phone: reg.user?.contact || '未知',
        registrationTime: reg.createdAt || reg.created_at || '未知'
      }))
      registrationsDialogVisible.value = true
    } else {
      ElMessage.error(response.message || '加载报名列表失败')
      selectedEventRegistrations.value = []
      registrationsDialogVisible.value = true
    }
  } catch (error) {
    console.error('加载报名列表失败:', error)
    ElMessage.error('加载报名列表失败')
    selectedEventRegistrations.value = []
    registrationsDialogVisible.value = true
  }
}


const viewResults = async (event) => {
  try {
    // 获取该项目的成绩列表（使用用户接口，裁判员权限）
    const response = await request.get(`/api/user/results?eventId=${event.id}`)
    if (response.code === 200) {
      // 确保response.data是数组
      const resultsData = Array.isArray(response.data) ? response.data : []
      eventResults.value = resultsData.map(result => ({
        ...result,
        athleteName: result.registration?.user?.name || '未知',
        student: result.registration?.user?.student || '未知',
        department: result.registration?.user?.college || '未知',
        recordTime: result.createdAt || result.created_at || '未知'
      }))
      viewResultsDialogVisible.value = true
    } else {
      ElMessage.error(response.message || '加载成绩列表失败')
      eventResults.value = []
      viewResultsDialogVisible.value = true
    }
  } catch (error) {
    console.error('加载成绩列表失败:', error)
    ElMessage.error('加载成绩列表失败')
    eventResults.value = []
    viewResultsDialogVisible.value = true
  }
}

// 查询处理
const handleSearch = async () => {
  loading.value = true
  try {
    const currentUser = userStore.user
    if (!currentUser) {
      ElMessage.error('用户未登录')
      return
    }

    const { eventName, sportsMeetId } = searchForm
    const params = new URLSearchParams()
    params.append('judgeId', currentUser.id.toString())

    if (eventName && eventName.trim()) {
      params.append('eventName', eventName.trim())
    }

    if (sportsMeetId !== null && sportsMeetId !== '') {
      params.append('sportsMeetId', sportsMeetId.toString())
    }

    const response = await request.get(`/api/user/judge/events?${params.toString()}`)
    if (response.code === 200) {
      events.value = await withCounts(response.data)
      // 更新过滤数据
      filteredEvents.value = [...events.value]
      // 重置到第一页
      currentPage.value = 1
    } else {
      ElMessage.error(response.message || '查询失败')
    }
  } catch (error) {
    console.error('查询失败:', error)
    ElMessage.error('查询失败')
  } finally {
    loading.value = false
  }
}

// 重置查询
const handleReset = () => {
  searchForm.eventName = ''
  searchForm.sportsMeetId = null
  loadEvents() // 重新加载所有数据
}

// 分页事件处理
const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
}

const handleCurrentChange = (val) => {
  currentPage.value = val
}

const getStatusType = (status) => {
  const types = {
    'SCHEDULED': 'info',
    'IN_PROGRESS': 'warning',
    'COMPLETED': 'success',
    'CANCELLED': 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    'SCHEDULED': '未开始',
    'IN_PROGRESS': '进行中',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消'
  }
  return texts[status] || status
}

const getRegistrationStatusType = (status) => {
  const types = {
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger'
  }
  return types[status] || 'info'
}

const getRegistrationStatusText = (status) => {
  const texts = {
    'PENDING': '待审核',
    'APPROVED': '已通过',
    'REJECTED': '已拒绝'
  }
  return texts[status] || status
}

const formatDateTime = (dateTime) => {
  if (!dateTime) return ''
  return new Date(dateTime).toLocaleString('zh-CN')
}

onMounted(async () => {
  await loadEvents()
  await loadSportsMeets()
  console.log('页面初始化完成，运动会数据:', sportsMeets.value)
})
</script>

<style scoped>
.event-management {
  padding: 0;
  background: linear-gradient(135deg, #F8FAFC 0%, #E2E8F0 50%, #CBD5E1 100%);
  min-height: 100vh;
}

.search-area {
  background: white;
  padding: 32px;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  margin-bottom: 32px;
  border: none;
  margin-top: 32px;
}

.search-form {
  margin: 0;
}

.search-form .el-form-item {
  margin-bottom: 0;
}

.search-form .el-form-item__label {
  color: #1F2937;
  font-weight: 600;
}

.search-form .el-input {
  border-radius: 12px;
}

.search-form .el-input :deep(.el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
  min-width: 200px;
  background: white;
}

.search-form .el-input :deep(.el-input__wrapper:hover) {
  border-color: #64748B;
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.15);
}

.search-form .el-select {
  border-radius: 12px;
}

.search-form .el-select :deep(.el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
  min-width: 200px;
  background: white;
}

.search-form .el-select :deep(.el-input__wrapper:hover) {
  border-color: #64748B;
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.15);
}

.search-form .el-button {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  border: none;
  border-radius: 12px;
  padding: 12px 20px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.25);
}

.search-form .el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(100, 116, 139, 0.35);
}

.search-form .el-button:not(.el-button--primary) {
  background: white;
  border: 1px solid #e4e7ed;
  color: #606266;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.search-form .el-button:not(.el-button--primary):hover {
  border-color: #64748B;
  color: #64748B;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.15);
}

.table-container {
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  overflow: hidden;
  border: none;
}

.table-container .el-table {
  border-radius: 0;
  border: none;
}

.table-container .el-table :deep(.el-table__header) {
  background: #F8FAFC;
}

.table-container .el-table :deep(.el-table__header th) {
  background: #F8FAFC;
  color: #1F2937;
  font-weight: 600;
  border-bottom: 1px solid #E5E7EB;
}

.table-container .el-table :deep(.el-table__body td) {
  padding: 16px;
  border-bottom: 1px solid #F0F2F5;
  color: #4B5563;
}

.table-container .el-table :deep(.el-table__body tr:hover) {
  background: #F9FAFB;
}

/* 表格按钮样式 */
.action-buttons {
  display: flex;
  gap: 8px;
  align-items: center;
  justify-content: flex-start;
}

.table-container .el-button--primary {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  border: none;
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(100, 116, 139, 0.25);
  margin: 0;
}

.table-container .el-button--primary:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.35);
}

.table-container .el-button--info {
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  border: none;
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.25);
  margin: 0;
}

.table-container .el-button--info:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(59, 130, 246, 0.35);
}

.pagination-container {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 24px 32px;
  background: white;
  border-top: 1px solid #E5E7EB;
  border-radius: 0 0 16px 16px;
  margin-top: -1px;
}

.pagination-container .el-pagination {
  background: white;
  border-radius: 12px;
  padding: 8px 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.pagination-container :deep(.el-pagination__total) {
  color: #6B7280;
  font-weight: 500;
  margin-right: 16px;
}

.pagination-container :deep(.el-pagination__sizes) {
  margin-right: 16px;
}

.pagination-container :deep(.el-select .el-input__wrapper) {
  border-radius: 8px;
  min-width: 80px;
  border: 1px solid #D1D5DB;
  background: white;
}

.pagination-container :deep(.el-select .el-input__inner) {
  color: #374151;
  font-size: 13px;
}

.pagination-container :deep(.el-pager li) {
  border-radius: 8px;
  margin: 0 2px;
  min-width: 32px;
  height: 32px;
  line-height: 30px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.pagination-container :deep(.el-pager li.active) {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(100, 116, 139, 0.3);
}

.pagination-container :deep(.el-pager li:hover:not(.active)) {
  background: #F3F4F6;
  color: #64748B;
  transform: translateY(-1px);
}

.pagination-container :deep(.btn-prev),
.pagination-container :deep(.btn-next) {
  border-radius: 8px;
  min-width: 32px;
  height: 32px;
  background: white;
  border: 1px solid #D1D5DB;
  transition: all 0.3s ease;
}

.pagination-container :deep(.btn-prev:hover),
.pagination-container :deep(.btn-next:hover) {
  background: #F3F4F6;
  border-color: #64748B;
  color: #64748B;
  transform: translateY(-1px);
}

.pagination-container :deep(.el-pagination__jump) {
  margin-left: 16px;
}

.pagination-container :deep(.el-pagination__jump .el-input__wrapper) {
  border-radius: 8px;
  min-width: 50px;
  border: 1px solid #D1D5DB;
  background: white;
}

.pagination-container :deep(.el-pagination__jump .el-input__inner) {
  color: #374151;
  font-size: 13px;
  text-align: center;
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
  color: #1F2937;
  font-weight: 600;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .search-area {
    padding: 24px;
    margin-top: 24px;
  }

  .search-form .el-form-item {
    margin-bottom: 16px;
  }

  .pagination-container {
    padding: 16px 24px;
  }

  .pagination-container .el-pagination {
    padding: 6px 12px;
  }

  .pagination-container :deep(.el-pagination__total),
  .pagination-container :deep(.el-pagination__sizes),
  .pagination-container :deep(.el-pagination__jump) {
    margin-right: 8px;
    margin-left: 8px;
  }
}
</style>