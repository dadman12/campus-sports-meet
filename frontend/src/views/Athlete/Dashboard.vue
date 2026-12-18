<template>
  <div class="athlete-dashboard">
    <!-- 个人信息卡片 -->
    <div class="profile-section">
      <el-card class="profile-card">
        <div class="profile-content">
          <div class="avatar-section">
            <el-avatar :size="80" :src="userStore.user?.avatar">
              {{ userStore.user?.name?.charAt(0) }}
            </el-avatar>
            <div class="user-info">
              <h2>{{ userStore.user?.name }}</h2>
              <p>学号：{{ userStore.user?.student }}</p>
              <p>学院：{{ userStore.user?.college }}</p>
            </div>
          </div>
          <div class="stats-section">
            <div class="stat-item">
              <div class="stat-number">{{ athleteStats.totalRegistrations }}</div>
              <div class="stat-label">报名项目</div>
            </div>
            <div class="stat-item">
              <div class="stat-number">{{ athleteStats.completedEvents }}</div>
              <div class="stat-label">已完成</div>
            </div>
            <div class="stat-item">
              <div class="stat-number">{{ athleteStats.bestRank }}</div>
              <div class="stat-label">最佳名次</div>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-content">
      <el-row :gutter="24">
        <!-- 我的报名 -->
        <el-col :span="24" :lg="16">
          <el-card class="registrations-card">
            <template #header>
              <div class="card-header">
                <span>我的报名</span>
                <el-button type="primary" @click="browseEvents">
                  <el-icon><Plus /></el-icon>
                  报名新项目
                </el-button>
              </div>
            </template>
            <div class="registrations-list">
              <div
                v-for="registration in myRegistrations"
                :key="registration.id"
                class="registration-item"
              >
                <div class="registration-info">
                  <div class="event-name">{{ registration.eventName }}</div>
                  <div class="event-details">
                    <el-tag :type="getStatusType(registration.status)">
                      {{ getStatusText(registration.status) }}
                    </el-tag>
                    <span class="event-meet">{{ registration.meetName }}</span>
                    <span class="event-time">{{ registration.eventTime }}</span>
                  </div>
                </div>
                <div class="registration-actions">
                  <el-button
                    v-if="registration.status === 'approved'"
                    size="small"
                    type="success"
                    @click="viewResult(registration)"
                  >
                    查看成绩
                  </el-button>
                  <el-button
                    v-if="registration.status === 'pending'"
                    size="small"
                    type="warning"
                    @click="cancelRegistration(registration)"
                  >
                    取消报名
                  </el-button>
                  <el-button
                    v-if="registration.status === 'rejected'"
                    size="small"
                    type="info"
                    @click="viewReason(registration)"
                  >
                    查看原因
                  </el-button>
                </div>
              </div>
              <div v-if="myRegistrations.length === 0" class="no-data">
                <el-empty description="您还没有报名任何项目">
                  <el-button type="primary" @click="browseEvents">
                    立即报名
                  </el-button>
                </el-empty>
              </div>
            </div>
          </el-card>
        </el-col>

        <!-- 可报名项目 -->
        <el-col :span="24" :lg="8">
          <el-card class="available-events-card">
            <template #header>
              <div class="card-header">
                <span>可报名项目</span>
                <el-button link @click="viewAllEvents">
                  查看全部
                </el-button>
              </div>
            </template>
            <div class="events-list">
              <div
                v-for="event in availableEvents"
                :key="event.id"
                class="event-item"
              >
                <div class="event-content">
                  <div class="event-name">{{ event.name }}</div>
                  <div class="event-info">
                    <el-tag size="small" :type="getEventTypeTag(event.type)">
                      {{ event.type }}
                    </el-tag>
                    <span class="deadline">截止：{{ event.registrationDeadline }}</span>
                  </div>
                </div>
                <el-button
                  size="small"
                  type="primary"
                  :disabled="event.registrationFull"
                  @click="registerEvent(event)"
                >
                  {{ event.registrationFull ? '已满员' : '报名' }}
                </el-button>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 我的成绩 -->
    <div class="my-results">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>我的成绩</span>
            <el-button link @click="viewAllResults">
              查看全部
            </el-button>
          </div>
        </template>
        <el-table :data="myResults" style="width: 100%">
          <el-table-column prop="eventName" label="项目名称" />
          <el-table-column prop="meetName" label="运动会" />
          <el-table-column prop="result" label="成绩" />
          <el-table-column prop="rank" label="名次">
            <template #default="{ row }">
              <el-tag v-if="row.rank <= 3" :type="getRankTagType(row.rank)">
                {{ getRankText(row.rank) }}
              </el-tag>
              <span v-else>第{{ row.rank }}名</span>
            </template>
          </el-table-column>
          <el-table-column prop="recordTime" label="记录时间" />
        </el-table>
        <div v-if="myResults.length === 0" class="no-data">
          <el-empty description="暂无成绩记录" />
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { Plus } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

