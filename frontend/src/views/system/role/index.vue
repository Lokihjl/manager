<template>
  <div class="role-management">
    <h2>角色管理</h2>
    
    <!-- 角色操作区 -->
    <div class="form-card">
      <div class="table-header">
        <h3>角色管理</h3>
        <button @click="openDetailDrawer()" class="btn btn-primary">添加角色</button>
      </div>
    </div>

    <!-- 角色列表 -->
    <div class="table-card">
      <div class="table-header">
        <h3>角色列表</h3>
      </div>
      <table class="data-table">
        <thead>
          <tr>
            <th @click="handleSort('id')" class="sortable">
              ID <span :class="['sort-icon', sortField === 'id' ? sortOrder : '']">{{ sortField === 'id' ? (sortOrder === 'asc' ? '↑' : '↓') : '' }}</span>
            </th>
            <th @click="handleSort('name')" class="sortable">
              角色名称 <span :class="['sort-icon', sortField === 'name' ? sortOrder : '']">{{ sortField === 'name' ? (sortOrder === 'asc' ? '↑' : '↓') : '' }}</span>
            </th>
            <th @click="handleSort('code')" class="sortable">
              角色编码 <span :class="['sort-icon', sortField === 'code' ? sortOrder : '']">{{ sortField === 'code' ? (sortOrder === 'asc' ? '↑' : '↓') : '' }}</span>
            </th>
            <th>角色描述</th>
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
          <tr v-for="role in roles" :key="role.id" class="data-row">
            <td>{{ role.id }}</td>
            <td>{{ role.name }}</td>
            <td>{{ role.code }}</td>
            <td>{{ role.description }}</td>
            <td>
              <span :class="['status-badge', role.status === 1 ? 'status-active' : 'status-inactive']">
                {{ role.status === 1 ? '启用' : '禁用' }}
              </span>
            </td>
            <td>{{ role.createTime }}</td>
            <td class="action-buttons">
              <button @click="editRole(role)" class="btn btn-edit">编辑</button>
              <button @click="role.id && deleteRole(role.id)" class="btn btn-delete">删除</button>
              <button @click="assignPermission(role)" class="btn btn-permission">分配权限</button>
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

    <!-- 角色详情抽屉 -->
    <div v-if="detailDrawerVisible" class="drawer-overlay">
      <div class="drawer">
        <div class="drawer-header">
          <h3>{{ isEdit ? '编辑角色' : '添加角色' }}</h3>
          <button @click="closeDetailDrawer" class="drawer-close">&times;</button>
        </div>
        <div class="drawer-body">
          <div class="form-grid">
            <div class="form-item">
              <label>角色名称</label>
              <input v-model="form.name" placeholder="请输入角色名称" class="form-input" />
            </div>
            <div class="form-item">
              <label>角色编码</label>
              <input v-model="form.code" placeholder="请输入角色编码" class="form-input" />
            </div>
            <div class="form-item">
              <label>角色描述</label>
              <input v-model="form.description" placeholder="请输入角色描述" class="form-input" />
            </div>
            <div class="form-item">
              <label>状态</label>
              <select v-model="form.status" class="form-input">
                <option value="1">启用</option>
                <option value="0">禁用</option>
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

    <!-- 权限分配抽屉 -->
    <div v-if="permissionModalVisible" class="drawer-overlay">
      <div class="drawer">
        <div class="drawer-header">
          <h3>分配权限 - {{ currentRole?.name }}</h3>
          <button @click="closePermissionModal" class="drawer-close">&times;</button>
        </div>
        <div class="drawer-body">
          <div class="permission-tree">
            <div v-for="permission in permissionTree" :key="permission.id" class="permission-item">
              <div class="permission-header">
                <input 
                  type="checkbox" 
                  v-model="permission.checked" 
                  @change="handlePermissionChange(permission)"
                  :id="'permission-' + permission.id"
                />
                <label :for="'permission-' + permission.id">{{ permission.name }}</label>
              </div>
              <div v-if="permission.children && permission.children.length > 0" class="permission-children">
                <div v-for="child in permission.children" :key="child.id" class="permission-item">
                  <div class="permission-header">
                    <input 
                      type="checkbox" 
                      v-model="child.checked" 
                      @change="handlePermissionChange(child)"
                      :id="'permission-' + child.id"
                    />
                    <label :for="'permission-' + child.id">{{ child.name }}</label>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
        <div class="drawer-footer">
          <button @click="closePermissionModal" class="btn btn-secondary">取消</button>
          <button @click="savePermissionAssign" class="btn btn-primary">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import request from '../../../utils/request'

interface Role {
  id?: number
  name: string
  code: string
  description: string
  status: number
  createTime?: string
  updateTime?: string
}

interface Permission {
  id: number
  name: string
  code: string
  type: number
  path: string
  method: string
  parentId: number | null
  sort: number
  status: number
  checked?: boolean
  children?: Permission[]
}

