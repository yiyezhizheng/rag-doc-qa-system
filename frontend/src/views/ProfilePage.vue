<template>
  <div class="profile-container">
    <el-header class="header">
      <el-button @click="goBack" icon="Back">返回文档列表</el-button>
      <h1 class="title">个人中心</h1>
    </el-header>

    <el-main class="main">
      <div class="profile-content">
        <!-- 用户信息卡片 -->
        <el-card class="profile-card" title="我的信息">
          <div class="avatar-section">
            <div class="avatar-preview">
              <img :src="userForm.avatar" alt="用户头像" class="avatar-img" />
            </div>
            <el-button type="primary" size="small" @click="openAvatarUpload">更换头像</el-button>
          </div>
          
          <el-form :model="userForm" label-width="100px" class="profile-form">
            <el-form-item label="用户名">
              <el-input v-model="userForm.username" disabled />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="userForm.email" />
            </el-form-item>
          </el-form>

          <div class="card-actions">
            <el-button type="primary" @click="saveUserProfile">保存修改</el-button>
          </div>
        </el-card>

        <!-- AI助手设置卡片 -->
        <el-card class="profile-card" title="AI助手设置">
          <div class="avatar-section">
            <div class="avatar-preview ai-avatar">
              <img :src="aiForm.aiAvatar" alt="AI头像" class="avatar-img" />
            </div>
            <el-button type="primary" size="small" @click="openAiAvatarUpload">更换头像</el-button>
          </div>
          
          <el-form :model="aiForm" label-width="100px" class="profile-form">
            <el-form-item label="助手名称">
              <el-input v-model="aiForm.aiName" placeholder="请输入AI助手名称" />
            </el-form-item>
            <el-form-item label="助手描述">
              <el-input 
                v-model="aiForm.aiDescription" 
                type="textarea" 
                :rows="3" 
                placeholder="请输入AI助手描述" 
              />
            </el-form-item>
          </el-form>

          <div class="card-actions">
            <el-button type="primary" @click="saveAiSetting">保存设置</el-button>
          </div>
        </el-card>

        <!-- 头像上传弹窗 -->
        <div v-if="showAvatarDialog" class="avatar-modal-overlay">
          <div class="avatar-modal">
            <div class="modal-header">
              <h3>{{ isAiAvatar ? '设置AI头像' : '设置用户头像' }}</h3>
              <button class="close-btn" @click="closeAvatarDialog">×</button>
            </div>
            <div class="modal-body">
              <!-- 自定义上传区域 -->
              <div class="upload-section">
                <h4>上传自定义头像</h4>
                <div 
                  class="upload-area" 
                  @click="triggerFileInput"
                  @dragover.prevent
                  @drop.prevent="handleDrop"
                >
                  <input 
                    ref="fileInput" 
                    type="file" 
                    accept="image/*" 
                    class="file-input"
                    @change="handleFileSelect"
                  />
                  <div v-if="!previewImage" class="upload-placeholder">
                    <el-icon size="48" color="#999"><Upload /></el-icon>
                    <p>点击或拖拽上传图片</p>
                    <p class="hint">支持 JPG、PNG、GIF 格式，大小不超过 2MB</p>
                  </div>
                  <img v-else :src="previewImage" alt="预览" class="preview-img" />
                </div>
              </div>
              
              <!-- 预设头像选项 -->
              <div class="preset-section">
                <h4>或选择预设头像</h4>
                <div class="avatar-grid">
                  <div 
                    v-for="avatar in avatarOptions" 
                    :key="avatar"
                    class="avatar-option"
                    :class="{ selected: selectedAvatar === avatar }"
                    @click="selectPresetAvatar(avatar)"
                  >
                    <img :src="avatar" alt="头像" class="avatar-option-img" />
                  </div>
                </div>
              </div>
            </div>
            <div class="modal-footer">
              <button class="cancel-btn" @click="closeAvatarDialog">取消</button>
              <button class="confirm-btn" @click="confirmAvatarUpload">确认</button>
            </div>
          </div>
        </div>
      </div>
    </el-main>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive, defineExpose } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/userStore'
import { ElMessage } from 'element-plus'
import { Upload } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const userForm = reactive({
  username: '',
  email: '',
  avatar: ''
})

const aiForm = reactive({
  aiName: '',
  aiAvatar: '',
  aiDescription: ''
})

const showAvatarDialog = ref(false)
const isAiAvatar = ref(false)
const selectedAvatar = ref('')
const previewImage = ref('')
const fileInput = ref(null)
const uploadedFile = ref(null)