// 运动员统计信息
const athleteStats = ref({
  totalRegistrations: 3,
  completedEvents: 2,
  bestRank: 2
})

// 我的报名
const myRegistrations = ref([
  {
    id: 1,
    eventName: '男子100米短跑',
    meetName: '2024春季运动会',
    status: 'approved',
    eventTime: '2024-03-15 09:00'
  },
  {
    id: 2,
    eventName: '男子跳远',
    meetName: '2024春季运动会',
    status: 'pending',
    eventTime: '2024-03-15 14:00'
  },
  {
    id: 3,
    eventName: '男子4x100米接力',
    meetName: '2024春季运动会',
    status: 'approved',
    eventTime: '2024-03-16 10:00'
  }
])

// 可报名项目
const availableEvents = ref([
  {
    id: 4,
    name: '男子跳高',
    type: '田径',
    registrationDeadline: '2024-03-10',
    registrationFull: false
  },
  {
    id: 5,
    name: '男子铅球',
    type: '田径',
    registrationDeadline: '2024-03-12',
    registrationFull: true
  },
  {
    id: 6,
    name: '男子1500米',
    type: '田径',
    registrationDeadline: '2024-03-08',
    registrationFull: false
  }
])

// 我的成绩
const myResults = ref([
  {
    id: 1,
    eventName: '男子100米短跑',
    meetName: '2023秋季运动会',
    result: '11.32秒',
    rank: 2,
    recordTime: '2023-10-15'
  },
  {
    id: 2,
    eventName: '男子跳远',
    meetName: '2023秋季运动会',
    result: '6.45米',
    rank: 1,
    recordTime: '2023-10-16'
  }
])

// 获取状态类型
const getStatusType = (status: string) => {
  const typeMap: Record<string, string> = {
    'pending': 'warning',
    'approved': 'success',
    'rejected': 'danger'
  }
  return typeMap[status] || 'info'
}

// 获取状态文本
const getStatusText = (status: string) => {
  const textMap: Record<string, string> = {
    'pending': '待审核',
    'approved': '已通过',
    'rejected': '已拒绝'
  }
  return textMap[status] || '未知'
}

// 获取项目类型标签
const getEventTypeTag = (type: string) => {
  const typeMap: Record<string, string> = {
    '田径': 'success',
    '游泳': 'primary',
    '球类': 'warning',
    '体操': 'info'
  }
  return typeMap[type] || 'info'
}

// 获取名次标签类型
const getRankTagType = (rank: number) => {
  if (rank === 1) return 'success'
  if (rank === 2) return 'warning'
  if (rank === 3) return 'info'
  return ''
}

// 获取名次文本
const getRankText = (rank: number) => {
  const rankMap: Record<number, string> = {
    1: '🥇 冠军',
    2: '🥈 亚军',
    3: '🥉 季军'
  }
  return rankMap[rank] || `第${rank}名`
}

