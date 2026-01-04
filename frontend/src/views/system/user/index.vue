<template>
  <div class="user-management">
    <h2>用户管理</h2>
    
    <!-- 用户操作区 -->
    <div class="table-card">
      <div class="table-header">
        <h3>用户管理</h3>
        <button @click="openDetailDrawer()" class="btn btn-primary">添加用户</button>
      </div>
    </div>

    <!-- 用户列表 -->
    <div class="table-card">
      <div class="table-header">
        <h3>用户列表</h3>
      </div>
      <table class="data-table">
        <thead>
          <tr>
            <th @click="handleSort('id')" class="sortable">
              ID <span :class="['sort-icon', sortField === 'id' ? sortOrder : '']">{{ sortField === 'id' ? (sortOrder === 'asc' ? '↑' : '↓') : '' }}</span>
            </th>
            <th @click="handleSort('username')" class="sortable">
              用户名 <span :class="['sort-icon', sortField === 'username' ? sortOrder : '']">{{ sortField === 'username' ? (sortOrder === 'asc' ? '↑' : '↓') : '' }}</span>
            </th>
            <th @click="handleSort('email')" class="sortable">
              邮箱 <span :class="['sort-icon', sortField === 'email' ? sortOrder : '']">{{ sortField === 'email' ? (sortOrder === 'asc' ? '↑' : '↓') : '' }}</span>
            </th>
            <th @click="handleSort('phone')" class="sortable">
              电话 <span :class="['sort-icon', sortField === 'phone' ? sortOrder : '']">{{ sortField === 'phone' ? (sortOrder === 'asc' ? '↑' : '↓') : '' }}</span>
            </th>
            <th>角色</th>
            <th @click="handleSort('status')" class="sortable">
              状态 <span :class="['sort-icon', sortField === 'status' ? sortOrder : '']">{{ sortField === 'status' ? (sortOrder === 'asc' ? '↑' : '↓') : '' }}</span>
            </th>
            <th @click="handleSort('createTime')" class="sortable">
              创建时间 <span :class="['sort-icon', sortField === 'createTime' ? sortOrder : '']">{{ sortField === 'createTime' ? (sortOrder === 'asc' ? '↑' : '↓') : '' }}</span>
            </th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="user in users" :key="user.id" class="data-row">
            <td>{{ user.id }}</td>
            <td>{{ user.username }}</td>
            <td>{{ user.email }}</td>
            <td>{{ user.phone }}</td>
            <td>
              <span v-if="user.roles && user.roles.length > 0" class="role-tags">
                <span v-for="role in user.roles" :key="role.id" class="role-tag">{{ role.name }}</span>
              </span>
              <span v-else class="no-role">未分配</span>
            </td>
            <td>
              <span :class="['status-badge', user.status === 1 ? 'status-active' : 'status-inactive']">
                {{ user.status === 1 ? '启用' : '禁用' }}
              </span>
            </td>
            <td>{{ user.createTime }}</td>
            <td class="action-buttons">
              <button @click="editUser(user)" class="btn btn-edit">编辑</button>
              <button @click="user.id && deleteUser(user.id)" class="btn btn-delete">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
      
      <!-- 分页组件 -->
      <div class="pagination">
        <div class="pagination-info">
          共 {{ total }} 条记录，当前第 {{ currentPage }}/{{ totalPages }} 页
        </div>
        <div class="pagination-controls">
          <button @click="changePage(1)" :disabled="currentPage === 1" class="btn btn-pagination">首页</button>
          <button @click="changePage(currentPage - 1)" :disabled="currentPage === 1" class="btn btn-pagination">上一页</button>
          <div class="page-input">
            <input type="number" v-model.number="pageInput" :min="1" :max="totalPages" @change="goToPage" class="page-input-field" />
          </div>
          <button @click="changePage(currentPage + 1)" :disabled="currentPage === totalPages" class="btn btn-pagination">下一页</button>
          <button @click="changePage(totalPages)" :disabled="currentPage === totalPages" class="btn btn-pagination">末页</button>
          <div class="page-size-selector">
            <label>每页条数：</label>
            <select v-model.number="pageSize" @change="handlePageSizeChange" class="page-size-select">
              <option value="10">10</option>
              <option value="20">20</option>
              <option value="50">50</option>
              <option value="100">100</option>
            </select>
          </div>
        </div>
      </div>
    </div>

    <!-- 用户详情抽屉 -->
    <div v-if="detailDrawerVisible" class="drawer-overlay">
      <div class="drawer">
        <div class="drawer-header">
          <h3>{{ isEdit ? '编辑用户' : '添加用户' }}</h3>
          <button @click="closeDetailDrawer" class="drawer-close">&times;</button>
        </div>
        <div class="drawer-body">
          <div class="form-grid">
            <div class="form-item">
              <label>用户名</label>
              <input v-model="form.username" placeholder="请输入用户名" class="form-input" />
            </div>
            <div class="form-item">
              <label>密码</label>
              <input v-model="form.password" placeholder="请输入密码" type="password" class="form-input" />
            </div>
            <div class="form-item">
              <label>邮箱</label>
              <input v-model="form.email" placeholder="请输入邮箱" class="form-input" />
            </div>
            <div class="form-item">
              <label>电话</label>
              <input v-model="form.phone" placeholder="请输入电话" class="form-input" />
            </div>
            <div class="form-item">
              <label>状态</label>
              <select v-model="form.status" class="form-input">
                <option value="1">启用</option>
                <option value="0">禁用</option>
              </select>
            </div>
            <div class="form-item">
              <label>角色</label>
              <select v-model="form.roleId" class="form-input">
                <option :value="undefined">请选择角色</option>
                <option v-for="role in roles" :key="role.id" :value="role.id">{{ role.name }}</option>
              </select>
            </div>
          </div>
        </div>
        <div class="drawer-footer">
          <button @click="closeDetailDrawer" class="btn btn-secondary">取消</button>
          <button @click="submitForm" class="btn btn-primary">{{ submitText }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import request from '../../../utils/request'

interface Role {
  id: number
  name: string
  code?: string
  status?: number
  createTime?: string
  updateTime?: string
}

interface User {
  id?: number
  username: string
  password?: string
  email: string
  phone: string
  status: number
  roleId?: number
  roleIds?: number[]
  roles?: Role[]
  createTime?: string
  updateTime?: string
}

const users = ref<User[]>([])
const roles = ref<Role[]>([])
const form = ref<User>({
  username: '',
  password: '',
  email: '',
  phone: '',
  status: 1,
  roleId: undefined
})
const isEdit = ref(false)
const editId = ref<number | undefined>(undefined)
const detailDrawerVisible = ref(false)

const submitText = ref('添加')

// 排序和分页相关状态
const sortField = ref('id')
const sortOrder = ref('asc')
const currentPage = ref(1)
const pageSize = ref(10)
const pageInput = ref(1)
const total = ref(0)

// 计算总页数
const totalPages = computed(() => {
  return Math.ceil(total.value / pageSize.value) || 1
})

// 获取用户列表
const getUsers = async () => {
  try {
    // 调用后端API获取用户数据，使用request工具函数自动添加token
    const data = await request({
      url: '/api/user',
      method: 'get',
      params: {
        page: currentPage.value,
        pageSize: pageSize.value,
        sortField: sortField.value,
        sortOrder: sortOrder.value
      }
    })
    
    console.log('响应数据:', data)
    
    users.value = data.records || data
    total.value = data.total || users.value.length
    
    // 对前端数据进行排序，确保排序功能正常工作
    if (sortField.value) {
      users.value.sort((a, b) => {
        const aVal = a[sortField.value as keyof User]
        const bVal = b[sortField.value as keyof User]
        
        if (aVal === null || aVal === undefined) return 1
        if (bVal === null || bVal === undefined) return -1
        
        if (typeof aVal === 'string' && typeof bVal === 'string') {
          return sortOrder.value === 'asc' 
            ? aVal.localeCompare(bVal) 
            : bVal.localeCompare(aVal)
        } else {
          return sortOrder.value === 'asc' 
            ? (aVal as number) - (bVal as number) 
            : (bVal as number) - (aVal as number)
        }
      })
    }
  } catch (error) {
    console.error('获取用户列表失败:', error)
    // 清空用户列表，不使用假数据
    users.value = []
    total.value = 0
    // 显示错误信息
    alert('获取用户列表失败，请检查服务器连接或联系管理员')
  }
}

// 处理排序
const handleSort = (field: string) => {
  if (sortField.value === field) {
    // 切换排序方向
    sortOrder.value = sortOrder.value === 'asc' ? 'desc' : 'asc'
  } else {
    // 设置新的排序字段和默认排序方向
    sortField.value = field
    sortOrder.value = 'asc'
  }
  // 重新获取数据
  getUsers()
}

// 切换页面
const changePage = (page: number) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page
    pageInput.value = page
    getUsers()
  }
}

