<template>
  <div class="judge-dashboard">
    <!-- 欢迎区域 -->
    <div class="welcome-section">
      <el-card class="welcome-card">
        <div class="welcome-content">
          <div class="welcome-text">
            <h2>欢迎回来，{{ userStore.user?.name }}</h2>
            <p>今天是 {{ currentDate }}，您有 {{ pendingTasks }} 项待处理任务</p>
          </div>
          <div class="welcome-stats">
            <div class="stat-item">
              <div class="stat-number">{{ totalEvents }}</div>
              <div class="stat-label">负责项目</div>
            </div>
            <div class="stat-item">
              <div class="stat-number">{{ pendingReviews }}</div>
              <div class="stat-label">待审核报名</div>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 主要内容区域 -->
    <div class="main-content">
      <el-row :gutter="24">
        <!-- 左侧负责项目 -->
        <el-col :span="16" :lg="16" :md="24">
          <el-card class="events-card">
            <template #header>
              <div class="card-header">
                <span>我的负责项目</span>
                <div class="header-actions">
                  <span class="project-count">显示 {{ myEvents.length }} / {{ totalEvents }} 项</span>
                  <el-button class="text-button" @click="refreshEvents">
                    <el-icon><Refresh /></el-icon>
                  </el-button>
                </div>
              </div>
            </template>
            <div class="events-list">
              <div
                v-for="event in myEvents"
                :key="event.id"
                class="event-item"
              >
                <div class="event-info">
                  <div class="event-name">{{ event.name }}</div>
                  <div class="event-details">
                    <el-tag size="small" :type="getEventTypeTag(event.type)">
                      {{ event.type }}
                    </el-tag>
                    <span class="event-time">{{ event.startTime }}</span>
                    <span class="event-location">{{ event.location }}</span>
                  </div>
                </div>
                <div class="event-stats">
                  <div class="stat">
                    <span class="stat-value">{{ event.registeredCount }}</span>
                    <span class="stat-label">已报名</span>
                  </div>
                  <div class="stat">
                    <span class="stat-value">{{ event.approvedCount }}</span>
                    <span class="stat-label">已通过</span>
                  </div>
                </div>
                <div class="event-actions">
                  <el-button size="small" type="primary" @click="viewRegistrations(event)">
                    查看报名
                  </el-button>
                  <el-button size="small" type="success" @click="enterResults(event)">
                    录入成绩
                  </el-button>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>

        <!-- 右侧待审核报名 -->
        <el-col :span="8" :lg="8" :md="24">
          <el-card class="reviews-card">
            <template #header>
              <div class="card-header">
                <span>待审核报名</span>
                <el-badge :value="pendingReviews" :hidden="pendingReviews === 0" />
              </div>
            </template>
            <div class="reviews-list">
              <div
                v-for="registration in pendingRegistrations"
                :key="registration.id"
                class="review-item"
              >
                <div class="review-content">
                  <div class="review-title">{{ registration.eventName }}</div>
                  <div class="review-athlete">{{ registration.athleteName }}</div>
                  <div class="review-time">{{ registration.submitTime }}</div>
                </div>
                <div class="review-actions">
                  <el-button size="small" type="success" @click="approveRegistration(registration)">
                    通过
                  </el-button>
                  <el-button size="small" type="danger" @click="rejectRegistration(registration)">
                    拒绝
                  </el-button>
                </div>
              </div>
              <div v-if="pendingRegistrations.length === 0" class="no-data">
                <el-empty description="暂无待审核报名" />
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { Refresh } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import request from '@/utils/request'

const router = useRouter()
const userStore = useUserStore()

// 定义接口类型
interface Event {
  id: number
  name: string
  type: string
  startTime: string
  location: string
  registeredCount?: number
  approvedCount?: number
}

interface Registration {
  id: number
  eventId: number
  userId: number
  eventName?: string
  athleteName?: string
  submitTime?: string
  status: string
}

// 当前日期
const currentDate = computed(() => {
  return new Date().toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  })
})

// 统计数据
const pendingTasks = ref(0)
const pendingReviews = ref(0)

