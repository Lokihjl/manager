<template>
  <template v-if="$route.path === '/login'">
    <router-view />
  </template>
  <template v-else>
    <div class="app-container">
      <header class="header">
        <div class="logo-container">
          <div class="logo">JM</div>
        </div>
        <div class="user-container">
          <div class="user-info" @click="toggleUserMenu">
              <div class="user-avatar">
                <img v-if="userInfo?.avatar" :src="userInfo.avatar" alt="用户头像" class="avatar-img">
                <span v-else class="avatar-text">{{ userInfo?.username?.charAt(0).toUpperCase() || 'U' }}</span>
              </div>
              <span class="user-name">{{ userInfo?.username || '未登录' }}</span>
              <span class="user-arrow" :class="{ 'arrow-open': isUserMenuOpen }">&#9662;</span>
            </div>
          <div class="user-menu" v-show="isUserMenuOpen">
            <router-link :to="'/user/profile'" class="menu-item" @click="isUserMenuOpen = false">
              <span class="menu-icon">👤</span>
              <span>个人中心</span>
            </router-link>
            <div class="menu-item logout" @click="handleLogout">
              <span class="menu-icon">🚪</span>
              <span>退出登录</span>
            </div>
          </div>
        </div>
      </header>
      <div class="main-content">
        <aside class="sidebar">
          <ul class="menu">
            <li v-for="menu in menus" :key="menu.id" class="menu-item">
              <template v-if="menu.children && menu.children.length > 0">
                <div class="menu-title" @click="toggleSubMenu(menu.id)">
                  <span class="menu-icon menu-icon-effect">{{ menu.icon.charAt(0).toUpperCase() }}</span>
                  <span>{{ menu.name }}</span>
                  <span class="menu-arrow" :class="{ 'arrow-open': expandedMenus.includes(menu.id) }">
                    ▶
                  </span>
                </div>
                <ul v-show="expandedMenus.includes(menu.id)" class="sub-menu">
                  <li v-for="subMenu in menu.children" :key="subMenu.id" class="sub-menu-item">
                    <router-link :to="subMenu.path" class="menu-link">
                      <span class="menu-icon menu-icon-effect">{{ subMenu.icon.charAt(0).toUpperCase() }}</span>
                      <span>{{ subMenu.name }}</span>
                    </router-link>
                  </li>
                </ul>
              </template>
              <template v-else>
                <router-link :to="menu.path" class="menu-link">
                  <span class="menu-icon menu-icon-effect">{{ menu.icon.charAt(0).toUpperCase() }}</span>
                  <span>{{ menu.name }}</span>
                </router-link>
              </template>
            </li>
          </ul>
        </aside>
        <main class="content">
          <router-view />
        </main>
      </div>
    </div>
  </template>
</template>

<script setup lang="ts">
import { computed, ref, onMounted } from 'vue'
import { usePermissionStore } from './stores/permission'
import { useAuthStore } from './stores/auth'
import { useRouter } from 'vue-router'

const permissionStore = usePermissionStore()
const authStore = useAuthStore()
const router = useRouter()

// 从store中获取菜单
const menus = computed(() => permissionStore.menus)

// 获取用户信息
const userInfo = computed(() => authStore.userInfo)

// 用于跟踪展开的菜单
const expandedMenus = ref<number[]>([])

// 用户菜单相关
const isUserMenuOpen = ref(false)

// 组件挂载时初始化用户信息
onMounted(async () => {
  // 初始化authStore，从localStorage加载用户信息
  authStore.init()
  // 如果已经登录，获取最新用户信息
  if (authStore.isLoggedIn) {
    await authStore.getUserInfo()
  }
  // 获取菜单列表
  permissionStore.getMenuList()
  
  // 添加点击事件监听器，点击页面其他地方时关闭用户菜单
  document.addEventListener('click', (e) => {
    const userContainer = document.querySelector('.user-container')
    if (userContainer && !userContainer.contains(e.target as Node)) {
      isUserMenuOpen.value = false
    }
  })
})

