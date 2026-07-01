import request from '@/utils/request'

// 获取文档列表
export function getDocumentList() {
  return request({
    url: '/doc/list',
    method: 'get'
  })
}

// 上传文档
export function uploadDocument(data) {
  return request({
    url: '/doc/upload',
    method: 'post',
    data,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 删除文档
export function deleteDocument(id) {
  return request({
    url: `/doc/${id}`,
    method: 'delete'
  })
}