// 预设头像选项（使用DiceBear头像服务）
const avatarOptions = [
  'https://api.dicebear.com/7.x/avataaars/svg?seed=user1',
  'https://api.dicebear.com/7.x/avataaars/svg?seed=user2',
  'https://api.dicebear.com/7.x/avataaars/svg?seed=user3',
  'https://api.dicebear.com/7.x/avataaars/svg?seed=user4',
  'https://api.dicebear.com/7.x/bottts/svg?seed=ai1',
  'https://api.dicebear.com/7.x/bottts/svg?seed=ai2',
  'https://api.dicebear.com/7.x/bottts/svg?seed=ai3',
  'https://api.dicebear.com/7.x/bottts/svg?seed=ai4',
  'https://api.dicebear.com/7.x/identicon/svg?seed=icon1',
  'https://api.dicebear.com/7.x/identicon/svg?seed=icon2',
  'https://api.dicebear.com/7.x/identicon/svg?seed=icon3',
  'https://api.dicebear.com/7.x/identicon/svg?seed=icon4',
  'https://api.dicebear.com/7.x/pixel-art/svg?seed=pixel1',
  'https://api.dicebear.com/7.x/pixel-art/svg?seed=pixel2',
  'https://api.dicebear.com/7.x/pixel-art/svg?seed=pixel3',
  'https://api.dicebear.com/7.x/pixel-art/svg?seed=pixel4'
]

onMounted(async () => {
  try {
    await userStore.getProfile()
    if (userStore.user) {
      userForm.username = userStore.user.username
      userForm.email = userStore.user.email
      userForm.avatar = userStore.user.avatar || 'https://api.dicebear.com/7.x/avataaars/svg?seed=default'
    }
    if (userStore.aiSetting) {
      aiForm.aiName = userStore.aiSetting.aiName
      aiForm.aiAvatar = userStore.aiSetting.aiAvatar
      aiForm.aiDescription = userStore.aiSetting.aiDescription
    }
  } catch (error) {
    console.error('Failed to load profile:', error)
    ElMessage.error('加载个人信息失败')
  }
})

const goBack = () => {
  router.push('/')
}

const openAvatarUpload = () => {
  isAiAvatar.value = false
  selectedAvatar.value = ''
  previewImage.value = ''
  uploadedFile.value = null
  showAvatarDialog.value = true
}

const openAiAvatarUpload = () => {
  isAiAvatar.value = true
  selectedAvatar.value = ''
  previewImage.value = ''
  uploadedFile.value = null
  showAvatarDialog.value = true
}

const closeAvatarDialog = () => {
  showAvatarDialog.value = false
  previewImage.value = ''
  uploadedFile.value = null
  selectedAvatar.value = ''
}

const triggerFileInput = () => {
  fileInput.value?.click()
}

const handleFileSelect = (event) => {
  const file = event.target.files?.[0]
  if (file) {
    validateAndPreview(file)
  }
}

const handleDrop = (event) => {
  const file = event.dataTransfer?.files?.[0]
  if (file && file.type.startsWith('image/')) {
    validateAndPreview(file)
  }
}

const validateAndPreview = (file) => {
  // 验证文件类型
  if (!file.type.startsWith('image/')) {
    ElMessage.error('请上传图片文件')
    return
  }
  
  // 验证文件大小（2MB）
  if (file.size > 2 * 1024 * 1024) {
    ElMessage.error('图片大小不能超过 2MB')
    return
  }
  
  // 预览图片
  const reader = new FileReader()
  reader.onload = (e) => {
    previewImage.value = e.target?.result
    uploadedFile.value = file
    selectedAvatar.value = ''
  }
  reader.readAsDataURL(file)
}

const selectPresetAvatar = (avatar) => {
  selectedAvatar.value = avatar
  previewImage.value = ''
  uploadedFile.value = null
}

const confirmAvatarUpload = async () => {
  if (uploadedFile.value) {
    // 上传自定义头像
    await uploadCustomAvatar(uploadedFile.value)
  } else if (selectedAvatar.value) {
    // 使用预设头像
    if (isAiAvatar.value) {
      aiForm.aiAvatar = selectedAvatar.value
    } else {
      userForm.avatar = selectedAvatar.value
    }
    ElMessage.success('头像已更换')
    closeAvatarDialog()
  } else {
    ElMessage.warning('请选择或上传头像')
    return
  }
}