// 负责的项目
const myEvents = ref<Event[]>([])
const totalEvents = ref(0)

// 待审核报名
const pendingRegistrations = ref<Registration[]>([])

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

// 加载裁判员负责的项目
const loadJudgeEvents = async () => {
  try {
    const response = await request.get('/api/user/judge/events', {
      params: {
        judgeId: userStore.user?.id
      }
    })

    if (response.code === 200) {
      const events = response.data
      // 为每个项目统计报名数量
      const eventsWithStats = await Promise.all(events.map(async (event: Event) => {
        try {
          const regResponse = await request.get('/api/user/judge/registrations', {
            params: { eventId: event.id }
          })

          if (regResponse.code === 200) {
            const registrations = regResponse.data
            event.registeredCount = registrations.length
            event.approvedCount = registrations.filter((reg: Registration) => reg.status === 'APPROVED').length
          }
        } catch (error) {
          console.error('获取项目统计数据失败:', error)
          event.registeredCount = 0
          event.approvedCount = 0
        }
        return event
      }))

      // 记录总数
      totalEvents.value = eventsWithStats.length
      // 只显示前5个项目
      myEvents.value = eventsWithStats.slice(0, 5)
    }
  } catch (error) {
    console.error('加载项目列表失败:', error)
    ElMessage.error('加载项目列表失败')
  }
}

// 加载待审核报名
const loadPendingRegistrations = async () => {
  try {
    const response = await request.get('/api/user/judge/registrations', {
      params: {
        status: 'PENDING'
      }
    })

    if (response.code === 200) {
      const registrations = response.data

      // 为每个报名添加赛事名称和运动员名称
      const enrichedRegistrations = await Promise.all(registrations.map(async (reg: any) => {
        try {
          // 使用API返回的事件信息
          if (reg.event && reg.event.name) {
            reg.eventName = reg.event.name
          }

          // 使用API返回的用户信息
          if (reg.user && reg.user.name) {
            reg.athleteName = reg.user.name
          } else {
            reg.athleteName = `运动员${reg.userId}`
          }

          // 格式化提交时间
          reg.submitTime = formatSubmitTime(reg.createdAt)
        } catch (error) {
          console.error('获取报名详情失败:', error)
        }
        return reg
      }))

      pendingRegistrations.value = enrichedRegistrations
      pendingReviews.value = enrichedRegistrations.length
    }
  } catch (error) {
    console.error('加载待审核报名失败:', error)
    ElMessage.error('加载待审核报名失败')
  }
}

// 格式化提交时间
const formatSubmitTime = (createdAt: string) => {
  if (!createdAt) return '未知时间'

  const now = new Date()
  const created = new Date(createdAt)
  const diff = now.getTime() - created.getTime()

  const hours = Math.floor(diff / (1000 * 60 * 60))
  const days = Math.floor(hours / 24)

  if (days > 0) {
    return `${days}天前`
  } else if (hours > 0) {
    return `${hours}小时前`
  } else {
    return '刚刚'
  }
}

// 刷新项目列表
const refreshEvents = async () => {
  ElMessage.info('正在刷新数据...')
  await Promise.all([
    loadJudgeEvents(),
    loadPendingRegistrations()
  ])
  ElMessage.success('数据已刷新')
}

// 查看报名详情
const viewRegistrations = (event: any) => {
  router.push(`/judge/registrations?eventId=${event.id}`)
}

// 录入成绩
const enterResults = (event: any) => {
  router.push(`/judge/results?eventId=${event.id}`)
}

// 审核通过
const approveRegistration = async (registration: Registration) => {
  try {
    const response = await request.put(`/api/user/judge/registrations/${registration.id}/approve`)

    if (response.code === 200) {
      ElMessage.success(`已通过 ${registration.athleteName} 的报名申请`)
      // 从待审核列表中移除
      const index = pendingRegistrations.value.findIndex(r => r.id === registration.id)
      if (index > -1) {
        pendingRegistrations.value.splice(index, 1)
        pendingReviews.value--
      }
    } else {
      ElMessage.error(response.message || '审核失败')
    }
  } catch (error) {
    console.error('审核失败:', error)
    ElMessage.error('审核失败')
  }
}

