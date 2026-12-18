<template>
  <div class="dashboard">
    <!-- 统计卡片区域 -->
    <div class="stats-cards">
      <el-row :gutter="24">
        <el-col :span="6" :sm="12" :xs="24">
          <el-card class="stats-card">
            <div class="stats-content">
              <div class="stats-icon users">
                <el-icon><User /></el-icon>
              </div>
              <div class="stats-info">
                <div class="stats-number">{{ stats.totalUsers }}</div>
                <div class="stats-label">总用户数</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6" :sm="12" :xs="24">
          <el-card class="stats-card">
            <div class="stats-content">
              <div class="stats-icon events">
                <el-icon><Trophy /></el-icon>
              </div>
              <div class="stats-info">
                <div class="stats-number">{{ stats.totalEvents }}</div>
                <div class="stats-label">总项目数</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6" :sm="12" :xs="24">
          <el-card class="stats-card">
            <div class="stats-content">
              <div class="stats-icon registrations">
                <el-icon><Document /></el-icon>
              </div>
              <div class="stats-info">
                <div class="stats-number">{{ stats.totalRegistrations }}</div>
                <div class="stats-label">总报名数</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6" :sm="12" :xs="24">
          <el-card class="stats-card">
            <div class="stats-content">
              <div class="stats-icon meets">
                <el-icon><Management /></el-icon>
              </div>
              <div class="stats-info">
                <div class="stats-number">{{ stats.totalMeets }}</div>
                <div class="stats-label">运动会数</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 图表和列表区域 -->
    <div class="content-section">
      <el-row :gutter="24">
        <!-- 左侧图表区域 -->
        <el-col :span="16" :lg="16" :md="24">
          <el-card class="chart-card">
            <template #header>
              <div class="card-header">
                <span>报名统计</span>
              </div>
            </template>
            <div class="chart-container">
              <div ref="chartRef" class="chart"></div>
            </div>
          </el-card>
        </el-col>

        <!-- 右侧列表区域 -->
        <el-col :span="8" :lg="8" :md="24">
          <el-card class="list-card">
            <template #header>
              <div class="card-header">
                <span>最新运动会</span>
              </div>
            </template>
            <div class="activity-list">
              <div
                v-for="meet in recentSportsMeets"
                :key="meet.id"
                class="activity-item"
              >
                <div class="activity-icon" :class="meet.status || 'preparing'">
                  <el-icon>
                    <Management />
                  </el-icon>
                </div>
                <div class="activity-content">
                  <div class="activity-title">{{ meet.name || '未命名运动会' }}</div>
                  <div class="activity-time">{{ formatMeetTime(meet.createdAt || meet.startTime) }}</div>
                </div>
              </div>
              <div v-if="recentSportsMeets.length === 0" class="empty-state">
                <div class="empty-icon">
                  <el-icon><Management /></el-icon>
                </div>
                <div class="empty-text">暂无运动会数据</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 快速操作区域 -->
    <div class="quick-actions">
      <el-card>
        <template #header>
          <span>快速操作</span>
        </template>
        <div class="actions-grid">
          <el-button
            type="primary"
            :icon="Plus"
            @click="createSportsMeet"
            class="action-btn"
          >
            创建运动会
          </el-button>
          <el-button
            type="success"
            :icon="Edit"
            @click="manageEvents"
            class="action-btn"
          >
            管理项目
          </el-button>
          <el-button
            type="warning"
            :icon="User"
            @click="manageUsers"
            class="action-btn"
          >
            用户管理
          </el-button>
          <el-button
            type="info"
            :icon="List"
            @click="manageRegistrations"
            class="action-btn"
          >
            报名管理
          </el-button>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { User, Trophy, Document, Management, Plus, Edit, List } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import request from '@/utils/request'

const router = useRouter()

// 统计数据
const stats = ref({
  totalUsers: 0,
  totalEvents: 0,
  totalRegistrations: 0,
  totalMeets: 0
})

// 最新运动会
const recentSportsMeets = ref([])

// 图表相关
const chartRef = ref<HTMLElement>()
let chartInstance: echarts.ECharts | null = null

// 格式化运动会时间
const formatMeetTime = (timeStr: string) => {
  if (!timeStr) return '时间未定'
  const date = new Date(timeStr)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))

  if (days === 0) {
    const hours = Math.floor(diff / (1000 * 60 * 60))
    if (hours === 0) {
      const minutes = Math.floor(diff / (1000 * 60))
      return minutes === 0 ? '刚刚' : `${minutes}分钟前`
    }
    return `${hours}小时前`
  } else if (days === 1) {
    return '昨天'
  } else if (days < 7) {
    return `${days}天前`
  } else {
    return date.toLocaleDateString('zh-CN')
  }
}

