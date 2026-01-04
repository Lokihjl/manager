import request from '../utils/request'

// 用户信息类型定义
export interface UserInfo {
  id: number
  username: string
  email: string
  phone: string
  roles: string[]
  permissions: string[]
}

// 登录表单类型定义
export interface LoginForm {
  username: string
  password: string
  remember: boolean
}

/**
 * 登录
 */
export const login = (data: LoginForm) => {
  return request({
    url: '/api/login',
    method: 'post',
    data
  })
}

/**
 * 登出
 */
export const logout = () => {
  return request({
    url: '/api/logout',
    method: 'post'
  })
}

/**
 * 获取用户信息
 */
export const getUserInfo = () => {
  return request({
    url: '/api/user/info',
    method: 'get'
  })
}

/**
 * 修改密码
 */
export const changePassword = (data: { oldPassword: string, newPassword: string, confirmPassword: string }) => {
  return request({
    url: '/api/user/change-password',
    method: 'post',
    data
  })
}
