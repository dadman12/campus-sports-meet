<template>
  <div class="layout">
    <!-- 移动端顶部导航栏（包含侧栏内容） -->
    <div class="mobile-header" v-if="userStore.isLoggedIn && isMobile">
      <div class="mobile-header-top">
        <div class="logo">
          <span class="logo-text">校园运动会</span>
          <span class="logo-subtitle">管理系统</span>
        </div>
        <el-button
          :icon="menuIcon"
          text
          @click="toggleMobileMenu"
          class="menu-toggle"
        />
      </div>
      <div class="mobile-menu" v-show="mobileMenuOpen">
        <el-menu
          :default-active="activeMenu"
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
    </div>

    <!-- 桌面端侧边栏 -->
    <Sidebar v-if="userStore.isLoggedIn && !isMobile" />

    <!-- 主内容区 -->
    <div class="main-content" :class="{ 'full-width': !userStore.isLoggedIn, 'mobile-content': isMobile }">
      <!-- 桌面端顶部导航栏 -->
      <Header v-if="userStore.isLoggedIn && !isMobile" />

      <!-- 内容区域 -->
      <div class="content-area">
        <router-view />
      </div>
    </div>

    <!-- AI悬浮按钮 -->
    <AIFloatButton v-if="userStore.isLoggedIn" />
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref, computed, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import Header from './Header.vue'
import Sidebar from './Sidebar.vue'
import AIFloatButton from '@/components/AIFloatButton.vue'
import { useUserStore } from '@/stores/user'
import {
  House,
  Trophy,
  Medal,
  User,
  Document,
  Calendar,
  Management,
  Collection,
  Menu,
  Close
} from '@element-plus/icons-vue'

const userStore = useUserStore()
const route = useRoute()
const isMobile = ref(window.innerWidth <= 768)
const mobileMenuOpen = ref(false)

const activeMenu = computed(() => route.path)

const menuIcon = computed(() => mobileMenuOpen.value ? Close : Menu)

const toggleMobileMenu = () => {
  mobileMenuOpen.value = !mobileMenuOpen.value
}

const handleResize = () => {
  isMobile.value = window.innerWidth <= 768
  if (!isMobile.value) {
    mobileMenuOpen.value = false
  }
}

onMounted(() => {
  userStore.initUser()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.layout {
  display: flex;
  height: 100vh;
  background-color: transparent;
  font-family: 'Microsoft YaHei', 'PingFang SC', sans-serif;
}

/* 移动端顶部导航栏 */
.mobile-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  background: linear-gradient(135deg, #1976D2 0%, #1565C0 100%);
  box-shadow: 0 4px 20px rgba(25, 118, 210, 0.2);
  backdrop-filter: blur(10px);
}

.mobile-header-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.15);
}

.mobile-header .logo {
  text-align: center;
  flex: 1;
}

.mobile-header .logo-text {
  display: block;
  color: #ffffff;
  font-size: 18px;
  font-weight: 700;
  letter-spacing: 1px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.mobile-header .logo-subtitle {
  display: block;
  color: rgba(255, 255, 255, 0.8);
  font-size: 11px;
  font-weight: 400;
  letter-spacing: 0.5px;
}

.menu-toggle {
  font-size: 20px;
  color: #ffffff;
  padding: 8px;
  border-radius: 8px;
  transition: all 0.3s ease;
  background: rgba(255, 255, 255, 0.1);
}

.menu-toggle:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: scale(1.05);
}

.mobile-menu {
  background: linear-gradient(135deg, #1976D2 0%, #1565C0 100%);
  max-height: 400px;
  overflow-y: auto;
  animation: slideDown 0.3s ease-out;
}

.mobile-menu :deep(.el-menu) {
  border: none;
  background: transparent;
}

.mobile-menu :deep(.el-menu-item),
.mobile-menu :deep(.el-sub-menu__title) {
  height: 48px;
  line-height: 48px;
  color: rgba(255, 255, 255, 0.9);
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  transition: all 0.3s ease;
  border-radius: 0;
  position: relative;
  font-weight: 500;
}

.mobile-menu :deep(.el-menu-item .el-icon),
.mobile-menu :deep(.el-sub-menu__title .el-icon) {
  margin-right: 12px;
  font-size: 16px;
  transition: all 0.3s ease;
}

.mobile-menu :deep(.el-menu-item:hover),
.mobile-menu :deep(.el-sub-menu__title:hover) {
  background-color: rgba(255, 255, 255, 0.1);
  color: #ffffff;
  transform: translateX(2px);
}

.mobile-menu :deep(.el-menu-item.is-active) {
  background: linear-gradient(90deg, rgba(255, 255, 255, 0.2) 0%, rgba(255, 255, 255, 0.1) 100%);
  color: #ffffff;
  border-left: 4px solid #ffffff;
  font-weight: 600;
  box-shadow: inset 0 0 20px rgba(255, 255, 255, 0.05);
}

.mobile-menu :deep(.el-sub-menu .el-menu-item) {
  background-color: rgba(0, 0, 0, 0.15);
  padding-left: 60px !important;
  height: 44px;
  line-height: 44px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.85);
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.main-content.full-width {
  margin-left: 0;
}

.main-content.mobile-content {
  margin-top: 60px;
  height: calc(100vh - 60px);
}

.content-area {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
  background: rgba(255, 255, 255, 0.7);
  backdrop-filter: blur(10px);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .content-area {
    padding: 16px;
  }
}

/* 滚动条样式 */
.content-area::-webkit-scrollbar {
  width: 6px;
}

.content-area::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.3);
  border-radius: 3px;
}

.content-area::-webkit-scrollbar-thumb {
  background: rgba(25, 118, 210, 0.4);
  border-radius: 3px;
}

.content-area::-webkit-scrollbar-thumb:hover {
  background: rgba(25, 118, 210, 0.6);
}

/* 动画效果 */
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
</style>