// 审核拒绝
const rejectRegistration = async (registration: Registration) => {
  try {
    const response = await request.put(`/api/user/judge/registrations/${registration.id}/reject`)

    if (response.code === 200) {
      ElMessage.warning(`已拒绝 ${registration.athleteName} 的报名申请`)
      // 从待审核列表中移除
      const index = pendingRegistrations.value.findIndex(r => r.id === registration.id)
      if (index > -1) {
        pendingRegistrations.value.splice(index, 1)
        pendingReviews.value--
      }
    } else {
      ElMessage.error(response.message || '审核失败')
    }
  } catch (error) {
    console.error('审核失败:', error)
    ElMessage.error('审核失败')
  }
}

onMounted(() => {
  // 加载裁判员的相关数据
  loadJudgeData()
})

// 加载裁判员数据
const loadJudgeData = async () => {
  if (!userStore.user?.id) {
    ElMessage.error('用户未登录')
    return
  }

  await Promise.all([
    loadJudgeEvents(),
    loadPendingRegistrations()
  ])

  // 计算待处理任务数
  pendingTasks.value = pendingReviews.value
}
</script>

<style scoped>
.judge-dashboard {
  padding: 0;
  background: linear-gradient(135deg, #F8FAFC 0%, #E2E8F0 50%, #CBD5E1 100%);
  min-height: 100vh;
}

/* 欢迎区域样式 */
.welcome-section {
  margin-bottom: 32px;
}

.welcome-card {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  color: white;
  border: none;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
}

.welcome-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.welcome-text h2 {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 600;
}

.welcome-text p {
  margin: 0;
  opacity: 0.9;
  font-size: 14px;
}

.welcome-stats {
  display: flex;
  gap: 32px;
}

.stat-item {
  text-align: center;
}

.stat-number {
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 4px;
}

.stat-label {
  font-size: 12px;
  opacity: 0.8;
}

/* 主要内容区域样式 */
.main-content {
  margin-bottom: 32px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.project-count {
  font-size: 13px;
  color: #6B7280;
  background: rgba(255, 255, 255, 0.9);
  padding: 6px 12px;
  border-radius: 8px;
  font-weight: 500;
  backdrop-filter: blur(5px);
}

.text-button {
  color: #606266;
  background: transparent;
  border: none;
  padding: 8px;
  min-height: auto;
  font-size: 14px;
}

.text-button:hover {
  color: #409eff;
  background: rgba(64, 158, 255, 0.1);
}

.text-button:focus {
  color: #409eff;
  background: rgba(64, 158, 255, 0.1);
}

/* 表格容器样式 */
.events-card,
.reviews-card {
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  overflow: hidden;
  border: none;
}

/* 项目列表样式 */
.events-list {
  max-height: 500px;
  overflow-y: auto;
  padding: 16px;
}

.event-item {
  display: flex;
  align-items: center;
  padding: 20px;
  border: 1px solid #F0F2F5;
  border-radius: 12px;
  margin-bottom: 16px;
  transition: all 0.3s ease;
  background: #FAFBFC;
}

.event-item:hover {
  box-shadow: 0 8px 25px rgba(100, 116, 139, 0.15);
  transform: translateY(-2px);
  border-color: #64748B;
}

.event-info {
  flex: 1;
  margin-right: 16px;
}

.event-name {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 8px;
}

.event-details {
  display: flex;
  align-items: center;
  gap: 12px;
  font-size: 13px;
  color: #909399;
  flex-wrap: wrap;
}

.event-stats {
  display: flex;
  gap: 24px;
  margin-right: 16px;
}

.stat {
  text-align: center;
}

.stat-value {
  display: block;
  font-size: 18px;
  font-weight: bold;
  color: #409eff;
}

.stat-label {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.event-actions {
  display: flex;
  gap: 8px;
  align-items: center;
}

.event-actions .el-button--primary {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  border: none;
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(100, 116, 139, 0.25);
  min-width: 80px;
  height: 32px;
  font-size: 13px;
  padding: 6px 12px;
}

.event-actions .el-button--primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.35);
}

.event-actions .el-button--success {
  background: linear-gradient(135deg, #10B981 0%, #059669 100%);
  border: none;
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(16, 185, 129, 0.25);
  min-width: 80px;
  height: 32px;
  font-size: 13px;
  padding: 6px 12px;
}

.event-actions .el-button--success:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(16, 185, 129, 0.35);
}

/* 待审核列表样式 */
.reviews-list {
  max-height: 500px;
  overflow-y: auto;
  padding: 16px;
}

.review-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  border: 1px solid #F0F2F5;
  border-radius: 12px;
  margin-bottom: 12px;
  background: #FAFBFC;
  transition: all 0.3s ease;
}

