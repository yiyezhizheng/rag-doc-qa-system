<template>
  <div class="document-container">
    <el-header class="header">
      <h1 class="title">我的文档</h1>
      <div class="header-actions">
        <el-button icon="User" @click="goToProfile">个人中心</el-button>
        <el-button type="danger" @click="handleLogout">退出登录</el-button>
      </div>
    </el-header>
    
    <el-main class="main">
      <FileUpload @upload-success="handleUploadSuccess" />
      
      <div class="document-grid">
        <DocumentCard 
          v-for="doc in documentStore.documents" 
          :key="doc.id"
          :id="doc.id"
          :filename="doc.filename"
          :file-size="doc.fileSize"
          :create-time="doc.createTime"
          :status="doc.status"
          @delete-success="handleDeleteSuccess"
        />
        
        <el-empty 
          v-if="documentStore.documents.length === 0 && !documentStore.loading"
          description="暂无文档，点击上方上传第一个文档"
        />
      </div>
    </el-main>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/userStore'
import { useDocumentStore } from '@/store/documentStore'
import FileUpload from '@/components/FileUpload.vue'
import DocumentCard from '@/components/DocumentCard.vue'

const router = useRouter()
const userStore = useUserStore()
const documentStore = useDocumentStore()
const pollingTimer = ref(null)

onMounted(() => {
  documentStore.fetchDocuments()
})

// 上传成功后轮询检查状态
const handleUploadSuccess = () => {
  documentStore.fetchDocuments()
  
  // 清除之前的轮询
  if (pollingTimer.value) {
    clearInterval(pollingTimer.value)
  }
  
  // 每2秒轮询一次，持续30秒
  let count = 0
  pollingTimer.value = setInterval(() => {
    documentStore.fetchDocuments()
    count++
    if (count >= 15) { // 30秒后停止轮询
      clearInterval(pollingTimer.value)
      pollingTimer.value = null
    }
  }, 2000)
}

// 删除成功后刷新列表
const handleDeleteSuccess = () => {
  documentStore.fetchDocuments()
}

// 跳转到个人中心
const goToProfile = () => {
  router.push('/profile')
}

// 退出登录
const handleLogout = () => {
  userStore.logout()
  ElMessage.success('退出登录成功')
  router.push('/login')
}
</script>

<style scoped>
.document-container {
  min-height: 100vh;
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
  font-size: 24px;
  color: #333;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.main {
  padding: 20px;
}

.document-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}
</style>