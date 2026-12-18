<template>
  <div class="registration-review">
    <div class="filters">
      <el-form :inline="true" :model="filters" class="filter-form">
        <el-form-item label="运动会">
          <el-select v-model="filters.sportsMeetId" placeholder="选择运动会" clearable class="filter-select">
            <el-option
              v-for="meet in sportsMeets"
              :key="meet.id"
              :label="meet.name"
              :value="meet.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="项目">
          <el-input v-model="filters.eventName" placeholder="请输入项目名称" clearable class="filter-input" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filters.status" placeholder="选择状态" clearable class="filter-select status-select">
            <el-option label="待审核" value="PENDING" />
            <el-option label="已通过" value="APPROVED" />
            <el-option label="已拒绝" value="REJECTED" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadRegistrations" class="query-btn">查询</el-button>
        </el-form-item>
        <el-form-item>
          <el-button
            type="success"
            :disabled="selectedRegistrations.length === 0"
            @click="batchApprove"
            class="batch-btn"
          >
            批量通过
          </el-button>
        </el-form-item>
        <el-form-item>
          <el-button
            type="danger"
            :disabled="selectedRegistrations.length === 0"
            @click="batchReject"
            class="batch-btn batch-btn--danger"
          >
            批量拒绝
          </el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-table
      v-loading="loading"
      :data="registrations"
      style="width: 100%"
      border
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" />
      <el-table-column prop="athleteName" label="运动员" width="120" />
      <el-table-column prop="student" label="学号" width="150" />
      <el-table-column prop="sportsMeetName" label="运动会" width="150" />
      <el-table-column prop="eventName" label="项目" width="150" />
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
      <el-table-column label="操作" width="280" align="center">
        <template #default="{ row }">
          <div class="action-buttons">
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
              type="info"
              size="small"
              @click="viewDetails(row)"
            >
              详情
            </el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

  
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

    <!-- 详情对话框 -->
    <el-dialog v-model="detailDialogVisible" title="报名详情" width="50%">
      <el-descriptions v-if="selectedRegistration" :column="2" border>
        <el-descriptions-item label="运动员">{{ selectedRegistration.athleteName }}</el-descriptions-item>
        <el-descriptions-item label="学号">{{ selectedRegistration.student }}</el-descriptions-item>
        <el-descriptions-item label="学院">{{ selectedRegistration.department }}</el-descriptions-item>
        <el-descriptions-item label="性别">{{ selectedRegistration.gender || '未知' }}</el-descriptions-item>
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
        <el-descriptions-item label="联系方式">{{ selectedRegistration.phone }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ selectedRegistration.remarks || '无' }}</el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'

const loading = ref(false)
const registrations = ref([])
const sportsMeets = ref([])
const events = ref([])
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)
const detailDialogVisible = ref(false)
const selectedRegistration = ref(null)
const selectedRegistrations = ref([])
const userStore = useUserStore()

const filters = reactive({
  sportsMeetId: null,
  eventName: '',
  status: null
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
    console.error('加载运动会列表失败:', error)
    ElMessage.error('加载运动会列表失败')
    sportsMeets.value = []
  }
}

const loadEvents = async () => {
  try {
    const response = await request.get('/api/user/events')
    if (response.code === 200) {
      events.value = response.data
    } else {
      ElMessage.error(response.message || '加载项目列表失败')
    }
  } catch (error) {
    console.error('加载项目列表失败:', error)
    ElMessage.error('加载项目列表失败')
    events.value = []
  }
}

