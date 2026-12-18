<template>
  <div class="registration-management">
    <div class="header">
      <h2>我的报名</h2>
      <div class="header-actions">
        <el-select
          v-model="selectedSportsMeet"
          placeholder="选择运动会"
          @change="loadEvents"
          class="sports-meet-select"
          style="min-width: 280px;"
          popper-class="sports-meet-dropdown"
        >
          <el-option
            v-for="meet in sportsMeets"
            :key="meet.id"
            :label="meet.name"
            :value="meet.id"
          />
        </el-select>
      </div>
    </div>

    <!-- 项目列表 -->
    <div v-if="selectedSportsMeet" class="events-section">
      <h3>可选项目</h3>
      <div class="table-container">
        <el-table
          v-loading="eventsLoading"
          :data="paginatedEvents"
          style="width: 100%"
          border
          min-width="800px"
        >
        <el-table-column prop="name" label="项目名称" min-width="120" />
        <el-table-column prop="eventType" label="项目类型" min-width="80" />
        <el-table-column prop="location" label="比赛地点" min-width="100" />
        <el-table-column prop="eventTime" label="比赛时间" min-width="140">
          <template #default="{ row }">
            {{ formatDateTime(row.eventTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="maxParticipants" label="最大人数" min-width="80" />
        <el-table-column prop="currentRegistrations" label="已报名" min-width="80" />
        <el-table-column prop="registrationEnd" label="报名截止" min-width="140">
          <template #default="{ row }">
            {{ formatDateTime(row.registrationEnd) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="100">
          <template #default="{ row }">
            <el-button
              type="primary"
              size="small"
              @click="registerForEvent(row)"
              :disabled="!canRegister(row)"
            >
              {{ canRegister(row) ? '报名' : '不可报名' }}
            </el-button>
          </template>
        </el-table-column>
          </el-table>
      </div>
      </div>

      <!-- 分页组件 -->
      <div v-if="availableEvents.length > 10" class="pagination-wrapper">
        <el-pagination
          v-model:current-page="eventsCurrentPage"
          v-model:page-size="eventsPageSize"
          :page-sizes="[10, 20, 50]"
          :total="availableEvents.length"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleEventsSizeChange"
          @current-change="handleEventsCurrentChange"
          class="events-pagination"
        />
      </div>
    </div>

    <!-- 我的报名记录 -->
    <div class="my-registrations">
      <h3>我的报名记录</h3>

      <div class="filters">
        <el-form :inline="true" :model="filters" class="filter-form">
          <el-form-item label="运动会">
            <el-select
              v-model="filters.sportsMeetId"
              placeholder="全部"
              clearable
              class="filter-sports-meet-select"
              popper-class="filter-sports-meet-dropdown"
              style="min-width: 200px;"
            >
              <el-option
                v-for="meet in sportsMeets"
                :key="meet.id"
                :label="meet.name"
                :value="meet.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select
              v-model="filters.status"
              placeholder="全部"
              clearable
              class="filter-status-select"
              popper-class="filter-status-dropdown"
              style="min-width: 120px;"
            >
              <el-option label="待审核" value="PENDING" />
              <el-option label="已通过" value="APPROVED" />
              <el-option label="已拒绝" value="REJECTED" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="loadRegistrations">查询</el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="table-container">
        <el-table
          v-loading="registrationsLoading"
          :data="registrations"
          style="width: 100%"
          border
          min-width="800px"
        >
        <el-table-column prop="sportsMeetName" label="运动会" min-width="120" />
        <el-table-column prop="eventName" label="项目" min-width="120" />
        <el-table-column prop="eventType" label="项目类型" min-width="80" />
        <el-table-column prop="eventTime" label="比赛时间" min-width="140">
          <template #default="{ row }">
            {{ formatDateTime(row.eventTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="registrationTime" label="报名时间" min-width="140">
          <template #default="{ row }">
            {{ formatDateTime(row.registrationTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" min-width="80">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" min-width="120">
          <template #default="{ row }">
            <el-button
              v-if="row.status === 'PENDING'"
              type="danger"
              size="small"
              @click="cancelRegistration(row)"
            >
              取消报名
            </el-button>
            <el-button
              v-if="row.status === 'APPROVED'"
              type="info"
              size="small"
              @click="viewEventDetails(row)"
            >
              项目详情
            </el-button>
            <el-button
              v-if="row.status === 'REJECTED'"
              type="warning"
              size="small"
              @click="cancelRegistration(row)"
            >
              取消报名
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 报名对话框 -->
    <el-dialog v-model="registerDialogVisible" title="项目报名" width="50%">
      <el-form :model="registrationForm" :rules="formRules" ref="formRef" label-width="100px">
        <el-form-item label="项目名称">
          <el-input :value="selectedEvent?.name" disabled />
        </el-form-item>
        <el-form-item label="比赛时间">
          <el-input :value="formatDateTime(selectedEvent?.eventTime)" disabled />
        </el-form-item>
        <el-form-item label="比赛地点">
          <el-input :value="selectedEvent?.location" disabled />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="registrationForm.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="备注" prop="remarks">
          <el-input
            v-model="registrationForm.remarks"
            type="textarea"
            :rows="3"
            placeholder="可选，如特殊需求说明"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="registerDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitRegistration">确认报名</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import request from '@/utils/request'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const eventsLoading = ref(false)
const registrationsLoading = ref(false)
const sportsMeets = ref([])
const availableEvents = ref([])
const registrations = ref([])
const selectedSportsMeet = ref(null)
const selectedEvent = ref(null)
const registerDialogVisible = ref(false)
const formRef = ref()

// 分页相关变量
const eventsCurrentPage = ref(1)
const eventsPageSize = ref(10)

const filters = reactive({
  sportsMeetId: null,
  status: null
})

const registrationForm = reactive({
  phone: '',
  remarks: ''
})

const formRules = {
  phone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号码', trigger: 'blur' }
  ]
}

const loadSportsMeets = async () => {
  try {
    const response = await request.get('/api/sports-meets')

    if (response.code === 200 && response.data) {
      sportsMeets.value = response.data
    } else {
      ElMessage.error(response.message || '加载运动会列表失败')
    }

    // 如果URL中有sportsMeetId参数，自动选择
    if (route.query.sportsMeetId) {
      selectedSportsMeet.value = parseInt(route.query.sportsMeetId)
      await loadEvents()
    }
  } catch (error) {
    console.error('加载运动会列表失败:', error)
    ElMessage.error('加载运动会列表失败')
  }
}

const loadEvents = async () => {
  if (!selectedSportsMeet.value) return

  eventsLoading.value = true
  resetEventsPagination() // 重置分页
  try {
    const response = await request.get(`/api/events/sports-meet/${selectedSportsMeet.value}`)

    if (response.code === 200 && response.data) {
      // 为每个事件获取当前报名人数
      const eventsWithRegistration = await Promise.all(
        response.data.map(async (event) => {
          try {
            const registrationResponse = await request.get(`/api/registrations/event/${event.id}/count/approved`)
            const currentRegistrations = registrationResponse.code === 200 ? registrationResponse.data : 0

            return {
              ...event,
              eventType: event.type,
              location: event.location || '待定',
              eventTime: event.eventTime || new Date().toISOString(),
              maxParticipants: event.maxParticipants || 50,
              currentRegistrations: currentRegistrations,
              registrationEnd: event.registrationEnd || new Date().toISOString()
            }
          } catch (error) {
            console.error('获取项目报名人数失败:', error)
            return {
              ...event,
              eventType: event.type,
              location: event.location || '待定',
              eventTime: event.eventTime || new Date().toISOString(),
              maxParticipants: event.maxParticipants || 50,
              currentRegistrations: 0,
              registrationEnd: event.registrationEnd || new Date().toISOString()
            }
          }
        })
      )

      availableEvents.value = eventsWithRegistration
    } else {
      ElMessage.error(response.message || '加载项目列表失败')
      availableEvents.value = []
    }
  } catch (error) {
    console.error('加载项目列表失败:', error)
    ElMessage.error('加载项目列表失败')
    availableEvents.value = []
  } finally {
    eventsLoading.value = false
  }
}

const loadRegistrations = async () => {
  registrationsLoading.value = true
  try {
    // 获取当前用户ID（这里假设从用户存储中获取，实际应用中需要根据具体情况调整）
    const userStore = useUserStore()
    const userId = userStore.user?.id || 1 // 临时使用用户ID为1

    const response = await request.get(`/api/registrations/user/${userId}`)

    if (response.code === 200 && response.data) {
      // 为每个报名记录获取详细信息
      const registrationDetails = await Promise.all(
        response.data.map(async (registration) => {
          try {
            // 先获取项目信息
            const eventResponse = await request.get(`/api/events/${registration.event?.id || registration.eventId}`)
            const event = eventResponse.data

            // 安全地获取运动会信息
            const sportsMeetId = event?.sportsMeet?.id
            const sportsMeetName = event?.sportsMeet?.name || '未知运动会'

            return {
              id: registration.id,
              sportsMeetId: sportsMeetId,
              sportsMeetName: sportsMeetName,
              eventId: event?.id || registration.eventId,
              eventName: event?.name || '未知项目',
              eventType: event?.type || '未分类',
              eventTime: event?.eventTime || new Date().toISOString(),
              registrationTime: registration.createdAt || new Date().toISOString(),
              status: registration.status || 'PENDING'
            }
          } catch (error) {
            console.error('获取报名详情失败:', error)
            return {
              id: registration.id,
              sportsMeetId: null,
              sportsMeetName: '未知运动会',
              eventId: registration.eventId,
              eventName: '未知项目',
              eventType: '未分类',
              eventTime: new Date().toISOString(),
              registrationTime: registration.createdAt || new Date().toISOString(),
              status: registration.status || 'PENDING'
            }
          }
        })
      )

      // 应用过滤器
      let filteredData = registrationDetails
      if (filters.sportsMeetId) {
        filteredData = filteredData.filter(reg => reg.sportsMeetId === filters.sportsMeetId)
      }
      if (filters.status) {
        filteredData = filteredData.filter(reg => reg.status === filters.status)
      }

      registrations.value = filteredData
    } else {
      ElMessage.error(response.message || '加载报名记录失败')
      registrations.value = []
    }
  } catch (error) {
    console.error('加载报名记录失败:', error)
    ElMessage.error('加载报名记录失败')
    registrations.value = []
  } finally {
    registrationsLoading.value = false
  }
}

const registerForEvent = (event) => {
  selectedEvent.value = event
  registrationForm.phone = ''
  registrationForm.remarks = ''
  registerDialogVisible.value = true
}

const submitRegistration = async () => {
  if (!formRef.value) return

  try {
    await formRef.value.validate()

    // 检查是否已报名该项目
    const alreadyRegistered = registrations.value.some(
      reg => reg.eventId === selectedEvent.value.id && reg.status !== 'REJECTED'
    )

    if (alreadyRegistered) {
      ElMessage.warning('您已报名该项目，请勿重复报名')
      return
    }

    // 获取当前用户ID
    const userStore = useUserStore()
    const userId = userStore.user?.id || 1

    // 提交报名到后端
    const registrationData = {
      user: { id: userId },
      sportsMeet: { id: selectedSportsMeet.value },
      event: { id: selectedEvent.value.id },
      phone: registrationForm.phone,
      remarks: registrationForm.remarks,
      status: 'PENDING'
    }

    const response = await request.post('/api/registrations', registrationData)

    if (response.code === 200 && response.data) {
      // 更新本地报名记录
      const newRegistration = {
        id: response.data.id,
        sportsMeetId: selectedSportsMeet.value,
        sportsMeetName: sportsMeets.value.find(m => m.id === selectedSportsMeet.value)?.name,
        eventId: selectedEvent.value.id,
        eventName: selectedEvent.value.name,
        eventType: selectedEvent.value.eventType,
        eventTime: selectedEvent.value.eventTime,
        registrationTime: response.data.createdAt || new Date().toISOString(),
        status: 'PENDING'
      }

      registrations.value.unshift(newRegistration)

      // 更新项目的当前报名数
      selectedEvent.value.currentRegistrations++

      ElMessage.success('报名申请已提交，请等待审核')
      registerDialogVisible.value = false
    } else {
      ElMessage.error(response.message || '报名失败')
    }
  } catch (error) {
    console.error('报名失败:', error)
    ElMessage.error('报名失败，请稍后重试')
  }
}

const cancelRegistration = async (registration) => {
  try {
    const isPending = registration.status === 'PENDING'
    const confirmText = isPending ? '确定要取消这个待审核的报名申请吗？' : '确定要取消这条已拒绝的报名记录吗？'
    const titleText = isPending ? '确认取消报名' : '确认取消记录'

    await ElMessageBox.confirm(confirmText, titleText, {
      type: 'warning'
    })

    // 调用后端API删除报名记录
    const response = await request.delete(`/api/registrations/${registration.id}`)

    if (response.code === 200) {
      const index = registrations.value.findIndex(reg => reg.id === registration.id)
      if (index !== -1) {
        registrations.value.splice(index, 1)
      }

      // 更新项目的当前报名数
      const event = availableEvents.value.find(e => e.id === registration.eventId)
      if (event) {
        event.currentRegistrations--
      }

      ElMessage.success('报名已取消')
    } else {
      ElMessage.error(response.message || '取消失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消报名失败:', error)
      ElMessage.error('取消失败，请稍后重试')
    }
  }
}

const viewEventDetails = (registration) => {
  ElMessage.info('项目详情功能开发中...')
}


const canRegister = (event) => {
  const now = new Date()
  const regEnd = new Date(event.registrationEnd)

  return event.currentRegistrations < event.maxParticipants && now <= regEnd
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

const formatDateTime = (dateTimeString) => {
  if (!dateTimeString) return ''
  return new Date(dateTimeString).toLocaleString('zh-CN')
}

// 计算属性：分页后的项目列表
const paginatedEvents = computed(() => {
  const start = (eventsCurrentPage.value - 1) * eventsPageSize.value
  const end = start + eventsPageSize.value
  return availableEvents.value.slice(start, end)
})

// 分页事件处理
const handleEventsSizeChange = (val) => {
  eventsPageSize.value = val
  eventsCurrentPage.value = 1
}

const handleEventsCurrentChange = (val) => {
  eventsCurrentPage.value = val
}

// 重置分页
const resetEventsPagination = () => {
  eventsCurrentPage.value = 1
  eventsPageSize.value = 10
}

onMounted(() => {
  loadSportsMeets()
  loadRegistrations()
})
</script>

<style scoped>
.registration-management {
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

.header-actions {
  display: flex;
  gap: 16px;
}

.header-actions .el-select {
  border-radius: 12px;
}

.header-actions .el-select :deep(.el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
  min-width: 500px;
  background: white;
  padding: 12px 16px;
  height: auto;
}

.header-actions .el-select :deep(.el-input__inner) {
  color: #1F2937 !important;
  font-size: 15px;
  font-weight: 500;
  line-height: 1.6;
  padding: 4px 0;
  background: transparent !important;
  border: none !important;
  height: auto !important;
}

.header-actions .el-select.is-focus :deep(.el-input__inner) {
  color: #1F2937 !important;
}

.header-actions .el-select :deep(.el-select__selected-item) {
  color: #1F2937 !important;
  font-size: 15px;
  font-weight: 500;
}

.header-actions .el-select :deep(.el-select__placeholder) {
  color: #9CA3AF !important;
  font-size: 15px;
}

.header-actions .el-select :deep(.el-input__wrapper:hover) {
  border-color: #64748B;
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.15);
}

/* 下拉列表样式 */
.header-actions .el-select :deep(.el-select-dropdown) {
  border-radius: 12px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
  border: 1px solid #e4e7ed;
  background: white;
  min-width: 500px;
  max-width: 600px;
}

.header-actions .el-select :deep(.el-select-dropdown__item) {
  padding: 12px 16px;
  font-size: 14px;
  color: #1F2937;
  border-radius: 8px;
  margin: 4px 8px;
  transition: all 0.3s ease;
}

.header-actions .el-select :deep(.el-select-dropdown__item:hover) {
  background: linear-gradient(135deg, #F8FAFC 0%, #E2E8F0 100%);
  color: #64748B;
  transform: translateX(4px);
}

.header-actions .el-select :deep(.el-select-dropdown__item.selected) {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  color: white;
  font-weight: 600;
}

.header-actions .el-button {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  border: none;
  border-radius: 12px;
  padding: 12px 24px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.25);
}

.header-actions .el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(100, 116, 139, 0.35);
}

.events-section,
.my-registrations {
  margin-bottom: 32px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  overflow: hidden;
  border: none;
}

.events-section h3,
.my-registrations h3 {
  margin: 0;
  padding: 24px 32px;
  color: white;
  font-size: 18px;
  font-weight: 600;
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

.table-container {
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
  margin: 0;
}

.events-section .el-table, .my-registrations .el-table {
  border-radius: 0;
  border: none;
  margin: 0;
}

.events-section .el-table :deep(.el-table__header),
.my-registrations .el-table :deep(.el-table__header) {
  background: #F8FAFC;
}

.events-section .el-table :deep(.el-table__header th),
.my-registrations .el-table :deep(.el-table__header th) {
  background: #F8FAFC;
  color: #1F2937;
  font-weight: 600;
  border-bottom: 1px solid #E5E7EB;
}

.events-section .el-table :deep(.el-table__body td),
.my-registrations .el-table :deep(.el-table__body td) {
  padding: 16px;
  border-bottom: 1px solid #F0F2F5;
  color: #4B5563;
}

.events-section .el-table :deep(.el-table__body tr:hover),
.my-registrations .el-table :deep(.el-table__body tr:hover) {
  background: #F9FAFB;
}

.filters {
  background: #F8FAFC;
  padding: 32px;
  border-radius: 0;
  margin-bottom: 0;
  border-bottom: 1px solid #E5E7EB;
}

.filter-form {
  margin: 0;
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.filter-form .el-form-item {
  margin-bottom: 0;
  flex: 1;
  min-width: 200px;
}

/* 分页样式 */
.pagination-wrapper {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 24px 32px;
  background: #FAFBFC;
  border-top: 1px solid #E5E7EB;
}

.events-pagination {
  background: white;
  border-radius: 12px;
  padding: 8px 16px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.events-pagination :deep(.el-pagination__total) {
  color: #6B7280;
  font-weight: 500;
  margin-right: 16px;
}

.events-pagination :deep(.el-pagination__sizes) {
  margin-right: 16px;
}

.events-pagination :deep(.el-select .el-input__wrapper) {
  border-radius: 8px;
  min-width: 80px;
  border: 1px solid #D1D5DB;
  background: white;
}

.events-pagination :deep(.el-select .el-input__inner) {
  color: #374151;
  font-size: 13px;
}

.events-pagination :deep(.el-pager li) {
  border-radius: 8px;
  margin: 0 2px;
  min-width: 32px;
  height: 32px;
  line-height: 30px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.events-pagination :deep(.el-pager li.active) {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  color: white;
  box-shadow: 0 2px 8px rgba(100, 116, 139, 0.3);
}

.events-pagination :deep(.el-pager li:hover:not(.active)) {
  background: #F3F4F6;
  color: #64748B;
  transform: translateY(-1px);
}

.events-pagination :deep(.btn-prev),
.events-pagination :deep(.btn-next) {
  border-radius: 8px;
  min-width: 32px;
  height: 32px;
  background: white;
  border: 1px solid #D1D5DB;
  transition: all 0.3s ease;
}

.events-pagination :deep(.btn-prev:hover),
.events-pagination :deep(.btn-next:hover) {
  background: #F3F4F6;
  border-color: #64748B;
  color: #64748B;
  transform: translateY(-1px);
}

.events-pagination :deep(.el-pagination__jump) {
  margin-left: 16px;
}

.events-pagination :deep(.el-pagination__jump .el-input__wrapper) {
  border-radius: 8px;
  min-width: 50px;
  border: 1px solid #D1D5DB;
  background: white;
}

.events-pagination :deep(.el-pagination__jump .el-input__inner) {
  color: #374151;
  font-size: 13px;
  text-align: center;
}

.filter-form .el-form-item__label {
  color: #1F2937;
  font-weight: 600;
}

.filter-form .el-select {
  border-radius: 12px;
}

.filter-form .el-select :deep(.el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
  min-width: 160px;
}

.filter-form .el-select :deep(.el-input__wrapper:hover) {
  border-color: #64748B;
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.15);
}

.filter-form .el-button {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  border: none;
  border-radius: 12px;
  padding: 12px 20px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.25);
}

.filter-form .el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(100, 116, 139, 0.35);
}

.filter-form .el-button:not(.el-button--primary) {
  background: white;
  border: 1px solid #e4e7ed;
  color: #606266;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.filter-form .el-button:not(.el-button--primary):hover {
  border-color: #64748B;
  color: #64748B;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.15);
}

/* 表格按钮样式 */
.events-section .el-button--primary,
.my-registrations .el-button--primary {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  border: none;
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(100, 116, 139, 0.25);
}

.events-section .el-button--primary:hover,
.my-registrations .el-button--primary:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.35);
}

.events-section .el-button--danger,
.my-registrations .el-button--danger {
  background: linear-gradient(135deg, #EF4444 0%, #DC2626 100%);
  border: none;
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(239, 68, 68, 0.25);
}

.events-section .el-button--danger:hover,
.my-registrations .el-button--danger:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(239, 68, 68, 0.35);
}

.events-section .el-button--warning,
.my-registrations .el-button--warning {
  background: linear-gradient(135deg, #F59E0B 0%, #D97706 100%);
  border: none;
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(245, 158, 11, 0.25);
}

.events-section .el-button--warning:hover,
.my-registrations .el-button--warning:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(245, 158, 11, 0.35);
}

.events-section .el-button--info,
.my-registrations .el-button--info {
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  border: none;
  border-radius: 8px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(59, 130, 246, 0.25);
}

.events-section .el-button--info:hover,
.my-registrations .el-button--info:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(59, 130, 246, 0.35);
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

:deep(.el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
}

:deep(.el-input__wrapper:hover) {
  border-color: #64748B;
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.15);
}

:deep(.el-textarea__inner) {
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
}

:deep(.el-textarea__inner:hover) {
  border-color: #64748B;
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.15);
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
  .header {
    flex-direction: column;
    gap: 16px;
    padding: 20px;
  }

  .header h2 {
    font-size: 20px;
  }

  .header-actions {
    width: 100%;
    flex-direction: column;
  }

  .header-actions .el-select :deep(.el-input__wrapper) {
    min-width: auto;
  }

  .events-section h3,
  .my-registrations h3 {
    padding: 16px 20px;
    font-size: 16px;
  }

  .filters {
    padding: 20px;
  }

  .filter-form {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-form .el-form-item {
    margin-bottom: 12px;
    width: 100%;
  }

  .filter-form .el-button {
    width: 100%;
    margin-top: 8px;
  }

  /* 表格响应式调整 */
  .table-container {
    overflow-x: auto;
    -webkit-overflow-scrolling: touch;
  }

  /* 分页响应式调整 */
  .pagination-wrapper {
    padding: 16px 20px;
  }

  .events-pagination {
    padding: 6px 12px;
    overflow-x: auto;
  }

  .events-pagination :deep(.el-pagination__total),
  .events-pagination :deep(.el-pagination__sizes),
  .events-pagination :deep(.el-pagination__jump) {
    margin-right: 8px;
    margin-left: 8px;
  }

  /* 按钮响应式调整 */
  .events-section .el-button,
  .my-registrations .el-button {
    width: 100%;
    margin-bottom: 4px;
  }
}
</style>

<style>
/* 全局样式确保下拉组件显示正常 */
.sports-meet-dropdown {
  min-width: 280px !important;
  max-width: 380px !important;
  background: white !important;
  border: 1px solid #e4e7ed !important;
  border-radius: 12px !important;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12) !important;
}

.sports-meet-dropdown .el-select-dropdown__item {
  padding: 10px 12px !important;
  font-size: 14px !important;
  color: #1F2937 !important;
  border-radius: 6px !important;
  margin: 2px 6px !important;
  transition: all 0.3s ease !important;
  white-space: normal !important;
  word-wrap: break-word !important;
  line-height: 1.4 !important;
  height: auto !important;
  display: flex !important;
  align-items: center !important;
}

.sports-meet-dropdown .el-select-dropdown__item:hover {
  background: linear-gradient(135deg, #F8FAFC 0%, #E2E8F0 100%) !important;
  color: #64748B !important;
  transform: translateX(4px) !important;
}

.sports-meet-dropdown .el-select-dropdown__item.selected {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%) !important;
  color: white !important;
  font-weight: 600 !important;
}

/* 确保输入框内容可见 */
.sports-meet-select .el-input__inner {
  color: #1F2937 !important;
  font-size: 14px !important;
  font-weight: 500 !important;
  background: white !important;
  border: none !important;
  padding: 0 !important;
  height: auto !important;
  line-height: 1.4 !important;
}

.sports-meet-select .el-input__wrapper {
  background: white !important;
  border: 1px solid #e4e7ed !important;
  border-radius: 12px !important;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05) !important;
  min-width: 280px !important;
  padding: 8px 12px !important;
  transition: all 0.3s ease !important;
}

.sports-meet-select .el-input__wrapper:hover {
  border-color: #64748B !important;
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.15) !important;
}

.sports-meet-select.is-focus .el-input__wrapper {
  border-color: #64748B !important;
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.25) !important;
}

.sports-meet-select .el-select__selected-item {
  color: #1F2937 !important;
  font-size: 15px !important;
  font-weight: 500 !important;
}

.sports-meet-select .el-select__placeholder {
  color: #9CA3AF !important;
  font-size: 15px !important;
}

/* 筛选器下拉列表样式 */
.filter-sports-meet-dropdown {
  min-width: 200px !important;
  max-width: 280px !important;
  background: white !important;
  border: 1px solid #e4e7ed !important;
  border-radius: 8px !important;
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1) !important;
}

.filter-status-dropdown {
  min-width: 120px !important;
  max-width: 160px !important;
  background: white !important;
  border: 1px solid #e4e7ed !important;
  border-radius: 8px !important;
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.1) !important;
}

.filter-sports-meet-dropdown .el-select-dropdown__item,
.filter-status-dropdown .el-select-dropdown__item {
  padding: 8px 12px !important;
  font-size: 13px !important;
  color: #1F2937 !important;
  border-radius: 4px !important;
  margin: 2px 4px !important;
  transition: all 0.3s ease !important;
  white-space: normal !important;
  word-wrap: break-word !important;
  line-height: 1.4 !important;
  height: auto !important;
  display: flex !important;
  align-items: center !important;
}

.filter-sports-meet-dropdown .el-select-dropdown__item:hover,
.filter-status-dropdown .el-select-dropdown__item:hover {
  background: linear-gradient(135deg, #F8FAFC 0%, #E2E8F0 100%) !important;
  color: #64748B !important;
  transform: translateX(2px) !important;
}

.filter-sports-meet-dropdown .el-select-dropdown__item.selected,
.filter-status-dropdown .el-select-dropdown__item.selected {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%) !important;
  color: white !important;
  font-weight: 600 !important;
}

/* 筛选器输入框样式 */
.filter-sports-meet-select .el-input__inner,
.filter-status-select .el-input__inner {
  color: #1F2937 !important;
  font-size: 13px !important;
  font-weight: 500 !important;
  background: white !important;
  border: none !important;
  padding: 0 !important;
  height: auto !important;
  line-height: 1.4 !important;
}

.filter-sports-meet-select .el-input__wrapper {
  background: white !important;
  border: 1px solid #e4e7ed !important;
  border-radius: 8px !important;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.04) !important;
  min-width: 200px !important;
  padding: 6px 10px !important;
  transition: all 0.3s ease !important;
}

.filter-status-select .el-input__wrapper {
  background: white !important;
  border: 1px solid #e4e7ed !important;
  border-radius: 8px !important;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.04) !important;
  min-width: 120px !important;
  padding: 6px 10px !important;
  transition: all 0.3s ease !important;
}

.filter-sports-meet-select .el-input__wrapper:hover,
.filter-status-select .el-input__wrapper:hover {
  border-color: #64748B !important;
  box-shadow: 0 4px 10px rgba(100, 116, 139, 0.12) !important;
}

.filter-sports-meet-select.is-focus .el-input__wrapper,
.filter-status-select.is-focus .el-input__wrapper {
  border-color: #64748B !important;
  box-shadow: 0 4px 10px rgba(100, 116, 139, 0.18) !important;
}

.filter-sports-meet-select .el-select__selected-item,
.filter-status-select .el-select__selected-item {
  color: #1F2937 !important;
  font-size: 13px !important;
  font-weight: 500 !important;
}

.filter-sports-meet-select .el-select__placeholder,
.filter-status-select .el-select__placeholder {
  color: #9CA3AF !important;
  font-size: 13px !important;
}
</style>