const roles = ref<Role[]>([])
const permissions = ref<Permission[]>([])
const permissionTree = ref<Permission[]>([])
const form = ref<Role>({
  name: '',
  code: '',
  description: '',
  status: 1
})
const isEdit = ref(false)
const editId = ref<number | undefined>(undefined)
const detailDrawerVisible = ref(false)

// 权限分配模态框状态
const permissionModalVisible = ref(false)
const currentRole = ref<Role | null>(null)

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

// 获取角色列表
const getRoles = async () => {
  try {
    // 调用后端API获取角色数据，使用request工具函数自动添加token
    const data = await request({
      url: '/api/role/page',
      method: 'get',
      params: {
        current: currentPage.value,
        size: pageSize.value
      }
    })
    roles.value = data.records || data
    total.value = data.total || roles.value.length
  } catch (error) {
    console.error('获取角色列表失败:', error)
    // 清空角色列表，不使用假数据
    roles.value = []
    total.value = 0
    // 显示错误信息
    alert('获取角色列表失败，请检查服务器连接或联系管理员')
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
  getRoles()
}

// 切换页面
const changePage = (page: number) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page
    pageInput.value = page
    getRoles()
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
  getRoles()
}

// 获取权限列表
const getPermissions = async () => {
  try {
    // 调用后端API获取权限数据，使用request工具函数自动添加token
    const data = await request({
      url: '/api/permission',
      method: 'get'
    })
    permissions.value = data
    buildPermissionTree()
  } catch (error) {
    console.error('获取权限列表失败:', error)
    // 清空权限列表，不使用假数据
    permissions.value = []
    permissionTree.value = []
    // 显示错误信息
    alert('获取权限列表失败，请检查服务器连接或联系管理员')
  }
}

// 构建权限树
const buildPermissionTree = () => {
  const permissionMap = new Map<number, Permission>()
  const rootPermissions: Permission[] = []
  
  // 将所有权限放入map中
  permissions.value.forEach(permission => {
    permission.checked = false
    permission.children = []
    permissionMap.set(permission.id, permission)
  })
  
  // 构建树形结构
  permissions.value.forEach(permission => {
    if (permission.parentId === null || permission.parentId === 0) {
      rootPermissions.push(permission)
    } else {
      const parent = permissionMap.get(permission.parentId)
      if (parent) {
        parent.children?.push(permission)
      }
    }
  })
  
  // 排序
  rootPermissions.sort((a, b) => a.sort - b.sort)
  rootPermissions.forEach(permission => {
    permission.children?.sort((a, b) => a.sort - b.sort)
  })
  
  permissionTree.value = rootPermissions
}

// 表单验证
const validateForm = (): boolean => {
  if (!form.value.name.trim()) {
    alert('请输入角色名称')
    return false
  }
  if (!form.value.code.trim()) {
    alert('请输入角色编码')
    return false
  }
  return true
}

// 提交表单
const submitForm = async () => {
  // 表单验证
  if (!validateForm()) return
  
  try {
    if (isEdit.value && editId.value) {
      // 更新角色
      await request({
        url: `/api/role`,
        method: 'put',
        data: { ...form.value, id: editId.value }
      })
    } else {
      // 添加角色
      await request({
        url: `/api/role`,
        method: 'post',
        data: form.value
      })
    }
    // 关闭抽屉
    closeDetailDrawer()
    // 重新获取角色列表
    getRoles()
  } catch (error) {
    console.error('提交表单失败:', error)
    alert('操作失败，请稍后重试')
  }
}

// 打开详情抽屉
const openDetailDrawer = (role?: Role) => {
  if (role) {
    // 编辑模式
    isEdit.value = true
    editId.value = role.id
    form.value = { ...role }
    submitText.value = '更新'
  } else {
    // 添加模式
    resetForm()
  }
  detailDrawerVisible.value = true
}

// 编辑角色
const editRole = (role: Role) => {
  openDetailDrawer(role)
}

// 删除角色
const deleteRole = async (id: number) => {
  if (confirm('确定要删除这个角色吗？')) {
    try {
      await request({
        url: `/api/role/${id}`,
        method: 'delete'
      })
      // 重新获取角色列表
      getRoles()
    } catch (error) {
      console.error('删除角色失败:', error)
      alert('删除失败，请稍后重试')
    }
  }
}

// 打开权限分配模态框
const assignPermission = async (role: Role) => {
  currentRole.value = role
  permissionModalVisible.value = true
  // 获取角色已有权限
  await getPermissions()
  await getRolePermissions(role.id!)
}

// 获取角色已有权限
const getRolePermissions = async (roleId: number) => {
  try {
    const rolePermissions = await request({
      url: `/api/role/${roleId}/permissions`,
      method: 'get'
    })
    
    // 设置已选权限
    setCheckedPermissions(permissionTree.value, rolePermissions)
  } catch (error) {
    console.error('获取角色权限失败:', error)
  }
}