const loadRegistrations = async () => {
  loading.value = true
  try {
    // 构建查询参数
    const params = new URLSearchParams()
    if (filters.eventId) params.append('eventId', filters.eventId)
    if (filters.status) params.append('status', filters.status)

    const response = await request.get(`/api/user/judge/registrations?${params.toString()}`)

    if (response.code === 200) {
      // 处理后端返回的数据，转换为前端需要的格式
      registrations.value = response.data.map(reg => ({
        id: reg.id,
        athleteName: reg.user?.name || '未知',
        student: reg.user?.student || '未知',
        department: reg.user?.college || '未知',
        gender: reg.user?.gender || '未知',
        sportsMeetName: reg.event?.sportsMeet?.name || '未知运动会',
        eventName: reg.event?.name || '未知项目',
        registrationTime: reg.createdAt,
        status: reg.status,
        phone: reg.user?.contact || '未知',
        remarks: reg.remarks || '',
        eventId: reg.event?.id,
        sportsMeetId: reg.event?.sportsMeet?.id
      }))

      // 前端过滤：运动会和项目过滤
      if (filters.sportsMeetId) {
        registrations.value = registrations.value.filter(reg => reg.sportsMeetId === filters.sportsMeetId)
      }
      if (filters.eventName) {
        registrations.value = registrations.value.filter(reg =>
          reg.eventName.toLowerCase().includes(filters.eventName.toLowerCase())
        )
      }

      total.value = registrations.value.length
    } else {
      ElMessage.error(response.message || '加载报名列表失败')
      
      registrations.value = []
      total.value = 0
    }
  } catch (error) {
    console.error('加载报名列表失败:', error)
    ElMessage.error('加载报名列表失败')
    
    registrations.value = []
      total.value = 0
  } finally {
    loading.value = false
  }
}

const approveRegistration = async (registration) => {
  try {
    await ElMessageBox.confirm('确定要通过这个报名申请吗？', '确认操作', {
      type: 'warning'
    })

    const response = await request.put(`/api/user/judge/registrations/${registration.id}/approve`)
    if (response.code === 200) {
      ElMessage.success('报名已通过')
      // 重新加载数据
      await loadRegistrations()
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('审核通过失败:', error)
      ElMessage.error('操作失败')
    }
  }
}

const rejectRegistration = async (registration) => {
  try {
    await ElMessageBox.confirm('确定要拒绝这个报名申请吗？', '确认操作', {
      type: 'warning'
    })

    const response = await request.put(`/api/user/judge/registrations/${registration.id}/reject`)
    if (response.code === 200) {
      ElMessage.success('报名已拒绝')
      // 重新加载数据
      await loadRegistrations()
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('审核拒绝失败:', error)
      ElMessage.error('操作失败')
    }
  }
}

const batchApprove = async () => {
  try {
    await ElMessageBox.confirm(`确定要通过选中的 ${selectedRegistrations.value.length} 个报名申请吗？`, '批量确认', {
      type: 'warning'
    })

    // 只处理待审核的报名
    const pendingRegistrations = selectedRegistrations.value.filter(reg => reg.status === 'PENDING')
    if (pendingRegistrations.length === 0) {
      ElMessage.warning('没有待审核的报名申请')
      return
    }

    const ids = pendingRegistrations.map(reg => reg.id)
    const response = await request.put('/api/user/judge/registrations/batch-approve', ids)

    if (response.code === 200) {
      ElMessage.success(response.message || `已通过 ${pendingRegistrations.length} 个报名申请`)
      selectedRegistrations.value = []
      // 重新加载数据
      await loadRegistrations()
    } else {
      ElMessage.error(response.message || '批量操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量审核通过失败:', error)
      ElMessage.error('批量操作失败')
    }
  }
}

const batchReject = async () => {
  try {
    await ElMessageBox.confirm(`确定要拒绝选中的 ${selectedRegistrations.value.length} 个报名申请吗？`, '批量确认', {
      type: 'warning'
    })

    // 只处理待审核的报名
    const pendingRegistrations = selectedRegistrations.value.filter(reg => reg.status === 'PENDING')
    if (pendingRegistrations.length === 0) {
      ElMessage.warning('没有待审核的报名申请')
      return
    }

    const ids = pendingRegistrations.map(reg => reg.id)
    const response = await request.put('/api/user/judge/registrations/batch-reject', ids)

    if (response.code === 200) {
      ElMessage.success(response.message || `已拒绝 ${pendingRegistrations.length} 个报名申请`)
      selectedRegistrations.value = []
      // 重新加载数据
      await loadRegistrations()
    } else {
      ElMessage.error(response.message || '批量操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量审核拒绝失败:', error)
      ElMessage.error('批量操作失败')
    }
  }
}

