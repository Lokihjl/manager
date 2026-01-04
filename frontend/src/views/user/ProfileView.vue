<template>
  <div class="profile-container">
    <div class="profile-header">
      <h2 class="profile-title">个人中心</h2>
      <p class="profile-subtitle">管理您的个人信息</p>
    </div>
    
    <div class="profile-content">
      <div class="profile-card">
        <div class="profile-info">
          <div class="avatar-section">
            <div class="avatar">
              <img v-if="userInfo?.avatar" :src="userInfo.avatar" alt="用户头像" class="avatar-image">
              <span v-else class="avatar-text">{{ userInfo?.username?.charAt(0).toUpperCase() || 'U' }}</span>
            </div>
            <input type="file" id="avatar-file" ref="avatarFile" class="avatar-file-input" accept="image/*" @change="handleFileChange">
            <button class="btn btn-secondary upload-btn" @click="triggerFileInput">
              <span>更换头像</span>
            </button>
            <div v-if="previewImage" class="preview-section">
              <h4>预览</h4>
              <img :src="previewImage" alt="预览" class="preview-image">
              <div class="preview-actions">
                <button class="btn btn-primary" @click="uploadAvatar">确定上传</button>
                <button class="btn btn-secondary" @click="cancelUpload">取消</button>
              </div>
            </div>
          </div>
          
          <div class="user-details">
            <div class="detail-item">
              <label class="detail-label">用户名</label>
              <span class="detail-value">{{ userInfo?.username || '未设置' }}</span>
            </div>
            <div class="detail-item">
              <label class="detail-label">邮箱</label>
              <span class="detail-value">{{ userInfo?.email || '未设置' }}</span>
            </div>
            <div class="detail-item">
              <label class="detail-label">手机号</label>
              <span class="detail-value">{{ userInfo?.phone || '未设置' }}</span>
            </div>
            <div class="detail-item">
              <label class="detail-label">角色</label>
              <span class="detail-value">{{ userInfo?.roleName || '普通用户' }}</span>
            </div>
          </div>
        </div>
      </div>
      
      <div class="settings-section">
        <div class="settings-card">
          <h3 class="settings-title">账户设置</h3>
          <div class="settings-form">
            <div class="form-row">
              <div class="form-group">
                <label for="oldPassword">原密码</label>
                <input type="password" id="oldPassword" v-model="passwordForm.oldPassword" class="form-input" placeholder="请输入原密码" />
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label for="newPassword">新密码</label>
                <input type="password" id="newPassword" v-model="passwordForm.newPassword" class="form-input" placeholder="请输入新密码" />
              </div>
              <div class="form-group">
                <label for="confirmPassword">确认新密码</label>
                <input type="password" id="confirmPassword" v-model="passwordForm.confirmPassword" class="form-input" placeholder="请确认新密码" />
              </div>
            </div>
            <div class="form-actions">
              <button type="button" class="btn btn-primary" @click="updatePassword">
                保存修改
              </button>
            </div>
          </div>
        </div>
      </div>
      
      <div class="settings-section">
        <div class="settings-card">
          <h3 class="settings-title">安全操作</h3>
          <div class="settings-actions">
            <button type="button" class="btn btn-danger" @click="handleLogout">
              退出登录
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useAuthStore } from '../../stores/auth'
import { changePassword } from '../../api/auth'
import request from '../../utils/request'

const authStore = useAuthStore()

// 获取用户信息
const userInfo = computed(() => authStore.userInfo)

// 密码修改表单
const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 头像上传相关
const avatarFile = ref<HTMLInputElement | null>(null)
const previewImage = ref<string | null>(null)
const selectedFile = ref<File | null>(null)

// 触发文件选择
const triggerFileInput = () => {
  avatarFile.value?.click()
}

// 处理文件选择
const handleFileChange = (event: Event) => {
  const input = event.target as HTMLInputElement
  if (input.files && input.files.length > 0) {
    selectedFile.value = input.files[0]
    // 生成预览图片
    const reader = new FileReader()
    reader.onload = (e) => {
      previewImage.value = e.target?.result as string
    }
    reader.readAsDataURL(selectedFile.value)
  }
}

// 上传头像
const uploadAvatar = async () => {
  if (!selectedFile.value) {
    alert('请选择要上传的图片')
    return
  }
  
  try {
    const formData = new FormData()
    formData.append('file', selectedFile.value)
    formData.append('userId', userInfo.value?.id?.toString() || '')
    
    const response = await request({
      url: '/api/user/avatar',
      method: 'post',
      data: formData
    })
    
    // 更新用户信息中的头像URL
    if (authStore.userInfo) {
      authStore.userInfo.avatar = response as string
      // 保存到本地存储
      localStorage.setItem('userInfo', JSON.stringify(authStore.userInfo))
    }
    
    // 重置预览和文件
    previewImage.value = null
    selectedFile.value = null
    if (avatarFile.value) {
      avatarFile.value.value = ''
    }
    
    alert('头像上传成功')
  } catch (err) {
    alert('头像上传失败，请稍后重试')
    console.error('头像上传失败:', err)
  }
}