// 处理页码输入
const goToPage = () => {
  let page = pageInput.value
  if (isNaN(page)) {
    page = 1
  }
  page = Math.max(1, Math.min(page, totalPages.value))
  changePage(page)
}

// 处理每页条数变化
const handlePageSizeChange = () => {
  currentPage.value = 1
  pageInput.value = 1
  getUsers()
}

// 获取角色列表
const getRoles = async () => {
  try {
    // 调用后端API获取角色数据，使用request工具函数自动添加token
    const response = await request({
      url: '/api/role',
      method: 'get'
    })
    // 处理后端返回的数据结构 Result<List<Role>>
    if (response && response.data && Array.isArray(response.data)) {
      roles.value = response.data
    } else if (Array.isArray(response)) {
      // 如果直接返回数组
      roles.value = response
    } else {
      console.warn('角色数据格式异常:', response)
      roles.value = []
    }
  } catch (error) {
    console.error('获取角色列表失败:', error)
    // 使用模拟数据作为备用
    roles.value = [
      { id: 1, name: '超级管理员', code: 'admin' },
      { id: 2, name: '普通用户', code: 'user' }
    ]
  }
}

// 根据roleId获取角色名称
const getRoleName = (roleId?: number): string => {
  if (!roleId) return '未分配'
  const role = roles.value.find(r => r.id === roleId)
  return role ? role.name : '未分配'
}

