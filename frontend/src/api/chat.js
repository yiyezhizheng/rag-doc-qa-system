import request from '@/utils/request'

// 创建对话会话
export function createSession(docId) {
  return request({
    url: '/chat/session',
    method: 'post',
    data: { docId }
  })
}

// 获取对话历史
export function getSessionMessages(sessionId) {
  return request({
    url: `/chat/session/${sessionId}/messages`,
    method: 'get'
  })
}

// 发送问题
export function sendQuestion(data) {
  return request({
    url: '/chat/ask',
    method: 'post',
    data
  })
}