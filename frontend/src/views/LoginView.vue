<template>
  <div class="login-container">
    <!-- 背景特效 -->
    <div class="background-effects">
      <div class="effect effect-1"></div>
      <div class="effect effect-2"></div>
      <div class="effect effect-3"></div>
      <div class="effect effect-4"></div>
      <div class="effect effect-5"></div>
    </div>
    
    <!-- 登录卡片 -->
    <div class="login-card">
      <div class="login-header">
        <div class="logo">
          <div class="logo-icon">
            <span class="logo-text">JM</span>
          </div>
        </div>
        <h2 class="login-title">系统登录</h2>
        <p class="login-subtitle">请输入您的账号和密码</p>
      </div>
      <div class="login-body">
        <form @submit.prevent="handleLogin" class="login-form">
          <div class="form-item">
            <div class="input-wrapper">
              <div class="input-icon">👤</div>
              <input 
                type="text" 
                id="username" 
                v-model="form.username" 
                placeholder="请输入用户名" 
                class="form-input"
                required
                autocomplete="username"
              />
            </div>
          </div>
          <div class="form-item">
            <div class="input-wrapper">
              <div class="input-icon">🔒</div>
              <input 
                type="password" 
                id="password" 
                v-model="form.password" 
                placeholder="请输入密码" 
                class="form-input"
                required
                autocomplete="current-password"
              />
            </div>
          </div>
          <div class="form-row">
            <div class="form-checkbox">
              <input 
                type="checkbox" 
                id="remember" 
                v-model="form.remember"
                class="custom-checkbox"
              />
              <label for="remember" class="checkbox-label">记住密码</label>
            </div>
            <div class="forgot-password">
              <a href="#" class="forgot-link">忘记密码？</a>
            </div>
          </div>
          <button type="submit" class="btn btn-primary" :disabled="isLoading">
            <span v-if="isLoading" class="loading-spinner"></span>
            <span v-else class="login-btn-text">{{ isLoading ? '登录中...' : '登录' }}</span>
          </button>
        </form>
        <div class="login-footer">
          <div class="footer-text">
            <span>© 2025 Java Manager System</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '../stores/auth'

const router = useRouter()
const authStore = useAuthStore()

const form = ref({
  username: '',
  password: '',
  remember: false
})

const isLoading = ref(false)

const handleLogin = async () => {
  isLoading.value = true
  
  try {
    // 调用登录API
    await authStore.login(form.value)
    // 登录成功，获取最新用户信息
    await authStore.getUserInfo()
    // 只有在getUserInfo成功后才跳转到首页
    if (authStore.userInfo) {
      await router.push('/')
    } else {
      throw new Error('获取用户信息失败')
    }
  } catch (error) {
    console.error('登录失败:', error)
    // 可以添加错误提示
    message.error('登录失败: 用户名或密码不正确')
  } finally {
    isLoading.value = false
  }
}
</script>

<style scoped>
/* 基础样式重置 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

/* 登录容器 */
.login-container {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
  position: relative;
  overflow: hidden;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

/* 背景特效 */
.background-effects {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 1;
  pointer-events: none;
}

.effect {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  animation: float 6s ease-in-out infinite;
  backdrop-filter: blur(10px);
}

.effect-1 {
  width: 100px;
  height: 100px;
  top: 10%;
  left: 10%;
  animation-delay: 0s;
}

.effect-2 {
  width: 150px;
  height: 150px;
  top: 60%;
  right: 15%;
  animation-delay: 2s;
}

.effect-3 {
  width: 80px;
  height: 80px;
  bottom: 20%;
  left: 20%;
  animation-delay: 4s;
}

.effect-4 {
  width: 120px;
  height: 120px;
  top: 30%;
  right: 30%;
  animation-delay: 1s;
}

.effect-5 {
  width: 90px;
  height: 90px;
  bottom: 40%;
  left: 70%;
  animation-delay: 3s;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0px) rotate(0deg);
    opacity: 0.6;
  }
  50% {
    transform: translateY(-30px) rotate(180deg);
    opacity: 0.3;
  }
}

/* 登录卡片 */
.login-card {
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  width: 100%;
  max-width: 450px;
  overflow: hidden;
  position: relative;
  z-index: 2;
  backdrop-filter: blur(10px);
  border: 1px solid rgba(255, 255, 255, 0.2);
  animation: slideUp 0.6s ease-out;
  transition: all 0.3s ease;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(50px) scale(0.9);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.login-card:hover {
  box-shadow: 0 25px 70px rgba(0, 0, 0, 0.35);
  transform: translateY(-5px);
}

/* 登录头部 */
.login-header {
  padding: 40px 30px 30px;
  text-align: center;
  position: relative;
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  overflow: hidden;
}

.login-header::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.1), transparent);
  animation: shine 3s infinite;
}

