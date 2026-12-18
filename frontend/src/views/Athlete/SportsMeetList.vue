<template>
  <div class="sports-meet-list">
    <!-- 搜索和筛选 -->
    <el-card class="filter-card">
      <el-row :gutter="16">
        <el-col :span="24" :sm="12">
          <el-input
            v-model="searchQuery"
            placeholder="搜索运动会名称"
            :prefix-icon="Search"
            clearable
            style="margin-bottom: 12px"
          />
        </el-col>
        <el-col :span="24" :sm="12">
          <el-select v-model="statusFilter" placeholder="状态筛选" clearable style="width: 100%">
            <el-option label="全部" value="" />
            <el-option label="计划中" value="upcoming" />
            <el-option label="报名中" value="registering" />
            <el-option label="进行中" value="ongoing" />
            <el-option label="已结束" value="finished" />
            <el-option label="准备中" value="preparing" />
          </el-select>
        </el-col>
        <el-col :span="24" class="action-button-col">
          <el-button type="primary" @click="loadSportsMeets" class="search-button">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="clearFilters" class="clear-button">
            <el-icon><Close /></el-icon>
            清空
          </el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 运动会卡片列表 -->
    <el-row :gutter="24">
      <el-col
        v-for="meet in sportsMeets"
        :key="meet.id"
        :xs="24"
        :sm="12"
        :md="8"
        :lg="6"
      >
        <el-card class="sports-meet-card" :body-style="{ padding: '0px' }">
          <div class="card-header">
            <h3>{{ meet.name }}</h3>
            <el-tag :type="getStatusType(meet.status)">
              {{ getStatusText(meet.status) }}
            </el-tag>
          </div>

          <div class="card-body">
            <div class="meet-info">
              <p><i class="el-icon-location"></i> 地点：{{ meet.location }}</p>
              <p><i class="el-icon-time"></i> 时间：{{ formatDate(meet.startDate) }} - {{ formatDate(meet.endDate) }}</p>
              <p><i class="el-icon-trophy"></i> 项目数：{{ meet.eventCount }}</p>
              <p><i class="el-icon-user"></i> 参与人数：{{ meet.participantCount }}</p>
            </div>

            <div class="meet-description">
              <p>{{ meet.description }}</p>
            </div>
          </div>

          <div class="card-footer">
            <el-button
              type="primary"
              size="small"
              @click="viewEvents(meet)"
              :disabled="!canRegister(meet)"
              class="action-button primary-action"
            >
              {{ canRegister(meet) ? '查看项目' : '报名已结束' }}
            </el-button>
            <el-button
              type="info"
              size="small"
              @click="viewDetails(meet)"
              class="action-button info-action"
            >
              详情
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 运动会详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="运动会详情" width="60%">
      <el-descriptions v-if="selectedMeet" :column="2" border>
        <el-descriptions-item label="运动会名称">{{ selectedMeet.name }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(selectedMeet.status)">
            {{ getStatusText(selectedMeet.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="开始时间">{{ formatDateTime(selectedMeet.startDate) }}</el-descriptions-item>
        <el-descriptions-item label="结束时间">{{ formatDateTime(selectedMeet.endDate) }}</el-descriptions-item>
        <el-descriptions-item label="地点" :span="2">{{ selectedMeet.location }}</el-descriptions-item>
        <el-descriptions-item label="项目总数">{{ selectedMeet.eventCount }}</el-descriptions-item>
        <el-descriptions-item label="参与人数">{{ selectedMeet.participantCount }}</el-descriptions-item>
        <el-descriptions-item label="报名开始时间">{{ formatDateTime(selectedMeet.registrationStart) }}</el-descriptions-item>
        <el-descriptions-item label="报名结束时间">{{ formatDateTime(selectedMeet.registrationEnd) }}</el-descriptions-item>
        <el-descriptions-item label="主办方" :span="2">{{ selectedMeet.organizer }}</el-descriptions-item>
        <el-descriptions-item label="描述" :span="2">{{ selectedMeet.description }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 空状态 -->
    <el-empty
      v-if="sportsMeets.length === 0 && !loading"
      description="暂无运动会信息"
      :image-size="200"
    />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Search, Close } from '@element-plus/icons-vue'
import request from '@/utils/request'

const router = useRouter()
const loading = ref(false)
const sportsMeets = ref([])
const detailDialogVisible = ref(false)
const selectedMeet = ref(null)

// 搜索和筛选
const searchQuery = ref('')
const statusFilter = ref('')

// 加载所有运动会数据（初次加载）
const loadAllSportsMeets = async () => {
  loading.value = true
  try {
    const response = await request.get('/api/sports-meets')

    if (response.code === 200 && response.data) {
      sportsMeets.value = response.data.map(meet => ({
        ...meet,
        startDate: meet.startTime,
        endDate: meet.endTime,
        location: meet.location || '待定',
        eventCount: meet.eventCount || 0,
        participantCount: meet.participantCount || 0,
        registrationStart: meet.registrationStart || meet.startTime,
        registrationEnd: meet.registrationEnd || meet.startTime,
        organizer: meet.organizer || '体育学院'
      }))
    } else {
      ElMessage.error(response.message || '加载运动会列表失败')
    }
  } catch (error) {
    console.error('加载运动会列表失败:', error)
    ElMessage.error('加载运动会列表失败')
  } finally {
    loading.value = false
  }
}

// 按条件搜索运动会（点击搜索按钮）
const loadSportsMeets = async () => {
  loading.value = true
  try {
    // 构建查询参数
    const params = new URLSearchParams()
    if (searchQuery.value) {
      params.append('search', searchQuery.value)
    }
    if (statusFilter.value) {
      params.append('status', statusFilter.value)
    }

    const url = params.toString() ? `/api/sports-meets?${params.toString()}` : '/api/sports-meets'
    const response = await request.get(url)

    if (response.code === 200 && response.data) {
      sportsMeets.value = response.data.map(meet => ({
        ...meet,
        startDate: meet.startTime,
        endDate: meet.endTime,
        location: meet.location || '待定',
        eventCount: meet.eventCount || 0,
        participantCount: meet.participantCount || 0,
        registrationStart: meet.registrationStart || meet.startTime,
        registrationEnd: meet.registrationEnd || meet.startTime,
        organizer: meet.organizer || '体育学院'
      }))

      // 显示搜索结果提示
      const searchParams = []
      if (searchQuery.value) searchParams.push(`搜索"${searchQuery.value}"`)
      if (statusFilter.value) searchParams.push(`状态"${getStatusText(statusFilter.value)}"`)

      if (searchParams.length > 0) {
        ElMessage.success(`已按${searchParams.join('、')}条件查询，找到${sportsMeets.value.length}条结果`)
      }
    } else {
      ElMessage.error(response.message || '搜索失败')
    }
  } catch (error) {
    console.error('搜索运动会失败:', error)
    ElMessage.error('搜索失败')
  } finally {
    loading.value = false
  }
}

const clearFilters = () => {
  searchQuery.value = ''
  statusFilter.value = ''
  loadAllSportsMeets() // 重新加载所有数据
  ElMessage.success('筛选条件已清空，已显示全部数据')
}

const viewEvents = (meet) => {
  router.push({
    name: 'athlete-registrations',
    query: { sportsMeetId: meet.id }
  })
}

const viewDetails = (meet) => {
  selectedMeet.value = meet
  detailDialogVisible.value = true
}

const canRegister = (meet) => {
  const now = new Date()
  const regStart = new Date(meet.registrationStart)
  const regEnd = new Date(meet.registrationEnd)

  // 允许报名的状态：registering, upcoming, preparing
  const allowedStatuses = ['registering', 'upcoming', 'preparing', 'REGISTRATION_OPEN']

  // 检查状态是否允许报名
  const statusValid = allowedStatuses.includes(meet.status)

  // 检查报名时间是否在有效期内
  const timeValid = now >= regStart && now <= regEnd

  return statusValid && timeValid
}


const getStatusType = (status) => {
  const types = {
    'upcoming': 'info',
    'registering': 'success',
    'ongoing': 'warning',
    'finished': 'primary',
    'preparing': 'info',
    'SCHEDULED': 'info',
    'REGISTRATION_OPEN': 'success',
    'IN_PROGRESS': 'warning',
    'COMPLETED': 'primary',
    'CANCELLED': 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
  const texts = {
    'upcoming': '计划中',
    'registering': '报名中',
    'ongoing': '进行中',
    'finished': '已结束',
    'preparing': '准备中',
    'SCHEDULED': '计划中',
    'REGISTRATION_OPEN': '报名中',
    'IN_PROGRESS': '进行中',
    'COMPLETED': '已结束',
    'CANCELLED': '已取消'
  }
  return texts[status] || status
}

const formatDate = (dateString) => {
  if (!dateString) return ''
  return new Date(dateString).toLocaleDateString('zh-CN')
}

const formatDateTime = (dateTimeString) => {
  if (!dateTimeString) return ''
  return new Date(dateTimeString).toLocaleString('zh-CN')
}

onMounted(() => {
  // 页面初次加载时显示所有数据
  loadAllSportsMeets()
})
</script>

<style scoped>
.sports-meet-list {
  padding: 0;
  background: linear-gradient(135deg, #F8FAFC 0%, #E2E8F0 50%, #CBD5E1 100%);
  min-height: 100vh;
}

.action-button-col {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 12px;
}

.search-button {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  border: none;
  border-radius: 12px;
  padding: 12px 20px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.25);
  width: auto;
  min-width: 100px;
}

.search-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(100, 116, 139, 0.35);
}

.clear-button {
  background: white;
  border: 1px solid #e4e7ed;
  color: #606266;
  border-radius: 12px;
  padding: 12px 20px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.clear-button:hover {
  border-color: #64748B;
  color: #64748B;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.15);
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

.sports-meet-card {
  margin-bottom: 24px;
  border-radius: 16px;
  overflow: hidden;
  border: none;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
  background: white;
}

.sports-meet-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.15);
}

.card-header {
  padding: 24px;
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  color: white;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
  flex: 1;
  margin-right: 16px;
}

.card-body {
  padding: 24px;
}

.meet-info {
  margin-bottom: 20px;
}

.meet-info p {
  margin: 12px 0;
  color: #4B5563;
  font-size: 14px;
  display: flex;
  align-items: center;
  line-height: 1.6;
}

.meet-info p i {
  margin-right: 12px;
  color: #64748B;
  font-size: 16px;
  width: 16px;
}

.meet-description {
  border-top: 1px solid #E5E7EB;
  padding-top: 16px;
}

.meet-description p {
  margin: 0;
  color: #6B7280;
  font-size: 13px;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.card-footer {
  padding: 20px 24px;
  background: #F9FAFB;
  text-align: center;
  border-top: 1px solid #E5E7EB;
}

.action-button {
  border-radius: 12px;
  font-weight: 500;
  transition: all 0.3s ease;
  border: none;
  padding: 10px 20px;
  margin: 0 6px;
  font-size: 13px;
}

.action-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.primary-action {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  color: white;
  border: none;
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.25);
}

.primary-action:hover:not(:disabled) {
  background: linear-gradient(135deg, #475569 0%, #334155 100%);
  box-shadow: 0 8px 25px rgba(100, 116, 139, 0.35);
}

.primary-action:disabled {
  background: #9CA3AF;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.info-action {
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  color: white;
  border: none;
  box-shadow: 0 4px 15px rgba(59, 130, 246, 0.25);
}

.info-action:hover {
  background: linear-gradient(135deg, #2563EB 0%, #1D4ED8 100%);
  box-shadow: 0 8px 25px rgba(59, 130, 246, 0.35);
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

:deep(.el-descriptions) {
  border-radius: 12px;
  overflow: hidden;
}

:deep(.el-descriptions__header) {
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  margin: -16px -16px 16px -16px;
  padding: 16px;
}

:deep(.el-descriptions__body) {
  background: white;
}

:deep(.el-descriptions-item__cell) {
  padding: 16px;
  border-bottom: 1px solid #f0f2f5;
}

:deep(.el-descriptions-item__label) {
  background: #f8fafc;
  font-weight: 600;
  color: #1F2937;
  border-right: 1px solid #e4e7ed;
}

/* 空状态样式 */
:deep(.el-empty) {
  padding: 60px 0;
}

:deep(.el-empty__description) {
  color: #6B7280;
  font-size: 16px;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .filter-card :deep(.el-card__body) {
    padding: 20px;
  }

  .action-button-col {
    flex-direction: column;
    gap: 8px;
  }

  .search-button,
  .clear-button {
    width: 100%;
    min-width: auto;
    margin-bottom: 8px;
  }

  .card-header {
    padding: 16px;
  }

  .card-header h3 {
    font-size: 16px;
  }

  .card-body {
    padding: 16px;
  }

  .card-footer {
    padding: 12px 16px;
  }

  .meet-info p {
    margin: 8px 0;
    font-size: 13px;
  }

  .meet-info p i {
    margin-right: 8px;
    font-size: 14px;
  }

  .action-button {
    margin: 4px 0;
    padding: 8px 12px;
    font-size: 12px;
    width: 100%;
  }

  .card-footer {
    display: flex;
    flex-direction: column;
    gap: 8px;
  }
}
</style>