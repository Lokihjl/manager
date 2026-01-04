<template>
  <div class="menu-management">
    <h2>菜单管理</h2>
    
    <!-- 菜单操作区 -->
    <div class="table-card">
      <div class="table-header">
        <h3>菜单管理</h3>
        <button @click="openDetailDrawer()" class="btn btn-primary">添加菜单</button>
      </div>
    </div>

    <!-- 菜单树 -->
    <div class="table-card">
      <h3>菜单树</h3>
      <div class="menu-tree">
        <!-- 递归菜单节点组件 -->
        <template v-for="menu in menuTree" :key="menu.id">
          <div class="menu-item">
            <div class="menu-node">
              <div class="menu-info">
                <span class="menu-type-badge" :class="getTypeClass(menu.type)">
                  {{ getTypeName(menu.type) }}
                </span>
                <span class="menu-icon">{{ menu.icon }}</span>
                <span class="menu-name">{{ menu.name }}</span>
                <span class="menu-path">{{ menu.path }}</span>
                <span :class="['status-badge', menu.status === 1 ? 'status-active' : 'status-inactive']">
                  {{ menu.status === 1 ? '启用' : '禁用' }}
                </span>
              </div>
              <div class="menu-actions">
                <button @click="editMenu(menu)" class="btn btn-edit">编辑</button>
                <button @click="menu.id && deleteMenu(menu.id)" class="btn btn-delete">删除</button>
              </div>
            </div>
            <!-- 递归显示子菜单 -->
            <div v-if="menu.children && menu.children.length > 0" class="menu-children">
              <div v-for="child in menu.children" :key="child.id" class="menu-item">
                <div class="menu-node">
                  <div class="menu-info">
                    <span class="menu-type-badge" :class="getTypeClass(child.type)">
                      {{ getTypeName(child.type) }}
                    </span>
                    <span class="menu-icon">{{ child.icon }}</span>
                    <span class="menu-name">{{ child.name }}</span>
                    <span class="menu-path">{{ child.path }}</span>
                    <span :class="['status-badge', child.status === 1 ? 'status-active' : 'status-inactive']">
                      {{ child.status === 1 ? '启用' : '禁用' }}
                    </span>
                  </div>
                  <div class="menu-actions">
                    <button @click="editMenu(child)" class="btn btn-edit">编辑</button>
                    <button @click="child.id && deleteMenu(child.id)" class="btn btn-delete">删除</button>
                  </div>
                </div>
                <!-- 递归显示更深层级的子菜单 -->
                <div v-if="child.children && child.children.length > 0" class="menu-children">
                  <div v-for="grandchild in child.children" :key="grandchild.id" class="menu-item">
                    <div class="menu-node">
                      <div class="menu-info">
                        <span class="menu-type-badge" :class="getTypeClass(grandchild.type)">
                          {{ getTypeName(grandchild.type) }}
                        </span>
                        <span class="menu-icon">{{ grandchild.icon }}</span>
                        <span class="menu-name">{{ grandchild.name }}</span>
                        <span class="menu-path">{{ grandchild.path }}</span>
                        <span :class="['status-badge', grandchild.status === 1 ? 'status-active' : 'status-inactive']">
                          {{ grandchild.status === 1 ? '启用' : '禁用' }}
                        </span>
                      </div>
                      <div class="menu-actions">
                        <button @click="editMenu(grandchild)" class="btn btn-edit">编辑</button>
                        <button @click="grandchild.id && deleteMenu(grandchild.id)" class="btn btn-delete">删除</button>
                      </div>
                    </div>
                    <!-- 支持更深层级的菜单 -->
                    <div v-if="grandchild.children && grandchild.children.length > 0" class="menu-children">
                      <!-- 这里可以继续嵌套，支持更多层级 -->
                      <div v-for="greatgrandchild in grandchild.children" :key="greatgrandchild.id" class="menu-item">
                        <div class="menu-node">
                          <div class="menu-info">
                            <span class="menu-type-badge" :class="getTypeClass(greatgrandchild.type)">
                              {{ getTypeName(greatgrandchild.type) }}
                            </span>
                            <span class="menu-icon">{{ greatgrandchild.icon }}</span>
                            <span class="menu-name">{{ greatgrandchild.name }}</span>
                            <span class="menu-path">{{ greatgrandchild.path }}</span>
                            <span :class="['status-badge', greatgrandchild.status === 1 ? 'status-active' : 'status-inactive']">
                              {{ greatgrandchild.status === 1 ? '启用' : '禁用' }}
                            </span>
                          </div>
                          <div class="menu-actions">
                            <button @click="editMenu(greatgrandchild)" class="btn btn-edit">编辑</button>
                            <button @click="greatgrandchild.id && deleteMenu(greatgrandchild.id)" class="btn btn-delete">删除</button>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </template>
      </div>
      

    </div>

    <!-- 菜单详情抽屉 -->
    <div v-if="detailDrawerVisible" class="drawer-overlay">
      <div class="drawer">
        <div class="drawer-header">
          <h3>{{ isEdit ? '编辑菜单' : '添加菜单' }}</h3>
          <button @click="closeDetailDrawer" class="drawer-close">&times;</button>
        </div>
        <div class="drawer-body">
          <div class="form-grid">
            <div class="form-item">
              <label>菜单名称</label>
              <input v-model="form.name" placeholder="请输入菜单名称" class="form-input" />
            </div>
            <div class="form-item">
              <label>菜单路径</label>
              <input v-model="form.path" placeholder="请输入菜单路径" class="form-input" />
            </div>
            <div class="form-item">
              <label>组件路径</label>
              <input v-model="form.component" placeholder="请输入组件路径" class="form-input" />
            </div>
            <div class="form-item">
              <label>菜单图标</label>
              <input v-model="form.icon" placeholder="请输入菜单图标" class="form-input" />
            </div>
            <div class="form-item">
              <label>父菜单</label>
              <select v-model="form.parentId" class="form-input">
                <option value="0">无父菜单</option>
                <option v-for="menu in menuList" :key="menu.id" :value="menu.id">{{ menu.name }}</option>
              </select>
            </div>
            <div class="form-item">
              <label>菜单类型</label>
              <select v-model="form.type" class="form-input">
                <option value="1">目录</option>
                <option value="2">菜单</option>
                <option value="3">按钮</option>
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

