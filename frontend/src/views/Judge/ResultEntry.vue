<template>
  <div class="result-entry">
    <!-- 查询条件区域 -->
    <div class="search-area">
      <el-form :inline="true" :model="filters" class="search-form">
        <el-form-item label="运动会">
          <el-select v-model="filters.sportsMeetId" placeholder="选择运动会" clearable style="width: 200px">
            <el-option
              v-for="meet in sportsMeets"
              :key="meet.id"
              :label="meet.name"
              :value="meet.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="项目">
          <el-input v-model="filters.eventName" placeholder="输入项目名称" clearable style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadEvents">查询</el-button>
        </el-form-item>
      </el-form>
    </div>

    <!-- 数据表格区域 -->
    <div class="table-container">
      <el-table
        v-loading="loading"
        :data="events"
        style="width: 100%; height: 100%"
        border
        height="100%"
      >
        <el-table-column prop="name" label="项目名称" min-width="150" />
        <el-table-column label="运动会" min-width="150">
          <template #default="{ row }">
            {{ row.sportsMeet?.name }}
          </template>
        </el-table-column>
        <el-table-column prop="type" label="项目类型" min-width="100" />
        <el-table-column prop="location" label="比赛地点" min-width="120" />
        <el-table-column prop="eventTime" label="比赛时间" min-width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.eventTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="120" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              @click="showResultDialog(row)"
            >
              录入成绩
            </el-button>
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
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>

    <!-- 成绩录入对话框 -->
    <el-dialog
      v-model="resultDialogVisible"
      :title="`录入成绩 - ${selectedEvent?.name}`"
      width="85%"
      :close-on-click-modal="false"
      top="5vh"
      center
    >
      <div class="result-form">
        <div class="event-info">
          <h3>项目信息</h3>
          <p><strong>项目名称：</strong>{{ selectedEvent?.name }}</p>
          <p><strong>项目类型：</strong>{{ selectedEvent?.type }}</p>
          <p><strong>比赛地点：</strong>{{ selectedEvent?.location }}</p>
          <p><strong>比赛时间：</strong>{{ formatDateTime(selectedEvent?.eventTime) }}</p>
        </div>

        <div class="batch-actions">
          <el-button type="success" @click="autoRank">自动排名</el-button>
          <el-button type="warning" @click="clearScores">清空成绩</el-button>
        </div>

        <el-table :data="registrations" border style="width: 100%">
          <el-table-column prop="athleteName" label="运动员姓名" min-width="120" />
          <el-table-column prop="student" label="学号" min-width="120" />
          <el-table-column prop="department" label="院系" min-width="120" />
          <el-table-column label="成绩" min-width="150">
            <template #default="{ row }">
              <el-input
                v-model="row.score"
                placeholder="请输入成绩"
                @input="validateScore(row)"
                @blur="validateScoreOnBlur(row)"
                :class="{ 'error-input': row.hasError }"
                clearable
              />
            </template>
          </el-table-column>
          <el-table-column label="排名" min-width="100">
            <template #default="{ row }">
              <el-input-number
                v-model="row.rank"
                :min="1"
                :max="registrations.length"
                size="small"
              />
            </template>
          </el-table-column>
          <el-table-column label="备注" min-width="150">
            <template #default="{ row }">
              <el-input
                v-model="row.remarks"
                placeholder="可选备注"
                size="small"
              />
            </template>
          </el-table-column>
        </el-table>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="resultDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveResults">保存成绩</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'

const loading = ref(false)
const events = ref([])
const sportsMeets = ref([])
const registrations = ref([])
const selectedEvent = ref(null)
const resultDialogVisible = ref(false)
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const allEvents = ref([]) // 存储所有数据，用于前端分页

const filters = reactive({
  sportsMeetId: null,
  eventName: ''
})

const userStore = useUserStore()

onMounted(() => {
  userStore.initUser()
  loadSportsMeets()
  loadEvents()
})

const formatDateTime = (dateTime) => {
  if (!dateTime) return '-'
  return new Date(dateTime).toLocaleString('zh-CN')
}

