<template>
  <div class="ai-float-button" @click="navigateToAI">
    <div class="button-content">
      <el-icon class="ai-icon"><ChatDotRound /></el-icon>
      <span class="button-text">AI助手</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'
import { ChatDotRound } from '@element-plus/icons-vue'

const router = useRouter()

const navigateToAI = () => {
  router.push('/ai-chat')
}
</script>

<style scoped>
.ai-float-button {
  position: fixed;
  right: 20px;
  bottom: 20px;
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #1976D2 0%, #1565C0 100%);
  border-radius: 50%;
  cursor: pointer;
  z-index: 9999;
  box-shadow: 0 4px 20px rgba(25, 118, 210, 0.4);
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
    box-shadow: 0 4px 20px rgba(25, 118, 210, 0.4);
  }
  50% {
    transform: scale(1.05);
    box-shadow: 0 6px 25px rgba(25, 118, 210, 0.6);
  }
}

.ai-float-button:hover {
  transform: scale(1.1);
  box-shadow: 0 6px 30px rgba(25, 118, 210, 0.6);
}

.button-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: white;
}

.ai-icon {
  font-size: 24px;
  margin-bottom: 2px;
}

.button-text {
  font-size: 10px;
  font-weight: 600;
  letter-spacing: 0.5px;
}

@media (max-width: 768px) {
  .ai-float-button {
    width: 50px;
    height: 50px;
    right: 15px;
    bottom: 15px;
  }

  .ai-icon {
    font-size: 20px;
  }

  .button-text {
    font-size: 8px;
  }
}
</style>
