<template>
  <div class="profile">
    <el-row :gutter="20">
      <!-- 基本信息卡片 -->
      <el-col :span="24">
        <el-card class="profile-card">
          <template #header>
            <div class="card-header">
              <span>基本信息</span>
              <el-tag type="success">{{ userInfo.role === 'athlete' ? '运动员' : '用户' }}</el-tag>
            </div>
          </template>

          <el-form
            :model="userInfo"
            :rules="formRules"
            ref="profileForm"
            label-width="100px"
          >
            <el-row :gutter="20">
              <el-col :span="24" :sm="12">
                <el-form-item label="用户名" prop="username">
                  <el-input v-model="userInfo.username" />
                </el-form-item>
              </el-col>
              <el-col :span="24" :sm="12">
                <el-form-item label="学号" prop="student">
                  <el-input v-model="userInfo.student" placeholder="请输入学号" />
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="24" :sm="12">
                <el-form-item label="姓名" prop="name">
                  <el-input v-model="userInfo.name" />
                </el-form-item>
              </el-col>
              <el-col :span="24" :sm="12">
                <el-form-item label="性别" prop="gender">
                  <el-select v-model="userInfo.gender" style="width: 100%" placeholder="请选择性别">
                    <el-option label="男" value="男" />
                    <el-option label="女" value="女" />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="24" :sm="12">
                <el-form-item label="学院" prop="college">
                  <select v-model="userInfo.college" class="college-select">
                    <option value="">请选择学院</option>
                    <option value="计算机学院">计算机学院</option>
                    <option value="外国语学院">外国语学院</option>
                    <option value="经济学院">经济学院</option>
                    <option value="理学院">理学院</option>
                    <option value="工学院">工学院</option>
                    <option value="医学院">医学院</option>
                    <option value="艺术学院">艺术学院</option>
                    <option value="体育学院">体育学院</option>
                  </select>
                </el-form-item>
              </el-col>
              <el-col :span="24" :sm="12">
                <el-form-item label="联系方式" prop="contact">
                  <el-input v-model="userInfo.contact" placeholder="请输入手机号码" />
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item>
              <el-button type="primary" @click="saveProfile">保存修改</el-button>
              <el-button @click="resetForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <!-- 修改密码卡片 -->
      <el-col :span="24">
        <el-card class="profile-card">
          <template #header>
            <div class="card-header">
              <span>修改密码</span>
              <el-tag type="warning">安全设置</el-tag>
            </div>
          </template>

          <el-form
            :model="passwordForm"
            :rules="passwordRules"
            ref="passwordFormRef"
            label-width="100px"
          >
            <el-form-item label="原密码" prop="oldPassword">
              <el-input v-model="passwordForm.oldPassword" type="password" show-password placeholder="请输入原密码" />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="passwordForm.newPassword" type="password" show-password placeholder="请输入新密码" />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input v-model="passwordForm.confirmPassword" type="password" show-password placeholder="请再次输入新密码" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="updatePassword">确认修改</el-button>
              <el-button @click="resetPasswordForm">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/stores/user'
import request from '@/utils/request'

const userStore = useUserStore()
const profileForm = ref()
const passwordFormRef = ref()

const userInfo = reactive({
  id: null,
  username: '',
  student: '',
  name: '',
  gender: '',
  college: '',
  contact: '',
  role: 'athlete',
  avatar: '',
  createdAt: null,
  updatedAt: null
})

const originalUserInfo = ref({})

const passwordForm = reactive({
  password: '',
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const formRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
    name: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度在 2 到 20 个字符', trigger: 'blur' }
  ],
  gender: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ],
  college: [
    { required: true, message: '请选择学院', trigger: 'change' }
  ],
  contact: [
    { required: true, message: '请输入联系方式', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号码', trigger: 'blur' }
  ]
}