interface Menu {
  id?: number
  name: string
  path: string
  component: string
  icon: string
  parentId: number | null
  type: number
  sort: number
  status: number
  createTime?: string
  updateTime?: string
  children?: Menu[]
}

const menus = ref<Menu[]>([])
const form = ref<Menu>({
  name: '',
  path: '',
  component: '',
  icon: '',
  parentId: 0,
  type: 1,
  sort: 0,
  status: 1
})
const isEdit = ref(false)
const editId = ref<number | undefined>(undefined)
const detailDrawerVisible = ref(false)

const submitText = ref('添加')

// 所有菜单列表（用于下拉选择父菜单）
const menuList = computed(() => {
  return menus.value.filter(menu => menu.type === 1) // 只显示目录类型的菜单作为父菜单
})

// 构建菜单树
const menuTree = computed(() => {
  return buildMenuTree(menus.value)
})

// 获取菜单列表
const getMenus = async () => {
  try {
    // 调用后端API获取菜单数据，使用request工具函数自动添加token
    const data = await request({
      url: '/api/menu',
      method: 'get'
    })
    menus.value = data
    console.log('菜单数据获取成功:', data)
  } catch (error) {
    console.error('获取菜单列表失败:', error)
    // 显示友好的错误提示
    alert('获取菜单列表失败，请检查服务器连接或联系管理员')
    
    // 清空菜单列表，不使用假数据
    menus.value = []
  }
}

// 根据类型获取样式类名
const getTypeClass = (type: number): string => {
  switch (type) {
    case 1: return 'type-directory'
    case 2: return 'type-menu'
    case 3: return 'type-button'
    default: return ''
  }
}

// 根据类型获取名称
const getTypeName = (type: number): string => {
  switch (type) {
    case 1: return '目录'
    case 2: return '菜单'
    case 3: return '按钮'
    default: return '未知'
  }
}

// 表单验证
const validateForm = (): boolean => {
  if (!form.value.name.trim()) {
    alert('请输入菜单名称')
    return false
  }
  if (form.value.type === 1 || form.value.type === 2) {
    if (!form.value.path.trim()) {
      alert('请输入菜单路径')
      return false
    }
  }
  if (form.value.type === 2 && !form.value.component.trim()) {
    alert('请输入组件路径')
    return false
  }
  return true
}

// 提交表单
const submitForm = async () => {
  // 表单验证
  if (!validateForm()) return
  
  try {
    const menuData = { ...form.value }
    // 处理parentId，将0转换为null
    if (menuData.parentId === 0) {
      menuData.parentId = null
    }
    
    if (isEdit.value && editId.value) {
      // 更新菜单
      await request({
        url: `/api/menu`,
        method: 'put',
        data: { ...menuData, id: editId.value }
      })
    } else {
      // 添加菜单
      await request({
        url: `/api/menu`,
        method: 'post',
        data: menuData
      })
    }
    // 关闭抽屉
    closeDetailDrawer()
    // 重新获取菜单列表
    getMenus()
  } catch (error) {
    console.error('提交表单失败:', error)
    alert('操作失败，请稍后重试')
  }
}