// 表单验证
const validateForm = (): boolean => {
  if (!form.value.username.trim()) {
    alert('请输入用户名')
    return false
  }
  if (!isEdit.value && !form.value.password?.trim()) {
    alert('请输入密码')
    return false
  }
  if (form.value.email && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(form.value.email)) {
    alert('请输入有效的邮箱地址')
    return false
  }
  if (form.value.phone && !/^1[3-9]\d{9}$/.test(form.value.phone)) {
    alert('请输入有效的手机号码')
    return false
  }
  return true
}

// 提交表单
const submitForm = async () => {
  // 表单验证
  if (!validateForm()) return
  
  try {
    const userData = { ...form.value }
    // 如果是编辑且未输入新密码，则不发送密码字段
    if (isEdit.value && !userData.password?.trim()) {
      delete userData.password
    }
    
    // 处理角色ID，确保它是正确的类型
    if (userData.roleId === undefined) {
      delete userData.roleId
    }
    
    if (isEdit.value && editId.value) {
      // 更新用户
      await request({
        url: `/api/user`,
        method: 'put',
        data: { ...userData, id: editId.value }
      })
    } else {
      // 添加用户
      await request({
        url: `/api/user`,
        method: 'post',
        data: userData
      })
    }
    // 关闭抽屉
    closeDetailDrawer()
    // 重新获取用户列表
    getUsers()
  } catch (error) {
    console.error('提交表单失败:', error)
    alert('操作失败，请稍后重试')
  }
}

// 打开详情抽屉
const openDetailDrawer = (user?: User) => {
  if (user) {
    // 编辑模式
    isEdit.value = true
    editId.value = user.id
    
    // 处理角色数据：将 roleIds 数组的第一个值赋给 roleId
    const roleId = user.roleIds && user.roleIds.length > 0 ? user.roleIds[0] : undefined
    
    form.value = { 
      username: user.username,
      password: '', // 编辑时密码字段置空
      email: user.email || '',
      phone: user.phone || '',
      status: user.status || 1,
      roleId: roleId
    }
    submitText.value = '更新'
  } else {
    // 添加模式
    resetForm()
  }
  detailDrawerVisible.value = true
}

