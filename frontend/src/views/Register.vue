<template>
  <div class="register-container">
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

    <div class="register-card">
      <div class="card-header">
        <div class="logo-section">
          <div class="logo-circle">
            <svg viewBox="0 0 24 24" fill="none" xmlns="http://www.w3.org/2000/svg">
              <path d="M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <circle cx="9" cy="7" r="4" stroke="currentColor" stroke-width="2"/>
              <path d="M22 21v-2a4 4 0 0 0-3-3.87" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              <path d="M16 3.13a4 4 0 0 1 0 7.75" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            </svg>
          </div>
        </div>
        <h1 class="system-title">用户注册</h1>
        <p class="system-subtitle">加入校园运动会</p>
        <div class="divider"></div>
      </div>

      <div class="form-section">
        <h3 class="welcome-text">创建账户</h3>
        <el-form :model="registerForm" :rules="rules" ref="formRef" class="register-form">
          <el-form-item prop="username">
            <el-input
              v-model="registerForm.username"
              placeholder="请输入用户名"
              prefix-icon="User"
              size="large"
              class="custom-input"
            />
          </el-form-item>

          <el-form-item prop="name">
            <el-input
              v-model="registerForm.name"
              placeholder="请输入真实姓名"
              prefix-icon="Avatar"
              size="large"
              class="custom-input"
            />
          </el-form-item>

          <el-form-item prop="email">
            <el-input
              v-model="registerForm.email"
              placeholder="请输入邮箱地址"
              prefix-icon="Message"
              size="large"
              class="custom-input"
            />
          </el-form-item>

          <el-form-item prop="phone">
            <el-input
              v-model="registerForm.phone"
              placeholder="请输入手机号码（可选）"
              prefix-icon="Phone"
              size="large"
              class="custom-input"
            />
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="registerForm.password"
              type="password"
              placeholder="请输入密码"
              prefix-icon="Lock"
              size="large"
              show-password
              class="custom-input"
            />
          </el-form-item>

          <el-form-item prop="confirmPassword">
            <el-input
              v-model="registerForm.confirmPassword"
              type="password"
              placeholder="请确认密码"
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
              class="register-button"
              :loading="loading"
              @click="handleRegister"
            >
              <span v-if="!loading">注册</span>
              <span v-else>注册中...</span>
            </el-button>
          </el-form-item>

          <el-form-item>
            <div class="login-link" style="position: relative; z-index: 1;">
              已有账户？
              <span class="link" @click="goToLogin">立即登录</span>
            </div>
          </el-form-item>
        </el-form>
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
import request from '@/utils/request'

const router = useRouter()
const formRef = ref<FormInstance>()
const loading = ref(false)

const registerForm = reactive({
  username: '',
  name: '',
  email: '',
  phone: '',
  password: '',
  confirmPassword: ''
})

// 验证密码是否一致
const validateConfirmPassword = (rule: any, value: any, callback: any) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== registerForm.password) {
    callback(new Error('两次输入密码不一致'))
  } else {
    callback()
  }
}

// 验证邮箱格式
const validateEmail = (rule: any, value: any, callback: any) => {
  if (value === '') {
    callback(new Error('请输入邮箱地址'))
  } else {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
    if (!emailRegex.test(value)) {
      callback(new Error('请输入正确的邮箱格式'))
    } else {
      callback()
    }
  }
}

// 验证手机号格式（可选）
const validatePhone = (rule: any, value: any, callback: any) => {
  if (value === '') {
    callback() // 手机号为空时跳过验证
  } else {
    const phoneRegex = /^1[3-9]\d{9}$/
    if (!phoneRegex.test(value)) {
      callback(new Error('请输入正确的手机号格式'))
    } else {
      callback()
    }
  }
}

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' },
    { min: 2, max: 10, message: '姓名长度在 2 到 10 个字符', trigger: 'blur' }
  ],
  email: [
    { validator: validateEmail, trigger: 'blur' }
  ],
  phone: [
    { validator: validatePhone, trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const handleRegister = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      loading.value = true
      try {
        const response = await request.post('/api/auth/register', {
          username: registerForm.username,
          name: registerForm.name,
          email: registerForm.email,
          phone: registerForm.phone || null,
          password: registerForm.password
        })

        ElMessage.success('注册成功！')

        // 注册成功后跳转到登录页面
        setTimeout(() => {
          router.push('/login')
        }, 1500)

      } catch (error: any) {
        const errorMessage = error.response?.data?.message || '注册失败，请稍后重试'
        ElMessage.error(errorMessage)
      } finally {
        loading.value = false
      }
    }
  })
}

