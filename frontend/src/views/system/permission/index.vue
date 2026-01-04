<template>
  <div class="permission-management">
    <h2>权限管理</h2>
    
    <!-- 权限操作区 -->
    <div class="table-card">
      <div class="table-header">
        <h3>权限管理</h3>
        <button @click="openDetailDrawer()" class="btn btn-primary">添加权限</button>
      </div>
    </div>

    <!-- 权限树形结构 -->
    <div class="table-card">
      <h3>权限树形结构</h3>
      <div class="permission-tree">
        <div v-for="permission in permissionTree" :key="permission.id" class="permission-item">
          <div class="permission-header">
            <div class="permission-info">
              <span class="permission-type-badge" :class="getTypeClass(permission.type)">
                {{ getTypeName(permission.type) }}
              </span>
              <span class="permission-name">{{ permission.name }}</span>
              <span class="permission-code">{{ permission.code }}</span>
              <span :class="['status-badge', permission.status === 1 ? 'status-active' : 'status-inactive']">
                {{ permission.status === 1 ? '启用' : '禁用' }}
              </span>
            </div>
            <div class="permission-actions">
              <button @click="editPermission(permission)" class="btn btn-edit">编辑</button>
              <button @click="permission.id && deletePermission(permission.id)" class="btn btn-delete">删除</button>
            </div>
          </div>
          <div v-if="permission.children && permission.children.length > 0" class="permission-children">
            <div v-for="child in permission.children" :key="child.id" class="permission-item">
              <div class="permission-header">
                <div class="permission-info">
                  <span class="permission-type-badge" :class="getTypeClass(child.type)">
                    {{ getTypeName(child.type) }}
                  </span>
                  <span class="permission-name">{{ child.name }}</span>
                  <span class="permission-code">{{ child.code }}</span>
                  <span :class="['status-badge', child.status === 1 ? 'status-active' : 'status-inactive']">
                    {{ child.status === 1 ? '启用' : '禁用' }}
                  </span>
                </div>
                <div class="permission-actions">
                  <button @click="editPermission(child)" class="btn btn-edit">编辑</button>
                  <button @click="child.id && deletePermission(child.id)" class="btn btn-delete">删除</button>
                </div>
              </div>
              <!-- 三级权限 -->
              <div v-if="child.children && child.children.length > 0" class="permission-children">
                <div v-for="grandchild in child.children" :key="grandchild.id" class="permission-item">
                  <div class="permission-header">
                    <div class="permission-info">
                      <span class="permission-type-badge" :class="getTypeClass(grandchild.type)">
                        {{ getTypeName(grandchild.type) }}
                      </span>
                      <span class="permission-name">{{ grandchild.name }}</span>
                      <span class="permission-code">{{ grandchild.code }}</span>
                      <span :class="['status-badge', grandchild.status === 1 ? 'status-active' : 'status-inactive']">
                        {{ grandchild.status === 1 ? '启用' : '禁用' }}
                      </span>
                    </div>
                    <div class="permission-actions">
                      <button @click="editPermission(grandchild)" class="btn btn-edit">编辑</button>
                      <button @click="grandchild.id && deletePermission(grandchild.id)" class="btn btn-delete">删除</button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      

    </div>

    <!-- 权限详情抽屉 -->
    <div v-if="detailDrawerVisible" class="drawer-overlay">
      <div class="drawer">
        <div class="drawer-header">
          <h3>{{ isEdit ? '编辑权限' : '添加权限' }}</h3>
          <button @click="closeDetailDrawer" class="drawer-close">&times;</button>
        </div>
        <div class="drawer-body">
          <div class="form-grid">
            <div class="form-item">
              <label>权限名称</label>
              <input v-model="form.name" placeholder="请输入权限名称" class="form-input" />
            </div>
            <div class="form-item">
              <label>权限编码</label>
              <input v-model="form.code" placeholder="请输入权限编码" class="form-input" />
            </div>
            <div class="form-item">
              <label>权限类型</label>
              <select v-model="form.type" class="form-input">
                <option value="1">菜单</option>
                <option value="2">按钮</option>
                <option value="3">API</option>
              </select>
            </div>
            <div class="form-item">
              <label>资源路径</label>
              <input v-model="form.path" placeholder="请输入资源路径" class="form-input" />
            </div>
            <div class="form-item">
              <label>请求方法</label>
              <select v-model="form.method" class="form-input">
                <option value="" disabled>请选择请求方法</option>
                <option value="GET">GET</option>
                <option value="POST">POST</option>
                <option value="PUT">PUT</option>
                <option value="DELETE">DELETE</option>
                <option value="PATCH">PATCH</option>
                <option value="HEAD">HEAD</option>
                <option value="OPTIONS">OPTIONS</option>
              </select>
            </div>
            <div class="form-item">
              <label>父权限</label>
              <select v-model="form.parentId" class="form-input">
                <option value="">无父权限</option>
                <option v-for="permission in permissionList" :key="permission.id" :value="permission.id">
                  {{ permission.name }}
                </option>
              </select>
            </div>
            <div class="form-item">
              <label>排序</label>
              <input v-model.number="form.sort" placeholder="请输入排序" class="form-input" />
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
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import request from '../../../utils/request'

interface Permission {
  id?: number
  name: string
  code: string
  type: number
  path: string
  method: string
  parentId: number | null
  sort: number
  status: number
  createTime?: string
  updateTime?: string
  children?: Permission[]
}