const viewDetails = (registration) => {
  selectedRegistration.value = registration
  detailDialogVisible.value = true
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

const handleSelectionChange = (selection) => {
  selectedRegistrations.value = selection
}

onMounted(() => {
  loadSportsMeets()
  loadEvents()
  loadRegistrations()
})
</script>

<style scoped>
.registration-review {
  padding: 0;
  background: linear-gradient(135deg, #F8FAFC 0%, #E2E8F0 50%, #CBD5E1 100%);
  min-height: 100vh;
}


.filters {
  background: white;
  padding: 24px 32px;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  margin-bottom: 32px;
  border: none;
}

.filter-form {
  margin: 0;
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 26px;
}

.filter-form .el-form-item {
  margin-bottom: 0;
  flex-shrink: 0;
  margin-right: 0;
}

.filter-form .el-form-item__label {
  color: #1F2937;
  font-weight: 600;
  min-width: 45px;
  font-size: 13px;
}

.filter-select {
  width: 145px;
}

.filter-input {
  width: 145px;
}

.status-select {
  width: 90px;
}

.query-btn {
  min-width: 70px;
}

.batch-btn {
  min-width: 85px;
}

.filter-form .el-select :deep(.el-input__wrapper) {
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
  height: 32px;
}

.filter-form .el-select :deep(.el-input__wrapper:hover) {
  border-color: #64748B;
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.15);
}

.filter-form .el-input :deep(.el-input__wrapper) {
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
  height: 32px;
}

.filter-form .el-input :deep(.el-input__wrapper:hover) {
  border-color: #64748B;
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.15);
}

.filter-form .el-button {
  border: none;
  border-radius: 10px;
  padding: 6px 12px;
  font-weight: 500;
  transition: all 0.3s ease;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
}

.filter-form .el-button--primary {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.25);
}

.filter-form .el-button--primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(100, 116, 139, 0.35);
}

.filter-form .el-button--success {
  background: linear-gradient(135deg, #10B981 0%, #059669 100%);
  box-shadow: 0 4px 15px rgba(16, 185, 129, 0.25);
}

.filter-form .el-button--success:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(16, 185, 129, 0.35);
}

.filter-form .el-button--danger {
  background: linear-gradient(135deg, #EF4444 0%, #DC2626 100%);
  box-shadow: 0 4px 15px rgba(239, 68, 68, 0.25);
}

.filter-form .el-button--danger:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(239, 68, 68, 0.35);
}

.filter-form .el-button:disabled {
  background: #E5E7EB;
  color: #9CA3AF;
  box-shadow: none;
  transform: none;
}

.filter-form .el-button:disabled:hover {
  transform: none;
  box-shadow: none;
}

/* 表格容器样式 */
.el-table {
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  overflow: hidden;
  border: none;
}

.el-table :deep(.el-table__header) {
  background: #F8FAFC;
}

.el-table :deep(.el-table__header th) {
  background: #F8FAFC;
  color: #1F2937;
  font-weight: 600;
  border-bottom: 1px solid #E5E7EB;
}

.el-table :deep(.el-table__body td) {
  padding: 16px;
  border-bottom: 1px solid #F0F2F5;
  color: #4B5563;
}

.el-table :deep(.el-table__body tr:hover) {
  background: #F9FAFB;
}

/* 修复选择框对齐问题 */
.el-table :deep(.el-table__header .el-checkbox) {
  vertical-align: middle;
  display: flex;
  align-items: center;
  justify-content: center;
}

.el-table :deep(.el-table__body .el-checkbox) {
  vertical-align: middle;
  display: flex;
  align-items: center;
  justify-content: center;
}

.el-table :deep(.el-table__header .el-table-column--selection .cell) {
  display: flex;
  align-items: center;
  justify-content: center;
  padding-left: 0;
  padding-right: 0;
}

.el-table :deep(.el-table__body .el-table-column--selection .cell) {
  display: flex;
  align-items: center;
  justify-content: center;
  padding-left: 0;
  padding-right: 0;
}