// 浏览项目
const browseEvents = () => {
  router.push('/athlete/sports-meets')
}

// 查看全部项目
const viewAllEvents = () => {
  router.push('/athlete/sports-meets')
}

// 查看全部成绩
const viewAllResults = () => {
  router.push('/athlete/results')
}

// 报名项目
const registerEvent = (event: any) => {
  ElMessage.success(`成功报名 ${event.name}`)
  // 从可报名列表中移除
  const index = availableEvents.value.findIndex(e => e.id === event.id)
  if (index > -1) {
    availableEvents.value.splice(index, 1)
  }
  // 添加到我的报名列表
  myRegistrations.value.push({
    id: Date.now(),
    eventName: event.name,
    meetName: '2024春季运动会',
    status: 'pending',
    eventTime: '待定'
  })
  athleteStats.value.totalRegistrations++
}

// 查看成绩
const viewResult = (registration: any) => {
  router.push(`/athlete/results?eventId=${registration.id}`)
}

// 取消报名
const cancelRegistration = (registration: any) => {
  ElMessage.warning(`已取消 ${registration.eventName} 的报名`)
  // 从我的报名列表中移除
  const index = myRegistrations.value.findIndex(r => r.id === registration.id)
  if (index > -1) {
    myRegistrations.value.splice(index, 1)
    athleteStats.value.totalRegistrations--
  }
}

// 查看拒绝原因
const viewReason = (registration: any) => {
  ElMessage.info('报名被拒绝原因：材料不齐全')
}

onMounted(() => {
  // 加载运动员数据
  // loadAthleteData()
})
</script>

<style scoped>
.athlete-dashboard {
  padding: 32px;
  background: linear-gradient(135deg, #F8FAFC 0%, #E2E8F0 50%, #CBD5E1 100%);
  min-height: 100vh;
}

/* 个人信息卡片样式 */
.profile-section {
  margin-bottom: 32px;
}

.profile-card {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  color: white;
  border: none;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  overflow: hidden;
}

.profile-card :deep(.el-card__body) {
  padding: 32px;
}

.profile-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 24px;
}

