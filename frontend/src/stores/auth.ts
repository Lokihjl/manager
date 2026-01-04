import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { login as loginApi, logout as logoutApi, getUserInfo as getUserInfoApi } from '../api/auth'

interface UserInfo {
  id: number
  username: string
  email: string
  phone: string
  roles: string[]
  permissions: string[]
  avatar?: string
}

interface LoginForm {
  username: string
  password: string
  remember: boolean
}

export const useAuthStore = defineStore('auth', () => {
  const router = useRouter()
  
  // 状态
  const token = ref<string | null>(localStorage.getItem('token') || null)
  const userInfo = ref<UserInfo | null>(null)
  const isLoading = ref(false)
  const error = ref<string | null>(null)
  
  // 计算属性
  const isLoggedIn = computed(() => !!token.value)
  
  // 登录
  const login = async (form: LoginForm) => {
    isLoading.value = true
    error.value = null
    
    try {
      // 调用登录API
      const response = await loginApi(form)
      
      // 处理后端返回的数据结构
      let data = response
      let userData = null
      let tokenValue = null
      
      // 检查是否是标准的Result格式 { code, message, data }
      if (response && response.code !== undefined) {
        // 如果是标准格式，使用response.data
        if (response.code === 200 && response.data) {
          data = response.data
          userData = data.user || null
          tokenValue = data.token || null
        } else {
          throw new Error(response.message || '登录失败')
        }
      } else {
        // 否则直接使用response
        userData = data.user || null
        tokenValue = data.token || null
      }
      
      // 验证token是否存在
      if (!tokenValue) {
        throw new Error('登录失败: 未获取到token')
      }
      
      // 保存token
      token.value = tokenValue
      localStorage.setItem('token', tokenValue)
      
      // 保存用户信息
      userInfo.value = userData
      if (form.remember && userData) {
        localStorage.setItem('userInfo', JSON.stringify(userData))
      } else {
        localStorage.removeItem('userInfo')
      }
      
      return data
    } catch (err) {
      error.value = err instanceof Error ? err.message : '登录失败，请稍后重试'
      throw err
    } finally {
      isLoading.value = false
    }
  }
  
  // 登出
  const logout = async () => {
    try {
      // 调用登出API
      await logoutApi()
    } catch (err) {
      console.error('登出失败:', err)
    } finally {
      // 清除本地存储
      token.value = null
      userInfo.value = null
      localStorage.removeItem('token')
      localStorage.removeItem('userInfo')
      
      // 跳转到登录页
      router.push('/login')
    }
  }
  
  // 获取用户信息
  const getUserInfo = async () => {
    if (!token.value) return
    
    try {
      const response = await getUserInfoApi()
      
      let userData = null
      
      // 处理后端返回的数据结构
      if (response && response.code !== undefined) {
        // 标准Result格式 { code, message, data }
        if (response.code === 200 && response.data) {
          userData = response.data
        } else {
          throw new Error(response.message || '获取用户信息失败')
        }
      } else {
        // 直接返回用户信息
        userData = response.data || response
      }
      
      // 验证用户信息是否存在
      if (userData) {
        userInfo.value = userData
      } else {
        throw new Error('获取用户信息失败: 未获取到有效用户信息')
      }
    } catch (err) {
      console.error('获取用户信息失败:', err)
      logout()
      throw err // 重新抛出错误，让调用者知道获取用户信息失败
    }
  }
  
  // 初始化
  const init = () => {
    // 从localStorage加载用户信息
    const savedUserInfo = localStorage.getItem('userInfo')
    if (savedUserInfo) {
      userInfo.value = JSON.parse(savedUserInfo)
    }
  }
  
  return {
    // 状态
    token,
    userInfo,
    isLoading,
    error,
    
    // 计算属性
    isLoggedIn,
    
    // 方法
    login,
    logout,
    getUserInfo,
    init
  }
})