<template>
  <div class="message-container" :class="{ 'user-message': isUser }">
    <div class="message-avatar">
      <img v-if="isUser && userAvatar" :src="userAvatar" alt="用户头像" class="avatar-img" />
      <el-icon v-else-if="isUser"><User /></el-icon>
      <img v-else-if="!isUser && aiAvatar" :src="aiAvatar" alt="AI头像" class="avatar-img" />
      <el-icon v-else><ChatDotRound /></el-icon>
    </div>
    <div class="message-content">
      <div class="message-bubble" :class="{ 'user-bubble': isUser, 'ai-bubble': !isUser }">
        <p v-if="isLoading" class="loading-text">正在思考中...</p>
        <div v-else v-html="formattedContent"></div>
      </div>
      
      <!-- 来源引用 -->
      <div v-if="!isUser && sources.length > 0" class="sources-container">
        <div class="sources-header">
          <el-icon size="14"><Document /></el-icon>
          <span>引用来源</span>
          <span class="source-count">(显示前{{ displaySources.length }}条，共{{ sources.length }}条相关)</span>
        </div>
        <div class="sources-list">
          <div 
            v-for="(source, index) in displaySources" 
            :key="index" 
            class="source-item"
          >
            <div class="source-header">
              <span class="source-index">第{{ index + 1 }}条</span>
              <span class="source-score">相似度: {{ (source.score * 100).toFixed(1) }}%</span>
            </div>
            <div class="source-content" v-html="highlightSource(source.content)"></div>
          </div>
        </div>
      </div>
      
      <div class="message-time">{{ formatTime(createTime) }}</div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { User, ChatDotRound, Document } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/userStore'

const userStore = useUserStore()

const props = defineProps({
  role: {
    type: String,
    required: true,
    validator: (v) => ['user', 'assistant'].includes(v)
  },
  content: {
    type: String,
    required: true
  },
  createTime: {
    type: String,
    required: true
  },
  sources: {
    type: Array,
    default: () => []
  },
  isLoading: {
    type: Boolean,
    default: false
  }
})

const isUser = computed(() => props.role === 'user')

// 获取用户头像
const userAvatar = computed(() => {
  return userStore.user?.avatar || null
})

// 获取AI头像
const aiAvatar = computed(() => {
  return userStore.aiSetting?.aiAvatar || null
})

// 显示前3条来源
const displaySources = computed(() => {
  return props.sources.slice(0, 3)
})

// 格式化内容（简单处理换行）
const formattedContent = computed(() => {
  return props.content.replace(/\n/g, '<br>')
})

// 高亮来源内容中的关键词
const highlightSource = (content) => {
  let result = content.replace(/\n/g, '<br>')
  // 简单高亮数字和条款号
  result = result.replace(/(第[\u4e00-\u9fa5\d]+条)/g, '<span class="highlight">$1</span>')
  result = result.replace(/(\d+)/g, '<span class="highlight">$1</span>')
  return result
}

// 格式化时间
const formatTime = (timeStr) => {
  const date = new Date(timeStr)
  return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}
</script>

<style scoped>
.message-container {
  display: flex;
  margin-bottom: 20px;
  align-items: flex-start;
}

.message-container.user-message {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background-color: #f0f0f0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  color: #666;
  overflow: hidden;
}

.message-container.user-message .message-avatar {
  background-color: #409eff;
  color: white;
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.message-content {
  max-width: 70%;
  margin: 0 12px;
}

.message-container.user-message .message-content {
  text-align: right;
}

.message-bubble {
  padding: 12px 16px;
  border-radius: 12px;
  line-height: 1.6;
  word-break: break-word;
}

.user-bubble {
  background-color: #409eff;
  color: white;
  border-bottom-right-radius: 4px;
}

.ai-bubble {
  background-color: #f5f5f5;
  color: #333;
  border-bottom-left-radius: 4px;
}

.message-time {
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

.loading-text {
  color: #999;
  animation: pulse 1.5s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

/* 来源引用样式 */
.sources-container {
  margin-top: 12px;
  padding: 12px;
  background-color: #fafafa;
  border-radius: 8px;
  border-left: 4px solid #409eff;
}

.sources-header {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  font-weight: 600;
  color: #409eff;
  margin-bottom: 10px;
}

.source-count {
  font-size: 12px;
  font-weight: normal;
  color: #999;
}

.sources-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.source-item {
  padding: 8px;
  background-color: white;
  border-radius: 6px;
}

.source-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.source-index {
  font-size: 12px;
  font-weight: 600;
  color: #409eff;
}

.source-score {
  font-size: 12px;
  color: #666;
}

.source-content {
  font-size: 13px;
  color: #555;
  line-height: 1.5;
  word-break: break-word;
}

.source-content .highlight {
  background-color: #fff3cd;
  padding: 1px 4px;
  border-radius: 2px;
  color: #856404;
}
</style>