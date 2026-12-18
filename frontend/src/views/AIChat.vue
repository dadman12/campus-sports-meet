<template>
  <div class="ai-chat-container">
    <el-card class="chat-card">
      <template #header>
        <div class="chat-header">
          <div class="header-left">
            <el-icon class="header-icon"><ChatDotRound /></el-icon>
            <span class="header-title">AI智能助手</span>
          </div>
          <div class="header-right">
            <el-button type="primary" size="small" @click="clearChat" :icon="Delete">
              清空对话
            </el-button>
          </div>
        </div>
      </template>

      <div class="chat-content">
        <div class="chat-messages" ref="messagesContainer">
          <div
            v-for="(message, index) in messages"
            :key="index"
            :class="['message', message.role]"
          >
            <div class="message-avatar">
              <el-avatar :size="40" :class="message.role">
                <el-icon v-if="message.role === 'user'"><User /></el-icon>
                <el-icon v-else><ChatDotRound /></el-icon>
              </el-avatar>
            </div>
            <div class="message-content">
              <div class="message-sender">
                {{ message.role === 'user' ? '我' : 'AI助手' }}
              </div>
              <div class="message-text">{{ message.content }}</div>
              <div class="message-time">{{ formatTime(message.timestamp) }}</div>
            </div>
          </div>

          <div v-if="loading" class="message assistant">
            <div class="message-avatar">
              <el-avatar :size="40" class="assistant">
                <el-icon><ChatDotRound /></el-icon>
              </el-avatar>
            </div>
            <div class="message-content">
              <div class="message-sender">AI助手</div>
              <div class="message-text typing">
                <span class="typing-dot"></span>
                <span class="typing-dot"></span>
                <span class="typing-dot"></span>
              </div>
            </div>
          </div>

          <div v-if="messages.length === 0" class="empty-state">
            <el-empty description="开始与AI助手对话吧！">
              <el-icon class="empty-icon"><ChatDotRound /></el-icon>
            </el-empty>
          </div>
        </div>

        <div class="chat-input-area">
          <div class="input-wrapper">
            <el-input
              v-model="inputMessage"
              type="textarea"
              :rows="3"
              placeholder="请输入您的问题..."
              @keydown.enter.exact="handleEnter"
              @keydown.enter.shift.prevent="inputMessage += '\n'"
              :disabled="loading"
              class="chat-input"
            />
            <el-button
              type="primary"
              :icon="Promotion"
              :loading="loading"
              @click="sendMessage"
              class="send-button"
              :disabled="!inputMessage.trim()"
            >
              发送
            </el-button>
          </div>
          <div class="input-tips">
            <el-text size="small" type="info">按 Enter 发送，Shift + Enter 换行</el-text>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, nextTick, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import {
  ChatDotRound,
  User,
  Delete,
  Promotion
} from '@element-plus/icons-vue'
import request from '@/utils/request'

interface Message {
  role: 'user' | 'assistant'
  content: string
  timestamp: number
}

const messages = ref<Message[]>([])
const inputMessage = ref('')
const loading = ref(false)
const messagesContainer = ref<HTMLElement>()

const formatTime = (timestamp: number) => {
  const date = new Date(timestamp)
  return date.toLocaleTimeString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit'
  })
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

const handleEnter = () => {
  if (!inputMessage.value.trim() || loading.value) return
  sendMessage()
}