// 递归设置已选权限
const setCheckedPermissions = (permissions: Permission[], rolePermissions: number[]) => {
  permissions.forEach(permission => {
    permission.checked = rolePermissions.includes(permission.id)
    if (permission.children && permission.children.length > 0) {
      setCheckedPermissions(permission.children, rolePermissions)
    }
  })
}

// 关闭权限分配模态框
const closePermissionModal = () => {
  permissionModalVisible.value = false
  currentRole.value = null
}

// 处理权限选择变化
const handlePermissionChange = (permission: Permission) => {
  // 如果是父权限，同步子权限状态
  if (permission.children && permission.children.length > 0) {
    syncChildrenPermissions(permission, permission.checked!)
  }
  // 检查父权限状态
  updateParentPermissionStatus(permission)
}

// 同步子权限状态
const syncChildrenPermissions = (permission: Permission, checked: boolean) => {
  if (permission.children) {
    permission.children.forEach(child => {
      child.checked = checked
      if (child.children && child.children.length > 0) {
        syncChildrenPermissions(child, checked)
      }
    })
  }
}

// 更新父权限状态
const updateParentPermissionStatus = (permission: Permission) => {
  // 查找父权限
  const findParent = (permissions: Permission[], childId: number): Permission | null => {
    for (const perm of permissions) {
      if (perm.children?.some(c => c.id === childId)) {
        return perm
      }
      if (perm.children && perm.children.length > 0) {
        const parent = findParent(perm.children, childId)
        if (parent) return parent
      }
    }
    return null
  }
  
  const parent = findParent(permissionTree.value, permission.id)
  if (parent) {
    const allChildrenChecked = parent.children?.every(c => c.checked === true)
    const someChildrenChecked = parent.children?.some(c => c.checked === true)
    
    if (allChildrenChecked) {
      parent.checked = true
    } else if (someChildrenChecked) {
      parent.checked = false
    } else {
      parent.checked = false
    }
    
    // 递归更新父权限
    updateParentPermissionStatus(parent)
  }
}

// 获取所有选中的权限ID
const getAllCheckedPermissions = (permissions: Permission[]): number[] => {
  const checkedIds: number[] = []
  
  const traverse = (permList: Permission[]) => {
    permList.forEach(perm => {
      if (perm.checked) {
        checkedIds.push(perm.id)
      }
      if (perm.children && perm.children.length > 0) {
        traverse(perm.children)
      }
    })
  }
  
  traverse(permissions)
  return checkedIds
}

// 保存权限分配
const savePermissionAssign = async () => {
  if (!currentRole.value || !currentRole.value.id) return
  
  try {
    const checkedPermissionIds = getAllCheckedPermissions(permissionTree.value)
    
    await request({
      url: `/api/role/${currentRole.value.id}/permissions`,
      method: 'post',
      data: checkedPermissionIds
    })
    
    alert('权限分配成功')
    closePermissionModal()
  } catch (error) {
    console.error('保存权限分配失败:', error)
    alert('权限分配失败，请稍后重试')
  }
}

// 重置表单
const resetForm = () => {
  form.value = {
    name: '',
    code: '',
    description: '',
    status: 1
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

// 组件挂载时获取角色列表
onMounted(() => {
  getRoles()
})
</script>

<style scoped>
.role-management {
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

.data-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 16px;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
}

.data-table thead {
  background-color: #f0f2f5;
}

.data-table th {
  padding: 15px 20px;
  text-align: left;
  color: #303133;
  font-weight: 600;
  border-bottom: 2px solid #e4e7ed;
  background-color: #f0f2f5;
  white-space: nowrap;
}

.data-table td {
  padding: 15px 20px;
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

.btn-permission {
  background: #f0f9eb;
  color: #67c23a;
  padding: 6px 12px;
  font-size: 12px;
}

.btn-permission:hover {
  background: #e1f3d8;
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

/* 权限树样式 */
.permission-tree {
  padding: 10px 0;
}

.permission-item {
  margin-bottom: 10px;
}

.permission-header {
  display: flex;
  align-items: center;
  padding: 10px 15px;
  background: #fafafa;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  transition: all 0.3s ease;
  cursor: pointer;
}

.permission-header:hover {
  background: #f0f5ff;
  border-color: #c6e2ff;
}

.permission-header input[type="checkbox"] {
  margin-right: 10px;
  cursor: pointer;
  accent-color: #667eea;
}

.permission-header label {
  cursor: pointer;
  flex: 1;
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.permission-children {
  padding-left: 30px;
  margin-top: 5px;
  border-left: 2px solid #e4e7ed;
}

.permission-children .permission-header {
  background: white;
}

.permission-children .permission-header:hover {
  background: #f0f9eb;
  border-color: #c2e7b0;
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

/* 表头样式优化 */
.data-table thead th {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: white;
  font-weight: 600;
  font-size: 16px;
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
  
  .drawer {
    max-height: 85vh;
  }
  
  .drawer-body {
    max-height: calc(85vh - 140px);
    padding: 15px;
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