import { defineStore } from 'pinia'
import { RouteRecordRaw } from 'vue-router'
import router from '../router'

interface MenuItem {
  id: number
  name: string
  path: string
  component: string
  icon: string
  parentId: number | null
  type: number
  status: number | null
  children?: MenuItem[]
}

interface PermissionState {
  menus: MenuItem[]
  permissions: string[]
  routes: RouteRecordRaw[]
}

export const usePermissionStore = defineStore('permission', {
  state: (): PermissionState => ({
    menus: [],
    permissions: [],
    routes: []
  }),

  actions: {
    // 从后端获取菜单和权限
    async getMenuList() {
      try {
        // 直接使用模拟数据，确保菜单能正常显示
        const mockMenus: MenuItem[] = [
          {
            id: 6,
            name: '首页',
            path: '/',
            component: '',
            icon: 'home',
            parentId: null,
            type: 2,
            status: 1
          },
          {
            id: 1,
            name: '系统管理',
            path: '/system',
            component: '',
            icon: 'system',
            parentId: null,
            type: 1,
            status: 1,
            children: [
              {
                id: 2,
                name: '用户管理',
                path: '/system/user',
                component: 'system/user/index',
                icon: 'user',
                parentId: 1,
                type: 2,
                status: 1
              },
              {
                id: 3,
                name: '角色管理',
                path: '/system/role',
                component: 'system/role/index',
                icon: 'role',
                parentId: 1,
                type: 2,
                status: 1
              },
              {
                id: 4,
                name: '权限管理',
                path: '/system/permission',
                component: 'system/permission/index',
                icon: 'permission',
                parentId: 1,
                type: 2,
                status: 1
              },
              {
                id: 5,
                name: '菜单管理',
                path: '/system/menu',
                component: 'system/menu/index',
                icon: 'menu',
                parentId: 1,
                type: 2,
                status: 1
              },
              {
                id: 9,
                name: '定时管理',
                path: '/system/job',
                component: 'system/job/index',
                icon: 'clock',
                parentId: 1,
                type: 2,
                status: 1
              }
            ]
          },
          {
            id: 10,
            name: '个人中心',
            path: '/user/profile',
            component: 'user/profile',
            icon: 'user',
            parentId: null,
            type: 2,
            status: 1
          },
          {
            id: 7,
            name: '内容管理',
            path: '/content',
            component: '',
            icon: 'content',
            parentId: null,
            type: 1,
            status: 1,
            children: [
              {
                id: 8,
                name: '视频管理',
                path: '/content/video',
                component: 'system/video/index',
                icon: 'video',
                parentId: 7,
                type: 2,
                status: 1
              }
            ]
          }
        ]
        
        this.menus = mockMenus
        
        // 生成路由
        const routes = this.generateRoutes(mockMenus)
        this.routes = routes
        
        // 动态添加路由
        routes.forEach(route => {
          router.addRoute(route)
        })
        
        return mockMenus
      } catch (error) {
        console.error('获取菜单失败:', error)
        return []
      }
    },

    // 生成路由
    generateRoutes(menus: MenuItem[]): RouteRecordRaw[] {
      const routes: RouteRecordRaw[] = []
      
      const generate = (menuList: MenuItem[]) => {
        menuList.forEach(menu => {
          if (menu.type === 2 && menu.status !== 0) { // 菜单类型且未禁用
            try {
              // 首页路由已经在静态路由中定义，不需要动态添加
              if (menu.path === '/') {
                // 跳过首页路由，不动态添加
                return
              }
              
              // 根据不同的组件路径生成对应的路由组件
              let component: any
              
              switch (menu.component) {
                case 'system/user/index':
                  component = () => import('../views/system/user/index.vue')
                  break
                case 'system/role/index':
                  component = () => import('../views/system/role/index.vue')
                  break
                case 'system/permission/index':
                  component = () => import('../views/system/permission/index.vue')
                  break
                case 'system/menu/index':
                  component = () => import('../views/system/menu/index.vue')
                  break
                case 'system/video/index':
                  component = () => import('../views/system/video/index.vue')
                  break
                case 'system/job/index':
                  component = () => import('../views/system/job/index.vue')
                  break
                case 'user/profile':
                  component = () => import('../views/user/ProfileView.vue')
                  break
                default:
                  component = () => import('../views/NotFoundView.vue')
              }
              
              const route: RouteRecordRaw = {
                path: menu.path,
                name: menu.name,
                component: component
              }
              routes.push(route)
            } catch (error) {
              console.error(`生成路由失败: ${menu.path}`, error)
            }
          }
          
          if (menu.children && menu.children.length > 0) {
            generate(menu.children)
          }
        })
      }
      
      generate(menus)
      return routes
    },

    // 检查用户是否有该按钮权限
    hasPermission(permission: string): boolean {
      return this.permissions.includes(permission)
    },

    // 设置权限
    setPermissions(permissions: string[]) {
      this.permissions = permissions
    },

    // 重置权限
    resetPermissions() {
      this.menus = []
      this.permissions = []
      this.routes = []
    }
  }
})