const permissions = ref<Permission[]>([])
const permissionTree = ref<Permission[]>([])
const form = ref<Permission>({
  name: '',
  code: '',
  type: 1,
  path: '',
  method: '',
  parentId: null,
  sort: 0,
  status: 1
})
const isEdit = ref(false)
const editId = ref<number | undefined>(undefined)
const detailDrawerVisible = ref(false)

const submitText = ref('添加')



// 用于下拉选择的权限列表
const permissionList = computed(() => {
  return permissions.value.filter(permission => permission.type === 1 || permission.type === 2)
})

// 获取权限列表
const getPermissions = async () => {
  try {
    // 调用后端API获取权限数据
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
    permission.children = []
    permissionMap.set(permission.id!, permission)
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
    permission.children?.forEach(child => {
      child.children?.sort((a, b) => a.sort - b.sort)
    })
  })
  
  permissionTree.value = rootPermissions
}

// 根据类型获取样式类名
const getTypeClass = (type: number): string => {
  switch (type) {
    case 1: return 'type-menu'
    case 2: return 'type-button'
    case 3: return 'type-api'
    default: return ''
  }
}

// 根据类型获取名称
const getTypeName = (type: number): string => {
  switch (type) {
    case 1: return '菜单'
    case 2: return '按钮'
    case 3: return 'API'
    default: return '未知'
  }
}

// 表单验证
const validateForm = (): boolean => {
  if (!form.value.name.trim()) {
    alert('请输入权限名称')
    return false
  }
  if (!form.value.code.trim()) {
    alert('请输入权限编码')
    return false
  }
  if (!form.value.path.trim()) {
    alert('请输入资源路径')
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
      // 更新权限
      await request({
        url: '/api/permission',
        method: 'put',
        data: { ...form.value, id: editId.value }
      })
    } else {
      // 添加权限
      await request({
        url: '/api/permission',
        method: 'post',
        data: form.value
      })
    }
    
    // 关闭抽屉
    closeDetailDrawer()
    // 重新获取权限列表
    getPermissions()
  } catch (error) {
    console.error('提交表单失败:', error)
    alert('操作失败，请稍后重试')
  }
}

// 打开详情抽屉
const openDetailDrawer = (permission?: Permission) => {
  if (permission) {
    // 编辑模式
    isEdit.value = true
    editId.value = permission.id
    form.value = { ...permission }
  } else {
    // 添加模式
    resetForm()
  }
  detailDrawerVisible.value = true
}

// 编辑权限
const editPermission = (permission: Permission) => {
  openDetailDrawer(permission)
}

// 删除权限
const deletePermission = async (id: number) => {
  if (confirm('确定要删除这个权限吗？')) {
    try {
      await request({
        url: `/api/permission/${id}`,
        method: 'delete'
      })
      // 重新获取权限列表
      getPermissions()
    } catch (error) {
      console.error('删除权限失败:', error)
      alert('删除失败，请稍后重试')
    }
  }
}

// 重置表单
const resetForm = () => {
  form.value = {
    name: '',
    code: '',
    type: 1,
    path: '',
    method: '',
    parentId: null,
    sort: 0,
    status: 1
  }
  isEdit.value = false
  editId.value = undefined
}

// 关闭详情抽屉
const closeDetailDrawer = () => {
  detailDrawerVisible.value = false
  resetForm()
}

// 组件挂载时获取权限列表
onMounted(() => {
  getPermissions()
})
</script>

<style scoped>
.permission-management {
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

.table-card h3 {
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
  justify-content: space-between;
  padding: 12px 15px;
  background: #fafafa;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.permission-header:hover {
  background: #f0f5ff;
  border-color: #c6e2ff;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.15);
}

.permission-info {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
}

.permission-type-badge {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
  text-transform: uppercase;
  flex-shrink: 0;
}

.type-menu {
  background: rgba(102, 126, 234, 0.2);
  color: #667eea;
}

.type-button {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.type-api {
  background: rgba(230, 162, 60, 0.2);
  color: #e6a23c;
}

.permission-name {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  flex: 1;
}

.permission-code {
  font-size: 12px;
  color: #909399;
  font-family: 'Courier New', monospace;
  background: white;
  padding: 2px 8px;
  border-radius: 4px;
  border: 1px solid #e4e7ed;
}

.status-badge {
  padding: 4px 12px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
  text-transform: uppercase;
  flex-shrink: 0;
}

.status-active {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.status-inactive {
  background: rgba(245, 108, 108, 0.2);
  color: #f56c6c;
}

.permission-actions {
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

.permission-children {
  margin-top: 10px;
  margin-left: 20px;
  padding-left: 20px;
  border-left: 2px solid #e4e7ed;
}

.permission-children .permission-header {
  background: white;
  margin-bottom: 5px;
}

.permission-children .permission-header:hover {
  background: #f0f9eb;
  border-color: #c2e7b0;
}

.permission-children .permission-children .permission-header {
  background: #fafafa;
}

.permission-children .permission-children .permission-header:hover {
  background: #fff7e6;
  border-color: #ffeeba;
}

/* 排序和分页样式 */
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
  
  .permission-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .permission-info {
    flex-direction: column;
    align-items: flex-start;
    gap: 5px;
  }
  
  .permission-actions {
    align-self: flex-end;
  }
  
  .permission-children {
    margin-left: 10px;
    padding-left: 15px;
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