const validateScore = (row) => {
  if (!row.score || row.score.trim() === '') {
    row.hasError = false
    return
  }

  const score = parseFloat(row.score)
  row.hasError = isNaN(score) || score < 0

  // 只在输入完成时显示警告，避免在输入过程中频繁提示
  if (row.hasError && row.score && row.score.trim() !== '') {
    // 不在这里显示警告，让用户完成输入
  }
}

const validateScoreOnBlur = (row) => {
  if (!row.score || row.score.trim() === '') {
    row.hasError = false
    return
  }

  const score = parseFloat(row.score)
  row.hasError = isNaN(score) || score < 0

  if (row.hasError) {
    ElMessage.warning('请输入有效的成绩（非负数）')
  }
}

const autoRank = () => {
  const validRegistrations = registrations.value.filter(reg =>
    reg.score && !reg.hasError
  )

  if (validRegistrations.length === 0) {
    ElMessage.warning('请先录入有效的成绩')
    return
  }

  validRegistrations.sort((a, b) => {
    const scoreA = parseFloat(a.score) || 0
    const scoreB = parseFloat(b.score) || 0
    return scoreB - scoreA
  })

  validRegistrations.forEach((reg, index) => {
    reg.rank = index + 1
  })

  ElMessage.success('自动排名完成')
}

const clearScores = () => {
  ElMessageBox.confirm('确定要清空所有成绩吗？', '确认操作', {
    type: 'warning'
  }).then(() => {
    registrations.value.forEach(reg => {
      reg.score = ''
      reg.rank = null
      reg.remarks = ''
      reg.hasError = false
    })
    ElMessage.success('成绩已清空')
  }).catch(() => {})
}


const loadSportsMeets = async () => {
  try {
    const response = await request.get('/api/user/sports-meets')
    if (response.code === 200) {
      sportsMeets.value = response.data
    } else {
      ElMessage.error(response.message || '加载运动会列表失败')
    }
  } catch (error) {
    console.error('加载运动会列表失败:', error)
    ElMessage.error('加载运动会列表失败')
    sportsMeets.value = []
  }
}

