import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import api from '@/api'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))
  
  const isLoggedIn = computed(() => !!token.value)
  const isAdmin = computed(() => userInfo.value?.role === 1)
  const username = computed(() => userInfo.value?.username || '')
  const nickname = computed(() => userInfo.value?.nickname || userInfo.value?.username || '')
  
  const setToken = (newToken) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }
  
  const setUserInfo = (info) => {
    userInfo.value = info
    localStorage.setItem('userInfo', JSON.stringify(info))
  }
  
  const login = async (username, password) => {
    const res = await api.auth.login({ username, password })
    if (res.code === 200) {
      setToken(res.data.token)
      setUserInfo(res.data.user)
      return true
    }
    throw new Error(res.message)
  }
  
  const logout = () => {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }
  
  const fetchUserInfo = async () => {
    try {
      const res = await api.auth.getCurrentUser()
      if (res.code === 200) {
        setUserInfo(res.data)
      }
    } catch (error) {
      console.error('获取用户信息失败:', error)
    }
  }
  
  return {
    token,
    userInfo,
    isLoggedIn,
    isAdmin,
    username,
    nickname,
    setToken,
    setUserInfo,
    login,
    logout,
    fetchUserInfo
  }
})
