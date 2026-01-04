import { usePermissionStore } from '../stores/permission'

export const permission = {
  mounted(el: HTMLElement, binding: any) {
    const permissionStore = usePermissionStore()
    const { value } = binding
    
    if (value) {
      const hasPermission = permissionStore.hasPermission(value)
      if (!hasPermission) {
        el.style.display = 'none'
      }
    }
  },
  updated(el: HTMLElement, binding: any) {
    const permissionStore = usePermissionStore()
    const { value } = binding
    
    if (value) {
      const hasPermission = permissionStore.hasPermission(value)
      if (!hasPermission) {
        el.style.display = 'none'
      } else {
        el.style.display = ''
      }
    }
  }
}

export function setupPermissionDirective(app: any) {
  app.directive('permission', permission)
}