@keyframes shine {
  0% {
    left: -100%;
  }
  100% {
    left: 100%;
  }
}

/* Logo */
.logo {
  display: flex;
  justify-content: center;
  margin-bottom: 20px;
}

.logo-icon {
  width: 60px;
  height: 60px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(10px);
  border: 2px solid rgba(255, 255, 255, 0.3);
  transition: all 0.3s ease;
}

.logo-icon:hover {
  transform: rotate(360deg) scale(1.1);
  background: rgba(255, 255, 255, 0.3);
}

.logo-text {
  font-size: 28px;
  font-weight: bold;
  color: white;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
}

.login-title {
  margin: 0 0 10px 0;
  font-size: 28px;
  font-weight: 700;
  color: white;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
  letter-spacing: 1px;
}

.login-subtitle {
  margin: 0;
  font-size: 14px;
  opacity: 0.9;
  color: rgba(255, 255, 255, 0.9);
  letter-spacing: 0.5px;
}

/* 登录主体 */
.login-body {
  padding: 35px;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 25px;
}

.form-item {
  position: relative;
}

.input-wrapper {
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.8);
  border: 2px solid #e0e0e0;
  border-radius: 12px;
  padding: 0 15px;
  transition: all 0.3s ease;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
}

.input-wrapper:focus-within {
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
  transform: translateY(-2px);
  background: white;
}

.input-icon {
  font-size: 18px;
  margin-right: 12px;
  color: #667eea;
  opacity: 0.7;
}

.form-input {
  flex: 1;
  padding: 16px 0;
  border: none;
  background: transparent;
  font-size: 16px;
  color: #333;
  outline: none;
  transition: all 0.3s ease;
}

.form-input::placeholder {
  color: #aaa;
  font-size: 15px;
}

.form-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.form-checkbox {
  display: flex;
  align-items: center;
  gap: 10px;
}

.custom-checkbox {
  width: 18px;
  height: 18px;
  accent-color: #667eea;
  cursor: pointer;
  transition: all 0.2s ease;
}

.custom-checkbox:hover {
  transform: scale(1.1);
}

.checkbox-label {
  font-size: 14px;
  color: #666;
  cursor: pointer;
  transition: all 0.2s ease;
}

.checkbox-label:hover {
  color: #667eea;
}

.forgot-password {
  font-size: 14px;
}

.forgot-link {
  color: #667eea;
  text-decoration: none;
  transition: all 0.2s ease;
  position: relative;
}

.forgot-link::after {
  content: '';
  position: absolute;
  bottom: -2px;
  left: 0;
  width: 0;
  height: 1px;
  background: #667eea;
  transition: width 0.2s ease;
}

.forgot-link:hover::after {
  width: 100%;
}

.forgot-link:hover {
  color: #764ba2;
}

/* 按钮 */
.btn {
  padding: 16px;
  border: none;
  border-radius: 12px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  position: relative;
  overflow: hidden;
}

.btn-primary {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.3);
}

.btn-primary::before {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.2), transparent);
  transition: left 0.5s ease;
}

.btn-primary:hover::before {
  left: 100%;
}

.btn-primary:hover:not(:disabled) {
  transform: translateY(-3px);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
  background: linear-gradient(135deg, #764ba2, #667eea);
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
}

/* 登录按钮文字 */
.login-btn-text {
  position: relative;
  z-index: 1;
  letter-spacing: 0.5px;
  font-weight: 600;
}

/* 加载动画 */
.loading-spinner {
  display: inline-block;
  width: 20px;
  height: 20px;
  border: 3px solid rgba(255, 255, 255, 0.3);
  border-radius: 50%;
  border-top-color: white;
  animation: spin 0.8s linear infinite;
  position: relative;
  z-index: 1;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

/* 登录页脚 */
.login-footer {
  margin-top: 30px;
  text-align: center;
}

.footer-text {
  font-size: 13px;
  color: #999;
  opacity: 0.8;
  letter-spacing: 0.5px;
}

/* 响应式设计 */
@media (max-width: 480px) {
  .login-card {
    margin: 20px;
    max-width: calc(100% - 40px);
  }
  
  .login-body {
    padding: 25px;
  }
  
  .login-header {
    padding: 30px 20px 25px;
  }
  
  .login-title {
    font-size: 24px;
  }
  
  .form-input {
    font-size: 15px;
  }
  
  .btn {
    padding: 14px;
    font-size: 15px;
  }
  
  .background-effects {
    display: none;
  }
}
</style>