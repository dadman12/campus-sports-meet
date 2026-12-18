<template>
  <div class="result-management">
    <!-- 筛选卡片 -->
    <el-card class="filter-card">
      <el-row :gutter="16">
        <el-col :span="8">
          <el-form-item label="赛事名称" label-width="80px">
            <el-input
              v-model="searchForm.eventName"
              placeholder="请输入赛事名称"
              clearable
              style="width: 100%"
              @keyup.enter="handleSearch"
            />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label="运动员" label-width="80px">
            <el-input
              v-model="searchForm.athleteName"
              placeholder="请输入运动员姓名"
              clearable
              style="width: 100%"
              @keyup.enter="handleSearch"
            />
          </el-form-item>
        </el-col>
        <el-col :span="8">
          <el-form-item label-width="0">
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>
              查询
            </el-button>
          </el-form-item>
        </el-col>
      </el-row>
    </el-card>

    <!-- 成绩列表卡片 -->
    <el-card class="table-card">
      <!-- 桌面端表格 -->
      <el-table
        v-loading="loading"
        :data="results"
        style="width: 100%"
        border
        table-layout="fixed"
        class="desktop-table"
      >
        <el-table-column prop="eventName" label="赛事名称" min-width="200">
          <template #default="scope">
            {{ scope.row.registration?.event?.name || '未知赛事' }}
          </template>
        </el-table-column>
        <el-table-column prop="athleteName" label="运动员" min-width="120">
          <template #default="scope">
            {{ scope.row.registration?.user?.name || '未知运动员' }}
          </template>
        </el-table-column>
        <el-table-column prop="student" label="学号" min-width="120">
          <template #default="scope">
            {{ scope.row.registration?.user?.student || '未知学号' }}
          </template>
        </el-table-column>
        <el-table-column prop="performance" label="成绩" min-width="100">
          <template #default="scope">
            {{ getDisplayScore(scope.row) || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="rank" label="排名" width="80">
          <template #default="scope">
            {{ scope.row.rank || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="round" label="轮次" width="80">
          <template #default="scope">
            {{ scope.row.round || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="记录时间" width="180">
          <template #default="scope">
            {{ formatDateTime(scope.row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="scope">
            <el-button size="small" type="danger" @click="deleteResult(scope.row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 移动端表格（折叠显示） -->
      <div class="mobile-table">
        <div v-for="result in results" :key="result.id" class="mobile-table-row">
          <div class="mobile-table-header">
            <div class="mobile-table-title">
              <span class="event-name">{{ result.registration?.event?.name || '未知赛事' }}</span>
              <span class="rank-badge">{{ result.rank || '-' }}</span>
            </div>
          </div>
          <div class="mobile-table-content">
            <div class="mobile-table-item">
              <span class="mobile-table-label">运动员：</span>
              <span class="mobile-table-value">{{ result.registration?.user?.name || '未知运动员' }}</span>
            </div>
            <div class="mobile-table-item">
              <span class="mobile-table-label">学号：</span>
              <span class="mobile-table-value">{{ result.registration?.user?.student || '未知学号' }}</span>
            </div>
            <div class="mobile-table-item">
              <span class="mobile-table-label">成绩：</span>
              <span class="mobile-table-value">{{ getDisplayScore(result) || '-' }}</span>
            </div>
            <div class="mobile-table-item">
              <span class="mobile-table-label">轮次：</span>
              <span class="mobile-table-value">{{ result.round || '-' }}</span>
            </div>
            <div class="mobile-table-item">
              <span class="mobile-table-label">记录时间：</span>
              <span class="mobile-table-value">{{ formatDateTime(result.createdAt) }}</span>
            </div>
            <div class="mobile-table-actions">
              <el-button size="small" type="danger" @click="deleteResult(result)" class="mobile-btn">
                删除
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <div class="pagination">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="pagination.total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import request from '@/utils/request'

interface Result {
  id: number
  registration: {
    id: number
    event: {
      id: number
      name: string
    }
    user: {
      id: number
      name: string
      student: string
    }
  }
  judge: {
    id: number
    name: string
  }
  performance: string
  score: number
  rank: number
  round: string
  createdAt: string
  updatedAt: string
}

const loading = ref(false)
const results = ref<Result[]>([])

const searchForm = reactive({
  eventName: '',
  athleteName: ''
})

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
  total: 0
})

const loadResults = async (params?: any) => {
  loading.value = true
  try {
    const requestParams: any = {}
    if (params?.eventName && params.eventName.trim()) {
      requestParams.eventName = params.eventName.trim()
    }
    if (params?.athleteName && params.athleteName.trim()) {
      requestParams.athleteName = params.athleteName.trim()
    }

    // 添加分页参数
    requestParams.page = pagination.currentPage - 1 // Spring Data JPA页码从0开始
    requestParams.size = pagination.pageSize

    const response = await request.get('/api/admin/results', { params: requestParams })
    results.value = response.data.content
    pagination.total = response.data.totalElements
  } catch (error) {
    ElMessage.error('加载成绩列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.currentPage = 1 // 查询时重置到第一页
  loadResults(searchForm)
}

const handleSizeChange = (newSize: number) => {
  pagination.pageSize = newSize
  pagination.currentPage = 1 // 改变每页大小时重置到第一页
  loadResults(searchForm)
}

const handleCurrentChange = (newPage: number) => {
  pagination.currentPage = newPage
  loadResults(searchForm)
}

const deleteResult = async (result: Result) => {
  try {
    const athleteName = result.registration?.user?.name || '运动员'
    await ElMessageBox.confirm(`确定要删除 ${athleteName} 的成绩记录吗？`, '确认删除', {
      type: 'warning'
    })

    await request.delete(`/api/admin/results/${result.id}`)
    ElMessage.success('成绩删除成功')

    // 如果当前页只有一条数据且不是第一页，则回到上一页
    if (results.value.length === 1 && pagination.currentPage > 1) {
      pagination.currentPage--
    }

    // 重新加载数据
    loadResults(searchForm)
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const formatDateTime = (dateTime: string) => {
  return new Date(dateTime).toLocaleString()
}

const getDisplayScore = (result: Result) => {
  // 如果performance有值，优先显示performance
  if (result.performance && result.performance.trim() !== '') {
    return result.performance
  }
  // 如果performance为空，显示score
  return result.score?.toString() || ''
}

onMounted(() => {
  loadResults()
})
</script>

<style scoped>
.result-management {
  background: linear-gradient(135deg, #F8FAFC 0%, #E2E8F0 50%, #CBD5E1 100%);
  min-height: 100vh;
  padding: 24px;
}

/* 筛选卡片样式 */
.filter-card {
  margin-bottom: 24px;
  border-radius: 12px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1), 0 2px 4px -1px rgba(0, 0, 0, 0.06);
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.8);
}

.filter-card :deep(.el-card__body) {
  padding: 24px;
}

/* 表格卡片样式 */
.table-card {
  border-radius: 12px;
  box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1), 0 4px 6px -2px rgba(0, 0, 0, 0.05);
  background: rgba(255, 255, 255, 0.98);
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.9);
  overflow: hidden;
}

.table-card :deep(.el-card__body) {
  padding: 0;
}

/* 桌面端表格 */
.desktop-table {
  border-radius: 0;
  border: none;
}

.desktop-table :deep(.el-table__header) {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
}

.desktop-table :deep(.el-table__header th) {
  background: transparent;
  color: white;
  font-weight: 600;
  text-align: center;
  border: none;
  padding: 16px 12px;
}

.desktop-table :deep(.el-table__body tr) {
  transition: all 0.3s ease;
}

.desktop-table :deep(.el-table__body tr:hover > td) {
  background-color: #f0f9ff !important;
  transform: translateX(2px);
}

.desktop-table :deep(.el-table__body td) {
  border-bottom: 1px solid #f1f5f9;
  padding: 14px 12px;
  text-align: center;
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

.rank-badge {
  background: white;
  color: #475569;
  font-weight: 600;
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 14px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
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
}

.mobile-btn {
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
  border: none;
  padding: 8px 16px;
  min-width: 80px;
  text-align: center;
}

.mobile-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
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

/* 筛选表单样式 */
.el-form-item {
  margin-bottom: 0;
}

.el-input {
  width: 100%;
}

/* 按钮样式 */
.el-button {
  border-radius: 12px;
  font-weight: 500;
  transition: all 0.3s ease;
  border: none;
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.25);
  padding: 12px 24px;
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

.el-button--danger {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
  border: none;
}

.el-button--danger:hover {
  background: linear-gradient(135deg, #dc2626 0%, #b91c1c 100%);
}

.el-button--small {
  border-radius: 8px;
  padding: 8px 16px;
  font-weight: 500;
  transition: all 0.3s ease;
  border: none;
  margin: 0 4px;
  box-shadow: 0 2px 8px rgba(100, 116, 139, 0.2);
}

.el-button--small:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.3);
}

/* 分页样式 */
.pagination {
  margin-top: 24px;
  text-align: center;
  padding: 20px;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 12px;
  box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.1);
}

.pagination :deep(.el-pagination) {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
}

.pagination :deep(.el-pagination .btn-prev),
.pagination :deep(.el-pagination .btn-next),
.pagination :deep(.el-pager li) {
  border-radius: 8px;
  margin: 0 2px;
  transition: all 0.3s ease;
  background: white;
  border: 1px solid #e2e8f0;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.05);
}

.pagination :deep(.el-pagination .btn-prev:hover),
.pagination :deep(.el-pagination .btn-next:hover),
.pagination :deep(.el-pager li:hover) {
  transform: translateY(-1px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.pagination :deep(.el-pager li.is-active) {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  color: white;
  border-color: transparent;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .result-management {
    padding: 16px;
  }

  .filter-card :deep(.el-card__body) {
    padding: 16px;
  }

  .desktop-table :deep(.el-table__header th),
  .desktop-table :deep(.el-table__body td) {
    padding: 12px 8px;
  }
}

@media (max-width: 768px) {
  .result-management {
    padding: 12px;
  }

  .filter-card :deep(.el-row) {
    flex-direction: column;
  }

  .filter-card :deep(.el-col) {
    width: 100% !important;
    margin-bottom: 12px;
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
  }

  .mobile-btn {
    padding: 6px 12px;
    font-size: 12px;
  }

  .pagination {
    padding: 16px;
    margin-top: 16px;
  }

  .el-button {
    padding: 8px 16px;
    font-size: 14px;
  }
}

/* 加载动画 */
.el-loading-mask {
  border-radius: 12px;
  backdrop-filter: blur(5px);
}
</style>