// 切换子菜单展开/折叠状态
const toggleSubMenu = (menuId: number) => {
  const index = expandedMenus.value.indexOf(menuId)
  if (index > -1) {
    expandedMenus.value.splice(index, 1)
  } else {
    expandedMenus.value.push(menuId)
  }
}

// 切换用户菜单
const toggleUserMenu = () => {
  console.log('toggleUserMenu called, before:', isUserMenuOpen.value)
  isUserMenuOpen.value = !isUserMenuOpen.value
  console.log('toggleUserMenu called, after:', isUserMenuOpen.value)
}

// 处理退出登录
const handleLogout = async () => {
  try {
    await authStore.logout()
    router.push('/login')
  } catch (error) {
    console.error('退出登录失败:', error)
  }
}
</script>

<style scoped>
.app-container {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  animation: fadeIn 0.5s ease-in;
}

.header {
  padding: 0 24px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  color: #303133;
  line-height: 64px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  transition: all 0.3s ease;
  position: relative;
  z-index: 100; /* 确保header有一定层级，但低于用户菜单 */
  /* 移除overflow: hidden，确保用户菜单能正确显示 */
  display: flex;
  justify-content: space-between;
  align-items: center;
}

/* 用户容器 */
.user-container {
  position: relative;
  display: flex;
  align-items: center;
  cursor: pointer;
}

/* 用户信息 */
.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  border-radius: 24px;
  transition: all 0.3s ease;
  background: rgba(102, 126, 234, 0.05);
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.1);
}

.user-info:hover {
  background: rgba(102, 126, 234, 0.15);
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.2);
}

/* 用户头像容器 */
.user-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-size: 16px;
  font-weight: bold;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.2);
  overflow: hidden;
}

/* 头像图片 */
.avatar-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 50%;
}

/* 头像文字 */
.avatar-text {
  color: white;
  font-size: 16px;
  font-weight: bold;
  line-height: 1;
}

.user-name {
  font-weight: 500;
  color: #303133;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 120px;
}

.user-arrow {
  font-size: 10px;
  transition: transform 0.3s ease;
  color: #606266;
}

.arrow-open {
  transform: rotate(180deg);
}

/* 用户菜单 */
.user-menu {
  position: absolute;
  top: 64px; /* 直接使用固定高度，确保菜单显示在header下方 */
  right: 24px; /* 固定右间距，确保菜单在header右侧内部 */
  background: white;
  border-radius: 8px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.3); /* 增强阴影，让菜单更明显 */
  width: 200px;
  z-index: 99999; /* 使用更高的z-index，确保菜单显示在最上层 */
  animation: slideDown 0.2s ease-out;
  border: 2px solid #667eea; /* 使用更明显的边框颜色 */
  overflow: visible; /* 确保菜单内容不被裁剪 */
  min-height: 100px; /* 确保菜单有最小高度，即使内容很少也能看到 */
  background-color: #ffffff; /* 确保背景色为白色，与header区分 */
  /* 移除!important样式，确保v-show能正常工作 */
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 用户菜单项 */
.user-menu .menu-item {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  color: #303133;
  text-decoration: none;
  transition: all 0.3s ease;
  border-radius: 6px;
  margin: 4px;
}

.user-menu .menu-item:hover {
  background: rgba(102, 126, 234, 0.1);
  color: #667eea;
  transform: translateX(4px);
}

.user-menu .menu-icon {
  margin-right: 10px;
  font-size: 16px;
}

.user-menu .logout {
  cursor: pointer;
  color: #f56c6c;
  border-top: 1px solid #e0e0e0;
}

.user-menu .logout:hover {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.header::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 3px;
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
}

.logo-container {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 20px;
  font-weight: 700;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
  animation: logoPulse 2s ease-in-out infinite;
  position: relative;
  overflow: hidden;
}

.logo::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle at 50% 50%, rgba(255, 255, 255, 0.3) 0%, transparent 70%);
  animation: logoShine 3s ease-in-out infinite;
}

