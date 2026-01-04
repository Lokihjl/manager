<template>
  <div class="user-view">
    <h1>用户管理</h1>
    
    <!-- 用户表单 -->
    <div class="user-form">
      <h2>{{ formTitle }}</h2>
      <form @submit.prevent="submitForm">
        <div class="form-grid">
          <div class="form-row">
            <label>用户名:</label>
            <input v-model="form.username" type="text" required>
          </div>
          
          <div class="form-row">
            <label>密码:</label>
            <input v-model="form.password" type="password" :required="!isEdit" :placeholder="isEdit ? '留空则不修改密码' : ''">
          </div>
          
          <div class="form-row">
            <label>邮箱:</label>
            <input v-model="form.email" type="email" required>
          </div>
          
          <div class="form-row">
            <label>电话:</label>
            <input v-model="form.phone" type="tel" required>
          </div>
          
          <div class="form-row">
            <label>状态:</label>
            <select v-model="form.status">
              <option :value="1">启用</option>
              <option :value="0">禁用</option>
            </select>
          </div>
        </div>
        
        <!-- 角色选择区域 -->
        <div class="form-row role-section">
          <label>分配角色:</label>
          <div class="role-checkboxes">
            <div v-for="role in availableRoles" :key="role.id" class="role-checkbox">
              <label>
                <input 
                  type="checkbox" 
                  :value="role.id" 
                  v-model="form.roleIds"
                >
                <span class="role-info">
                  <strong>{{ role.name }}</strong>
                  <small v-if="role.code">({{ role.code }})</small>
                </span>
              </label>
            </div>
          </div>
          <div v-if="availableRoles.length === 0" class="no-roles">
            暂无可用角色
          </div>
        </div>
        
        <!-- 已选择的角色显示 -->
        <div v-if="form.roleIds.length > 0" class="selected-roles">
          <label>已选择的角色:</label>
          <div class="role-tags">
            <span v-for="roleId in form.roleIds" :key="roleId" class="role-tag selected">
              {{ getRoleName(roleId) }}
            </span>
          </div>
        </div>
        
        <div class="form-actions">
          <button type="submit" class="submit-btn">{{ submitText }}</button>
          <button type="button" @click="resetForm" class="reset-btn">重置</button>
        </div>
      </form>
    </div>
    
    <!-- 用户列表 -->
    <div class="user-list">
      <div class="list-header">
        <h2>用户列表</h2>
        <div class="total-info">共 {{ total }} 个用户</div>
      </div>
      
      <div class="table-container">
        <table class="user-table">
          <thead>
            <tr>
              <th class="col-id">ID</th>
              <th class="col-username">用户名</th>
              <th class="col-email">邮箱</th>
              <th class="col-phone">电话</th>
              <th class="col-status">状态</th>
              <th class="col-roles">角色</th>
              <th class="col-actions">操作</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="user in users" :key="user.id" class="user-row">
              <td class="col-id">{{ user.id }}</td>
              <td class="col-username">{{ user.username }}</td>
              <td class="col-email">{{ user.email }}</td>
              <td class="col-phone">{{ user.phone }}</td>
              <td class="col-status">
                <span :class="['status-badge', user.status === 1 ? 'active' : 'inactive']">
                  {{ user.status === 1 ? '启用' : '禁用' }}
                </span>
              </td>
              <td class="col-roles">
                <div v-if="user.roles && user.roles.length > 0" class="role-tags">
                  <span v-for="role in user.roles" :key="role.id" class="role-tag">
                    {{ role.name }}
                  </span>
                </div>
                <span v-else class="no-role">无角色</span>
              </td>
              <td class="col-actions">
                <button @click="editUser(user)" class="edit-btn">编辑</button>
                <button @click="deleteUser(user.id)" class="delete-btn">删除</button>
              </td>
            </tr>
            <tr v-if="users.length === 0">
              <td colspan="7" class="no-data">暂无用户数据</td>
            </tr>
          </tbody>
        </table>
      </div>
      
      <!-- 分页控件 -->
      <div class="pagination" v-if="totalPages > 1">
        <div class="pagination-info">
          <span>显示第 {{ (currentPage - 1) * pageSize + 1 }} - {{ Math.min(currentPage * pageSize, total) }} 条，共 {{ total }} 条</span>
        </div>
        <div class="pagination-controls">
          <button 
            @click="changePage(1)" 
            :disabled="currentPage <= 1"
            class="page-btn"
          >
            首页
          </button>
          <button 
            @click="changePage(currentPage - 1)" 
            :disabled="currentPage <= 1"
            class="page-btn"
          >
            上一页
          </button>
          <span class="page-numbers">
            <button 
              v-for="page in getPageNumbers()" 
              :key="page"
              @click="changePage(page)" 
              :class="['page-number', { active: page === currentPage }]"
            >
              {{ page }}
            </button>
          </span>
          <button 
            @click="changePage(currentPage + 1)" 
            :disabled="currentPage >= totalPages"
            class="page-btn"
          >
            下一页
          </button>
          <button 
            @click="changePage(totalPages)" 
            :disabled="currentPage >= totalPages"
            class="page-btn"
          >
            末页
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* 用户管理页面样式 */
.user-view {
  padding: 20px;
  max-width: 1400px;
  margin: 0 auto;
  background: #f5f7fa;
  min-height: 100vh;
}