const uploadCustomAvatar = async (file) => {
  const formData = new FormData()
  formData.append('file', file)
  formData.append('type', isAiAvatar.value ? 'ai' : 'user')
  
  try {
    const url = '/upload/avatar'
    console.log('Upload URL:', url)
    console.log('Token:', localStorage.getItem('token'))
    const response = await fetch(url, {
      method: 'POST',
      headers: {
        'Authorization': localStorage.getItem('token') || ''
      },
      body: formData
    })
    
    const result = await response.json()
    if (result.code === 200) {
      const avatarUrl = '/api' + result.data.url
      if (isAiAvatar.value) {
        aiForm.aiAvatar = avatarUrl
        // 更新store中的AI头像
        if (userStore.aiSetting) {
          userStore.aiSetting.aiAvatar = avatarUrl
        }
      } else {
        userForm.avatar = avatarUrl
        // 更新store中的用户头像
        if (userStore.user) {
          userStore.user.avatar = avatarUrl
        }
      }
      ElMessage.success('头像上传成功')
      closeAvatarDialog()
    } else {
      ElMessage.error('上传失败：' + result.message)
    }
  } catch (error) {
    console.error('Upload failed:', error)
    ElMessage.error('上传失败，请重试')
  }
}

const saveUserProfile = async () => {
  try {
    await userStore.updateProfile({
      username: userForm.username,
      email: userForm.email,
      avatar: userForm.avatar
    })
    ElMessage.success('个人信息更新成功')
  } catch (error) {
    ElMessage.error('更新失败：' + error.message)
  }
}

const saveAiSetting = async () => {
  try {
    await userStore.updateAiSetting({
      aiName: aiForm.aiName,
      aiAvatar: aiForm.aiAvatar,
      aiDescription: aiForm.aiDescription
    })
    ElMessage.success('AI助手设置更新成功')
  } catch (error) {
    ElMessage.error('更新失败：' + error.message)
  }
}

defineExpose({
  showAvatarDialog
})
</script>

<style scoped>
.profile-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.title {
  font-size: 24px;
  font-weight: bold;
}

.main {
  flex: 1;
  padding: 20px;
  background-color: #f5f7fa;
}

.profile-content {
  max-width: 600px;
  margin: 0 auto;
}

.profile-card {
  margin-bottom: 20px;
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}

.avatar-preview {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  overflow: hidden;
  border: 3px solid #409eff;
}

.avatar-preview.ai-avatar {
  border-color: #67c23a;
}

.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.profile-form {
  margin-bottom: 20px;
}

.card-actions {
  text-align: right;
}

/* 自定义弹窗样式 */
.avatar-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.avatar-modal {
  background-color: white;
  border-radius: 12px;
  width: 600px;
  max-width: 90%;
  max-height: 80vh;
  overflow-y: auto;
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #eee;
}

.modal-header h3 {
  margin: 0;
  font-size: 18px;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  cursor: pointer;
  color: #999;
  padding: 0;
  line-height: 1;
}

.modal-body {
  padding: 20px;
}

.modal-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding: 16px 20px;
  border-top: 1px solid #eee;
}

.cancel-btn {
  padding: 8px 16px;
  border: 1px solid #ddd;
  border-radius: 4px;
  background-color: white;
  cursor: pointer;
}

.confirm-btn {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  background-color: #409eff;
  color: white;
  cursor: pointer;
}

/* 上传区域样式 */
.upload-section {
  margin-bottom: 24px;
}

.upload-section h4 {
  margin: 0 0 12px 0;
  font-size: 14px;
  font-weight: 600;
}

.upload-area {
  border: 2px dashed #d9d9d9;
  border-radius: 8px;
  padding: 30px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
}

.upload-area:hover {
  border-color: #409eff;
  background-color: #f5f7fa;
}

.file-input {
  display: none;
}

.upload-placeholder p {
  margin: 8px 0;
  color: #666;
}

.upload-placeholder .hint {
  font-size: 12px;
  color: #999;
}

.preview-img {
  max-width: 100%;
  max-height: 200px;
  border-radius: 8px;
}

/* 预设头像区域样式 */
.preset-section h4 {
  margin: 0 0 12px 0;
  font-size: 14px;
  font-weight: 600;
}

.avatar-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
}

.avatar-option {
  padding: 8px;
  border: 2px solid transparent;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
}

.avatar-option:hover {
  border-color: #409eff;
}

.avatar-option.selected {
  border-color: #409eff;
  background-color: #e6f7ff;
}

.avatar-option-img {
  width: 100%;
  height: auto;
  border-radius: 8px;
}
</style>