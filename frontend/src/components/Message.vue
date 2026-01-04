<template>
  <div class="message-container">
    <div 
      v-for="message in messages" 
      :key="message.id" 
      class="message" 
      :class="message.type"
      @animationend="removeMessage(message.id)"
    >
      <div class="message-icon">{{ getIcon(message.type) }}</div>
      <div class="message-content">{{ message.content }}</div>
      <button class="message-close" @click="removeMessage(message.id)">&times;</button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'

// 消息类型
interface MessageItem {
  id: number
  content: string
  type: 'success' | 'error' | 'warning' | 'info'
  duration: number
}

// 消息列表
const messages = ref<MessageItem[]>([])
let messageId = 0

// 显示消息
const showMessage = (content: string, type: MessageItem['type'] = 'info', duration: number = 3000) => {
  const id = ++messageId
  messages.value.push({
    id,
    content,
    type,
    duration
  })
  
  // 自动移除消息
  setTimeout(() => {
    removeMessage(id)
  }, duration)
}

// 移除消息
const removeMessage = (id: number) => {
  const index = messages.value.findIndex(msg => msg.id === id)
  if (index > -1) {
    messages.value.splice(index, 1)
  }
}

// 获取消息图标
const getIcon = (type: MessageItem['type']) => {
  switch (type) {
    case 'success':
      return '✅'
    case 'error':
      return '❌'
    case 'warning':
      return '⚠️'
    case 'info':
      return 'ℹ️'
    default:
      return 'ℹ️'
  }
}

// 暴露方法给全局使用
defineExpose({
  showMessage,
  removeMessage
})
</script>

<style scoped>
.message-container {
  position: fixed;
  top: 20px;
  right: 20px;
  z-index: 999999;
  display: flex;
  flex-direction: column;
  gap: 12px;
  pointer-events: none;
}

.message {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  border-radius: 8px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
  min-width: 300px;
  max-width: 450px;
  animation: slideIn 0.3s ease-out forwards, fadeOut 0.3s ease-in forwards 2.7s;
  pointer-events: auto;
  background-color: white;
  border-left: 4px solid;
}

// 不同类型消息的样式
.message.success {
  border-left-color: #67c23a;
  color: #67c23a;
  background-color: rgba(103, 194, 58, 0.05);
}

.message.error {
  border-left-color: #f56c6c;
  color: #f56c6c;
  background-color: rgba(245, 108, 108, 0.05);
}

.message.warning {
  border-left-color: #e6a23c;
  color: #e6a23c;
  background-color: rgba(230, 162, 60, 0.05);
}

.message.info {
  border-left-color: #909399;
  color: #909399;
  background-color: rgba(144, 147, 153, 0.05);
}

.message-icon {
  font-size: 20px;
  flex-shrink: 0;
}

.message-content {
  flex: 1;
  font-size: 14px;
  font-weight: 500;
  line-height: 1.5;
  color: #303133;
}

.message-close {
  background: none;
  border: none;
  font-size: 18px;
  color: #909399;
  cursor: pointer;
  padding: 0;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  transition: all 0.3s ease;
  flex-shrink: 0;
}

.message-close:hover {
  background-color: rgba(0, 0, 0, 0.1);
  color: #606266;
}

// 动画效果
@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateX(100%);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

@keyframes fadeOut {
  from {
    opacity: 1;
    transform: translateX(0);
  }
  to {
    opacity: 0;
    transform: translateX(100%);
  }
}
</style>