// 取消上传
const cancelUpload = () => {
  previewImage.value = null
  selectedFile.value = null
  if (avatarFile.value) {
    avatarFile.value.value = ''
  }
}

// 更新密码
const updatePassword = async () => {
  // 简单的表单验证
  if (!passwordForm.value.oldPassword) {
    alert('请输入原密码')
    return
  }
  
  if (!passwordForm.value.newPassword) {
    alert('请输入新密码')
    return
  }
  
  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    alert('两次输入的新密码不一致')
    return
  }
  
  try {
    // 调用修改密码API
    const data = await changePassword(passwordForm.value)
    alert('密码更新成功')
    
    // 重置表单
    passwordForm.value = {
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    }
  } catch (err) {
    alert('密码更新失败，请稍后重试')
    console.error('密码更新失败:', err)
  }
}

// 退出登录
const handleLogout = () => {
  if (confirm('确定要退出登录吗？')) {
    authStore.logout()
  }
}
</script>

<style scoped>
.profile-container {
  padding: 20px;
  background: #fafafa;
  min-height: calc(100vh - 150px);
}

.profile-header {
  margin-bottom: 30px;
}

.profile-title {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  margin-bottom: 8px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.profile-subtitle {
  font-size: 14px;
  color: #909399;
  margin: 0;
}

.profile-content {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.profile-card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  padding: 24px;
  transition: all 0.3s ease;
}

.profile-card:hover {
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08);
  transform: translateY(-2px);
}

.profile-info {
  display: flex;
  gap: 32px;
  align-items: center;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
}

.avatar {
  width: 100px;
  height: 100px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 48px;
  font-weight: bold;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
  transition: all 0.3s ease;
}

.avatar:hover {
  transform: scale(1.05) rotate(5deg);
  box-shadow: 0 6px 16px rgba(102, 126, 234, 0.4);
}

.avatar-text {
  line-height: 1;
}

.upload-btn {
  padding: 8px 20px;
  font-size: 14px;
}

.user-details {
  flex: 1;
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 24px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.detail-label {
  font-size: 14px;
  color: #909399;
  font-weight: 500;
}

.detail-value {
  font-size: 16px;
  color: #303133;
  font-weight: 500;
  background: #f5f7fa;
  padding: 12px;
  border-radius: 8px;
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
}

.detail-value:hover {
  background: #ecf5ff;
  border-color: #d9ecff;
}

.settings-section {
  display: flex;
  gap: 24px;
}

.settings-card {
  flex: 1;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  padding: 24px;
  transition: all 0.3s ease;
}

.settings-card:hover {
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.08);
  transform: translateY(-2px);
}

.settings-title {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 24px;
}

.settings-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-group label {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.form-input {
  padding: 12px 16px;
  border: 1px solid #dcdfe6;
  border-radius: 8px;
  font-size: 14px;
  transition: all 0.3s ease;
  background: #fafafa;
}

.form-input:focus {
  outline: none;
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.1);
  background: white;
}

.form-actions {
  display: flex;
  justify-content: flex-start;
  gap: 12px;
  margin-top: 8px;
}

.settings-actions {
  display: flex;
  justify-content: flex-start;
  gap: 12px;
  margin-top: 8px;
}

/* 头像文件输入 */
.avatar-file-input {
  display: none;
}

/* 头像图片 */
.avatar-image {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  object-fit: cover;
}

/* 预览区域 */
.preview-section {
  margin-top: 20px;
  text-align: center;
  width: 100%;
}

.preview-section h4 {
  margin-bottom: 12px;
  color: #303133;
  font-size: 16px;
  font-weight: 600;
}

.preview-image {
  width: 150px;
  height: 150px;
  border-radius: 50%;
  object-fit: cover;
  border: 2px solid #667eea;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
  margin-bottom: 16px;
}

.preview-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
}

/* 按钮样式 */
.btn {
  padding: 12px 24px;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.btn-primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(102, 126, 234, 0.4);
  background: linear-gradient(135deg, #764ba2 0%, #667eea 100%);
}

.btn-secondary {
  background: white;
  color: #667eea;
  border: 1px solid #667eea;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.2);
}

.btn-secondary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
  background: rgba(102, 126, 234, 0.05);
}

.btn-danger {
  background: linear-gradient(135deg, #ff6b6b 0%, #ee5a24 100%);
  color: white;
  box-shadow: 0 4px 12px rgba(255, 107, 107, 0.3);
}

.btn-danger:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 16px rgba(255, 107, 107, 0.4);
  background: linear-gradient(135deg, #ee5a24 0%, #ff6b6b 100%);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .profile-info {
    flex-direction: column;
    text-align: center;
  }
  
  .user-details {
    grid-template-columns: 1fr;
  }
  
  .settings-section {
    flex-direction: column;
  }
  
  .form-row {
    grid-template-columns: 1fr;
  }
  
  .form-actions {
    flex-direction: column;
  }
}
</style>
