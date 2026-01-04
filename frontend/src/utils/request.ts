// 创建一个简单的请求函数
import JSONbig from 'json-bigint'
import message from './message'

const request = async (config: any) => {
  const { url, method = 'get', params = {}, data = {} } = config

  try {
    let fetchUrl = url
    let fetchOptions: any = {
      method,
      headers: {},
      credentials: 'include' // 包含cookie
    }

    // 添加token到请求头
    const token = localStorage.getItem('token')
    if (token) {
      fetchOptions.headers.Authorization = `Bearer ${token}`
    }

    // 处理GET请求的参数
    if (method.toLowerCase() === 'get' && Object.keys(params).length > 0) {
      const queryString = new URLSearchParams(params).toString()
      fetchUrl = `${url}?${queryString}`
    }

    // 处理POST、PUT等请求的数据
    if (method.toLowerCase() !== 'get') {
      // 如果是FormData类型，直接传递，不设置Content-Type
      if (data instanceof FormData) {
        fetchOptions.body = data
      } else if (Object.keys(data).length > 0) {
        // 否则，设置Content-Type为application/json并序列化数据
        fetchOptions.headers['Content-Type'] = 'application/json'
        fetchOptions.body = JSON.stringify(data)
      }
    }

    const response = await fetch(fetchUrl, fetchOptions)

    // 检查响应状态
    if (!response.ok) {
      if (response.status === 401) {
        // 未授权，清除本地存储的token和用户信息
        localStorage.removeItem('token')
        localStorage.removeItem('userInfo')
        // 跳转到登录页
        if (window.location.pathname !== '/login') {
          window.location.href = '/login'
        }
      }
      // 统一处理500错误消息
      if (response.status === 500) {
        throw new Error('服务开小差~')
      }
      const errorText = await response.text()
      throw new Error(errorText || `HTTP error! status: ${response.status}`)
    }

    // 解析响应数据
    let text = await response.text()
    try {
      const JSONbigString = JSONbig({ storeAsString: true });
      // 尝试解析为JSON
      const result = JSONbigString.parse(text);
      return result;
    } catch (e) {
      // 如果解析失败，返回原始文本
      return text;
    }
  } catch (error: any) {
    // 错误处理
    console.error('Request error:', error)
    // 使用自定义消息组件显示错误信息
    let errorMessage = error.message || '请求失败'
    // 检查是否包含500状态码
    if (errorMessage.includes('500') || errorMessage.includes('HTTP error! status: 500')) {
      errorMessage = '服务开小差~'
    }
    if (errorMessage !== 'Failed to fetch') {
      message.error(errorMessage)
    }
    throw error
  }
}

export default request
