<template>
  <div class="upload-container">
    <el-upload
      class="upload-demo"
      :action="uploadUrl"
      :headers="uploadHeaders"
      :on-progress="handleProgress"
      :on-success="handleSuccess"
      :on-error="handleError"
      accept=".pdf,.txt"
      :show-file-list="true"
      :disabled="isUploading"
    >
      <el-button type="primary" :loading="isUploading">
        {{ isUploading ? '上传中...' : '点击上传文档' }}
      </el-button>
      <template #tip>
        <div class="el-upload__tip">{{ uploadText }}</div>
      </template>
    </el-upload>
    
    <!-- 进度条 -->
    <div v-if="isUploading" class="progress-container">
      <el-progress
        :percentage="uploadPercent"
        :status="uploadPercent >= 100 ? 'success' : 'loading'"
        :show-text="true"
        text-inside
        stroke-width="8"
      />
      <div class="progress-text">{{ statusText }}</div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { ElMessage } from 'element-plus'

const emit = defineEmits(['upload-success'])

// 上传接口（使用开发代理或直接请求后端）：/api/doc/upload
const uploadUrl = ref('/api/doc/upload')
// 携带token
const uploadHeaders = ref({
  Authorization: localStorage.getItem('token') || ''
})

const uploadPercent = ref(0)
const isUploading = ref(false)

const uploadText = computed(() => {
  if (uploadPercent.value <= 0) {
    return '支持 PDF / TXT 文件，上传后会自动处理'
  }
  if (uploadPercent.value >= 100) {
    return '正在保存并处理文档...'
  }
  return `上传中 ${uploadPercent.value}%`
})

const statusText = computed(() => {
  if (uploadPercent.value <= 0) {
    return '准备上传...'
  }
  if (uploadPercent.value < 100) {
    return '正在上传文件...'
  }
  return '文件上传完成，正在处理文档...'
})

// 上传成功
const handleSuccess = (response) => {
  setTimeout(() => {
    uploadPercent.value = 0
    isUploading.value = false
    ElMessage.success('文档已上传，系统正在后台处理')
    emit('upload-success', response)
  }, 500)
}

// 上传失败
const handleError = (err) => {
  uploadPercent.value = 0
  isUploading.value = false
  ElMessage.error('上传失败：' + err.message)
}

const handleProgress = (event, file, fileList) => {
  isUploading.value = true
  uploadPercent.value = Math.round(event.percent || 0)
}
</script>

<style scoped>
.upload-container {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.progress-container {
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.progress-text {
  text-align: center;
  font-size: 14px;
  color: #666;
}
</style>