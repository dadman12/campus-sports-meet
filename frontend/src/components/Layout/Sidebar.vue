<template>
  <div class="sidebar">
    <!-- Logo区域 -->
    <div class="sidebar-header">
      <div class="logo">
        <span class="logo-text">校园运动会</span>
        <span class="logo-subtitle">管理系统</span>
      </div>
    </div>

    <!-- 导航菜单 -->
    <div class="sidebar-menu">
      <el-menu
        :default-active="activeMenu"
        :collapse="false"
        router
        background-color="transparent"
        text-color="rgba(255, 255, 255, 0.9)"
        active-text-color="#ffffff"
        unique-opened
      >
        <!-- 管理员菜单 -->
        <template v-if="userStore.user?.role === 'admin'">
          <el-menu-item index="/admin/dashboard">
            <el-icon><House /></el-icon>
            <span>首页</span>
          </el-menu-item>

          <el-sub-menu index="sports-management">
            <template #title>
              <el-icon><Trophy /></el-icon>
              <span>运动会管理</span>
            </template>
            <el-menu-item index="/admin/sports-meets">
              <el-icon><Management /></el-icon>
              <span>运动会列表</span>
            </el-menu-item>
            <el-menu-item index="/admin/event-types">
              <el-icon><Collection /></el-icon>
              <span>赛事类型管理</span>
            </el-menu-item>
            <el-menu-item index="/admin/events">
              <el-icon><Calendar /></el-icon>
              <span>项目管理</span>
            </el-menu-item>
          </el-sub-menu>

          <el-menu-item index="/admin/registrations">
            <el-icon><Document /></el-icon>
            <span>报名管理</span>
          </el-menu-item>

          <el-menu-item index="/admin/results">
            <el-icon><Medal /></el-icon>
            <span>成绩管理</span>
          </el-menu-item>

          <el-menu-item index="/admin/users">
            <el-icon><User /></el-icon>
            <span>用户管理</span>
          </el-menu-item>

  
          </template>

        <!-- 裁判员菜单 -->
        <template v-else-if="userStore.user?.role === 'judge'">
          <el-menu-item index="/judge/dashboard">
            <el-icon><House /></el-icon>
            <span>工作台</span>
          </el-menu-item>

          <el-menu-item index="/judge/events">
            <el-icon><Calendar /></el-icon>
            <span>负责项目</span>
          </el-menu-item>

          <el-menu-item index="/judge/registrations">
            <el-icon><Document /></el-icon>
            <span>报名审核</span>
          </el-menu-item>

          <el-menu-item index="/judge/results">
            <el-icon><Medal /></el-icon>
            <span>成绩录入</span>
          </el-menu-item>

          <el-menu-item index="/judge/profile">
            <el-icon><User /></el-icon>
            <span>个人信息</span>
          </el-menu-item>
        </template>

        <!-- 运动员菜单 -->
        <template v-else-if="userStore.user?.role === 'athlete'">
          <el-menu-item index="/athlete/dashboard">
            <el-icon><House /></el-icon>
            <span>个人中心</span>
          </el-menu-item>

          <el-menu-item index="/athlete/sports-meets">
            <el-icon><Trophy /></el-icon>
            <span>运动会列表</span>
          </el-menu-item>

          <el-menu-item index="/athlete/registrations">
            <el-icon><Document /></el-icon>
            <span>我的报名</span>
          </el-menu-item>

          <el-menu-item index="/athlete/results">
            <el-icon><Medal /></el-icon>
            <span>我的成绩</span>
          </el-menu-item>

          <el-menu-item index="/athlete/profile">
            <el-icon><User /></el-icon>
            <span>个人信息</span>
          </el-menu-item>
        </template>
      </el-menu>
    </div>

    <!-- 底部用户信息 -->
    <div class="sidebar-footer">
      <div class="user-info">
        <el-avatar :size="32" :src="userAvatar">
          {{ userStore.user?.name?.charAt(0) }}
        </el-avatar>
        <div class="user-details">
          <div class="user-name">{{ userStore.user?.name }}</div>
          <div class="user-role">{{ getRoleName(userStore.user?.role) }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { useUserStore } from '@/stores/user'
import {
  House,
  Trophy,
  Medal,
  User,
  Document,
  Calendar,
  Management,
  DataAnalysis,
  Collection
} from '@element-plus/icons-vue'

const route = useRoute()
const userStore = useUserStore()

const activeMenu = computed(() => route.path)
const userAvatar = computed(() => {
  return userStore.user?.avatar || ''
})

const getRoleName = (role?: string) => {
  const roleMap: Record<string, string> = {
    admin: '管理员',
    judge: '裁判员',
    athlete: '运动员'
  }
  return roleMap[role || ''] || '未知'
}
</script>

<style scoped>
.sidebar {
  width: 260px;
  height: 100vh;
  background: linear-gradient(135deg, #1976D2 0%, #1565C0 100%);
  display: flex;
  flex-direction: column;
  position: relative;
  box-shadow: 4px 0 20px rgba(25, 118, 210, 0.2);
  backdrop-filter: blur(10px);
  animation: slideInFromLeft 0.5s ease-out;
}

@keyframes slideInFromLeft {
  from {
    opacity: 0;
    transform: translateX(-30px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.sidebar-header {
  padding: 24px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.15);
  backdrop-filter: blur(10px);
}

.logo {
  text-align: center;
  position: relative;
}

.logo-text {
  display: block;
  color: #ffffff;
  font-size: 22px;
  font-weight: 700;
  margin-bottom: 6px;
  letter-spacing: 1px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.logo-subtitle {
  display: block;
  color: rgba(255, 255, 255, 0.8);
  font-size: 13px;
  font-weight: 400;
  letter-spacing: 0.5px;
}

.sidebar-menu {
  flex: 1;
  overflow-y: auto;
}

.sidebar-menu :deep(.el-menu) {
  border: none;
  background: transparent;
}

.sidebar-menu :deep(.el-menu-item),
.sidebar-menu :deep(.el-sub-menu__title) {
  height: 54px;
  line-height: 54px;
  color: rgba(255, 255, 255, 0.9);
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  transition: all 0.3s ease;
  border-radius: 0;
  position: relative;
  font-weight: 500;
}

.sidebar-menu :deep(.el-menu-item .el-icon),
.sidebar-menu :deep(.el-sub-menu__title .el-icon) {
  margin-right: 12px;
  font-size: 18px;
  transition: all 0.3s ease;
}

.sidebar-menu :deep(.el-menu-item:hover .el-icon),
.sidebar-menu :deep(.el-sub-menu__title:hover .el-icon) {
  transform: scale(1.1);
}

.sidebar-menu :deep(.el-menu-item.is-active .el-icon) {
  transform: scale(1.15);
  filter: drop-shadow(0 2px 4px rgba(255, 255, 255, 0.3));
}

.sidebar-menu :deep(.el-menu-item:hover),
.sidebar-menu :deep(.el-sub-menu__title:hover) {
  background-color: rgba(255, 255, 255, 0.1);
  color: #ffffff;
  transform: translateX(2px);
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, rgba(255, 255, 255, 0.2) 0%, rgba(255, 255, 255, 0.1) 100%);
  color: #ffffff;
  border-right: 4px solid #ffffff;
  font-weight: 600;
  box-shadow: inset 0 0 20px rgba(255, 255, 255, 0.05);
}

.sidebar-menu :deep(.el-sub-menu .el-menu-item) {
  background-color: rgba(0, 0, 0, 0.15);
  padding-left: 60px !important;
  height: 48px;
  line-height: 48px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.85);
}

.sidebar-menu :deep(.el-sub-menu .el-menu-item:hover) {
  background-color: rgba(255, 255, 255, 0.15);
  color: #ffffff;
}

.sidebar-menu :deep(.el-sub-menu .el-menu-item.is-active) {
  background: linear-gradient(90deg, rgba(255, 255, 255, 0.25) 0%, rgba(255, 255, 255, 0.15) 100%);
  color: #ffffff;
}

.sidebar-menu :deep(.el-sub-menu__title .el-sub-menu__icon-arrow) {
  transition: transform 0.3s ease;
  color: rgba(255, 255, 255, 0.7);
}

.sidebar-menu :deep(.el-sub-menu.is-opened .el-sub-menu__title .el-sub-menu__icon-arrow) {
  transform: rotateZ(180deg);
  color: #ffffff;
}

.sidebar-menu :deep(.el-sub-menu .el-menu) {
  background-color: transparent;
  animation: slideDown 0.3s ease-out;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.sidebar-footer {
  padding: 24px 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.15);
  background: rgba(0, 0, 0, 0.15);
  backdrop-filter: blur(10px);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 12px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  transition: all 0.3s ease;
}

.user-info:hover {
  background: rgba(255, 255, 255, 0.15);
  transform: translateY(-1px);
}

.user-details {
  flex: 1;
  min-width: 0;
}

.user-name {
  color: #ffffff;
  font-size: 15px;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.1);
}

.user-role {
  color: rgba(255, 255, 255, 0.8);
  font-size: 12px;
  margin-top: 3px;
  font-weight: 400;
}

/* 滚动条样式 */
.sidebar-menu::-webkit-scrollbar {
  width: 6px;
}

.sidebar-menu::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 3px;
}

.sidebar-menu::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.25);
  border-radius: 3px;
  transition: all 0.3s ease;
}

.sidebar-menu::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.4);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .sidebar {
    width: 200px;
  }

  .logo-text {
    font-size: 16px;
  }

  .logo-subtitle {
    font-size: 10px;
  }
}
</style>