// 打开详情抽屉
const openDetailDrawer = (menu?: Menu) => {
  if (menu) {
    // 编辑模式
    isEdit.value = true
    editId.value = menu.id
    form.value = { 
      ...menu,
      parentId: menu.parentId || 0
    }
  } else {
    // 添加模式
    resetForm()
  }
  detailDrawerVisible.value = true
}

// 编辑菜单
const editMenu = (menu: Menu) => {
  openDetailDrawer(menu)
}

// 删除菜单
const deleteMenu = async (id: number) => {
  if (confirm('确定要删除这个菜单吗？')) {
    try {
      await request({
        url: `/api/menu/${id}`,
        method: 'delete'
      })
      // 重新获取菜单列表
      getMenus()
    } catch (error) {
      console.error('删除菜单失败:', error)
      alert('删除失败，请稍后重试')
    }
  }
}

// 重置表单
const resetForm = () => {
  form.value = {
    name: '',
    path: '',
    component: '',
    icon: '',
    parentId: 0,
    type: 1,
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

// 构建菜单树
const buildMenuTree = (menus: Menu[]): Menu[] => {
  const menuMap = new Map<number, Menu>()
  const rootMenus: Menu[] = []
  
  // 将所有菜单放入map中
  menus.forEach(menu => {
    menu.children = []
    menuMap.set(menu.id!, menu)
  })
  
  // 构建树形结构
  menus.forEach(menu => {
    if (menu.parentId === null || menu.parentId === 0) {
      rootMenus.push(menu)
    } else {
      const parent = menuMap.get(menu.parentId)
      if (parent) {
        parent.children?.push(menu)
      }
    }
  })
  
  // 递归排序子菜单
  const sortChildren = (menuList: Menu[]) => {
    menuList.sort((a, b) => a.sort - b.sort)
    menuList.forEach(menu => {
      if (menu.children && menu.children.length > 0) {
        sortChildren(menu.children)
      }
    })
  }
  
  sortChildren(rootMenus)
  
  return rootMenus
}

// 组件挂载时获取菜单列表
onMounted(() => {
  getMenus()
})
</script>

<style scoped>
.menu-management {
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

/* 菜单树样式 */
.menu-tree {
  padding: 10px 0;
}

.menu-item {
  margin-bottom: 10px;
}

.menu-node {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 15px;
  background: #fafafa;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  transition: all 0.3s ease;
}

.menu-node:hover {
  background: #f0f5ff;
  border-color: #c6e2ff;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.15);
}

.menu-info {
  display: flex;
  align-items: center;
  gap: 10px;
  flex: 1;
}

.menu-type-badge {
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
  text-transform: uppercase;
  flex-shrink: 0;
}

.type-directory {
  background: rgba(102, 126, 234, 0.2);
  color: #667eea;
}

.type-menu {
  background: rgba(103, 194, 58, 0.2);
  color: #67c23a;
}

.type-button {
  background: rgba(230, 162, 60, 0.2);
  color: #e6a23c;
}

.menu-icon {
  font-size: 16px;
  color: #667eea;
  font-weight: bold;
  min-width: 20px;
  text-align: center;
}

.menu-name {
  font-size: 14px;
  font-weight: 500;
  color: #333;
  flex: 1;
}

.menu-path {
  font-size: 12px;
  color: #909399;
  font-family: 'Courier New', monospace;
  background: white;
  padding: 2px 8px;
  border-radius: 4px;
  border: 1px solid #e4e7ed;
  flex-shrink: 0;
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

.menu-actions {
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

.menu-children {
  margin-top: 10px;
  margin-left: 20px;
  padding-left: 20px;
  border-left: 2px solid #e4e7ed;
}

.menu-children .menu-node {
  background: white;
  margin-bottom: 5px;
}

.menu-children .menu-node:hover {
  background: #f0f9eb;
  border-color: #c2e7b0;
}

.menu-children .menu-children .menu-node {
  background: #fafafa;
}

.menu-children .menu-children .menu-node:hover {
  background: #fff7e6;
  border-color: #ffeeba;
}

.menu-children .menu-children .menu-children .menu-node {
  background: #f8f9fa;
}

.menu-children .menu-children .menu-children .menu-node:hover {
  background: #f3f0ff;
  border-color: #e1d5ff;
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
  
  .menu-node {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .menu-info {
    flex-direction: column;
    align-items: flex-start;
    gap: 5px;
    width: 100%;
  }
  
  .menu-name {
    width: 100%;
  }
  
  .menu-path {
    width: calc(100% - 20px);
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
  
  .menu-actions {
    align-self: flex-end;
  }
  
  .menu-children {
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