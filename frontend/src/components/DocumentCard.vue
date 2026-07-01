<template>
  <el-card class="document-card" shadow="hover">
    <div class="card-header">
      <el-icon class="doc-icon"><Document /></el-icon>
      <span class="doc-name" :title="filename">{{ filename }}</span>
    </div>
    <div class="card-body">
      <p class="doc-info">大小: {{ formatFileSize(fileSize) }}</p>
      <p class="doc-info">上传时间: {{ formatDate(createTime) }}</p>
      <el-tag :type="statusTag.type" size="small">{{ statusTag.text }}</el-tag>
    </div>
    <div class="card-footer">
      <el-button 
        type="primary" 
        size="small" 
        @click="handleChat"
        :disabled="status !== 'processed'"
      >
        开始问答
      </el-button>
      <el-button 
        type="danger" 
        size="small" 
        @click="handleDelete"
      >
        删除
      </el-button>
    </div>
  </el-card>
</template>

<script setup>
import { computed } from 'vue'
import { Document } from '@element-plus/icons-vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { useRouter } from 'vue-router'
import { useDocumentStore } from '@/store/documentStore'

const props = defineProps({
  id: {
    type: Number,
    required: true
  },
  filename: {
    type: String,
    required: true
  },
  fileSize: {
    type: Number,
    required: true
  },
  createTime: {
    type: String,
    required: true
  },
  status: {
    type: String,
    required: true,
    validator: (v) => ['processing', 'processed', 'failed'].includes(v)
  }
})

const emit = defineEmits(['delete-success'])

const router = useRouter()
const documentStore = useDocumentStore()

// 状态标签
const statusTag = computed(() => {
  switch (props.status) {
    case 'processing':
      return { type: 'warning', text: '处理中' }
    case 'processed':
      return { type: 'success', text: '可提问' }
    case 'failed':
      return { type: 'danger', text: '处理失败' }
    default:
      return { type: 'info', text: '未知' }
  }
})

// 格式化文件大小
const formatFileSize = (size) => {
  if (size < 1024) return `${size} B`
  if (size < 1024 * 1024) return `${(size / 1024).toFixed(2)} KB`
  return `${(size / 1024 / 1024).toFixed(2)} MB`
}

// 格式化日期
const formatDate = (dateStr) => {
  const date = new Date(dateStr)
  return date.toLocaleDateString('zh-CN')
}

// 进入聊天页面
const handleChat = () => {
  router.push(`/chat/${props.id}`)
}

// 删除文档
const handleDelete = () => {
  ElMessageBox.confirm(
    '确定要删除这个文档吗？删除后将无法恢复！',
    '删除确认',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    await documentStore.deleteDoc(props.id)
    ElMessage.success('删除成功')
    emit('delete-success')
  }).catch(() => {})
}
</script>

<style scoped>
.document-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.card-header {
  display: flex;
  align-items: center;
  margin-bottom: 12px;
}

.doc-icon {
  font-size: 24px;
  color: #409eff;
  margin-right: 8px;
}

.doc-name {
  font-size: 16px;
  font-weight: 500;
  color: #333;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
}

.card-body {
  flex: 1;
  margin-bottom: 16px;
}

.doc-info {
  font-size: 13px;
  color: #666;
  margin-bottom: 6px;
}

.card-footer {
  display: flex;
  justify-content: space-between;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}
</style>