// 简化项目名称
const shortenEventName = (eventName: string) => {
  if (!eventName) return '未知项目'

  // 如果名称长度小于等于15个字符，直接返回
  if (eventName.length <= 15) return eventName

  // 尝试按常见格式简化
  let name = eventName

  // 移除学院前缀（如果太长）
  name = name.replace(/^(计算机科学与技术学院|经济管理学院|外国语学院|机械工程学院|材料科学与工程学院|土木建筑学院|电气工程学院|化学化工学院)/, (match) => {
    if (match.length > 6) return match.substring(0, 2) + '学院'
    return match
  })

  // 移除运动会前缀
  name = name.replace(/^.*?(院运会|春季|秋季|综合)/, '$1')

  // 移除项目编号
  name = name.replace(/（第\d+项）/, '')
  name = name.replace(/\(第\d+项\)/, '')

  // 简化性别和组别
  name = name.replace(/男子组/, '男')
  name = name.replace(/女子组/, '女')
  name = name.replace(/团体组/, '团体')
  name = name.replace(/混合组/, '混合')

  // 移除破折号前后的重复词
  name = name.replace(/田径\s*-\s*田径/, '田径')
  name = name.replace(/综合\s*-\s*综合/, '综合')

  // 如果仍然太长，截断并添加省略号
  if (name.length > 15) {
    return name.substring(0, 12) + '...'
  }

  return name.trim()
}

// 加载最新运动会数据
const loadRecentSportsMeets = async () => {
  try {
    const response = await request.get('/api/admin/sports-meets/list')
    if (response.code === 200) {
      // 过滤掉无效数据，按ID倒序排列（通常ID越大越新），取最新的5个
      recentSportsMeets.value = response.data
        .filter((meet: any) => meet.name && meet.id) // 确保有基本数据
        .sort((a: any, b: any) => b.id - a.id) // 按ID倒序排列
        .slice(0, 5)
    }
  } catch (error) {
    console.error('加载最新运动会失败:', error)
  }
}

// 初始化图表
const initChart = () => {
  if (!chartRef.value) return
  chartInstance = echarts.init(chartRef.value)
}

// 加载统计数据
const loadStats = async () => {
  try {
    const response = await request.get('/api/admin/stats')
    if (response.code === 200) {
      stats.value = {
        totalUsers: response.data.totalUsers || 0,
        totalEvents: response.data.totalEvents || 0,
        totalRegistrations: response.data.totalRegistrations || 0,
        totalMeets: response.data.totalMeets || 0
      }

      // 更新图表数据
      if (chartInstance) {
        // 确保 eventStats 存在且是数组
        const eventStats = response.data.eventStats || []
        const eventNames = eventStats.map((item: any) => shortenEventName(item.eventName || '未知项目'))
        const registrationCounts = eventStats.map((item: any) => item.registrationCount || 0)

        const option = {
          tooltip: {
            trigger: 'axis',
            backgroundColor: 'rgba(255, 255, 255, 0.95)',
            borderColor: 'rgba(100, 116, 139, 0.2)',
            borderWidth: 1,
            padding: 12,
            textStyle: {
              color: '#1F2937'
            }
          },
          grid: {
            left: '3%',
            right: '4%',
            bottom: '15%',
            top: '10%',
            containLabel: true
          },
          xAxis: {
            type: 'category',
            data: eventNames,
            axisLabel: {
              rotate: eventNames.length > 4 ? 45 : 0,
              color: '#64748B',
              fontSize: 12
            },
            axisLine: {
              lineStyle: {
                color: '#e2e8f0'
              }
            },
            axisTick: {
              show: false
            }
          },
          yAxis: {
            type: 'value',
            axisLabel: {
              color: '#64748B',
              fontSize: 12
            },
            axisLine: {
              show: false
            },
            axisTick: {
              show: false
            },
            splitLine: {
              lineStyle: {
                color: '#f1f5f9',
                type: 'dashed'
              }
            }
          },
          series: [
            {
              name: '报名人数',
              type: 'bar',
              data: registrationCounts,
              itemStyle: {
                color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                  { offset: 0, color: '#64748B' },
                  { offset: 1, color: '#475569' }
                ]),
                borderRadius: [4, 4, 0, 0]
              },
              barWidth: '60%',
              emphasis: {
                itemStyle: {
                  color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
                    { offset: 0, color: '#475569' },
                    { offset: 1, color: '#334155' }
                  ])
                }
              }
            }
          ]
        }
        chartInstance.setOption(option)
      }
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
    // 显示默认空图表
    if (chartInstance) {
      const option = {
        tooltip: {
          trigger: 'axis'
        },
        xAxis: {
          type: 'category',
          data: []
        },
        yAxis: {
          type: 'value'
        },
        series: [
          {
            name: '报名人数',
            type: 'bar',
            data: []
          }
        ]
      }
      chartInstance.setOption(option)
    }
  }
}


