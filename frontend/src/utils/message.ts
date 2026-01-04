// 消息服务，用于全局调用消息提示

// 消息类型
export type MessageType = 'success' | 'error' | 'warning' | 'info'

// 消息服务接口
interface MessageService {
  showMessage: (content: string, type?: MessageType, duration?: number) => void
  success: (content: string, duration?: number) => void
  error: (content: string, duration?: number) => void
  warning: (content: string, duration?: number) => void
  info: (content: string, duration?: number) => void
}

// 消息服务实例
const messageService: MessageService = {
  // 显示消息
  showMessage(content: string, type: MessageType = 'info', duration: number = 3000) {
    // 创建消息元素
    const messageElement = document.createElement('div')
    messageElement.className = `message ${type}`
    messageElement.innerHTML = `
      <div class="message-icon">${this.getIcon(type)}</div>
      <div class="message-content">${content}</div>
      <button class="message-close">&times;</button>
    `
    
    // 添加到消息容器
    let messageContainer = document.querySelector('.message-container')
    if (!messageContainer) {
      messageContainer = document.createElement('div')
      messageContainer.className = 'message-container'
      document.body.appendChild(messageContainer)
      
      // 添加消息容器样式
      this.addStyles()
    }
    messageContainer.appendChild(messageElement)
    
    // 添加关闭事件
    const closeButton = messageElement.querySelector('.message-close')
    closeButton?.addEventListener('click', () => {
      this.removeMessage(messageElement)
    })
    
    // 自动移除消息
    setTimeout(() => {
      this.removeMessage(messageElement)
    }, duration)
  },
  
  // 成功消息
  success(content: string, duration: number = 3000) {
    this.showMessage(content, 'success', duration)
  },
  
  // 错误消息
  error(content: string, duration: number = 4000) {
    this.showMessage(content, 'error', duration)
  },
  
  // 警告消息
  warning(content: string, duration: number = 3500) {
    this.showMessage(content, 'warning', duration)
  },
  
  // 信息消息
  info(content: string, duration: number = 3000) {
    this.showMessage(content, 'info', duration)
  },
  
  // 获取消息图标
  getIcon(type: MessageType) {
    switch (type) {
      case 'success':
        return '✅'
      case 'error':
        return '❌'
      case 'warning':
        return '⚠️'
      case 'info':
        return 'ℹ️'
      default:
        return 'ℹ️'
    }
  },
  
  // 移除消息
  removeMessage(element: HTMLElement) {
    element.style.animation = 'fadeOut 0.3s ease-in forwards'
    element.addEventListener('animationend', () => {
      element.remove()
      
      // 如果消息容器为空，移除容器
      const messageContainer = document.querySelector('.message-container')
      if (messageContainer && messageContainer.children.length === 0) {
        messageContainer.remove()
      }
    })
  },
  
  // 添加样式
  addStyles() {
    // 检查样式是否已经添加
    if (document.getElementById('message-styles')) {
      return
    }
    
    // 创建样式元素
    const styleElement = document.createElement('style')
    styleElement.id = 'message-styles'
    styleElement.innerHTML = `
      /* 消息容器样式 */
      .message-container {
        position: fixed;
        top: 20px;
        right: 20px;
        z-index: 999999;
        display: flex;
        flex-direction: column;
        gap: 12px;
        pointer-events: none;
      }
      
      /* 消息样式 */
      .message {
        display: flex;
        align-items: center;
        gap: 12px;
        padding: 16px 20px;
        border-radius: 8px;
        box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
        min-width: 300px;
        max-width: 450px;
        animation: slideIn 0.3s ease-out forwards;
        pointer-events: auto;
        background-color: white;
        border-left: 4px solid;
      }
      
      /* 不同类型消息的样式 */
      .message.success {
        border-left-color: #67c23a;
        color: #67c23a;
        background-color: rgba(103, 194, 58, 0.05);
      }
      
      .message.error {
        border-left-color: #f56c6c;
        color: #f56c6c;
        background-color: rgba(245, 108, 108, 0.05);
      }
      
      .message.warning {
        border-left-color: #e6a23c;
        color: #e6a23c;
        background-color: rgba(230, 162, 60, 0.05);
      }
      
      .message.info {
        border-left-color: #909399;
        color: #909399;
        background-color: rgba(144, 147, 153, 0.05);
      }
      
      .message-icon {
        font-size: 20px;
        flex-shrink: 0;
      }
      
      .message-content {
        flex: 1;
        font-size: 14px;
        font-weight: 500;
        line-height: 1.5;
        color: #303133;
      }
      
      .message-close {
        background: none;
        border: none;
        font-size: 18px;
        color: #909399;
        cursor: pointer;
        padding: 0;
        width: 20px;
        height: 20px;
        display: flex;
        align-items: center;
        justify-content: center;
        border-radius: 50%;
        transition: all 0.3s ease;
        flex-shrink: 0;
      }
      
      .message-close:hover {
        background-color: rgba(0, 0, 0, 0.1);
        color: #606266;
      }
      
      /* 动画效果 */
      @keyframes slideIn {
        from {
          opacity: 0;
          transform: translateX(100%);
        }
        to {
          opacity: 1;
          transform: translateX(0);
        }
      }
      
      @keyframes fadeOut {
        from {
          opacity: 1;
          transform: translateX(0);
        }
        to {
          opacity: 0;
          transform: translateX(100%);
        }
      }
    `
    
    // 添加到文档头部
    document.head.appendChild(styleElement)
  }
}

export default messageService