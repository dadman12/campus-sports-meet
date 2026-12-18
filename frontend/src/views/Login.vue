<template>
  <div class="login-container">
    <div class="sports-decoration">
      <div class="track-line"></div>
      <div class="sports-icon">
        <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
          <path d="M12 2L2 7L12 12L22 7L12 2Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          <path d="M2 17L12 22L22 17" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          <path d="M2 12L12 17L22 12" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
        </svg>
      </div>
    </div>

    <div class="login-card">
      <div class="card-header">
        <div class="logo-section">
          <div class="logo-circle">
            <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M13 2L3 14H12L11 22L21 10H12L13 2Z" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
          </div>
        </div>
        <h1 class="system-title">校园运动会</h1>
        <p class="system-subtitle">管理系统</p>
        <div class="divider"></div>
      </div>

      <div class="form-section">
        <h3 class="welcome-text">欢迎登录</h3>
        <el-form :model="loginForm" :rules="rules" ref="formRef" class="login-form">
          <el-form-item prop="username">
            <el-input
              v-model="loginForm.username"
              placeholder="请输入用户名"
              prefix-icon="User"
              size="large"
              class="custom-input"
            />
          </el-form-item>
          <el-form-item prop="password">
            <el-input
              v-model="loginForm.password"
              type="password"
              placeholder="请输入密码"
              prefix-icon="Lock"
              size="large"
              show-password
              class="custom-input"
            />
          </el-form-item>
          <el-form-item>
            <el-button
              type="primary"
              size="large"
              class="login-button"
              :loading="loading"
              @click="handleLogin"
            >
              <span v-if="!loading">登录</span>
              <span v-else>登录中...</span>
            </el-button>
          </el-form-item>
        </el-form>

        <div class="register-link">
          还没有账户？
          <a href="/register" class="link" style="color: #64748B; text-decoration: none; font-weight: 600; margin-left: 4px; transition: color 0.3s ease;">立即注册</a>
        </div>
      </div>
    </div>

    <div class="bottom-decoration">
      <div class="wave-pattern"></div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref<FormInstance>()
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const response = await request.post('/api/auth/login', loginForm)
        if (!response.data?.token) throw new Error('登录失败')
        const { token, ...profile } = response.data
        sessionStorage.setItem('accessToken', token)
        userStore.setUser(profile)
        ElMessage.success('登录成功')

        // 根据角色跳转到对应的仪表板
        switch (response.data.role) {
          case 'admin':
            router.push('/admin/dashboard')
            break
          case 'judge':
            router.push('/judge/dashboard')
            break
          case 'athlete':
            router.push('/athlete/dashboard')
            break
          default:
            router.push('/user/dashboard')
        }
      } catch (error) {
        ElMessage.error('登录失败，请检查用户名和密码')
      } finally {
        loading.value = false
      }
    }
  })
}
</script>

<style scoped>
.login-container {
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-image: url('@/assets/images/aa.jpg');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  overflow: hidden;
}

/* 运动装饰元素 */
.sports-decoration {
  position: absolute;
  top: 10%;
  left: 5%;
  opacity: 0.05;
  pointer-events: none;
}

.track-line {
  width: 200px;
  height: 200px;
  border: 3px solid rgba(71, 85, 105, 0.2);
  border-radius: 50%;
  position: relative;
}

.track-line::before {
  content: '';
  position: absolute;
  top: -15px;
  left: -15px;
  right: -15px;
  bottom: -15px;
  border: 2px solid rgba(71, 85, 105, 0.15);
  border-radius: 50%;
}

.sports-icon {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 80px;
  height: 80px;
  color: rgba(71, 85, 105, 0.3);
}

/* 登录卡片 */
.login-card {
  background: rgb(255, 255, 255);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  box-shadow:
    0 10px 40px rgba(71, 85, 105, 0.144),
    0 0 0 1px rgba(71, 85, 105, 0.05);
  width: 450px;
  overflow: hidden;
  animation: slideUp 0.6s ease-out;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 卡片头部 */
.card-header {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  padding: 40px 30px 30px;
  text-align: center;
  position: relative;
}

.logo-section {
  margin-bottom: 20px;
}

.logo-circle {
  width: 80px;
  height: 80px;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  backdrop-filter: blur(10px);
  border: 2px solid rgba(255, 255, 255, 0.2);
}

.logo-circle svg {
  width: 40px;
  height: 40px;
  color: white;
}

.system-title {
  font-size: 28px;
  font-weight: 700;
  color: white;
  margin: 0 0 8px 0;
  letter-spacing: 1px;
}

.system-subtitle {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.8);
  margin: 0;
  font-weight: 300;
}

.divider {
  width: 60px;
  height: 3px;
  background: rgba(255, 255, 255, 0.3);
  margin: 20px auto 0;
  border-radius: 2px;
}

/* 表单区域 */
.form-section {
  padding: 40px 30px;
}

.welcome-text {
  font-size: 24px;
  font-weight: 600;
  color: #1F2937;
  text-align: center;
  margin: 0 0 30px 0;
}

.login-form {
  margin-bottom: 0;
}

.custom-input {
  margin-bottom: 20px;
}

.custom-input :deep(.el-input__wrapper) {
  border-radius: 12px;
  padding: 16px 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  border: 1px solid #E5E7EB;
  transition: all 0.3s ease;
}

.custom-input :deep(.el-input__wrapper:hover) {
  border-color: #64748B;
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.15);
}

.custom-input :deep(.el-input__wrapper.is-focus) {
  border-color: #64748B;
  box-shadow: 0 0 0 3px rgba(100, 116, 139, 0.1);
}

.custom-input :deep(.el-input__inner) {
  font-size: 16px;
  color: #374151;
}

.custom-input :deep(.el-input__inner::placeholder) {
  color: #9CA3AF;
}

.login-button {
  width: 100%;
  height: 50px;
  border-radius: 12px;
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  border: none;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 0.5px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.25);
}

.login-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(100, 116, 139, 0.35);
}

.login-button:active {
  transform: translateY(0);
}

.register-link {
  text-align: center;
  color: #6B7280;
  font-size: 14px;
  margin-top: 20px;
  position: relative;
  z-index: 1;
}

.link:hover {
  color: #475569 !important;
}

/* 底部装饰 */
.bottom-decoration {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 120px;
  overflow: hidden;
  opacity: 0.1;
  pointer-events: none;
}

.wave-pattern {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 100px;
  background: repeating-linear-gradient(
    90deg,
    transparent,
    transparent 20px,
    rgba(71, 85, 105, 0.05) 20px,
    rgba(71, 85, 105, 0.05) 40px
  );
  transform: skewY(-3deg);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .login-card {
    width: 90%;
    margin: 20px;
  }

  .card-header {
    padding: 30px 20px 25px;
  }

  .form-section {
    padding: 30px 20px;
  }

  .sports-decoration {
    display: none;
  }
}

/* 暗色主题适配 */
@media (prefers-color-scheme: dark) {
  .login-card {
    background: rgba(17, 24, 39, 0.95);
  }

  .welcome-text {
    color: #F9FAFB;
  }

  .custom-input :deep(.el-input__wrapper) {
    background: rgba(31, 41, 55, 0.5);
    border-color: #374151;
  }

  .custom-input :deep(.el-input__inner) {
    color: #F9FAFB;
  }
}
</style>