.avatar-section .el-avatar {
  border: 4px solid rgba(255, 255, 255, 0.2);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.user-info h2 {
  margin: 0 0 12px 0;
  font-size: 28px;
  font-weight: 600;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

.user-info p {
  margin: 6px 0;
  opacity: 0.9;
  font-size: 15px;
  font-weight: 500;
}

.stats-section {
  display: flex;
  gap: 48px;
}

.stat-item {
  text-align: center;
  padding: 20px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  transition: all 0.3s ease;
}

.stat-item:hover {
  background: rgba(255, 255, 255, 0.15);
  transform: translateY(-2px);
}

.stat-number {
  font-size: 36px;
  font-weight: bold;
  margin-bottom: 8px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

.stat-label {
  font-size: 14px;
  opacity: 0.9;
  font-weight: 500;
}

/* 主要内容区域样式 */
.main-content {
  margin-bottom: 32px;
}

.my-results {
  margin-bottom: 32px;
}

.registrations-card,
.available-events-card {
  background: white;
  border: none;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  overflow: hidden;
  margin-bottom: 24px;
}

.registrations-card :deep(.el-card__header),
.available-events-card :deep(.el-card__header) {
  background: white;
  color: #1F2937;
  padding: 24px 32px;
  border-bottom: 1px solid #E5E7EB;
}

.registrations-card :deep(.el-card__body),
.available-events-card :deep(.el-card__body) {
  padding: 32px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-header span {
  color: #1F2937;
  font-size: 18px;
  font-weight: 600;
}

.card-header .el-button {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  border: none;
  color: white;
  border-radius: 12px;
  padding: 8px 16px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.25);
}

.card-header .el-button:hover {
  background: linear-gradient(135deg, #475569 0%, #334155 100%);
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(100, 116, 139, 0.35);
}

.card-header .el-button--text {
  background: transparent;
  border: 1px solid #E5E7EB;
  color: #64748B;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.card-header .el-button--text:hover {
  background: #F8FAFC;
  border-color: #64748B;
  color: #64748B;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.15);
}

/* 报名列表样式 */
.registrations-list {
  max-height: 500px;
  overflow-y: auto;
}

.registration-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px;
  background: #F9FAFB;
  border: 1px solid #E5E7EB;
  border-radius: 12px;
  margin-bottom: 16px;
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
}

.registration-item:hover {
  background: #F3F4F6;
  border-color: #D1D5DB;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transform: translateY(-2px);
}

.registration-info {
  flex: 1;
}

.event-name {
  font-size: 16px;
  font-weight: 600;
  color: #1F2937;
  margin-bottom: 8px;
}

.event-details {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 13px;
  color: #6B7280;
  flex-wrap: wrap;
}

.registration-actions {
  display: flex;
  gap: 8px;
}

/* 可报名项目样式 */
.events-list {
  max-height: 500px;
  overflow-y: auto;
}

.event-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  background: #F9FAFB;
  border: 1px solid #E5E7EB;
  border-radius: 12px;
  margin-bottom: 12px;
  transition: all 0.3s ease;
}

.event-item:hover {
  background: #F3F4F6;
  border-color: #D1D5DB;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transform: translateY(-2px);
}

.event-content {
  flex: 1;
  margin-right: 16px;
}

.event-name {
  font-size: 14px;
  font-weight: 600;
  color: #1F2937;
  margin-bottom: 6px;
}

.event-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #6B7280;
  flex-wrap: wrap;
}

.deadline {
  color: #EF4444;
  font-weight: 500;
}

/* 成绩表格样式 */
.my-results .el-card {
  background: white;
  border: none;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  overflow: hidden;
}

.my-results :deep(.el-card__header) {
  background: white;
  color: #1F2937;
  padding: 24px 32px;
  border-bottom: 1px solid #E5E7EB;
}

.my-results :deep(.el-card__body) {
  padding: 32px;
}

.my-results .el-table {
  border-radius: 12px;
  overflow: hidden;
}

.my-results :deep(.el-table__header) {
  background: #F8FAFC;
}

.my-results :deep(.el-table__header th) {
  background: #F8FAFC;
  color: #1F2937;
  font-weight: 600;
  border-bottom: 1px solid #E5E7EB;
}

.my-results :deep(.el-table__body td) {
  padding: 16px;
  border-bottom: 1px solid #F0F2F5;
  color: #4B5563;
}

.my-results :deep(.el-table__body tr:hover) {
  background: #F9FAFB;
}

.no-data {
  text-align: center;
  padding: 60px 0;
}

/* 按钮样式 */
.registration-actions .el-button,
.event-item .el-button {
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
  border: none;
  padding: 8px 16px;
  font-size: 13px;
}

.registration-actions .el-button--primary,
.event-item .el-button--primary {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  box-shadow: 0 2px 8px rgba(100, 116, 139, 0.25);
}

.registration-actions .el-button--primary:hover,
.event-item .el-button--primary:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.35);
}

.registration-actions .el-button--success {
  background: linear-gradient(135deg, #10B981 0%, #059669 100%);
  box-shadow: 0 2px 8px rgba(16, 185, 129, 0.25);
}

.registration-actions .el-button--success:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(16, 185, 129, 0.35);
}

.registration-actions .el-button--warning {
  background: linear-gradient(135deg, #F59E0B 0%, #D97706 100%);
  box-shadow: 0 2px 8px rgba(245, 158, 11, 0.25);
}

.registration-actions .el-button--warning:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(245, 158, 11, 0.35);
}

.registration-actions .el-button--info {
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.25);
}

.registration-actions .el-button--info:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(59, 130, 246, 0.35);
}