@keyframes logoPulse {
  0%, 100% {
    transform: scale(1);
    box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
  }
  50% {
    transform: scale(1.05);
    box-shadow: 0 6px 16px rgba(102, 126, 234, 0.6);
  }
}

@keyframes logoShine {
  0%, 100% {
    transform: scale(1);
    opacity: 0.3;
  }
  50% {
    transform: scale(1.2);
    opacity: 0.6;
  }
}

.header h1 {
  margin: 0;
  font-size: 22px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  font-weight: 600;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  animation: fadeInLeft 0.5s ease-out;
}

@keyframes fadeInLeft {
  from {
    opacity: 0;
    transform: translateX(-20px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.header:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
}

.main-content {
  display: flex;
  flex: 1;
  overflow: hidden;
  margin: 0;
  background: white;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  animation: slideUp 0.5s ease-out;
  position: relative;
  z-index: 10; /* 确保main-content的层级低于header和用户菜单 */
}

.sidebar {
  width: 240px;
  background: linear-gradient(180deg, #3a4b6a 0%, #2d3b55 100%);
  color: white;
  overflow-y: auto;
  transition: all 0.3s ease;
  position: relative;
  z-index: 1;
}

.sidebar::after {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  width: 2px;
  height: 100%;
  background: linear-gradient(180deg, #667eea 0%, #764ba2 100%);
  opacity: 0;
  transition: all 0.3s ease;
}

.sidebar:hover::after {
  opacity: 1;
}

.menu {
  list-style: none;
  padding: 0;
  margin: 0;
}

.menu-item {
  margin: 0;
  position: relative;
  overflow: hidden;
}

.menu-item::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  width: 4px;
  height: 100%;
  background: linear-gradient(180deg, #667eea 0%, #764ba2 100%);
  transform: scaleY(0);
  transition: all 0.3s ease;
}

.menu-item:hover::before {
  transform: scaleY(1);
}

.menu-title {
  padding: 16px 24px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: space-between;
  transition: all 0.3s ease;
  font-weight: 500;
  position: relative;
  z-index: 1;
}

.menu-title::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(255, 255, 255, 0.1);
  transform: translateX(-100%);
  transition: all 0.3s ease;
  z-index: -1;
}

.menu-title:hover::after {
  transform: translateX(0);
}

.menu-title:hover {
  transform: translateX(10px);
  background: rgba(255, 255, 255, 0.05);
}

.menu-arrow {
  font-size: 10px;
  transition: transform 0.3s ease;
  margin-left: auto;
  color: rgba(255, 255, 255, 0.8);
}

.arrow-open {
  transform: rotate(90deg);
}

.sub-menu {
  list-style: none;
  padding: 8px 0;
  margin: 0;
  background: rgba(0, 0, 0, 0.2);
}

.sub-menu-item {
  margin: 0;
  position: relative;
}

.sub-menu-item::before {
  content: '';
  position: absolute;
  left: 0;
  top: 0;
  width: 2px;
  height: 100%;
  background: linear-gradient(180deg, #667eea 0%, #764ba2 100%);
  transform: scaleY(0);
  transition: all 0.3s ease;
}

.sub-menu-item:hover::before {
  transform: scaleY(1);
}

.sub-menu-item a {
  display: flex;
  align-items: center;
  padding: 12px 24px 12px 56px;
  color: rgba(255, 255, 255, 0.9);
  text-decoration: none;
  transition: all 0.3s ease;
  font-size: 14px;
  position: relative;
  z-index: 1;
}

.sub-menu-item a::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(255, 255, 255, 0.15);
  transform: translateX(-100%);
  transition: all 0.3s ease;
  z-index: -1;
}

.sub-menu-item a:hover::after {
  transform: translateX(0);
}

.sub-menu-item a:hover {
  transform: translateX(10px);
  color: white;
}

.menu-link {
  display: flex;
  align-items: center;
  padding: 16px 24px;
  color: rgba(255, 255, 255, 0.9);
  text-decoration: none;
  transition: all 0.3s ease;
  font-weight: 500;
  position: relative;
  overflow: hidden;
  z-index: 1;
}

.menu-link::after {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(255, 255, 255, 0.15);
  transform: translateX(-100%);
  transition: all 0.3s ease;
  z-index: -1;
}

.menu-link:hover::after {
  transform: translateX(0);
}

.menu-link:hover {
  transform: translateX(10px);
  color: white;
}

.menu-icon {
  margin-right: 12px;
  font-size: 18px;
  width: 24px;
  height: 24px;
  text-align: center;
  line-height: 24px;
  transition: all 0.3s ease;
  border-radius: 50%;
}

.menu-icon-effect {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.3), rgba(118, 75, 162, 0.3));
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.2);
  animation: iconPulse 3s ease-in-out infinite;
}