const goToLogin = () => {
  router.push('/login')
}
</script>

<style scoped>
.register-container {
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background-image: url('@/assets/images/aaa.jpg');
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  overflow: hidden;
}

.register-container::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: linear-gradient(135deg, rgba(255, 255, 255, 0.8) 0%, rgba(255, 255, 255, 0.6) 100%);
  z-index: 1;
}

/* 运动装饰元素 */
.sports-decoration {
  position: absolute;
  top: 10%;
  left: 5%;
  opacity: 0.08;
  pointer-events: none;
  z-index: 2;
}

.track-line {
  width: 200px;
  height: 200px;
  border: 3px solid rgba(25, 118, 210, 0.3);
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
  border: 2px solid rgba(25, 118, 210, 0.2);
  border-radius: 50%;
}

.sports-icon {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 80px;
  height: 80px;
  color: rgba(25, 118, 210, 0.4);
}

/* 注册卡片 */
.register-card {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  border-radius: 24px;
  box-shadow:
    0 10px 40px rgba(0, 0, 0, 0.1),
    0 0 0 1px rgba(255, 255, 255, 0.1);
  width: 500px;
  overflow: hidden;
  animation: slideUp 0.6s ease-out;
  z-index: 3;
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
  background: linear-gradient(135deg, #1976D2 0%, #1565C0 100%);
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

.register-form {
  margin-bottom: 0;
}

.custom-input {
  margin-bottom: 16px;
}

.custom-input :deep(.el-input__wrapper) {
  border-radius: 12px;
  padding: 16px 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  border: 1px solid #E5E7EB;
  transition: all 0.3s ease;
}

.custom-input :deep(.el-input__wrapper:hover) {
  border-color: #1976D2;
  box-shadow: 0 4px 12px rgba(25, 118, 210, 0.15);
}

.custom-input :deep(.el-input__wrapper.is-focus) {
  border-color: #1976D2;
  box-shadow: 0 0 0 3px rgba(25, 118, 210, 0.1);
}

.custom-input :deep(.el-input__inner) {
  font-size: 16px;
  color: #374151;
}

.custom-input :deep(.el-input__inner::placeholder) {
  color: #9CA3AF;
}

.register-button {
  width: 100%;
  height: 50px;
  border-radius: 12px;
  background: linear-gradient(135deg, #1976D2 0%, #1565C0 100%);
  border: none;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: 0.5px;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(25, 118, 210, 0.25);
}

.register-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(25, 118, 210, 0.35);
}

.register-button:active {
  transform: translateY(0);
}

.login-link {
  text-align: center;
  color: #6B7280;
  font-size: 14px;
}

.link {
  color: #1976D2;
  text-decoration: none;
  font-weight: 600;
  margin-left: 4px;
  transition: color 0.3s ease;
  cursor: pointer;
}

.link:hover {
  color: #1565C0;
}

/* 底部装饰 */
.bottom-decoration {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 120px;
  overflow: hidden;
  opacity: 0.15;
  pointer-events: none;
  z-index: 2;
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
    rgba(25, 118, 210, 0.1) 20px,
    rgba(25, 118, 210, 0.1) 40px
  );
  transform: skewY(-3deg);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .register-card {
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
  .register-container::before {
    background: linear-gradient(135deg, rgba(17, 24, 39, 0.8) 0%, rgba(17, 24, 39, 0.9) 100%);
  }

  .register-card {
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

  .login-link {
    color: #9CA3AF;
  }
}
</style>