// 编辑用户
const editUser = (user: User) => {
  openDetailDrawer(user)
}

// 删除用户
const deleteUser = async (id: number) => {
  if (confirm('确定要删除这个用户吗？')) {
    try {
      await request({
        url: `/api/user/${id}`,
        method: 'delete'
      })
      // 重新获取用户列表
      getUsers()
    } catch (error) {
      console.error('删除用户失败:', error)
      alert('删除失败，请稍后重试')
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
    roleId: undefined
  }
  isEdit.value = false
  editId.value = undefined
  submitText.value = '添加'
}

// 关闭详情抽屉
const closeDetailDrawer = () => {
  detailDrawerVisible.value = false
  resetForm()
}

// 组件挂载时获取用户列表和角色列表
onMounted(async () => {
  await Promise.all([getUsers(), getRoles()])
})
</script>

<style scoped>
.user-management {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.form-card {
  background: white;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  margin-bottom: 30px;
}

.form-card h3 {
  margin-top: 0;
  margin-bottom: 20px;
  font-size: 18px;
  color: #333;
  border-bottom: 1px solid #f0f0f0;
  padding-bottom: 10px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 20px;
  margin-bottom: 20px;
}

.form-item {
  display: flex;
  flex-direction: column;
}

.form-item label {
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
  font-weight: 500;
}

.form-input {
  padding: 10px 12px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
  transition: all 0.3s ease;
  outline: none;
}

.form-input:focus {
  border-color: #667eea;
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.2);
}

.form-actions {
  display: flex;
  gap: 10px;
  justify-content: flex-end;
  padding-top: 20px;
  border-top: 1px solid #f0f0f0;
}

.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 4px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s ease;
  outline: none;
}