.review-item:hover {
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.1);
  border-color: #64748B;
}

.review-content {
  flex: 1;
  margin-right: 12px;
}

.review-title {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  margin-bottom: 4px;
}

.review-athlete {
  font-size: 13px;
  color: #606266;
  margin-bottom: 2px;
}

.review-time {
  font-size: 12px;
  color: #909399;
}

.review-actions {
  display: flex;
  gap: 6px;
  align-items: center;
}

.review-actions .el-button--success {
  background: linear-gradient(135deg, #10B981 0%, #059669 100%);
  border: none;
  border-radius: 6px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(16, 185, 129, 0.25);
  min-width: 60px;
  height: 28px;
  font-size: 12px;
  padding: 4px 8px;
}

.review-actions .el-button--success:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(16, 185, 129, 0.35);
}

.review-actions .el-button--danger {
  background: linear-gradient(135deg, #EF4444 0%, #DC2626 100%);
  border: none;
  border-radius: 6px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(239, 68, 68, 0.25);
  min-width: 60px;
  height: 28px;
  font-size: 12px;
  padding: 4px 8px;
}

.review-actions .el-button--danger:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(239, 68, 68, 0.35);
}

.no-data {
  text-align: center;
  padding: 40px 0;
}

/* 标签样式 */
.el-tag {
  border-radius: 8px;
  font-weight: 500;
  padding: 4px 12px;
  border: none;
}

.el-tag--success {
  background: linear-gradient(135deg, #10B981 0%, #059669 100%);
  color: white;
}

.el-tag--warning {
  background: linear-gradient(135deg, #F59E0B 0%, #D97706 100%);
  color: white;
}

.el-tag--info {
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  color: white;
}

.el-tag--primary {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  color: white;
}

/* 滚动条样式 */
.events-list::-webkit-scrollbar,
.reviews-list::-webkit-scrollbar {
  width: 6px;
}

.events-list::-webkit-scrollbar-track,
.reviews-list::-webkit-scrollbar-track {
  background: #F1F5F9;
  border-radius: 3px;
}

.events-list::-webkit-scrollbar-thumb,
.reviews-list::-webkit-scrollbar-thumb {
  background: #CBD5E1;
  border-radius: 3px;
}

.events-list::-webkit-scrollbar-thumb:hover,
.reviews-list::-webkit-scrollbar-thumb:hover {
  background: #94A3B8;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .main-content .el-col {
    margin-bottom: 16px;
  }
}

@media (max-width: 768px) {
  .welcome-content {
    flex-direction: column;
    text-align: center;
  }

  .welcome-stats {
    margin-top: 16px;
    gap: 16px;
  }

  .event-item {
    flex-direction: column;
    align-items: flex-start;
  }

  .event-info,
  .event-stats,
  .event-actions {
    margin: 8px 0;
    width: 100%;
  }

  .event-stats {
    justify-content: space-around;
  }

  .event-actions {
    justify-content: center;
    flex-wrap: wrap;
  }

  .review-item {
    flex-direction: column;
    align-items: flex-start;
  }

  .review-actions {
    margin-top: 8px;
    width: 100%;
    justify-content: center;
    flex-wrap: wrap;
  }

  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }

  .header-actions {
    width: 100%;
    justify-content: space-between;
  }

  .event-details {
    gap: 8px;
  }

  .event-details .el-tag {
    margin-bottom: 4px;
  }
}
</style>