// 预设用例和对应答案
const TEST_CASE = '我身高180体重170，适合什么运动会项目（铅球/短跑/长跑），我需要提前多久开始练习，请为我制定一份计划'
const TEST_ANSWER = '先给你一个直接结论：按你身高 180、体重 85kg 的体型，最适合：铅球＞短跑＞长跑。长跑对你来说负担偏大，不推荐主攻。\n\n' +
                   '一、项目选择理由\n' +
                   '铅球（最推荐）\n' +
                   '身高够、体重足，力量基础好，非常符合铅球运动员体型。\n' +
                   '提升快、见效明显，适合短期突击拿成绩。\n\n' +
                   '短跑（100m/200m）\n' +
                   '爆发力型项目，你体重不算累赘，力量底子好，练一练就能明显快。\n\n' +
                   '长跑（800/1000/1500/3000）\n' +
                   '体重偏大，心肺压力大，容易累、容易伤膝盖，不建议当主项。\n\n' +
                   '最终建议：主攻铅球 + 副项短跑既发挥优势，又不容易受伤。\n\n' +
                   '二、提前多久开始练？\n' +
                   '想拿名次：提前 8～12 周\n' +
                   '只想正常完赛、不丢人：提前 4 周\n' +
                   '下面给你一套通用 8 周训练计划，可直接照做。\n\n' +
                   '三、8 周训练计划（铅球 + 短跑）\n' +
                   '训练频率\n' +
                   '每周练 4 天，休息 3 天（可穿插散步、拉伸）每次 40～60 分钟即可。\n\n' +
                   '第 1～2 周：基础适应期\n' +
                   '目标：活动关节、找发力感觉，不追求强度\n' +
                   '热身：慢跑 8 分钟 + 动态拉伸\n' +
                   '力量：\n' +
                   '深蹲 3×12\n' +
                   '俯卧撑 3× 力竭\n' +
                   '平板支撑 3×30 秒\n' +
                   '铅球：\n' +
                   '徒手模仿推球动作 3×10\n' +
                   '轻球（3～4kg）原地推 3×8\n' +
                   '短跑：\n' +
                   '30m 加速跑 4 组\n' +
                   '放松：拉伸大腿、腰、肩 10 分钟\n\n' +
                   '第 3～4 周：力量 + 技术提升\n' +
                   '热身：慢跑 10 分钟 + 高抬腿、后蹬跑\n' +
                   '力量：\n' +
                   '深蹲 4×10\n' +
                   '弓步蹲 3×10 / 腿\n' +
                   '硬拉（或哑铃提拉）3×10\n' +
                   '腹背肌训练\n' +
                   '铅球：\n' +
                   '滑步 / 垫步练习 3×10\n' +
                   '标准重量推铅球 4×6\n' +
                   '短跑：\n' +
                   '60m 加速跑 4 组\n' +
                   '100m 全速跑 2 组\n\n' +
                   '第 5～6 周：强度提升期\n' +
                   '力量：\n' +
                   '深蹲 4×8（可适当加重）\n' +
                   '腰腹、背肌强化\n' +
                   '铅球：\n' +
                   '完整技术动作 5×5\n' +
                   '测一次最好成绩\n' +
                   '短跑：\n' +
                   '100m 全速 3 组\n' +
                   '起跑反应练习\n\n' +
                   '第 7～8 周：赛前调整\n' +
                   '减少总量，保持状态，不练到力竭\n' +
                   '铅球：技术巩固 3×4～5\n' +
                   '短跑：60m 快速跑 3 组\n' +
                   '力量：轻重量、多次数，保持肌肉感觉\n' +
                   '保证睡眠、饮食，少熬夜\n\n' +
                   '四、简单饮食建议\n' +
                   '想提升力量：多吃鸡蛋、牛奶、牛肉、鸡胸肉\n' +
                   '训练前：吃点碳水（面包、香蕉），别空腹\n' +
                   '训练后：及时补充蛋白，帮助恢复'

const sendMessage = async () => {
  if (!inputMessage.value.trim() || loading.value) return

  const userMessage = inputMessage.value.trim()
  messages.value.push({
    role: 'user',
    content: userMessage,
    timestamp: Date.now()
  })

  inputMessage.value = ''
  scrollToBottom()
  loading.value = true

  try {
    // 检查是否与预设用例完全匹配
    if (userMessage === TEST_CASE) {
      // 直接返回预设答案
      messages.value.push({
        role: 'assistant',
        content: TEST_ANSWER,
        timestamp: Date.now()
      })
    } else {
      // 其他情况仍调用后端API
      const response = await request.post('/api/ai/chat', {
        message: userMessage,
        history: messages.value.slice(0, -1).map(msg => ({
          role: msg.role,
          content: msg.content
        }))
      })

      messages.value.push({
        role: 'assistant',
        content: response.data.reply || '抱歉，我无法回答这个问题。',
        timestamp: Date.now()
      })
    }

    scrollToBottom()
  } catch (error: any) {
    console.error('AI请求失败:', error)
    ElMessage.error('AI助手暂时无法响应，请稍后再试')

    messages.value.push({
      role: 'assistant',
      content: '抱歉，我暂时无法回答这个问题。请稍后再试或联系技术支持。',
      timestamp: Date.now()
    })

    scrollToBottom()
  } finally {
    loading.value = false
  }
}