@keyframes iconPulse {
  0%, 100% {
    transform: scale(1);
    box-shadow: 0 2px 8px rgba(102, 126, 234, 0.2);
  }
  50% {
    transform: scale(1.1);
    box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
  }
}

.menu-title:hover .menu-icon,
.menu-link:hover .menu-icon {
  transform: scale(1.2) rotate(180deg);
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.6), rgba(118, 75, 162, 0.6));
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
  animation: iconSpin 0.5s ease-out;
}

@keyframes iconSpin {
  0% {
    transform: rotate(0deg) scale(1);
  }
  50% {
    transform: rotate(180deg) scale(1.3);
  }
  100% {
    transform: rotate(360deg) scale(1.2);
  }
}

/* 为菜单项添加进入动画 */
.menu-item {
  animation: menuItemFadeIn 0.5s ease-out;
  animation-fill-mode: both;
}

.menu-item:nth-child(1) { animation-delay: 0.1s; }
.menu-item:nth-child(2) { animation-delay: 0.2s; }
.menu-item:nth-child(3) { animation-delay: 0.3s; }
.menu-item:nth-child(4) { animation-delay: 0.4s; }
.menu-item:nth-child(5) { animation-delay: 0.5s; }

@keyframes menuItemFadeIn {
  from {
    opacity: 0;
    transform: translateX(-20px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

/* 子菜单项动画 */
.sub-menu-item {
  animation: subMenuItemFadeIn 0.3s ease-out;
  animation-fill-mode: both;
}

@keyframes subMenuItemFadeIn {
  from {
    opacity: 0;
    transform: translateX(-10px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}

.sub-menu-item:nth-child(1) { animation-delay: 0.1s; }
.sub-menu-item:nth-child(2) { animation-delay: 0.2s; }
.sub-menu-item:nth-child(3) { animation-delay: 0.3s; }
.sub-menu-item:nth-child(4) { animation-delay: 0.4s; }

.content {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
  background: #fafafa;
  position: relative;
}

.content::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle at 20% 80%, rgba(102, 126, 234, 0.1) 0%, transparent 50%),
              radial-gradient(circle at 80% 20%, rgba(118, 75, 162, 0.1) 0%, transparent 50%);
  pointer-events: none;
  z-index: 0;
}

.content > * {
  position: relative;
  z-index: 1;
}

/* 滚动条样式 */
.sidebar::-webkit-scrollbar,
.content::-webkit-scrollbar {
  width: 6px;
  height: 6px;
}

.sidebar::-webkit-scrollbar-track,
.content::-webkit-scrollbar-track {
  background: rgba(0, 0, 0, 0.1);
  border-radius: 3px;
}

.sidebar::-webkit-scrollbar-thumb,
.content::-webkit-scrollbar-thumb {
  background: rgba(102, 126, 234, 0.6);
  border-radius: 3px;
  transition: all 0.3s ease;
}

.sidebar::-webkit-scrollbar-thumb:hover,
.content::-webkit-scrollbar-thumb:hover {
  background: rgba(102, 126, 234, 0.8);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .main-content {
    flex-direction: column;
    margin: 8px;
  }
  
  .sidebar {
    width: 100%;
    height: auto;
    max-height: 200px;
  }
  
  .content {
    padding: 16px;
  }
  
  .header {
    padding: 0 16px;
    line-height: 56px;
  }
  
  .header h1 {
    font-size: 20px;
  }
}
</style>