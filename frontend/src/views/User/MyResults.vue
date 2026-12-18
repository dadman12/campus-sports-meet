<template>
  <div class="my-results">
    <h2>我的成绩</h2>

    <el-table :data="results" style="width: 100%" v-if="results.length > 0">
      <el-table-column prop="eventName" label="赛事名称" />
      <el-table-column prop="type" label="类型" />
      <el-table-column prop="rank" label="排名" width="100">
        <template #default="scope">
          <span v-if="scope.row.rank" class="rank-badge" :class="getRankClass(scope.row.rank)">
            {{ getRankText(scope.row.rank) }}
          </span>
          <span v-else>-</span>
        </template>
      </el-table-column>
      <el-table-column prop="score" label="得分/成绩" />
      <el-table-column prop="performance" label="表现" />
      <el-table-column prop="recordTime" label="记录时间">
        <template #default="scope">
          {{ formatDateTime(scope.row.recordTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态">
        <template #default="scope">
          <el-tag :type="scope.row.status === 'confirmed' ? 'success' : 'warning'">
            {{ scope.row.status === 'confirmed' ? '已确认' : '待确认' }}
          </el-tag>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-else description="暂无成绩记录" />

    <div class="statistics" v-if="results.length > 0">
      <el-divider content-position="left">成绩统计</el-divider>
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-number">{{ results.length }}</div>
              <div class="stat-label">参赛次数</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-number">{{ firstPlaceCount }}</div>
              <div class="stat-label">第一名</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-number">{{ topThreeCount }}</div>
              <div class="stat-label">前三名</div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-number">{{ confirmedCount }}</div>
              <div class="stat-label">已确认成绩</div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

interface Result {
  id: number
  eventId: number
  eventName: string
  type: string
  rank: number
  score: string
  performance: string
  recordTime: string
  status: string
}

const userStore = useUserStore()
const results = ref<Result[]>([])

const firstPlaceCount = computed(() => {
  return results.value.filter(result => result.rank === 1).length
})

const topThreeCount = computed(() => {
  return results.value.filter(result => result.rank && result.rank <= 3).length
})

const confirmedCount = computed(() => {
  return results.value.filter(result => result.status === 'confirmed').length
})

const loadResults = async () => {
  try {
    const response = await request.get(`/api/user/results?userId=${userStore.user?.id}`)
    results.value = response.data
  } catch (error) {
    ElMessage.error('加载成绩失败')
  }
}

const formatDateTime = (dateTime: string) => {
  return new Date(dateTime).toLocaleString()
}

const getRankClass = (rank: number) => {
  if (rank === 1) return 'rank-first'
  if (rank === 2) return 'rank-second'
  if (rank === 3) return 'rank-third'
  return 'rank-normal'
}

const getRankText = (rank: number) => {
  if (rank === 1) return '🥇 第一名'
  if (rank === 2) return '🥈 第二名'
  if (rank === 3) return '🥉 第三名'
  return `第${rank}名`
}

onMounted(() => {
  loadResults()
})
</script>

<style scoped>
.my-results h2 {
  margin-bottom: 20px;
  color: #303133;
}

.statistics {
  margin-top: 30px;
}

.stat-card {
  text-align: center;
}

.stat-content {
  padding: 20px 0;
}

.stat-number {
  font-size: 32px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 8px;
}

.stat-label {
  font-size: 14px;
  color: #606266;
}

.rank-badge {
  display: inline-block;
  padding: 4px 8px;
  border-radius: 4px;
  font-weight: bold;
  font-size: 12px;
}

.rank-first {
  background-color: #fff3cd;
  color: #856404;
  border: 1px solid #ffeaa7;
}

.rank-second {
  background-color: #e2e3e5;
  color: #383d41;
  border: 1px solid #d6d8db;
}

.rank-third {
  background-color: #fbe9e7;
  color: #795548;
  border: 1px solid #ffccbc;
}

.rank-normal {
  background-color: #f8f9fa;
  color: #6c757d;
  border: 1px solid #dee2e6;
}
</style>