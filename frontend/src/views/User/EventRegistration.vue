<template>
  <div class="event-registration">
    <h2>赛事报名</h2>

    <div class="filter-bar">
      <el-select v-model="filterType" placeholder="选择赛事类型" clearable style="width: 150px; margin-right: 10px;">
        <el-option label="全部" value="" />
        <el-option label="田径" value="田径" />
        <el-option label="球类" value="球类" />
        <el-option label="游泳" value="游泳" />
        <el-option label="其他" value="其他" />
      </el-select>
      <el-button type="primary" @click="loadEvents">查询</el-button>
    </div>

    <el-row :gutter="20">
      <el-col :span="8" v-for="event in filteredEvents" :key="event.id">
        <el-card class="event-card" :body-style="{ padding: '20px' }">
          <h3>{{ event.name }}</h3>
          <div class="event-info">
            <p><strong>类型：</strong>{{ event.type }}</p>
            <p><strong>地点：</strong>{{ event.location }}</p>
            <p><strong>时间：</strong>{{ formatDateTime(event.startTime) }}</p>
            <p><strong>状态：</strong>
              <el-tag :type="getStatusType(event.status)">
                {{ getStatusText(event.status) }}
              </el-tag>
            </p>
            <p><strong>描述：</strong>{{ event.description || '暂无描述' }}</p>
          </div>
          <div class="event-actions">
            <el-button
              type="primary"
              size="small"
              :disabled="isRegistered(event.id) || event.status !== 'upcoming'"
              @click="registerEvent(event)"
            >
              {{ isRegistered(event.id) ? '已报名' : '立即报名' }}
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 我的报名 -->
    <el-divider content-position="left">我的报名</el-divider>
    <el-table :data="myRegistrations" style="width: 100%">
      <el-table-column prop="eventName" label="赛事名称" />
      <el-table-column prop="type" label="类型" />
      <el-table-column prop="startTime" label="开始时间">
        <template #default="scope">
          {{ formatDateTime(scope.row.startTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="报名状态">
        <template #default="scope">
          <el-tag :type="getRegistrationStatusType(scope.row.registrationStatus)">
            {{ getRegistrationStatusText(scope.row.registrationStatus) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120">
        <template #default="scope">
          <el-button
            size="small"
            type="danger"
            :disabled="scope.row.registrationStatus === 'approved'"
            @click="cancelRegistration(scope.row)"
          >
            取消报名
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

interface Event {
  id: number
  name: string
  description: string
  type: string
  location: string
  maxParticipants: number
  startTime: string
  endTime: string
  status: string
}

interface Registration {
  id: number
  eventId: number
  eventName: string
  type: string
  startTime: string
  registrationStatus: string
}

const userStore = useUserStore()
const events = ref<Event[]>([])
const myRegistrations = ref<Registration[]>([])
const filterType = ref('')

const filteredEvents = computed(() => {
  if (!filterType.value) {
    return events.value
  }
  return events.value.filter(event => event.type === filterType.value)
})

const loadEvents = async () => {
  try {
    const response = await request.get('/api/user/events')
    events.value = response.data
  } catch (error) {
    ElMessage.error('加载赛事列表失败')
  }
}

const loadMyRegistrations = async () => {
  try {
    const response = await request.get(`/api/user/registrations?userId=${userStore.user?.id}`)
    myRegistrations.value = response.data
  } catch (error) {
    ElMessage.error('加载我的报名失败')
  }
}

const isRegistered = (eventId: number) => {
  return myRegistrations.value.some(reg => reg.eventId === eventId)
}

const registerEvent = async (event: Event) => {
  try {
    await ElMessageBox.confirm(`确定要报名参加 ${event.name} 吗？`, '确认报名', {
      type: 'info'
    })

    await request.post('/api/user/registrations', {
      userId: userStore.user?.id,
      eventId: event.id
    })

    ElMessage.success('报名成功')
    loadMyRegistrations()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('报名失败')
    }
  }
}

const cancelRegistration = async (registration: Registration) => {
  try {
    await ElMessageBox.confirm('确定要取消报名吗？', '确认取消', {
      type: 'warning'
    })

    await request.delete(`/api/user/registrations/${registration.id}`)
    ElMessage.success('取消报名成功')
    loadMyRegistrations()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('取消报名失败')
    }
  }
}

const formatDateTime = (dateTime: string) => {
  return new Date(dateTime).toLocaleString()
}

const getStatusType = (status: string) => {
  const typeMap: { [key: string]: string } = {
    upcoming: 'info',
    ongoing: 'warning',
    completed: 'success',
    cancelled: 'danger'
  }
  return typeMap[status] || 'info'
}

const getStatusText = (status: string) => {
  const textMap: { [key: string]: string } = {
    upcoming: '即将开始',
    ongoing: '进行中',
    completed: '已完成',
    cancelled: '已取消'
  }
  return textMap[status] || status
}

const getRegistrationStatusType = (status: string) => {
  const typeMap: { [key: string]: string } = {
    pending: 'warning',
    approved: 'success',
    rejected: 'danger'
  }
  return typeMap[status] || 'info'
}

const getRegistrationStatusText = (status: string) => {
  const textMap: { [key: string]: string } = {
    pending: '待审核',
    approved: '已通过',
    rejected: '已拒绝'
  }
  return textMap[status] || status
}

onMounted(() => {
  loadEvents()
  loadMyRegistrations()
})
</script>

<style scoped>
.event-registration h2 {
  margin-bottom: 20px;
  color: #303133;
}

.filter-bar {
  margin-bottom: 20px;
  display: flex;
  align-items: center;
}

.event-card {
  margin-bottom: 20px;
  transition: transform 0.2s;
}

.event-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
}

.event-card h3 {
  margin: 0 0 15px 0;
  color: #303133;
  font-size: 18px;
}

.event-info p {
  margin: 8px 0;
  color: #606266;
  font-size: 14px;
}

.event-actions {
  margin-top: 15px;
  text-align: right;
}
</style>