const passwordRules = {
  oldPassword: [
    { required: true, message: '请输入原密码', trigger: 'blur' }
  ],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value !== passwordForm.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const loadProfile = async () => {
  try {
    const currentUser = userStore.user
    if (currentUser) {
      // 直接使用store中的用户信息
      Object.assign(userInfo, currentUser)
      originalUserInfo.value = JSON.parse(JSON.stringify(currentUser))

      // 尝试从后端获取最新的用户信息（可选）
      if (currentUser.id) {
        try {
          const result = await request.get('/api/user/profile', {
            params: { userId: currentUser.id }
          })
          if (result && result.code === 200 && result.data) {
            // 处理字段名映射
            const userData = { ...result.data }
            // 如果后端返回的是student_id，映射为student
            if (userData.student_id && !userData.student) {
              userData.student = userData.student_id
            }
            Object.assign(userInfo, userData)
            originalUserInfo.value = JSON.parse(JSON.stringify(userData))
            // 更新store中的用户信息
            userStore.setUser(userData)
          }
        } catch (apiError) {
          console.warn('API调用失败，使用缓存数据:', apiError)
        }
      }
    }
  } catch (error) {
    console.error('加载个人信息失败:', error)
    ElMessage.error('加载个人信息失败，请刷新页面重试')
  }
}

const saveProfile = async () => {
  if (!profileForm.value) return

  try {
    await profileForm.value.validate()

    // 准备更新数据，不包含敏感信息
    const updateData = {
      id: userInfo.id,
      username: userInfo.username,
      name: userInfo.name,
      gender: userInfo.gender,
      college: userInfo.college,
      contact: userInfo.contact,
      role: userInfo.role,
      student: userInfo.student
    }

    // 调用API更新用户信息
    const result = await request.put('/api/user/profile', updateData)

    if (result && result.code === 200 && result.data) {
      Object.assign(userInfo, result.data)
      originalUserInfo.value = JSON.parse(JSON.stringify(result.data))
      userStore.setUser(result.data)

      ElMessage.success('个人信息保存成功')
    } else {
      throw new Error(result?.message || '保存失败')
    }
  } catch (error) {
    console.error('保存个人信息失败:', error)
    ElMessage.error('保存失败，请重试')
  }
}

const resetForm = () => {
  Object.assign(userInfo, JSON.parse(JSON.stringify(originalUserInfo.value)))
}

const resetPasswordForm = () => {
  passwordForm.oldPassword = ''
  passwordForm.newPassword = ''
  passwordForm.confirmPassword = ''
  if (passwordFormRef.value) {
    passwordFormRef.value.clearValidate()
  }
}

const updatePassword = async () => {
  if (!passwordFormRef.value) return

  try {
    await passwordFormRef.value.validate()

    const result = await request.put('/api/user/change-password', {
      userId: userInfo.id,
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })

    if (result && result.code === 200) {
      ElMessage.success('密码修改成功')
      resetPasswordForm()
    } else {
      throw new Error(result?.message || '密码修改失败')
    }
  } catch (error) {
    console.error('密码修改失败:', error)
    ElMessage.error(error.message || '密码修改失败，请重试')
  }
}


const getRoleDisplayName = (role) => {
  const roleMap = {
    'admin': '管理员',
    'judge': '裁判员',
    'athlete': '运动员'
  }
  return roleMap[role] || '用户'
}

const getRoleTagType = (role) => {
  const typeMap = {
    'admin': 'danger',
    'judge': 'warning',
    'athlete': 'success'
  }
  return typeMap[role] || 'info'
}

const formatDate = (dateString) => {
  if (!dateString) return '未知'
  return new Date(dateString).toLocaleDateString('zh-CN')
}

onMounted(() => {
  loadProfile()
})
</script>

<style scoped>
.profile {
  padding: 32px;
  background: linear-gradient(135deg, #F8FAFC 0%, #E2E8F0 50%, #CBD5E1 100%);
  min-height: 100vh;
}

.profile-card {
  margin-bottom: 32px;
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  backdrop-filter: blur(10px);
  overflow: hidden;
  border: none;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  color: white;
  padding: 24px 32px;
  margin: -20px -20px 20px -20px;
  border-radius: 16px 16px 0 0;
}

.card-header span {
  color: white;
  font-size: 18px;
  font-weight: 600;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.3);
}

/* 表单样式 */
.el-form {
  padding: 0 32px 32px 32px;
}

.el-form-item {
  margin-bottom: 24px;
  align-items: flex-start;
}

:deep(.el-form-item__content) {
  display: flex;
  align-items: center;
  min-height: 40px;
  flex: 1;
}

:deep(.el-select .el-select__wrapper) {
  min-height: 40px;
  display: flex;
  align-items: center;
}

:deep(.el-select .el-select__selected-item) {
  line-height: 40px;
  height: 40px;
  display: flex;
  align-items: center;
}

.el-form-item__label {
  color: #1F2937;
  font-weight: 600;
  font-size: 14px;
  line-height: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  padding-top: 0;
  padding-bottom: 0;
}

.el-input__wrapper {
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
  background: white;
}

.el-input__wrapper:hover {
  border-color: #64748B;
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.15);
}

.el-input__inner {
  color: #1F2937;
  font-size: 14px;
  font-weight: 500;
  background: transparent;
}

.el-input__inner::placeholder {
  color: #9CA3AF;
}

.el-select {
  width: 100%;
}

:deep(.el-select .el-input__wrapper) {
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
  background: white;
  min-height: 40px;
  display: flex;
  align-items: center;
  padding: 0;
}

:deep(.el-select .el-input__wrapper:hover) {
  border-color: #64748B;
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.15);
}

:deep(.el-select .el-input__inner) {
  color: #1F2937;
  font-size: 14px;
  font-weight: 500;
  background: transparent;
  line-height: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  padding: 0;
}