// 查看全部运动会
const viewAllSportsMeets = () => {
  router.push('/admin/sports-meets')
}

// 快速操作方法
const createSportsMeet = () => {
  router.push('/admin/sports-meets?action=create')
}

const manageEvents = () => {
  router.push('/admin/events')
}

const manageUsers = () => {
  router.push('/admin/users')
}

const manageRegistrations = () => {
  router.push('/admin/registrations')
}

onMounted(async () => {
  await nextTick()
  initChart()
  await loadStats()
  await loadRecentSportsMeets()

  // 窗口大小变化时重新调整图表
  window.addEventListener('resize', handleResize)
})

// 窗口大小变化处理函数
const handleResize = () => {
  chartInstance?.resize()
}

// 组件销毁时清理资源
onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  if (chartInstance) {
    chartInstance.dispose()
    chartInstance = null
  }
})
</script>

<style scoped>
.dashboard {
  background: linear-gradient(135deg, #F8FAFC 0%, #E2E8F0 50%, #CBD5E1 100%);
  min-height: 100vh;
  padding: 24px;
}

/* 统计卡片样式 */
.stats-cards {
  margin-bottom: 24px;
}

.stats-card {
  border-radius: 12px;
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05);
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.9);
  overflow: hidden;
  transition: all 0.3s ease;
  cursor: pointer;
}

.stats-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.15), 0 8px 10px -6px rgba(0, 0, 0, 0.1);
}

.stats-card :deep(.el-card__body) {
  padding: 24px;
}

.stats-content {
  display: flex;
  align-items: center;
  padding: 8px 0;
}

.stats-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
  font-size: 24px;
  color: white;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.stats-icon.users {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
}

.stats-icon.events {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
}

.stats-icon.registrations {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
}

.stats-icon.meets {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
}

.stats-info {
  flex: 1;
}

.stats-number {
  font-size: 36px;
  font-weight: 700;
  color: #1F2937;
  line-height: 1;
  margin-bottom: 8px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.stats-label {
  font-size: 16px;
  color: #64748B;
  font-weight: 500;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

/* 内容区域样式 */
.content-section {
  margin-bottom: 24px;
}

.chart-card,
.list-card {
  border-radius: 12px;
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05);
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.9);
  overflow: hidden;
  height: 400px;
}

.chart-card :deep(.el-card__header),
.list-card :deep(.el-card__header) {
  background: transparent;
  margin: 0;
  padding: 20px 24px;
  border: none;
  border-bottom: 1px solid rgba(100, 116, 139, 0.1);
}

.chart-card :deep(.el-card__body),
.list-card :deep(.el-card__body) {
  padding: 24px;
  height: calc(400px - 65px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  color: #1F2937;
  font-weight: 600;
  font-size: 16px;
  min-height: 24px;
}

.chart-container {
  height: calc(320px - 24px);
}

.chart {
  width: 100%;
  height: 100%;
}

/* 快速操作区域样式 */
.quick-actions {
  margin-bottom: 24px;
}

.quick-actions :deep(.el-card) {
  border-radius: 12px;
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05);
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.9);
  overflow: hidden;
}

.quick-actions :deep(.el-card__header) {
  background: transparent;
  margin: 0;
  padding: 20px 24px;
  border: none;
  border-bottom: 1px solid rgba(100, 116, 139, 0.1);
  color: #1F2937;
  font-weight: 600;
  display: flex;
  align-items: center;
  min-height: 24px;
}

.quick-actions :deep(.el-card__body) {
  padding: 24px;
}

.actions-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 16px;
}

@media (max-width: 768px) {
  .actions-grid {
    grid-template-columns: 1fr;
  }
}

/* 按钮样式 */
.el-button {
  border-radius: 12px;
  font-weight: 500;
  transition: all 0.3s ease;
  border: none;
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.25);
  padding: 16px 24px;
  font-size: 15px;
  height: auto;
}

.el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(100, 116, 139, 0.35);
}

.el-button--primary {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  color: white;
  border: none;
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.25);
}