.registration-actions .el-button:disabled {
  background: #9CA3AF;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

/* 标签样式 */
:deep(.el-tag) {
  border-radius: 8px;
  font-weight: 500;
  padding: 4px 12px;
  border: none;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

:deep(.el-tag--success) {
  background: linear-gradient(135deg, #10B981 0%, #059669 100%);
  color: white;
}

:deep(.el-tag--warning) {
  background: linear-gradient(135deg, #F59E0B 0%, #D97706 100%);
  color: white;
}

:deep(.el-tag--danger) {
  background: linear-gradient(135deg, #EF4444 0%, #DC2626 100%);
  color: white;
}

:deep(.el-tag--info) {
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  color: white;
}

:deep(.el-tag--primary) {
  background: linear-gradient(135deg, #6366F1 0%, #4F46E5 100%);
  color: white;
}

/* 滚动条样式 */
.registrations-list::-webkit-scrollbar,
.events-list::-webkit-scrollbar {
  width: 6px;
}

.registrations-list::-webkit-scrollbar-track,
.events-list::-webkit-scrollbar-track {
  background: #F1F5F9;
  border-radius: 3px;
}

.registrations-list::-webkit-scrollbar-thumb,
.events-list::-webkit-scrollbar-thumb {
  background: #CBD5E1;
  border-radius: 3px;
}

.registrations-list::-webkit-scrollbar-thumb:hover,
.events-list::-webkit-scrollbar-thumb:hover {
  background: #94A3B8;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .main-content .el-col {
    margin-bottom: 24px;
  }
}

@media (max-width: 768px) {
  .main-content .el-col {
    margin-bottom: 24px;
  }
}

@media (max-width: 768px) {
  .athlete-dashboard {
    padding: 16px;
  }

  .profile-content {
    flex-direction: column;
    text-align: center;
    gap: 24px;
  }

  .avatar-section {
    flex-direction: column;
    gap: 16px;
  }

  .user-info h2 {
    font-size: 24px;
  }

  .stats-section {
    margin-top: 24px;
    justify-content: space-around;
    gap: 12px;
    flex-wrap: wrap;
  }

  .stat-item {
    padding: 12px;
    min-width: 80px;
  }

  .stat-number {
    font-size: 24px;
  }

  .stat-label {
    font-size: 12px;
  }

  .registration-item {
    flex-direction: column;
    align-items: flex-start;
    padding: 16px;
  }

  .registration-actions {
    margin-top: 12px;
    width: 100%;
    display: flex;
    justify-content: center;
    gap: 8px;
  }

  .registration-actions .el-button {
    flex: 1;
    text-align: center;
  }

  .event-item {
    flex-direction: column;
    align-items: flex-start;
    padding: 12px;
  }

  .event-item .el-button {
    margin-top: 8px;
    width: 100%;
  }

  .registrations-card :deep(.el-card__body),
  .available-events-card :deep(.el-card__body),
  .my-results :deep(.el-card__body) {
    padding: 16px;
  }

  .registrations-card :deep(.el-card__header),
  .available-events-card :deep(.el-card__header),
  .my-results :deep(.el-card__header) {
    padding: 16px 20px;
  }

  .card-header {
    flex-direction: column;
    gap: 12px;
    text-align: center;
  }

  .card-header .el-button {
    width: 100%;
  }

  /* 表格移动端适配 */
  .my-results .el-table {
    overflow-x: auto;
  }

  .my-results .el-table :deep(.el-table__body td) {
    padding: 12px 8px;
    font-size: 13px;
  }

  .my-results .el-table :deep(.el-table__header th) {
    padding: 12px 8px;
    font-size: 13px;
  }
}
</style>

<style>
/* 确保全局样式正确应用 */
.athlete-dashboard .el-empty {
  background: transparent;
}

.athlete-dashboard .el-empty__description {
  color: #6B7280;
  font-size: 16px;
}

.athlete-dashboard .el-empty__image {
  opacity: 0.6;
}
</style>