<template>
  <div class="registration-management">
    <!-- 筛选卡片 -->
    <el-card class="filter-card">
      <el-row :gutter="16">
        <el-col :span="6">
          <el-select v-model="filters.sportsMeetId" placeholder="选择运动会" clearable style="width: 100%">
            <el-option
              v-for="meet in sportsMeets"
              :key="meet.id"
              :label="meet.name"
              :value="meet.id"
            />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-input
            v-model="filters.eventName"
            placeholder="输入项目名称"
            clearable
            style="width: 100%"
          />
        </el-col>
        <el-col :span="6">
          <el-select v-model="filters.status" placeholder="选择状态" clearable style="width: 100%">
            <el-option label="待审核" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
          </el-select>
        </el-col>
        <el-col :span="6">
          <el-button type="primary" @click="loadRegistrations">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </el-col>
      </el-row>
    </el-card>

    <!-- 报名列表卡片 -->
    <el-card class="table-card">
      <!-- 桌面端表格 -->
      <el-table
        v-loading="loading"
        :data="registrations"
        style="width: 100%"
        border
        table-layout="fixed"
        class="desktop-table"
      >
        <el-table-column prop="athleteName" label="运动员" width="120" />
        <el-table-column prop="sportsMeetName" label="运动会" width="150" />
        <el-table-column prop="eventName" label="项目" width="180" />
        <el-table-column prop="registrationTime" label="报名时间" width="180">
          <template #default="{ row }">
            {{ formatDateTime(row.registrationTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="280">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'PENDING'"
              type="success"
              size="small"
              @click="approveRegistration(row)"
            >
              通过
            </el-button>
            <el-button
              v-if="row.status === 'PENDING'"
              type="danger"
              size="small"
              @click="rejectRegistration(row)"
            >
              拒绝
            </el-button>
            <el-button
              type="danger"
              size="small"
              @click="deleteRegistration(row)"
            >
              删除
            </el-button>
            <el-button
              type="info"
              size="small"
              @click="viewDetails(row)"
            >
              详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 移动端表格（折叠显示） -->
      <div class="mobile-table">
        <div v-for="registration in registrations" :key="registration.id" class="mobile-table-row">
          <div class="mobile-table-header">
            <div class="mobile-table-title">
              <span class="athlete-name">{{ registration.athleteName }}</span>
              <el-tag :type="getStatusType(registration.status)" size="small">
                {{ getStatusText(registration.status) }}
              </el-tag>
            </div>
          </div>
          <div class="mobile-table-content">
            <div class="mobile-table-item">
              <span class="mobile-table-label">运动会：</span>
              <span class="mobile-table-value">{{ registration.sportsMeetName }}</span>
            </div>
            <div class="mobile-table-item">
              <span class="mobile-table-label">项目：</span>
              <span class="mobile-table-value">{{ registration.eventName }}</span>
            </div>
            <div class="mobile-table-item">
              <span class="mobile-table-label">报名时间：</span>
              <span class="mobile-table-value">{{ formatDateTime(registration.registrationTime) }}</span>
            </div>
            <div class="mobile-table-actions">
              <el-button
                v-if="registration.status === 'PENDING'"
                type="success"
                size="small"
                @click="approveRegistration(registration)"
                class="mobile-btn"
              >
                通过
              </el-button>
              <el-button
                v-if="registration.status === 'PENDING'"
                type="danger"
                size="small"
                @click="rejectRegistration(registration)"
                class="mobile-btn"
              >
                拒绝
              </el-button>
              <el-button
                type="danger"
                size="small"
                @click="deleteRegistration(registration)"
                class="mobile-btn"
              >
                删除
              </el-button>
              <el-button
                type="info"
                size="small"
                @click="viewDetails(registration)"
                class="mobile-btn"
              >
                详情
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <div class="pagination">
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
    </el-card>

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="报名详情" width="50%">
      <el-descriptions v-if="selectedRegistration" :column="2" border>
        <el-descriptions-item label="报名ID">{{ selectedRegistration.id }}</el-descriptions-item>
        <el-descriptions-item label="运动员">{{ selectedRegistration.athleteName }}</el-descriptions-item>
        <el-descriptions-item label="运动会">{{ selectedRegistration.sportsMeetName }}</el-descriptions-item>
        <el-descriptions-item label="项目">{{ selectedRegistration.eventName }}</el-descriptions-item>
        <el-descriptions-item label="报名时间">
          {{ formatDateTime(selectedRegistration.registrationTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(selectedRegistration.status)">
            {{ getStatusText(selectedRegistration.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="联系电话" :span="2">{{ selectedRegistration.phone }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ selectedRegistration.remarks || '无' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { registrationApi, sportsMeetApi, eventApi } from '@/api'
import { getEventsBySportsMeetId } from '@/api/event'
import request from '@/utils/request'
import { Search } from '@element-plus/icons-vue'

const loading = ref(false)
const registrations = ref([])
const sportsMeets = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const detailDialogVisible = ref(false)
const selectedRegistration = ref(null)

const filters = reactive({
  sportsMeetId: null,
  eventName: '',
  status: null
})

const loadSportsMeets = async () => {
  try {
    const response = await request.get('/api/admin/sports-meets/list')
    if (response.code === 200) {
      sportsMeets.value = response.data
    }
  } catch (error) {
    ElMessage.error('加载运动会列表失败')
  }
}


const loadRegistrations = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value - 1,
      size: pageSize.value,
      ...filters
    }
    // 移除eventId参数，使用eventName进行过滤
    if (params.eventId) {
      delete params.eventId
    }

    const response = await request.get('/api/admin/registrations', { params })
    registrations.value = response.data.content
    total.value = response.data.totalElements
  } catch (error) {
    ElMessage.error('加载报名列表失败')
  } finally {
    loading.value = false
  }
}

const approveRegistration = async (registration) => {
  try {
    await ElMessageBox.confirm('确定要通过这个报名申请吗？', '确认操作', {
      type: 'warning'
    })

    await request.put(`/api/admin/registrations/${registration.id}/approve`)
    ElMessage.success('报名已通过')
    loadRegistrations()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const rejectRegistration = async (registration) => {
  try {
    await ElMessageBox.confirm('确定要拒绝这个报名申请吗？', '确认操作', {
      type: 'warning'
    })

    await request.put(`/api/admin/registrations/${registration.id}/reject`)
    ElMessage.success('报名已拒绝')
    loadRegistrations()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

const deleteRegistration = async (registration) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除这个报名记录吗？<br><br>
      <strong>运动员：</strong>${registration.athleteName}<br>
      <strong>项目：</strong>${registration.eventName}<br>
      <strong>状态：</strong>${getStatusText(registration.status)}<br>
      <strong>注意：</strong>删除操作无法撤销！`,
      '确认删除',
      {
        type: 'warning',
        dangerouslyUseHTMLString: true
      }
    )

    await request.delete(`/api/admin/registrations/${registration.id}`)
    ElMessage.success('报名记录已删除')
    loadRegistrations()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const viewDetails = (registration) => {
  selectedRegistration.value = registration
  detailDialogVisible.value = true
}


const resetFilters = () => {
  filters.sportsMeetId = null
  filters.eventName = ''
  filters.status = null
  loadRegistrations()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  loadRegistrations()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  loadRegistrations()
}

const getStatusType = (status) => {
  const types = {
    'PENDING': 'warning',
    'APPROVED': 'success',
    'REJECTED': 'danger'
  }
  return types[status] || 'info'
}

const getStatusText = (status) => {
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


onMounted(() => {
  loadSportsMeets()
  loadRegistrations()
})
</script>

<style scoped>
.registration-management {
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
  color: #1F2937;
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

.athlete-name {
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
  gap: 8px;
  margin-top: 16px;
  flex-wrap: wrap;
}

.mobile-btn {
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
  border: none;
  padding: 6px 12px;
  flex: 1;
  min-width: 60px;
  text-align: center;
  font-size: 12px;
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

.mobile-table :deep(.el-tag--warning) {
  background: linear-gradient(135deg, #fbbf24 0%, #f59e0b 100%);
  color: white;
}

.mobile-table :deep(.el-tag--success) {
  background: linear-gradient(135deg, #34d399 0%, #10b981 100%);
  color: white;
}

.mobile-table :deep(.el-tag--danger) {
  background: linear-gradient(135deg, #f87171 0%, #ef4444 100%);
  color: white;
}

/* 筛选表单样式 */
.el-select {
  width: 100%;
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

.el-button--success {
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  color: white;
  border: none;
}

.el-button--success:hover {
  background: linear-gradient(135deg, #059669 0%, #047857 100%);
}

.el-button--danger {
  background: linear-gradient(135deg, #ef4444 0%, #dc2626 100%);
  color: white;
  border: none;
}

.el-button--danger:hover {
  background: linear-gradient(135deg, #dc2626 0%, #b91c1c 100%);
}

.el-button--info {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  color: white;
  border: none;
}

.el-button--info:hover {
  background: linear-gradient(135deg, #475569 0%, #334155 100%);
}

.el-button.is-plain {
  background: white;
  border: 1px solid #e2e8f0;
  color: #4a5568;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.el-button.is-plain:hover {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  color: white;
  border-color: transparent;
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.25);
}

/* 小按钮样式 */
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

/* 对话框样式 */
.el-dialog {
  border-radius: 16px;
  overflow: hidden;
}

.el-dialog :deep(.el-dialog__header) {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  color: white;
  padding: 20px 24px;
  margin: 0;
}

.el-dialog :deep(.el-dialog__title) {
  color: white;
  font-weight: 600;
  font-size: 18px;
}

.el-dialog :deep(.el-dialog__headerbtn .el-dialog__close) {
  color: white;
  font-size: 20px;
}

.el-dialog :deep(.el-dialog__body) {
  padding: 24px;
}

/* 标签样式 */
.el-tag {
  border-radius: 20px;
  padding: 4px 12px;
  font-weight: 500;
  border: none;
  font-size: 12px;
}

.el-tag--warning {
  background: linear-gradient(135deg, #fbbf24 0%, #f59e0b 100%);
  color: white;
}

.el-tag--success {
  background: linear-gradient(135deg, #34d399 0%, #10b981 100%);
  color: white;
}

.el-tag--danger {
  background: linear-gradient(135deg, #f87171 0%, #ef4444 100%);
  color: white;
}

/* 响应式设计 */
@media (max-width: 1200px) {
  .registration-management {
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
  .registration-management {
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

  .pagination {
    padding: 16px;
    margin-top: 16px;
  }

  .el-dialog {
    width: 90% !important;
    margin: 20px auto !important;
  }

  .el-dialog :deep(.el-dialog__header) {
    padding: 16px 20px;
  }

  .el-dialog :deep(.el-dialog__body) {
    padding: 20px;
  }

  .el-dialog :deep(.el-dialog__footer) {
    padding: 16px 20px 20px;
  }

  .el-dialog :deep(.el-dialog__footer .el-button) {
    padding: 8px 16px;
    font-size: 14px;
    margin-left: 8px;
  }
}

/* 加载动画 */
.el-loading-mask {
  border-radius: 12px;
  backdrop-filter: blur(5px);
}

/* 描述列表样式 */
.el-descriptions {
  border-radius: 8px;
  overflow: hidden;
}

.el-descriptions :deep(.el-descriptions__header) {
  background: linear-gradient(135deg, #f8fafc 0%, #e2e8f0 100%);
  margin-bottom: 0;
}

.el-descriptions :deep(.el-descriptions__body) {
  background: white;
}
</style>