.el-select-dropdown {
  border-radius: 12px;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
  border: 1px solid #e4e7ed;
  background: white;
}

.el-select-dropdown__item {
  padding: 12px 16px;
  font-size: 14px;
  color: #1F2937;
  border-radius: 8px;
  margin: 4px 8px;
  transition: all 0.3s ease;
}

.el-select-dropdown__item:hover {
  background: linear-gradient(135deg, #F8FAFC 0%, #E2E8F0 100%);
  color: #64748B;
  transform: translateX(4px);
}

.el-select-dropdown__item.selected {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  color: white;
  font-weight: 600;
}

/* 按钮样式 */
.el-form .el-button {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%);
  border: none;
  border-radius: 12px;
  padding: 12px 24px;
  font-weight: 500;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(100, 116, 139, 0.25);
  margin-right: 12px;
}

.el-form .el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(100, 116, 139, 0.35);
}

.el-form .el-button:not(.el-button--primary) {
  background: white;
  border: 1px solid #e4e7ed;
  color: #606266;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.el-form .el-button:not(.el-button--primary):hover {
  border-color: #64748B;
  color: #64748B;
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(100, 116, 139, 0.15);
}

/* 标签样式 */
.el-tag {
  border-radius: 8px;
  font-weight: 500;
  padding: 4px 12px;
  border: none;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
}

.el-tag--success {
  background: linear-gradient(135deg, #10B981 0%, #059669 100%);
  color: white;
}

.el-tag--warning {
  background: linear-gradient(135deg, #F59E0B 0%, #D97706 100%);
  color: white;
}


/* 学院下拉列表美化样式 */
.college-select {
  width: 100%;
  height: 36px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  padding: 0 12px;
  font-size: 14px;
  background-color: #ffffff;
  color: #374151;
  cursor: pointer;
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
  appearance: none;
  background-image: url("data:image/svg+xml,%3csvg xmlns='http://www.w3.org/2000/svg' fill='none' viewBox='0 0 20 20'%3e%3cpath stroke='%236b7280' stroke-linecap='round' stroke-linejoin='round' stroke-width='1.5' d='M6 8l4 4 4-4'/%3e%3c/svg%3e");
  background-position: right 8px center;
  background-repeat: no-repeat;
  background-size: 16px;
  padding-right: 36px;
}

.college-select:hover {
  border-color: #9ca3af;
}

.college-select:focus {
  outline: none;
  border-color: #64748b;
  box-shadow: 0 0 0 2px rgba(100, 116, 139, 0.1);
}

.college-select option {
  padding: 8px 12px;
  background-color: #ffffff;
  color: #374151;
}

.college-select option:hover {
  background-color: #f9fafb;
}

.college-select option:checked {
  background-color: #64748b;
  color: #ffffff;
}

/* 响应式调整 */
@media (max-width: 768px) {
  .profile {
    padding: 16px;
  }

  .el-form {
    padding: 0 20px 20px 20px;
  }

  .card-header {
    padding: 16px 20px;
  }

  .card-header span {
    font-size: 16px;
  }

  .el-form-item {
    margin-bottom: 16px;
  }

  .el-form-item__label {
    width: 80px;
    font-size: 13px;
  }

  .el-form .el-button {
    width: 100%;
    margin-right: 0;
    margin-bottom: 8px;
  }

  .college-select {
    height: 32px;
    padding-right: 32px;
    background-size: 14px;
  }
}
</style>

<style>
/* 全局下拉列表样式 */
.profile .el-select-dropdown {
  border-radius: 12px !important;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12) !important;
  border: 1px solid #e4e7ed !important;
  background: white !important;
}

.profile .el-select-dropdown__item {
  padding: 12px 16px !important;
  font-size: 14px !important;
  color: #1F2937 !important;
  border-radius: 8px !important;
  margin: 4px 8px !important;
  transition: all 0.3s ease !important;
}

.profile .el-select-dropdown__item:hover {
  background: linear-gradient(135deg, #F8FAFC 0%, #E2E8F0 100%) !important;
  color: #64748B !important;
  transform: translateX(4px) !important;
}

.profile .el-select-dropdown__item.selected {
  background: linear-gradient(135deg, #64748B 0%, #475569 100%) !important;
  color: white !important;
  font-weight: 600 !important;
}


/* 表单验证错误样式 */
.profile .el-form-item.is-error .el-input__wrapper,
.profile .el-form-item.is-error .el-textarea__inner {
  border-color: #EF4444 !important;
  box-shadow: 0 2px 8px rgba(239, 68, 68, 0.15) !important;
}

.profile .el-form-item__error {
  color: #EF4444;
  font-size: 12px;
  margin-top: 4px;
}

/* 密码输入框样式优化 */
.profile .el-input--password .el-input__wrapper {
  padding-right: 38px;
}

.profile .el-input--password .el-input__suffix {
  color: #6B7280;
}
</style>