.btn-primary {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.btn-secondary {
  background: #f5f7fa;
  color: #606266;
  border: 1px solid #dcdfe6;
}

.btn-secondary:hover {
  background: #ecf5ff;
  border-color: #c6e2ff;
}

.table-card {
  background: white;
  border-radius: 8px;
  padding: 24px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  margin-bottom: 30px;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.table-header h3 {
  margin: 0;
  border-bottom: none;
  padding-bottom: 0;
}

/* 抽屉样式 */
.drawer-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: flex-end;
  justify-content: center;
  z-index: 1000;
}

.drawer {
  background: white;
  border-radius: 12px 12px 0 0;
  width: 100%;
  max-height: 70vh;
  overflow: hidden;
  box-shadow: 0 -10px 30px rgba(0, 0, 0, 0.3);
  display: flex;
  flex-direction: column;
  animation: slideUp 0.3s ease-out;
}

@keyframes slideUp {
  from {
    transform: translateY(100%);
  }
  to {
    transform: translateY(0);
  }
}

.drawer-header {
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #fafafa;
}

.drawer-header h3 {
  margin: 0;
  font-size: 18px;
  color: #333;
  border-bottom: none;
  padding-bottom: 0;
}

.drawer-close {
  background: none;
  border: none;
  font-size: 24px;
  color: #909399;
  cursor: pointer;
  padding: 0;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.drawer-close:hover {
  background: #f5f7fa;
  color: #606266;
}

.drawer-body {
  padding: 20px;
  overflow-y: auto;
  flex: 1;
  max-height: calc(70vh - 140px);
}

.drawer-footer {
  padding: 20px;
  border-top: 1px solid #f0f0f0;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  background: #fafafa;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 16px; /* 增大字体大小 */
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
}

.data-table thead {
  background-color: #f0f2f5; /* 调整背景色，使其更淡更清晰 */
}

.data-table th {
  padding: 15px 20px; /* 增加内边距 */
  text-align: left;
  color: #303133;
  font-weight: 600;
  border-bottom: 2px solid #e4e7ed;
  background-color: #f0f2f5;
  white-space: nowrap;
}

.data-table td {
  padding: 15px 20px; /* 增加内边距 */
  color: #303133;
  border-bottom: 1px solid #e4e7ed;
  background-color: white;
  white-space: nowrap;
}

.data-row {
  transition: background-color 0.3s ease;
}

.data-row:hover {
  background-color: #f5f7fa;
}

.status-badge {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
  text-transform: uppercase;
}

.status-active {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.status-inactive {
  background: rgba(245, 108, 108, 0.2);
  color: #f56c6c;
}

.action-buttons {
  display: flex;
  gap: 8px;
}

/* 角色标签样式 */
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
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
}

.role-tag:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
}

.no-role {
  color: #909399;
  font-style: italic;
  font-size: 14px;
}

.btn-edit {
  background: #ecf5ff;
  color: #409eff;
  padding: 6px 12px;
  font-size: 12px;
}

.btn-edit:hover {
  background: #c6e2ff;
}

.btn-delete {
  background: #fef0f0;
  color: #f56c6c;
  padding: 6px 12px;
  font-size: 12px;
}

.btn-delete:hover {
  background: #fbc4c4;
}

/* 排序样式 */
.sortable {
  cursor: pointer;
  user-select: none;
  position: relative;
  padding-right: 20px;
  background-color: #fafafa;
}

.sortable:hover {
  background-color: #f0f5ff;
}

.sort-icon {
  position: absolute;
  right: 8px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 12px;
  color: #909399;
}

.sort-icon.asc {
  color: #409eff;
}

.sort-icon.desc {
  color: #409eff;
}

/* 分页样式 */
.pagination {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #e4e7ed;
}

.pagination-info {
  font-size: 14px;
  color: #606266;
}

.pagination-controls {
  display: flex;
  align-items: center;
  gap: 10px;
}

.btn-pagination {
  background: #f5f7fa;
  color: #606266;
  border: 1px solid #dcdfe6;
  padding: 6px 12px;
  font-size: 14px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.btn-pagination:hover:not(:disabled) {
  background: #ecf5ff;
  border-color: #c6e2ff;
  color: #409eff;
}

.btn-pagination:disabled {
  cursor: not-allowed;
  opacity: 0.5;
}

.page-input {
  display: flex;
  align-items: center;
  gap: 5px;
}

.page-input-field {
  width: 60px;
  padding: 6px 10px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
  text-align: center;
  outline: none;
  transition: all 0.3s ease;
}

.page-input-field:focus {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.page-size-selector {
  display: flex;
  align-items: center;
  gap: 5px;
}

.page-size-select {
  padding: 6px 10px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
  outline: none;
  transition: all 0.3s ease;
  cursor: pointer;
}

.page-size-select:focus {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

/* 表头样式优化 */
.data-table thead th {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  font-weight: 600;
  font-size: 16px;
}

/* 排序样式 */
.sortable {
  cursor: pointer;
  user-select: none;
  position: relative;
  padding-right: 20px;
  transition: all 0.3s ease;
}

.sortable:hover {
  background: linear-gradient(135deg, #764ba2, #667eea);
  transform: translateY(-1px);
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.3);
}

.sort-icon {
  position: absolute;
  right: 8px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
  transition: all 0.3s ease;
}

.sort-icon.asc {
  color: white;
  font-weight: bold;
  transform: translateY(-50%) rotate(180deg);
}

.sort-icon.desc {
  color: white;
  font-weight: bold;
}

@media (max-width: 768px) {
  .form-grid {
    grid-template-columns: 1fr;
  }
  
  .data-table {
    font-size: 12px;
  }
  
  .data-table th,
  .data-table td {
    padding: 8px 10px;
  }
  
  .action-buttons {
    flex-direction: column;
    gap: 5px;
  }
  
  /* 移动端分页样式 */
  .pagination {
    flex-direction: column;
    gap: 15px;
    align-items: stretch;
  }
  
  .pagination-controls {
    justify-content: center;
    flex-wrap: wrap;
  }
}
</style>