h1 {
  color: #303133;
  margin-bottom: 30px;
  text-align: center;
  font-size: 28px;
  font-weight: 600;
  position: relative;
}

h1::after {
  content: '';
  display: block;
  width: 80px;
  height: 4px;
  background: linear-gradient(90deg, #409eff, #66b1ff);
  margin: 10px auto;
  border-radius: 2px;
}

h2 {
  color: #303133;
  font-size: 20px;
  font-weight: 600;
  margin: 0 0 20px 0;
}

/* 表单样式 */
.user-form {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  margin-bottom: 30px;
  overflow: hidden;
  border: 1px solid #ebeef5;
}

.user-form h2 {
  background: linear-gradient(135deg, #409eff, #66b1ff);
  color: white;
  margin: 0;
  padding: 20px 30px;
  font-size: 18px;
  font-weight: 600;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
  padding: 30px;
}

.form-row {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-row label {
  font-weight: 500;
  color: #606266;
  font-size: 14px;
}

.form-row input,
.form-row select {
  padding: 12px 16px;
  border: 2px solid #ebeef5;
  border-radius: 8px;
  font-size: 14px;
  transition: all 0.3s ease;
  background: #fff;
}

.form-row input:focus,
.form-row select:focus {
  outline: none;
  border-color: #409eff;
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.1);
}

.form-row input::placeholder {
  color: #c0c4cc;
}

/* 角色选择区域 */
.role-section {
  grid-column: 1 / -1;
  margin-top: 10px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.role-checkboxes {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 12px;
  margin-top: 10px;
}

.role-checkbox {
  padding: 12px;
  border: 2px solid #ebeef5;
  border-radius: 8px;
  transition: all 0.3s ease;
  cursor: pointer;
}

.role-checkbox:hover {
  border-color: #409eff;
  background: #f0f9ff;
}

.role-checkbox input[type="checkbox"] {
  margin-right: 10px;
  transform: scale(1.1);
}

.role-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.role-info strong {
  color: #303133;
  font-size: 14px;
}

.role-info small {
  color: #909399;
  font-size: 12px;
}

.no-roles {
  padding: 20px;
  text-align: center;
  color: #909399;
  background: #f5f7fa;
  border-radius: 8px;
  margin-top: 10px;
}

/* 已选择的角色显示 */
.selected-roles {
  grid-column: 1 / -1;
  padding: 15px 20px;
  background: #f0f9ff;
  border-radius: 8px;
  border: 1px solid #b3d8ff;
  margin-top: 15px;
}

.selected-roles label {
  color: #409eff;
  font-weight: 600;
  margin-bottom: 10px;
  display: block;
}

.role-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.role-tag {
  background: #409eff;
  color: white;
  padding: 6px 12px;
  border-radius: 16px;
  font-size: 13px;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 6px;
}

.role-tag.selected {
  background: #67c23a;
  position: relative;
}

.form-actions {
  grid-column: 1 / -1;
  display: flex;
  gap: 15px;
  justify-content: center;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.submit-btn {
  padding: 12px 30px;
  background: linear-gradient(135deg, #409eff, #66b1ff);
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 600;
  transition: all 0.3s ease;
  min-width: 100px;
}

.submit-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
}

.reset-btn {
  padding: 12px 30px;
  background: #909399;
  color: white;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 600;
  transition: all 0.3s ease;
  min-width: 100px;
}

.reset-btn:hover {
  background: #a6a9af;
  transform: translateY(-1px);
}

/* 列表样式 */
.user-list {
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  overflow: hidden;
  border: 1px solid #ebeef5;
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 30px;
  background: #f5f7fa;
  border-bottom: 1px solid #ebeef5;
}

.total-info {
  color: #606266;
  font-size: 14px;
  font-weight: 500;
}

.table-container {
  overflow-x: auto;
}

.user-table {
  width: 100%;
  border-collapse: collapse;
}

.user-table th {
  background: #f5f7fa;
  font-weight: 600;
  color: #303133;
  font-size: 14px;
  padding: 16px 12px;
  text-align: left;
  border-bottom: 2px solid #ebeef5;
  white-space: nowrap;
}

.user-table td {
  padding: 16px 12px;
  border-bottom: 1px solid #ebeef5;
  color: #606266;
  font-size: 14px;
  vertical-align: middle;
}

.user-row:hover {
  background: #f5f7fa;
}

/* 表格列宽设置 */
.col-id { width: 60px; }
.col-username { width: 120px; }
.col-email { width: 200px; }
.col-phone { width: 130px; }
.col-status { width: 80px; }
.col-roles { width: 180px; }
.col-actions { width: 140px; }

/* 状态徽章 */
.status-badge {
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 600;
  text-align: center;
  display: inline-block;
  min-width: 40px;
}

.status-badge.active {
  background: #f0f9ff;
  color: #409eff;
  border: 1px solid #b3d8ff;
}

.status-badge.inactive {
  background: #fef0f0;
  color: #f56c6c;
  border: 1px solid #fbc4c4;
}

/* 角色标签 */
.role-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.role-tag {
  background: linear-gradient(135deg, #67c23a, #85ce61);
  color: white;
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
  white-space: nowrap;
}

.no-role {
  color: #c0c4cc;
  font-style: italic;
  font-size: 13px;
}

/* 操作按钮 */
.edit-btn {
  padding: 6px 12px;
  background: #409eff;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 12px;
  font-weight: 500;
  margin-right: 8px;
  transition: all 0.3s ease;
}

.edit-btn:hover {
  background: #66b1ff;
  transform: translateY(-1px);
}

.delete-btn {
  padding: 6px 12px;
  background: #f56c6c;
  color: white;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 12px;
  font-weight: 500;
  transition: all 0.3s ease;
}

.delete-btn:hover {
  background: #f78989;
  transform: translateY(-1px);
}

/* 无数据提示 */
.no-data {
  text-align: center;
  color: #909399;
  padding: 40px 20px;
  font-size: 14px;
}

/* 分页样式 */
.pagination {
  background: #f5f7fa;
  padding: 20px 30px;
  border-top: 1px solid #ebeef5;
}

.pagination-info {
  text-align: center;
  color: #606266;
  font-size: 14px;
  margin-bottom: 15px;
}

.pagination-controls {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.page-btn {
  padding: 8px 12px;
  background: #fff;
  color: #606266;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s ease;
}

.page-btn:hover:not(:disabled) {
  background: #409eff;
  color: white;
  border-color: #409eff;
}

.page-btn:disabled {
  background: #f5f7fa;
  color: #c0c4cc;
  cursor: not-allowed;
}

.page-numbers {
  display: flex;
  gap: 4px;
}

.page-number {
  padding: 8px 12px;
  background: #fff;
  color: #606266;
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s ease;
  min-width: 40px;
}

.page-number:hover {
  background: #409eff;
  color: white;
  border-color: #409eff;
}

.page-number.active {
  background: #409eff;
  color: white;
  border-color: #409eff;
  font-weight: 600;
}

/* 响应式设计 */
@media (max-width: 1024px) {
  .user-view {
    padding: 15px;
  }
  
  .form-grid {
    grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
    gap: 15px;
    padding: 20px;
  }
  
  .list-header {
    flex-direction: column;
    gap: 10px;
    align-items: flex-start;
  }
}

@media (max-width: 768px) {
  .form-grid {
    grid-template-columns: 1fr;
  }
  
  .role-checkboxes {
    grid-template-columns: 1fr;
  }
  
  .user-table {
    font-size: 12px;
  }
  
  .user-table th,
  .user-table td {
    padding: 8px 6px;
  }
  
  .pagination-controls {
    gap: 4px;
  }
  
  .page-btn,
  .page-number {
    padding: 6px 8px;
    font-size: 12px;
    min-width: 32px;
  }
  
  .form-actions {
    flex-direction: column;
  }
  
  .submit-btn,
  .reset-btn {
    width: 100%;
  }
}

@media (max-width: 480px) {
  .user-view {
    padding: 10px;
  }
  
  .user-form h2,
  .list-header {
    padding: 15px 20px;
  }
  
  .form-grid,
  .pagination {
    padding: 15px;
  }
  
  .page-numbers {
    display: none;
  }
}
</style>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useAuthStore } from '../stores/auth'

interface Role {
  id: number
  name: string
  code: string
  status: number
  createTime: string
  updateTime: string
}

interface User {
  id?: number
  username: string
  password: string
  email: string
  phone: string
  status: number
  createTime?: string
  updateTime?: string
  roleIds: number[]
  roles: Role[]
}

interface UserPageResponse {
  records: User[]
  total: number
  size: number
  current: number
  pages: number
}

const users = ref<User[]>([])
const availableRoles = ref<Role[]>([])
const form = ref<User>({
  username: '',
  password: '',
  email: '',
  phone: '',
  status: 1,
  roleIds: [],
  roles: []
})
const isEdit = ref(false)
const editId = ref<number | undefined>(undefined)

// 使用认证store
const authStore = useAuthStore()

// 分页相关
const currentPage = ref(1)
const pageSize = ref(10)
const totalPages = ref(1)
const total = ref(0)

const formTitle = computed(() => isEdit.value ? '编辑用户' : '添加用户')
const submitText = computed(() => isEdit.value ? '更新' : '添加')

// 获取角色列表
const getRoles = async () => {
  try {
    const response = await fetch('/api/role?current=1&size=100')
    if (response.ok) {
      const data = await response.json()
      availableRoles.value = data.records || []
    }
  } catch (error) {
    console.error('获取角色列表失败:', error)
    // 如果获取角色失败，使用默认角色
    availableRoles.value = [
      { id: 1, name: '超级管理员', code: 'admin', status: 1, createTime: '', updateTime: '' }
    ]
  }
}

// 获取用户列表
const getUsers = async () => {
  try {
    const token = authStore.token
    const response = await fetch(`/api/user?current=${currentPage.value}&size=${pageSize.value}`, {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    })
    if (response.ok) {
      const data: UserPageResponse = await response.json()
      users.value = data.records || []
      total.value = data.total || 0
      totalPages.value = data.pages || 1
    } else {
      console.error('获取用户列表失败:', response.statusText)
    }
  } catch (error) {
    console.error('获取用户列表失败:', error)
  }
}

// 分页功能
const changePage = (page: number) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page
    getUsers()
  }
}

// 提交表单
const submitForm = async () => {
  try {
    const token = authStore.token
    const url = isEdit.value && editId.value ? `/api/user` : '/api/user'
    const method = isEdit.value ? 'PUT' : 'POST'
    
    const requestBody = {
      ...form.value,
      id: editId.value
    }
    
    const response = await fetch(url, {
      method,
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify(requestBody)
    })
    
    if (response.ok) {
      // 重置表单
      resetForm()
      // 重新获取用户列表
      getUsers()
      alert(isEdit.value ? '用户更新成功！' : '用户添加成功！')
    } else {
      const error = await response.text()
      console.error('提交失败:', error)
      alert('操作失败，请重试')
    }
  } catch (error) {
    console.error('提交表单失败:', error)
    alert('操作失败，请重试')
  }
}

// 编辑用户
const editUser = (user: User) => {
  isEdit.value = true
  editId.value = user.id
  form.value = { 
    ...user,
    password: '' // 编辑时不显示密码
  }
}

// 删除用户
const deleteUser = async (id: number) => {
  if (confirm('确定要删除这个用户吗？')) {
    try {
      const token = authStore.token
      const response = await fetch(`/api/user/${id}`, {
        method: 'DELETE',
        headers: {
          'Authorization': `Bearer ${token}`
        }
      })
      
      if (response.ok) {
        // 重新获取用户列表
        getUsers()
        alert('用户删除成功！')
      } else {
        alert('删除失败，请重试')
      }
    } catch (error) {
      console.error('删除用户失败:', error)
      alert('删除失败，请重试')
    }
  }
}

// 重置表单
const resetForm = () => {
  form.value = {
    username: '',
    password: '',
    email: '',
    phone: '',
    status: 1,
    roleIds: [],
    roles: []
  }
  isEdit.value = false
  editId.value = undefined
}

// 获取角色名称
const getRoleName = (roleId: number): string => {
  const role = availableRoles.value.find(r => r.id === roleId)
  return role ? role.name : `角色${roleId}`
}

// 生成分页页码数组
const getPageNumbers = (): number[] => {
  const pages = []
  const start = Math.max(1, currentPage.value - 2)
  const end = Math.min(totalPages.value, currentPage.value + 2)
  
  for (let i = start; i <= end; i++) {
    pages.push(i)
  }
  return pages
}

// 组件挂载时获取数据
onMounted(() => {
  getUsers()
  getRoles()
})
</script>