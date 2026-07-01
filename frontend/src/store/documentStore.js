import { defineStore } from 'pinia'
import request from '@/utils/request'

export const useDocumentStore = defineStore('document', {
  state: () => ({
    documents: [],
    loading: false
  }),
  
  actions: {
    // 获取文档列表
    async fetchDocuments() {
      this.loading = true
      try {
        const res = await request({
          url: '/doc/list',
          method: 'get'
        })
        this.documents = res.data
      } finally {
        this.loading = false
      }
    },
    
    // 上传文档
    async uploadFile(file) {
      const formData = new FormData()
      formData.append('file', file)
      const res = await request({
        url: '/doc/upload',
        method: 'post',
        data: formData,
        headers: {
          'Content-Type': 'multipart/form-data'
        }
      })
      // 上传成功后刷新列表
      await this.fetchDocuments()
      return res
    },
    
    // 删除文档
    async deleteDoc(id) {
      const res = await request({
        url: `/doc/${id}`,
        method: 'delete'
      })
      // 删除成功后刷新列表
      await this.fetchDocuments()
      return res
    }
  }
})