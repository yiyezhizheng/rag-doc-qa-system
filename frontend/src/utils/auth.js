const TOKEN_KEY = 'token'
const USER_KEY = 'rag_user'

// 存储token
export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
}

// 获取token
export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

// 移除token
export function removeToken() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}

// 存储用户信息
export function setUser(user) {
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

// 获取用户信息
export function getUser() {
  const userStr = localStorage.getItem(USER_KEY)
  return userStr ? JSON.parse(userStr) : null
}

// 判断是否登录
export function isLoggedIn() {
  return !!getToken()
}