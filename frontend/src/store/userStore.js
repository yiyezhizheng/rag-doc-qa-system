import { defineStore } from 'pinia'
import request from '@/utils/request'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    user: null,  // 用户信息
    aiSetting: null  // AI助手设置
  }),
  
  actions: {
    // 登录：验证返回结果并存储token
    async login(loginForm) {
      const res = await request.post('/auth/login', loginForm)
      // 检查返回码（后端成功码为200）
      if (res.code !== 200) {
        throw new Error(res.message || '登录失败')
      }
      // 存储token
      this.token = res.data.token
      localStorage.setItem('token', res.data.token)
      
      // 存储用户信息
      this.user = res.data.user
      return res
    },

    // 注册：验证返回结果
    async register(registerForm) {
      const res = await request.post('/auth/register', registerForm)
      // 检查返回码（后端成功码为200）
      if (res.code !== 200) {
        throw new Error(res.message || '注册失败')
      }
      return res
    },

    // 获取用户个人信息
    async getProfile() {
      const res = await request.get('/api/user/profile')
      if (res.code === 200) {
        this.user = {
          id: res.data.id,
          username: res.data.username,
          email: res.data.email,
          avatar: res.data.avatar
        }
        this.aiSetting = {
          aiName: res.data.aiName,
          aiAvatar: res.data.aiAvatar,
          aiDescription: res.data.aiDescription
        }
      }
      return res
    },

    // 更新用户个人信息
    async updateProfile(data) {
      const res = await request.put('/api/user/profile', data)
      if (res.code === 200) {
        this.user = {
          id: res.data.id,
          username: res.data.username,
          email: res.data.email,
          avatar: res.data.avatar
        }
        this.aiSetting = {
          aiName: res.data.aiName,
          aiAvatar: res.data.aiAvatar,
          aiDescription: res.data.aiDescription
        }
      }
      return res
    },

    // 更新AI助手设置
    async updateAiSetting(data) {
      const res = await request.put('/api/user/ai-setting', data)
      if (res.code === 200) {
        this.aiSetting = {
          aiName: res.data.aiName,
          aiAvatar: res.data.aiAvatar,
          aiDescription: res.data.aiDescription
        }
      }
      return res
    },

    // 退出登录
    logout() {
      this.token = ''
      this.user = null
      this.aiSetting = null
      localStorage.removeItem('token')
    }
  }
})