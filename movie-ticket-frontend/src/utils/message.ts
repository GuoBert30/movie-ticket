import { createApp, h } from 'vue'
import Message from '@/components/Message.vue'

interface MessageOptions {
  type?: 'success' | 'warning' | 'error' | 'info'
  message: string
  title?: string
  duration?: number
  closable?: boolean
  onClose?: () => void
}

const createMessage = (options: MessageOptions) => {
  const container = document.createElement('div')
  container.className = 'message-wrapper'
  document.body.appendChild(container)

  const app = createApp({
    render() {
      return h(Message, {
        ...options,
        onClose: () => {
          options.onClose?.()
          app.unmount()
          container.remove()
        }
      })
    }
  })

  app.mount(container)
}

const message = {
  success: (message: string, options?: Omit<MessageOptions, 'type' | 'message'>) => {
    createMessage({ type: 'success', message, ...options })
  },
  warning: (message: string, options?: Omit<MessageOptions, 'type' | 'message'>) => {
    createMessage({ type: 'warning', message, ...options })
  },
  error: (message: string, options?: Omit<MessageOptions, 'type' | 'message'>) => {
    createMessage({ type: 'error', message, ...options })
  },
  info: (message: string, options?: Omit<MessageOptions, 'type' | 'message'>) => {
    createMessage({ type: 'info', message, ...options })
  }
}

export default message
