<template>
  <div class="my-results">
    <!-- 成绩统计卡片 -->
    <el-row :gutter="20" class="stats-cards">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon total">
              <el-icon><Trophy /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalEvents }}</div>
              <div class="stat-label">参赛项目</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon completed">
              <el-icon><Check /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.completedEvents }}</div>
              <div class="stat-label">完成项目</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon medal">
              <el-icon><Medal /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.medalCount }}</div>
              <div class="stat-label">获得奖牌</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon points">
              <el-icon><Star /></el-icon>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalPoints }}</div>
              <div class="stat-label">总积分</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 成绩列表 -->
    <div class="results-section">
      <div class="section-header">
        <h3>成绩记录</h3>
        <div class="filters">
          <el-select v-model="filters.sportsMeetId" placeholder="选择运动会" clearable style="width: 200px">
            <el-option
              v-for="meet in sportsMeets"
              :key="meet.id"
              :label="meet.name"
              :value="meet.id"
            />
          </el-select>
          <el-select v-model="filters.eventType" placeholder="选择项目类型" clearable style="width: 150px">
            <el-option
              v-for="type in eventTypes"
              :key="type.id"
              :label="type.name"
              :value="type.name"
            />
          </el-select>
          <el-button type="primary" @click="loadResults">查询</el-button>
          <el-button @click="resetFilters">重置</el-button>
        </div>
      </div>

      <div class="table-container">
        <el-table
          v-loading="loading"
          :data="results"
          style="width: 100%"
          border
          empty-text="暂无成绩记录"
        >
          <el-table-column prop="sportsMeetName" label="运动会" width="150" />
          <el-table-column prop="eventName" label="项目名称" width="150" />
          <el-table-column prop="eventType" label="项目类型" width="100" />
          <el-table-column prop="eventTime" label="比赛时间" width="180">
            <template #default="{ row }">
              {{ formatDateTime(row.eventTime) }}
            </template>
          </el-table-column>
          <el-table-column prop="score" label="成绩" width="80" />
          <el-table-column prop="rank" label="排名" width="80">
            <template #default="{ row }">
              <span :class="getRankClass(row.rank)">
                {{ row.rank ? `第${row.rank}名` : '无排名' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="medal" label="奖牌" width="120">
            <template #default="{ row }">
              <el-tag v-if="row.medal" :type="getMedalType(row.medal)">
                {{ row.medal }}
              </el-tag>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="points" label="积分" width="80" />
          <el-table-column label="操作" width="140" fixed="right">
            <template #default="{ row }">
              <div class="action-buttons">
                <el-button type="primary" size="small" @click="viewDetails(row)">
                  详情
                </el-button>
                <el-button type="success" size="small" @click="downloadCertificate(row)">
                  证书
                </el-button>
              </div>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <!-- 成绩详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="成绩详情" width="50%">
      <el-descriptions v-if="selectedResult" :column="2" border>
        <el-descriptions-item label="运动会">{{ selectedResult.sportsMeetName }}</el-descriptions-item>
        <el-descriptions-item label="项目名称">{{ selectedResult.eventName }}</el-descriptions-item>
        <el-descriptions-item label="项目类型">{{ selectedResult.eventType }}</el-descriptions-item>
        <el-descriptions-item label="比赛地点">{{ selectedResult.location }}</el-descriptions-item>
        <el-descriptions-item label="比赛时间">
          {{ formatDateTime(selectedResult.eventTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="成绩">{{ selectedResult.score }}</el-descriptions-item>
        <el-descriptions-item label="排名">
          <span :class="getRankClass(selectedResult.rank)">
            {{ selectedResult.rank ? `第${selectedResult.rank}名` : '无排名' }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="奖牌">
          <el-tag v-if="selectedResult.medal" :type="getMedalType(selectedResult.medal)">
            {{ selectedResult.medal }}
          </el-tag>
          <span v-else>无</span>
        </el-descriptions-item>
        <el-descriptions-item label="积分">{{ selectedResult.points }}</el-descriptions-item>
        <el-descriptions-item label="录入时间">
          {{ formatDateTime(selectedResult.recordTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="裁判员">{{ selectedResult.judgeName }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ selectedResult.remarks || '无' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <!-- 证书预览对话框 -->
    <el-dialog v-model="certificateDialogVisible" title="获奖证书" width="60%">
      <div class="certificate-preview">
        <div class="certificate-content">
          <h1 class="certificate-title">获奖证书</h1>
          <div class="certificate-body">
            <p class="certificate-text">
              <strong>{{ selectedResult?.athleteName }}</strong> 同学：
            </p>
            <p class="certificate-text">
              在 <strong>{{ selectedResult?.sportsMeetName }}</strong>
              <strong>{{ selectedResult?.eventName }}</strong> 项目中表现优异，
            </p>
            <p class="certificate-text">
              以 <strong>{{ selectedResult?.score }}</strong> 的成绩获得
              <strong>{{ selectedResult?.rank ? `第${selectedResult.rank}名` : '' }}</strong>
            </p>
            <p class="certificate-text" v-if="selectedResult?.medal">
              荣获 <strong>{{ selectedResult?.medal }}</strong>
            </p>
            <div class="certificate-signatures">
              <div class="signature-item">
                <p>裁判长签名</p>
                <div class="signature-line"></div>
              </div>
              <div class="signature-item">
                <p>颁奖日期</p>
                <div class="signature-line">
                  {{ formatDate(selectedResult?.recordTime) }}
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="certificateDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { Trophy, Check, Medal, Star } from '@element-plus/icons-vue'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'

const loading = ref(false)
const results = ref([])
const sportsMeets = ref([])
const eventTypes = ref([])
const detailDialogVisible = ref(false)
const certificateDialogVisible = ref(false)
const selectedResult = ref(null)
const userStore = useUserStore()

const stats = reactive({
  totalEvents: 0,
  completedEvents: 0,
  medalCount: 0,
  totalPoints: 0
})

const filters = reactive({
  sportsMeetId: null,
  eventType: null
})

const loadSportsMeets = async () => {
  try {
    const response = await request.get('/api/user/sports-meets')
    if (response.code === 200) {
      sportsMeets.value = response.data
    } else {
      ElMessage.error(response.message || '加载运动会列表失败')
    }
  } catch (error) {
    ElMessage.error('加载运动会列表失败')
  }
}

const loadEventTypes = async () => {
  try {
    const response = await request.get('/api/admin/event-types/active')
    if (response.code === 200) {
      eventTypes.value = response.data
    } else {
      ElMessage.error(response.message || '加载项目类型失败')
    }
  } catch (error) {
    ElMessage.error('加载项目类型失败')
  }
}

const loadResults = async () => {
  loading.value = true
  try {
    if (!userStore.user?.id) {
      ElMessage.error('用户未登录')
      return
    }

    const response = await request.get('/api/user/results', {
      params: { userId: userStore.user.id }
    })

    if (response.code === 200) {
      // 将后端返回的数据转换为前端需要的格式
      const formattedResults = response.data.map(result => ({
        id: result.id,
        sportsMeetId: result.registration?.event?.sportsMeet?.id,
        sportsMeetName: result.registration?.event?.sportsMeet?.name,
        eventId: result.registration?.event?.id,
        eventName: result.registration?.event?.name,
        eventType: result.registration?.event?.type,
        location: result.registration?.event?.location,
        eventTime: result.registration?.event?.eventTime,
        score: result.performance || result.score,
        rank: result.rank,
        medal: getMedalByRank(result.rank),
        points: calculatePoints(result.rank),
        recordTime: result.createdAt,
        judgeName: result.judge?.name,
        remarks: result.performance,
        athleteName: result.registration?.user?.name
      }))

      // 应用过滤器
      let filteredData = formattedResults
      if (filters.sportsMeetId) {
        filteredData = filteredData.filter(result => result.sportsMeetId === filters.sportsMeetId)
      }
      if (filters.eventType) {
        filteredData = filteredData.filter(result => result.eventType === filters.eventType)
      }

      results.value = filteredData
      updateStats(filteredData)
    } else {
      ElMessage.error(response.message || '加载成绩记录失败')
    }
  } catch (error) {
    ElMessage.error('加载成绩记录失败')
  } finally {
    loading.value = false
  }
}

const updateStats = (data) => {
  stats.totalEvents = data.length
  stats.completedEvents = data.filter(r => r.rank).length
  stats.medalCount = data.filter(r => r.medal).length
  stats.totalPoints = data.reduce((sum, r) => sum + (r.points || 0), 0)
}

const viewDetails = (result) => {
  selectedResult.value = result
  detailDialogVisible.value = true
}

const downloadCertificate = (result) => {
  selectedResult.value = result
  certificateDialogVisible.value = true
}


const getMedalByRank = (rank) => {
  if (rank === 1) return '金牌'
  if (rank === 2) return '银牌'
  if (rank === 3) return '铜牌'
  return null
}

const calculatePoints = (rank) => {
  if (rank === 1) return 10
  if (rank === 2) return 8
  if (rank === 3) return 5
  if (rank && rank > 3) return 2
  return 0
}

const resetFilters = () => {
  filters.sportsMeetId = null
  filters.eventType = null
  loadResults()
}

const getRankClass = (rank) => {
  if (rank === 1) return 'rank-first'
  if (rank === 2) return 'rank-second'
  if (rank === 3) return 'rank-third'
  return ''
}

const getMedalType = (medal) => {
  const types = {
    '金牌': 'warning',
    '银牌': 'success',
    '铜牌': 'info'
  }
  return types[medal] || 'info'
}

const formatDateTime = (dateTimeString) => {
  if (!dateTimeString) return ''
  return new Date(dateTimeString).toLocaleString('zh-CN')
}

const formatDate = (dateTimeString) => {
  if (!dateTimeString) return ''
  return new Date(dateTimeString).toLocaleDateString('zh-CN')
}

onMounted(() => {
  userStore.initUser()
  loadSportsMeets()
  loadEventTypes()
  loadResults()
})
</script>

<style scoped>
.my-results {
  padding: 0;
  background: linear-gradient(135deg, #F8FAFC 0%, #E2E8F0 50%, #CBD5E1 100%);
  min-height: 100vh;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 32px;
  padding: 32px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
}

.header h2 {
  margin: 0;
  color: #1F2937;
  font-size: 24px;
  font-weight: 600;
}

.stats-cards {
  margin: 32px 32px 32px 32px;
  padding: 0;
}

.stat-card {
  height: 120px;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  overflow: hidden;
  border: none;
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}

.stat-content {
  display: flex;
  align-items: center;
  height: 100%;
  padding: 20px;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
  font-size: 24px;
  color: white;
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.3);
}

.stat-icon.total {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
}

.stat-icon.completed {
  background: linear-gradient(135deg, #10B981 0%, #059669 100%);
}

.stat-icon.medal {
  background: linear-gradient(135deg, #F59E0B 0%, #D97706 100%);
}

.stat-icon.points {
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #1F2937;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #6B7280;
  font-weight: 500;
}

.results-section {
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  overflow: hidden;
  border: none;
  margin: 0;
  width: 100%;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin: 0;
  padding: 24px 32px;
  background: transparent;
  border-bottom: 1px solid #E5E7EB;
}

.section-header h3 {
  margin: 0;
  color: #1F2937;
  font-size: 18px;
  font-weight: 600;
  text-shadow: none;
  border-bottom: none;
  padding-bottom: 0;
}

.filters {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
}

.filters .el-select {
  border-radius: 12px;
}

.filters .el-select :deep(.el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
  background: white;
}

.filters .el-select :deep(.el-input__wrapper:hover) {
  border-color: #64748B;
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.15);
}

.filters .el-button {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  border: none;
  border-radius: 12px;
  padding: 12px 20px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.25);
}

.filters .el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(100, 116, 139, 0.35);
}

.filters .el-button:not(.el-button--primary) {
  background: white;
  border: 1px solid #e4e7ed;
  color: #606266;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.filters .el-button:not(.el-button--primary):hover {
  border-color: #64748B;
  color: #64748B;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.15);
}

/* 表格容器样式 */
.table-container {
  background: white;
  padding: 0;
  overflow-x: auto;
}

/* 表格样式 */
.table-container .el-table {
  border-radius: 0;
  border: none;
  margin: 0;
  min-width: 800px;
}

.table-container .el-table :deep(.el-table__header) {
  background: #F8FAFC;
}

.table-container .el-table :deep(.el-table__header th) {
  background: #F8FAFC;
  color: #1F2937;
  font-weight: 600;
  border-bottom: 1px solid #E5E7EB;
  padding: 16px;
}

.table-container .el-table :deep(.el-table__body td) {
  padding: 16px;
  border-bottom: 1px solid #F0F2F5;
  color: #4B5563;
}

.table-container .el-table :deep(.el-table__body tr:hover) {
  background: #F9FAFB;
}

/* 操作按钮容器样式 */
.action-buttons {
  display: flex;
  flex-direction: row;
  gap: 6px;
  align-items: center;
  width: 100%;
  padding: 0 4px;
  justify-content: center;
  flex-wrap: wrap;
}

/* 表格按钮样式 */
.action-buttons .el-button--primary {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  border: none;
  border-radius: 6px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(100, 116, 139, 0.25);
  min-width: 50px;
  font-size: 12px;
  padding: 5px 8px;
}

.action-buttons .el-button--primary:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.35);
}

.action-buttons .el-button--success {
  background: linear-gradient(135deg, #10B981 0%, #059669 100%);
  border: none;
  border-radius: 6px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(16, 185, 129, 0.25);
  min-width: 50px;
  font-size: 12px;
  padding: 5px 8px;
}

.action-buttons .el-button--success:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(16, 185, 129, 0.35);
}

/* 标签样式 */
:deep(.el-tag) {
  border-radius: 8px;
  font-weight: 500;
  padding: 4px 12px;
  border: none;
}

:deep(.el-tag--success) {
  background: linear-gradient(135deg, #10B981 0%, #059669 100%);
  color: white;
}

:deep(.el-tag--warning) {
  background: linear-gradient(135deg, #F59E0B 0%, #D97706 100%);
  color: white;
}

:deep(.el-tag--info) {
  background: linear-gradient(135deg, #6B7280 0%, #4B5563 100%);
  color: white;
}

.rank-first {
  color: #F59E0B;
  font-weight: bold;
  text-shadow: 0 1px 2px rgba(245, 158, 11, 0.3);
}

.rank-second {
  color: #6B7280;
  font-weight: bold;
  text-shadow: 0 1px 2px rgba(107, 114, 128, 0.3);
}

.rank-third {
  color: #DC2626;
  font-weight: bold;
  text-shadow: 0 1px 2px rgba(220, 38, 38, 0.3);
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

:deep(.el-descriptions__label) {
  color: #1F2937;
  font-weight: 600;
}

:deep(.el-descriptions__content) {
  color: #4B5563;
}

.certificate-preview {
  text-align: center;
  padding: 20px;
}

.certificate-content {
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
  border: 3px solid #64748B;
  border-radius: 16px;
  padding: 40px;
  max-width: 600px;
  margin: 0 auto;
  box-shadow: 0 8px 30px rgba(100, 116, 139, 0.2);
}

.certificate-title {
  font-size: 36px;
  color: #1F2937;
  margin-bottom: 30px;
  font-weight: bold;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.certificate-body {
  text-align: left;
  max-width: 500px;
  margin: 0 auto;
}

.certificate-text {
  font-size: 18px;
  line-height: 1.8;
  margin: 15px 0;
  color: #374151;
}

.certificate-signatures {
  display: flex;
  justify-content: space-around;
  margin-top: 40px;
}

.signature-item {
  text-align: center;
}

.signature-item p {
  margin: 0 0 10px 0;
  font-size: 16px;
  color: #4B5563;
  font-weight: 500;
}

.signature-line {
  border-bottom: 2px solid #64748B;
  height: 30px;
  width: 150px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  color: #6B7280;
  font-weight: 500;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .my-results {
    padding: 16px;
  }

  .header {
    flex-direction: column;
    gap: 16px;
    padding: 24px;
    margin-bottom: 24px;
  }

  .header h2 {
    font-size: 20px;
  }

  .stats-cards {
    padding: 0 16px;
    margin-bottom: 24px;
  }

  .results-section {
    margin: 0;
  }

  .section-header {
    flex-direction: column;
    gap: 16px;
    align-items: stretch;
    padding: 20px 24px;
  }

  .section-header h3 {
    font-size: 16px;
  }

  .filters {
    flex-direction: column;
    align-items: stretch;
    gap: 8px;
  }

  .filters .el-select {
    width: 100%;
  }

  .filters .el-select :deep(.el-input__wrapper) {
    width: 100%;
  }

  .filters .el-button {
    width: 100%;
  }

  .stat-content {
    padding: 16px;
  }

  .stat-icon {
    width: 50px;
    height: 50px;
    font-size: 20px;
    margin-right: 16px;
  }

  .stat-value {
    font-size: 24px;
  }

  .table-container {
    overflow-x: auto;
    -webkit-overflow-scrolling: touch;
  }

  .action-buttons {
    flex-direction: column;
    gap: 4px;
  }

  .action-buttons .el-button {
    width: 100%;
    margin-bottom: 4px;
  }

  .certificate-content {
    padding: 24px;
    margin: 16px;
  }

  .certificate-title {
    font-size: 28px;
  }

  .certificate-text {
    font-size: 16px;
  }

  .certificate-signatures {
    flex-direction: column;
    gap: 20px;
    margin-top: 30px;
  }
}
</style>