const loadEvents = async () => {
  loading.value = true
  try {
    // 获取所有赛事数据，不进行后端筛选
    const response = await request.get('/api/user/events')

    if (response.code === 200) {
      let allData = response.data || []

      // 在前端进行所有筛选
      // 1. 按运动会筛选
      if (filters.sportsMeetId) {
        allData = allData.filter(event =>
          event.sportsMeet && event.sportsMeet.id === filters.sportsMeetId
        )
      }

      // 2. 按项目名称筛选
      if (filters.eventName && filters.eventName.trim()) {
        allData = allData.filter(event =>
          event.name.toLowerCase().includes(filters.eventName.toLowerCase().trim())
        )
      }

      // 存储所有筛选后的数据
      allEvents.value = allData
      total.value = allData.length

      // 重置到第一页
      currentPage.value = 1

      // 应用分页
      updatePagedEvents()
    } else {
      allEvents.value = []
      events.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('加载项目列表失败:', error)
    ElMessage.error('加载项目列表失败')
    allEvents.value = []
    events.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const updatePagedEvents = () => {
  const start = (currentPage.value - 1) * pageSize.value
  const end = start + pageSize.value
  events.value = allEvents.value.slice(start, end)
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  updatePagedEvents()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  updatePagedEvents()
}

const loadRegistrations = async (eventId) => {
  try {
    // 并行加载报名列表和成绩列表
    const [registrationsResponse, resultsResponse] = await Promise.all([
      request.get('/api/user/judge/registrations', { params: { eventId } }),
      request.get('/api/user/results', { params: { eventId } })
    ])

    if (registrationsResponse.code === 200) {
      const allRegs = registrationsResponse.data || []
      const approvedRegs = allRegs.filter(reg =>
        reg.status === 'APPROVED'
      )

      // 获取成绩数据
      const results = resultsResponse.code === 200 ? (resultsResponse.data || []) : []

      registrations.value = approvedRegs.map(reg => {
        // 查找该报名记录对应的成绩
        const result = results.find(r => r.registration && r.registration.id === reg.id)

        return {
          ...reg,
          athleteName: reg.user?.name || '',
          student: reg.user?.studentId || '',
          department: reg.user?.college || '',
          score: result ? (result.score !== null ? result.score.toString() : result.performance || '') : '',
          rank: result?.rank || null,
          remarks: result?.performance || '',
          hasError: false,
          resultId: result?.id || null // 保存成绩记录ID，用于更新
        }
      })
    } else {
      registrations.value = []
    }
  } catch (error) {
    console.error('loadRegistrations: 加载报名列表失败:', error)
    ElMessage.error('加载报名列表失败')
    registrations.value = []
  }
}

const showResultDialog = async (event) => {
  selectedEvent.value = event
  await loadRegistrations(event.id)
  resultDialogVisible.value = true
}

const saveResults = async () => {
  // 检查用户是否登录
  if (!userStore.isLoggedIn || !userStore.user) {
    ElMessage.error('请先登录裁判员账号')
    return
  }

  const invalidRegs = registrations.value.filter(reg =>
    reg.hasError || (reg.score && !reg.rank)
  )

  if (invalidRegs.length > 0) {
    ElMessage.error('请检查成绩数据，确保有成绩的运动员都有排名')
    return
  }

  const hasScoreRegs = registrations.value.filter(reg => reg.score)

  if (hasScoreRegs.length === 0) {
    ElMessage.warning('请至少录入一名运动员的成绩')
    return
  }

  try {
    const promises = hasScoreRegs.map(reg => {
      const resultData = {
        registration: { id: reg.id },
        score: reg.score,
        rank: reg.rank,
        remarks: reg.remarks,
        judgeId: userStore.user.id  // 添加当前登录用户的ID作为裁判员ID
      }

      // 根据是否有resultId决定是更新还是新增
      if (reg.resultId) {
        // 更新现有成绩记录
        return request.put(`/api/user/results/${reg.resultId}`, resultData)
      } else {
        // 创建新的成绩记录
        return request.post('/api/user/results', resultData)
      }
    })

    const results = await Promise.all(promises)

    // 统计成功和失败的数量
    const successCount = results.filter(r => r.code === 200).length
    const failCount = results.length - successCount

    if (failCount === 0) {
      ElMessage.success('成绩保存成功')
      resultDialogVisible.value = false
      loadEvents()
    } else {
      ElMessage.warning(`部分成绩保存失败，成功：${successCount} 个，失败：${failCount} 个`)
    }
  } catch (error) {
    console.error('保存成绩失败:', error)
    ElMessage.error('保存成绩失败: ' + (error.response?.data?.message || error.message))
  }
}

</script>

<style scoped>
.result-entry {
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
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 26px;
}

.search-form .el-form-item {
  margin-bottom: 0;
  flex-shrink: 0;
  margin-right: 0;
}

.search-form .el-form-item__label {
  color: #1F2937;
  font-weight: 600;
  min-width: 45px;
  font-size: 13px;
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

.table-container {
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  overflow: hidden;
  border: none;
  width: 100%;
  height: calc(100vh - 400px);
  min-height: 400px;
}

.table-container :deep(.el-table) {
  width: 100%;
  height: 100%;
}

.table-container :deep(.el-table__body-wrapper) {
  height: calc(100% - 40px);
  overflow-y: auto;
}

.table-container :deep(.el-table__header) {
  background: #F8FAFC;
}

.table-container :deep(.el-table__header th) {
  background: #F8FAFC;
  color: #1F2937;
  font-weight: 600;
  border-bottom: 1px solid #E5E7EB;
}

.table-container :deep(.el-table__body td) {
  padding: 16px;
  border-bottom: 1px solid #F0F2F5;
  color: #4B5563;
}

.table-container :deep(.el-table__body tr:hover) {
  background: #F9FAFB;
}

.table-container .el-button--primary {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  border: none;
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(100, 116, 139, 0.25);
  min-width: 80px;
}

.table-container .el-button--primary:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.35);
}

.pagination-container {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 24px 32px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  margin-top: 32px;
}

.pagination-container :deep(.el-pagination) {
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

/* 成绩录入对话框样式 */
.result-form {
  padding: 20px 0;
}

.result-form :deep(.el-table) {
  width: 100%;
}

.result-form :deep(.el-table__header th) {
  background: #F8FAFC;
  color: #1F2937;
  font-weight: 600;
  border-bottom: 1px solid #E5E7EB;
  padding: 12px 8px;
}

.result-form :deep(.el-table__body td) {
  padding: 12px 8px;
  border-bottom: 1px solid #F0F2F5;
  color: #4B5563;
}

.result-form :deep(.el-table__body tr:hover) {
  background: #F9FAFB;
}

.event-info {
  margin-bottom: 20px;
  padding: 20px;
  background: linear-gradient(135deg, #F8FAFC 0%, #E2E8F0 100%);
  border-radius: 12px;
  border: 1px solid #E5E7EB;
}

.event-info h3 {
  margin: 0 0 15px 0;
  color: #1F2937;
  font-weight: 600;
  font-size: 16px;
}

.event-info p {
  margin: 8px 0;
  color: #4B5563;
  font-size: 14px;
}

.batch-actions {
  margin: 24px 0;
  text-align: center;
  padding: 20px;
  background: #F9FAFB;
  border-radius: 12px;
  border: 1px solid #E5E7EB;
}

.batch-actions .el-button {
  margin: 0 12px;
  border-radius: 10px;
  padding: 10px 20px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.batch-actions .el-button--success {
  background: linear-gradient(135deg, #10B981 0%, #059669 100%);
  border: none;
  color: white;
}

.batch-actions .el-button--success:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(16, 185, 129, 0.35);
}

.batch-actions .el-button--warning {
  background: linear-gradient(135deg, #F59E0B 0%, #D97706 100%);
  border: none;
  color: white;
}

.batch-actions .el-button--warning:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(245, 158, 11, 0.35);
}

.batch-actions .el-button--info {
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  border: none;
  color: white;
}

.batch-actions .el-button--info:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(59, 130, 246, 0.35);
}

.dialog-footer {
  text-align: right;
  padding-top: 20px;
}

.dialog-footer .el-button {
  border-radius: 10px;
  padding: 10px 20px;
  font-weight: 500;
  transition: all 0.3s ease;
  margin-left: 12px;
}

.dialog-footer .el-button--primary {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  border: none;
  box-shadow: 0 2px 8px rgba(100, 116, 139, 0.25);
}

.dialog-footer .el-button--primary:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.35);
}

.dialog-footer .el-button:not(.el-button--primary) {
  background: white;
  border: 1px solid #E5E7EB;
  color: #6B7280;
}

.dialog-footer .el-button:not(.el-button--primary):hover {
  border-color: #64748B;
  color: #64748B;
  transform: translateY(-1px);
}

.el-input-number {
  width: 100%;
}

.el-input-number :deep(.el-input__wrapper) {
  border-radius: 8px;
}

.error-input {
  border: 1px solid #f56c6c !important;
  border-radius: 8px !important;
}

.error-input :deep(.el-input__inner) {
  border-color: #f56c6c !important;
}

.error-input:focus-within {
  box-shadow: 0 0 0 2px rgba(245, 108, 108, 0.2);
}

/* 弹窗样式 */
:deep(.el-dialog) {
  border-radius: 20px;
  overflow: hidden;
  backdrop-filter: blur(20px);
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(255, 255, 255, 0.2);
  max-height: 90vh;
  margin-top: 3vh !important;
  display: flex;
  flex-direction: column;
}

:deep(.el-dialog__body) {
  max-height: calc(90vh - 180px);
  overflow-y: auto;
  flex: 1;
}

:deep(.el-dialog__footer) {
  padding: 20px 32px;
  background: #F8FAFC;
  border-top: 1px solid #E5E7EB;
  flex-shrink: 0;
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
</style>