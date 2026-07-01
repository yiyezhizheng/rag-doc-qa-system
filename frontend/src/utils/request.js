import axios from 'axios'

// 创建请求实例
const service = axios.create({
  // 核心：基础路径，匹配你的后端上下文 /api
  baseURL: '/api',
  timeout: 120000
})

// 请求拦截器（自动带token）
service.interceptors.request.use(
  config => {
    const token = localStorage.getItem('token')
    if (token) {
      config.headers['Authorization'] = token
    }
    return config
  },
  error => Promise.reject(error)
)

// 响应拦截器
service.interceptors.response.use(
  res => res.data,
  error => {
    console.error('接口请求失败：', error)
    return Promise.reject(error)
  }
)

// 流式请求
export const streamRequest = async (url, data, onMessage, onSources) => {
  const token = localStorage.getItem('token')
  
  const response = await fetch('/api' + url, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Authorization': token || ''
    },
    body: JSON.stringify(data)
  })

  if (!response.ok) {
    throw new Error('流式请求失败')
  }

  const reader = response.body.getReader()
  const decoder = new TextDecoder('utf-8')
  
  while (true) {
    const { done, value } = await reader.read()
    if (done) break
    
    const text = decoder.decode(value, { stream: true })
    const lines = text.split('\n\n')
    
    for (const line of lines) {
      if (line.startsWith('data: ')) {
        try {
          const parsed = JSON.parse(line.slice(6))
          if (parsed.type === 'sources' && parsed.sources && onSources) {
            onSources(parsed.sources)
          } else if (parsed.type === 'content' && parsed.content && onMessage) {
            onMessage(parsed.content)
          }
        } catch (e) {
          console.error('解析流式数据失败:', e)
        }
      }
    }
  }
}

export default service