import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'
import HomeView from '../views/HomeView.vue'

// 静态路由
const staticRoutes: RouteRecordRaw[] = [
  {
    path: '/',
    name: 'home',
    component: HomeView,
    meta: {
      requiresAuth: true
    }
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/LoginView.vue'),
    meta: {
      requiresAuth: false
    }
  },
  {
    path: '/user/profile',
    name: 'user-profile',
    component: () => import('../views/user/ProfileView.vue'),
    meta: {
      requiresAuth: true
    }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: () => import('../views/NotFoundView.vue')
  }
]

// 动态路由 - 从后端获取
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL as string),
  routes: staticRoutes
})

// 路由守卫
router.beforeEach(async (to, _from, next) => {
  // 从Pinia store获取认证和权限信息
  const { useAuthStore } = await import('../stores/auth')
  const { usePermissionStore } = await import('../stores/permission')
  
  const authStore = useAuthStore()
  const permissionStore = usePermissionStore()
  

  
  // 检查用户是否登录
  const isLoggedIn = authStore.isLoggedIn
  
  // 定义需要公开访问的路径
  const publicPaths = ['/login']
  
  // 检查当前路径是否为公开路径
  const isPublic = publicPaths.includes(to.path) || to.meta.requiresAuth === false
  
  if (isPublic) {
    if (isLoggedIn && to.path === '/login') {
      // 已登录用户访问登录页，重定向到首页
      next('/')
    } else {
      next()
    }
    return
  }
  
  if (isLoggedIn) {
    // 已登录，检查是否已获取菜单
    if (permissionStore.menus.length === 0) {
      try {
        // 未获取菜单，调用API获取菜单和权限
        await permissionStore.getMenuList()
        
        // 动态添加路由后，重新导航到目标路由
        next({ ...to, replace: true })
      } catch (error) {
        console.error('获取菜单失败:', error)
        // 获取菜单失败，退出登录
        await authStore.logout()
        next('/login')
      }
    } else {
      // 已获取菜单，直接放行
      next()
    }
  } else {
    // 未登录，跳转到登录页
    next('/login')
  }
})

export default router