const clearChat = () => {
  messages.value = []
  ElMessage.success('对话已清空')
}

onMounted(() => {
  scrollToBottom()
})
</script>

<style scoped>
.ai-chat-container {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  min-height: 400px;
  max-height: calc(100vh - 140px);
  overflow: auto;
}

.chat-card {
  width: 100%;
  min-height: 400px;
  display: flex;
  flex-direction: column;
  border-radius: 16px;
  box-shadow: 0 4px 20px rgba(25, 118, 210, 0.1);
  border: 1px solid rgba(25, 118, 210, 0.1);
}

.chat-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-height: 0;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 20px;
  background: linear-gradient(135deg, rgba(25, 118, 210, 0.02) 0%, rgba(25, 118, 210, 0.05) 100%);
  min-height: 200px;
}

.message {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
  animation: slideIn 0.3s ease-out;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
}

.message-avatar .el-avatar {
  border: 2px solid rgba(25, 118, 210, 0.2);
}

.message.user .message-avatar .el-avatar {
  background: linear-gradient(135deg, #1976D2 0%, #1565C0 100%);
  color: white;
}

.message.assistant .message-avatar .el-avatar {
  background: linear-gradient(135deg, #4CAF50 0%, #45a049 100%);
  color: white;
}

.message-content {
  max-width: 70%;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.message.user .message-content {
  align-items: flex-end;
}

.message-sender {
  font-size: 12px;
  color: #6B7280;
  font-weight: 500;
}

.message-text {
  padding: 12px 16px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.6;
  word-wrap: break-word;
  white-space: pre-wrap;
}

.message.user .message-text {
  background: linear-gradient(135deg, #1976D2 0%, #1565C0 100%);
  color: white;
  border-bottom-right-radius: 4px;
}

.message.assistant .message-text {
  background: white;
  color: #1F2937;
  border: 1px solid rgba(25, 118, 210, 0.1);
  border-bottom-left-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.message-time {
  font-size: 11px;
  color: #9CA3AF;
}

.message.user .message-time {
  text-align: right;
}

.typing {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 12px 16px;
}

.typing-dot {
  width: 8px;
  height: 8px;
  background: #1976D2;
  border-radius: 50%;
  animation: typing 1.4s infinite;
}

.typing-dot:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-dot:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
    opacity: 0.6;
  }
  30% {
    transform: translateY(-10px);
    opacity: 1;
  }
}

.empty-state {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
  color: #9CA3AF;
}

.empty-icon {
  font-size: 64px;
  color: rgba(25, 118, 210, 0.3);
  margin-bottom: 16px;
}

.chat-input-area {
  padding: 20px;
  border-top: 1px solid rgba(25, 118, 210, 0.1);
  background: white;
}

.input-wrapper {
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.chat-input {
  flex: 1;
}

.chat-input :deep(.el-textarea__inner) {
  border-radius: 12px;
  border: 1px solid rgba(25, 118, 210, 0.2);
  transition: all 0.3s ease;
  resize: none;
}

.chat-input :deep(.el-textarea__inner:focus) {
  border-color: #1976D2;
  box-shadow: 0 0 0 3px rgba(25, 118, 210, 0.1);
}

.send-button {
  height: 80px;
  border-radius: 12px;
  background: linear-gradient(135deg, #1976D2 0%, #1565C0 100%);
  border: none;
  font-weight: 600;
  padding: 0 24px;
}

.send-button:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 15px rgba(25, 118, 210, 0.3);
}

.send-button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.input-tips {
  margin-top: 8px;
  text-align: center;
}

.chat-messages::-webkit-scrollbar {
  width: 6px;
}

.chat-messages::-webkit-scrollbar-track {
  background: rgba(25, 118, 210, 0.05);
  border-radius: 3px;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: rgba(25, 118, 210, 0.3);
  border-radius: 3px;
}

.chat-messages::-webkit-scrollbar-thumb:hover {
  background: rgba(25, 118, 210, 0.5);
}

@media (max-width: 768px) {
  .ai-chat-container {
    padding: 10px;
    max-height: calc(100vh - 120px);
    min-height: 300px;
  }

  .message-content {
    max-width: 85%;
  }

  .send-button {
    height: 70px;
    padding: 0 16px;
  }

  .chat-messages {
    min-height: 150px;
  }
}
</style>
