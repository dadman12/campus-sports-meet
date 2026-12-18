<template>
  <div class="header">
    <!-- 左侧工具栏 -->
    <div class="header-left">
      <el-button
        :icon="Expand"
        text
        @click="toggleSidebar"
        class="sidebar-toggle"
      />
      <div class="breadcrumb">
        <el-breadcrumb separator="/">
          <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
          <el-breadcrumb-item v-if="currentRoute.meta.title">
            {{ currentRoute.meta.title }}
          </el-breadcrumb-item>
        </el-breadcrumb>
      </div>
    </div>

    <!-- 右侧操作栏 -->
    <div class="header-right">
      <!-- 用户菜单 -->
      <el-dropdown v-if="userStore.isLoggedIn" @command="handleCommand">
        <div class="user-profile">
          <el-avatar :size="32" :src="userAvatar">
            {{ userStore.user?.name?.charAt(0) }}
          </el-avatar>
          <div class="user-info">
            <div class="user-name">{{ userStore.user?.name }}</div>
            <div class="user-role">{{ getRoleName(userStore.user?.role) }}</div>
          </div>
          <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
        </div>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item v-if="userStore.user?.role !== 'admin'" command="profile">
              <el-icon><User /></el-icon>
              个人信息
            </el-dropdown-item>
            <el-dropdown-item divided command="logout">
              <el-icon><SwitchButton /></el-icon>
              退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </div>

  </template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import {
  Expand,
  User,
  SwitchButton,
  ArrowDown
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const currentRoute = computed(() => route)
const userAvatar = computed(() => userStore.user?.avatar || '')

const getRoleName = (role?: string) => {
  const roleMap: Record<string, string> = {
    admin: '管理员',
    judge: '裁判员',
    athlete: '运动员'
  }
  return roleMap[role || ''] || '未知'
}

const toggleSidebar = () => {
  // 触发侧边栏折叠事件
  window.dispatchEvent(new CustomEvent('toggle-sidebar'))
}


const handleCommand = (command: string) => {
  switch (command) {
    case 'profile':
      // 根据用户角色跳转到相应的个人信息页面
      if (userStore.user?.role === 'athlete') {
        router.push('/athlete/profile')
      } else if (userStore.user?.role === 'judge') {
        router.push('/judge/profile')
      } else if (userStore.user?.role === 'admin') {
        router.push('/admin/profile')
      } else {
        router.push('/profile')
      }
      break
    case 'logout':
      handleLogout()
      break
  }
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 70px;
  padding: 0 32px;
  background: linear-gradient(90deg, rgba(255, 255, 255, 0.95) 0%, rgba(255, 255, 255, 0.9) 100%);
  border-bottom: 1px solid rgba(25, 118, 210, 0.15);
  box-shadow: 0 4px 20px rgba(25, 118, 210, 0.1);
  backdrop-filter: blur(10px);
  position: relative;
  z-index: 100;
  animation: slideInFromTop 0.6s ease-out;
}

@keyframes slideInFromTop {
  from {
    opacity: 0;
    transform: translateY(-20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.header-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.sidebar-toggle {
  font-size: 20px;
  color: #1976D2;
  padding: 8px;
  border-radius: 8px;
  transition: all 0.3s ease;
  background: rgba(25, 118, 210, 0.08);
}

.sidebar-toggle:hover {
  background: rgba(25, 118, 210, 0.15);
  color: #1565C0;
  transform: scale(1.05);
}

.breadcrumb {
  font-size: 14px;
  font-weight: 500;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.user-profile {
  display: flex;
  align-items: center;
  gap: 14px;
  cursor: pointer;
  padding: 10px 16px;
  border-radius: 12px;
  transition: all 0.3s ease;
  background: linear-gradient(135deg, rgba(25, 118, 210, 0.05) 0%, rgba(25, 118, 210, 0.08) 100%);
  border: 1px solid rgba(25, 118, 210, 0.1);
  position: relative;
  overflow: hidden;
}

.user-profile::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s ease;
}

.user-profile:hover::before {
  left: 100%;
}

.user-profile:hover {
  background: linear-gradient(135deg, rgba(25, 118, 210, 0.1) 0%, rgba(25, 118, 210, 0.15) 100%);
  border-color: rgba(25, 118, 210, 0.2);
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(25, 118, 210, 0.15);
}

.user-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.user-name {
  font-size: 15px;
  font-weight: 600;
  color: #1F2937;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  text-shadow: 0 1px 2px rgba(0, 0, 0, 0.02);
}

.user-role {
  font-size: 12px;
  color: #1976D2;
  margin-top: 3px;
  font-weight: 500;
}

.dropdown-icon {
  color: #1976D2;
  font-size: 14px;
  transition: all 0.3s ease;
  opacity: 0.8;
}

.user-profile:hover .dropdown-icon {
  transform: rotate(180deg);
  opacity: 1;
  color: #1565C0;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .header {
    padding: 0 24px;
  }

  .breadcrumb {
    font-size: 13px;
  }
}

@media (max-width: 768px) {
  .header {
    height: 64px;
    padding: 0 16px;
  }

  .header-left {
    gap: 12px;
  }

  .sidebar-toggle {
    font-size: 18px;
    padding: 6px;
  }

  .breadcrumb {
    font-size: 12px;
  }

  .header-right {
    gap: 12px;
  }

  .user-profile {
    padding: 8px 12px;
    gap: 10px;
  }

  .user-info {
    display: none;
  }
}

@media (max-width: 480px) {
  .header {
    padding: 0 12px;
  }

  .breadcrumb {
    display: none;
  }
}

/* Element Plus 样式覆盖 */
:deep(.el-breadcrumb__item) {
  font-size: 13px;
  font-weight: 500;
}

:deep(.el-breadcrumb__item .el-breadcrumb__inner) {
  color: #1976D2;
  transition: color 0.3s ease;
}

:deep(.el-breadcrumb__item .el-breadcrumb__inner:hover) {
  color: #1565C0;
}

:deep(.el-breadcrumb__item:last-child .el-breadcrumb__inner) {
  color: #1F2937;
  font-weight: 600;
}

:deep(.el-avatar) {
  border: 2px solid rgba(25, 118, 210, 0.2);
  transition: all 0.3s ease;
}

.user-profile:hover :deep(.el-avatar) {
  border-color: rgba(25, 118, 210, 0.3);
  transform: scale(1.05);
}

:deep(.el-dropdown-menu) {
  border-radius: 12px;
  box-shadow: 0 8px 30px rgba(25, 118, 210, 0.15);
  border: 1px solid rgba(25, 118, 210, 0.1);
  padding: 8px;
  margin-top: 8px;
}

:deep(.el-dropdown-menu__item) {
  border-radius: 8px;
  padding: 10px 16px;
  transition: all 0.3s ease;
  margin-bottom: 4px;
  font-weight: 500;
}

:deep(.el-dropdown-menu__item:hover) {
  background: linear-gradient(135deg, rgba(25, 118, 210, 0.05) 0%, rgba(25, 118, 210, 0.08) 100%);
  color: #1565C0;
  transform: translateX(4px);
}

:deep(.el-dropdown-menu__item i) {
  margin-right: 8px;
  color: #1976D2;
  transition: color 0.3s ease;
}

:deep(.el-dropdown-menu__item:hover i) {
  color: #1565C0;
}
</style>