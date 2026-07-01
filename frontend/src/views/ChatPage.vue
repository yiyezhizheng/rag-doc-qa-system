<template>
  <div class="chat-container">
    <el-header class="header">
      <el-button @click="$router.push('/')" icon="Back">返回文档列表</el-button>
      <h1 class="title">{{ currentDoc?.filename || '智能问答' }}</h1>
      <el-button 
        type="primary" 
        icon="Plus" 
        @click="createNewChat"
        :disabled="isLoading"
      >
        新建对话
      </el-button>
    </el-header>
    
    <div class="chat-body">
      <!-- 对话列表侧边栏 -->
      <aside class="chat-sidebar">
        <div class="sidebar-header">
          <span class="sidebar-title">对话历史</span>
          <span class="sidebar-count">{{ chats.length }}</span>
        </div>
        <el-menu 
          class="chat-list"
          active-text-color="#409eff"
          :default-active="currentChatId"
        >
          <el-menu-item 
            v-for="chat in chats" 
            :key="chat.id"
            :index="chat.id.toString()"
            @click="switchChat(chat.id)"
          >
            <template #title>
              <span class="chat-title">{{ chat.title }}</span>
              <span class="chat-time">{{ formatTime(chat.updateTime) }}</span>
            </template>
          </el-menu-item>
        </el-menu>
      </aside>
      
      <!-- 聊天区域 -->
      <el-main class="main">
        <div class="chat-messages" ref="messagesRef">
          <ChatMessage 
            v-for="(msg, index) in messages" 
            :key="index"
            :role="msg.role"
            :content="msg.content"
            :create-time="msg.createTime"
            :sources="msg.sources"
            :is-loading="index === messages.length - 1 && msg.role === 'assistant' && isLoading"
          />
          <div v-if="messages.length === 0" class="empty-tip">
            <el-icon size="48"><ChatDotRound /></el-icon>
            <p>请输入您的问题，我会基于文档内容为您解答</p>
          </div>
        </div>
        
        <div class="chat-input-area">
          <el-input 
            v-model="question"
            type="textarea"
            :rows="3"
            placeholder="请输入您的问题..."
            @keydown.enter.prevent="handleSend"
            :disabled="isLoading"
          />
          <el-button 
            type="primary" 
            class="send-btn"
            @click="handleSend"
            :loading="isLoading"
            :disabled="!question.trim()"
          >
            发送
          </el-button>
        </div>
      </el-main>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, nextTick, computed } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Back, Plus, ChatDotRound } from '@element-plus/icons-vue'
import request, { streamRequest } from '@/utils/request'
import ChatMessage from '@/components/ChatMessage.vue'

const route = useRoute()
const docId = ref(route.params.docId)
const sessionId = ref(null)
const currentDoc = ref(null)
const messages = ref([])
const question = ref('')
const isLoading = ref(false)
const messagesRef = ref(null)

// 对话历史管理
const chats = ref([])
const currentChatId = ref('')

// 创建新对话对象
const createNewChatObject = () => {
  return {
    id: Date.now().toString(),
    sessionId: null,
    title: '新对话',
    messages: [],
    updateTime: new Date().toISOString()
  }
}

// 从localStorage加载对话历史
const loadChats = () => {
  const key = `chats_${docId.value}`
  const stored = localStorage.getItem(key)
  if (stored) {
    chats.value = JSON.parse(stored)
  } else {
    // 如果没有对话历史，创建一个默认对话
    const defaultChat = createNewChatObject()
    chats.value = [defaultChat]
    currentChatId.value = defaultChat.id
    saveChats()
  }
}

// 保存对话历史到localStorage
const saveChats = () => {
  const key = `chats_${docId.value}`
  localStorage.setItem(key, JSON.stringify(chats.value))
}

// 获取当前对话
const currentChat = computed(() => {
  return chats.value.find(c => c.id === currentChatId.value) || null
})

// 初始化会话
onMounted(async () => {
  try {
    // 加载对话历史
    loadChats()
    
    // 如果没有对话，创建一个新对话
    if (!currentChat.value) {
      createNewChat()
      return
    }
    
    // 如果是新对话，创建会话
    if (!currentChat.value.sessionId) {
      const res = await request({
        url: '/chat/session',
        method: 'post',
        data: { docId: docId.value }
      })
      currentChat.value.sessionId = res.data.sessionId
      currentDoc.value = res.data.document
      saveChats()
    } else {
      // 已有会话，获取文档信息
      const res = await request({
        url: `/chat/session/${currentChat.value.sessionId}/messages`,
        method: 'get'
      })
      messages.value = res.data.length > 0 ? res.data : currentChat.value.messages
      
      // 获取文档信息
      const docRes = await request({
        url: `/doc/${docId.value}`,
        method: 'get'
      })
      currentDoc.value = docRes.data
    }
  } catch (error) {
    console.error('初始化会话失败:', error)
    ElMessage.error('初始化聊天会话失败')
  }
})

// 滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    if (messagesRef.value) {
      messagesRef.value.scrollTop = messagesRef.value.scrollHeight
    }
  })
}