/* 操作列按钮容器样式 */
.action-buttons {
  display: flex;
  gap: 8px;
  align-items: center;
  justify-content: flex-start;
  flex-wrap: nowrap;
}

/* 表格内按钮样式 */
.el-table .el-button--success {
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

.el-table .el-button--success:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(16, 185, 129, 0.35);
}

.el-table .el-button--danger {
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

.el-table .el-button--danger:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(239, 68, 68, 0.35);
}

.el-table .el-button--info {
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  border: none;
  border-radius: 6px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.25);
  min-width: 60px;
  height: 28px;
  font-size: 12px;
  padding: 4px 8px;
}

.el-table .el-button--info:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(59, 130, 246, 0.35);
}

/* 分页样式 */
.pagination {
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

.pagination :deep(.el-pagination) {
  background: white;
  border-radius: 12px;
  padding: 8px 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.pagination :deep(.el-pagination__total) {
  color: #6B7280;
  font-weight: 500;
  margin-right: 16px;
}

.pagination :deep(.el-pagination__sizes) {
  margin-right: 16px;
}

.pagination :deep(.el-select .el-input__wrapper) {
  border-radius: 8px;
  min-width: 80px;
  border: 1px solid #D1D5DB;
  background: white;
}

.pagination :deep(.el-select .el-input__inner) {
  color: #374151;
  font-size: 13px;
}

.pagination :deep(.el-pager li) {
  border-radius: 8px;
  margin: 0 2px;
  min-width: 32px;
  height: 32px;
  line-height: 30px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.pagination :deep(.el-pager li.active) {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(100, 116, 139, 0.3);
}

.pagination :deep(.el-pager li:hover:not(.active)) {
  background: #F3F4F6;
  color: #64748B;
  transform: translateY(-1px);
}

.pagination :deep(.btn-prev),
.pagination :deep(.btn-next) {
  border-radius: 8px;
  min-width: 32px;
  height: 32px;
  background: white;
  border: 1px solid #D1D5DB;
  transition: all 0.3s ease;
}

.pagination :deep(.btn-prev:hover),
.pagination :deep(.btn-next:hover) {
  background: #F3F4F6;
  border-color: #64748B;
  color: #64748B;
  transform: translateY(-1px);
}

.pagination :deep(.el-pagination__jump) {
  margin-left: 16px;
}

.pagination :deep(.el-pagination__jump .el-input__wrapper) {
  border-radius: 8px;
  min-width: 50px;
  border: 1px solid #D1D5DB;
  background: white;
}

.pagination :deep(.el-pagination__jump .el-input__inner) {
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

:deep(.el-tag--danger) {
  background: linear-gradient(135deg, #EF4444 0%, #DC2626 100%);
  color: white;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .filters {
    padding: 20px 24px;
  }

  .filter-form {
    flex-direction: column;
    align-items: stretch;
    gap: 12px;
  }

  .filter-form .el-form-item {
    width: 100%;
  }

  .filter-select,
  .filter-input,
  .status-select,
  .query-btn,
  .batch-btn {
    width: 100%;
  }

  .pagination {
    padding: 16px 24px;
  }

  .pagination :deep(.el-pagination) {
    padding: 6px 12px;
  }

  .pagination :deep(.el-pagination__total),
  .pagination :deep(.el-pagination__sizes),
  .pagination :deep(.el-pagination__jump) {
    margin-right: 8px;
    margin-left: 8px;
  }
}

@media (max-width: 1024px) {
  .filter-form {
    gap: 10px;
  }

  .filter-select {
    width: 140px;
  }

  .filter-input {
    width: 140px;
  }

  .status-select {
    width: 90px;
  }

  .query-btn {
    min-width: 60px;
  }

  .batch-btn {
    min-width: 80px;
  }

  .filter-form .el-form-item__label {
    min-width: 45px;
    font-size: 13px;
  }
}

@media (max-width: 1200px) {
  .filter-form {
    gap: 11px;
  }

  .filter-select {
    width: 150px;
  }

  .filter-input {
    width: 150px;
  }

  .status-select {
    width: 95px;
  }
}
</style>