.el-button--primary:hover {
  background: linear-gradient(135deg, #475569 0%, #334155 100%);
  box-shadow: 0 8px 25px rgba(100, 116, 139, 0.35);
}

.el-button--success {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: white;
  border: none;
}

.el-button--success:hover {
  background: linear-gradient(135deg, #059669 0%, #047857 100%);
}

.el-button--warning {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
  color: white;
  border: none;
}

.el-button--warning:hover {
  background: linear-gradient(135deg, #d97706 0%, #b45309 100%);
}

.el-button--info {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  color: white;
  border: none;
}

.el-button--info:hover {
  background: linear-gradient(135deg, #475569 0%, #334155 100%);
}

/* 活动列表样式 */
.activity-list {
  height: calc(320px - 24px);
  overflow-y: auto;
}

.activity-item {
  display: flex;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px solid rgba(241, 245, 249, 0.8);
  transition: all 0.3s ease;
}

.activity-item:hover {
  background: rgba(240, 249, 255, 0.5);
  padding-left: 8px;
}

.activity-item:last-child {
  border-bottom: none;
}

.activity-icon {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  font-size: 18px;
  color: white;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.activity-icon.preparing {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
}

.activity-icon.registering {
  background: linear-gradient(135deg, #f59e0b 0%, #d97706 100%);
}

.activity-icon.ongoing {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
}

.activity-icon.completed {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
}

.activity-icon.cancelled {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
}

/* 默认状态，防止没有匹配的状态时图标不显示 */
.activity-icon:not(.preparing):not(.registering):not(.ongoing):not(.completed):not(.cancelled) {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
}

.activity-content {
  flex: 1;
  min-width: 0;
}

.activity-title {
  font-size: 15px;
  color: #1F2937;
  font-weight: 500;
  margin-bottom: 6px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.activity-time {
  font-size: 13px;
  color: #64748B;
  font-weight: 400;
}

/* 链接按钮样式 */
.el-button--link {
  color: #64748B;
  font-weight: 500;
  text-decoration: none;
  border: none;
  background: transparent;
  padding: 0;
  box-shadow: none;
  font-size: 14px;
  transition: all 0.3s ease;
  height: 16px;
  line-height: 1;
  display: inline-flex;
  align-items: center;
}

.el-button--link:hover {
  color: #475569;
  transform: translateY(-1px);
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .dashboard {
    padding: 16px;
  }

  .stats-cards .el-col {
    margin-bottom: 16px;
  }

  .content-section .el-col {
    margin-bottom: 16px;
  }
}

@media (max-width: 768px) {
  .dashboard {
    padding: 12px;
  }

  .stats-content {
    flex-direction: column;
    text-align: center;
  }

  .stats-icon {
    margin-right: 0;
    margin-bottom: 16px;
  }

  .actions-grid {
    grid-template-columns: 1fr;
  }

  .stats-number {
    font-size: 28px;
  }

  .stats-label {
    font-size: 14px;
  }

  .chart-card,
  .list-card {
    height: auto;
    min-height: 300px;
  }

  .chart-card :deep(.el-card__body),
  .list-card :deep(.el-card__body) {
    height: auto;
    min-height: 250px;
  }

  .chart-container {
    height: 250px;
  }

  .activity-list {
    height: auto;
    max-height: 300px;
  }
}

/* 滚动条样式 */
.activity-list::-webkit-scrollbar {
  width: 6px;
}

.activity-list::-webkit-scrollbar-track {
  background: rgba(241, 245, 249, 0.5);
  border-radius: 3px;
}

.activity-list::-webkit-scrollbar-thumb {
  background: linear-gradient(135deg, #cbd5e1 0%, #94a3b8 100%);
  border-radius: 3px;
}

.activity-list::-webkit-scrollbar-thumb:hover {
  background: linear-gradient(135deg, #94a3b8 0%, #64748b 100%);
}

/* 空状态样式 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  text-align: center;
}

.empty-icon {
  font-size: 56px;
  color: #cbd5e1;
  margin-bottom: 20px;
}

.empty-text {
  font-size: 16px;
  color: #64748b;
  font-weight: 500;
}

/* 图表样式 */
.chart :deep(.axis-label) {
  color: #64748B;
  font-weight: 500;
}

.chart :deep(.axis-line) {
  stroke: #e2e8f0;
}

.chart :deep(.split-line) {
  stroke: #f1f5f9;
}

.chart :deep(.axis-pointer) {
  background: rgba(100, 116, 139, 0.1);
  border: 1px solid rgba(100, 116, 139, 0.2);
}

.chart :deep(.tooltip) {
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(100, 116, 139, 0.2);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}
</style>