// 消息变化时滚动到底部
watch(messages, () => {
  scrollToBottom()
}, { deep: true })

// 发送问题
const handleSend = async () => {
  if (!question.value.trim() || isLoading.value) return
  
  const userQuestion = question.value.trim()
  question.value = ''
  
  // 添加用户消息
  const userMessage = {
    role: 'user',
    content: userQuestion,
    createTime: new Date().toISOString()
  }
  messages.value.push(userMessage)
  
  // 添加AI消息（包含sources字段）
  const aiMessage = {
    role: 'assistant',
    content: '',
    sources: [],
    createTime: new Date().toISOString()
  }
  const aiMessageIndex = messages.value.push(aiMessage) - 1
  
  isLoading.value = true
  
  try {
    // 使用流式请求
    await streamRequest('/ai/v1/chat/stream', {
      doc_id: docId.value,
      question: userQuestion
    }, (chunk) => {
      // 逐字追加内容
      messages.value[aiMessageIndex].content += chunk
    }, (sources) => {
      // 保存来源信息
      messages.value[aiMessageIndex].sources = sources
    })
    
    // 更新对话标题（使用第一个问题）
    if (currentChat.value && currentChat.value.title === '新对话') {
      currentChat.value.title = userQuestion.slice(0, 20) + (userQuestion.length > 20 ? '...' : '')
    }
  } catch (error) {
    console.error('发送问题失败:', error)
    if (!messages.value[aiMessageIndex].content) {
      messages.value[aiMessageIndex].content = '抱歉，我遇到了一些问题，请稍后再试'
    }
  } finally {
    isLoading.value = false
    // 保存对话
    if (currentChat.value) {
      currentChat.value.messages = [...messages.value]
      currentChat.value.updateTime = new Date().toISOString()
      saveChats()
    }
  }
}

// 新建对话
const createNewChat = async () => {
  try {
    // 如果当前对话是空的（没有消息），直接使用当前对话
    if (currentChat.value && currentChat.value.messages.length === 0) {
      // 如果当前对话还没有sessionId，创建会话
      if (!currentChat.value.sessionId) {
        const res = await request({
          url: '/chat/session',
          method: 'post',
          data: { docId: docId.value }
        })
        currentChat.value.sessionId = res.data.sessionId
        saveChats()
      }
      messages.value = []
      ElMessage.success('已重置对话')
      return
    }
    
    const newChat = createNewChatObject()
    
    // 创建新会话
    const res = await request({
      url: '/chat/session',
      method: 'post',
      data: { docId: docId.value }
    })
    newChat.sessionId = res.data.sessionId
    
    chats.value.unshift(newChat)
    currentChatId.value = newChat.id
    messages.value = []
    saveChats()
    
    ElMessage.success('已创建新对话')
  } catch (error) {
    console.error('创建新对话失败:', error)
    ElMessage.error('创建新对话失败')
  }
}

// 切换对话
const switchChat = async (chatId) => {
  const chat = chats.value.find(c => c.id === chatId)
  if (!chat) return
  
  currentChatId.value = chatId
  
  try {
    // 从后端获取消息
    if (chat.sessionId) {
      const res = await request({
        url: `/chat/session/${chat.sessionId}/messages`,
        method: 'get'
      })
      messages.value = res.data.length > 0 ? res.data : chat.messages
    } else {
      messages.value = [...chat.messages]
    }
  } catch (error) {
    console.error('切换对话失败:', error)
    messages.value = [...chat.messages]
  }
}

// 格式化时间
const formatTime = (timeStr) => {
  const date = new Date(timeStr)
  return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}
</script>

<style scoped>
.chat-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #f5f7fa;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: white;
  padding: 0 20px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.title {
  font-size: 20px;
  color: #333;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 50%;
}

.chat-body {
  flex: 1;
  display: flex;
  overflow: hidden;
}

.chat-sidebar {
  width: 280px;
  background-color: #fff;
  border-right: 1px solid #e8e8e8;
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  padding: 16px;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.sidebar-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
}

.sidebar-count {
  background-color: #409eff;
  color: white;
  font-size: 12px;
  padding: 2px 8px;
  border-radius: 10px;
}

.chat-list {
  flex: 1;
  overflow-y: auto;
}

.chat-list .el-menu-item {
  padding: 12px 16px;
  cursor: pointer;
}

.chat-list .el-menu-item:hover {
  background-color: #f5f7fa;
}

.chat-list .el-menu-item.is-active {
  background-color: #e6f7ff;
  color: #409eff;
}

.chat-title {
  display: block;
  font-size: 14px;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.chat-time {
  display: block;
  font-size: 12px;
  color: #999;
  margin-top: 4px;
}

.main {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 20px;
  overflow: hidden;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding-right: 10px;
  margin-bottom: 20px;
}

.empty-tip {
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #999;
}

.empty-tip p {
  margin-top: 16px;
  font-size: 16px;
}

.chat-input-area {
  display: flex;
  gap: 12px;
  align-items: flex-end;
}

.send-btn {
  height: 60px;
  width: 80px;
}
</style>