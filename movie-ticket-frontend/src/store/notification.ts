import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export type NotificationType = 'system' | 'order' | 'promotion' | 'reminder'

export interface Notification {
  id: string
  type: NotificationType
  title: string
  content: string
  isRead: boolean
  createdAt: number
  data?: Record<string, any>
}

export const useNotificationStore = defineStore('notification', () => {
  const notifications = ref<Notification[]>([])

  const unreadCount = computed(() => notifications.value.filter(n => !n.isRead).length)

  const hasUnread = computed(() => unreadCount.value > 0)

  const allNotifications = computed(() =>
    [...notifications.value].sort((a, b) => b.createdAt - a.createdAt)
  )

  const getNotificationsByType = (type: NotificationType) =>
    computed(() => notifications.value.filter(n => n.type === type))

  const addNotification = (notification: Omit<Notification, 'id' | 'createdAt' | 'isRead'>) => {
    const newNotification: Notification = {
      ...notification,
      id: `notification_${Date.now()}_${Math.random().toString(36).substr(2, 9)}`,
      isRead: false,
      createdAt: Date.now()
    }
    notifications.value.unshift(newNotification)
    saveToStorage()
    return newNotification
  }

  const markAsRead = (id: string) => {
    const notification = notifications.value.find(n => n.id === id)
    if (notification) {
      notification.isRead = true
      saveToStorage()
    }
  }

  const markAllAsRead = () => {
    notifications.value.forEach(n => (n.isRead = true))
    saveToStorage()
  }

  const removeNotification = (id: string) => {
    const index = notifications.value.findIndex(n => n.id === id)
    if (index !== -1) {
      notifications.value.splice(index, 1)
      saveToStorage()
    }
  }

  const clearAll = () => {
    notifications.value = []
    saveToStorage()
  }

  const clearRead = () => {
    notifications.value = notifications.value.filter(n => !n.isRead)
    saveToStorage()
  }

  const saveToStorage = () => {
    const userId = getCurrentUserId()
    if (userId) {
      localStorage.setItem(`notifications_${userId}`, JSON.stringify(notifications.value))
    }
  }

  const loadFromStorage = () => {
    const userId = getCurrentUserId()
    if (userId) {
      const saved = localStorage.getItem(`notifications_${userId}`)
      if (saved) {
        try {
          notifications.value = JSON.parse(saved)
        } catch (e) {
          notifications.value = []
        }
      } else {
        initDefaultNotifications()
      }
    }
  }

  const getCurrentUserId = () => {
    const userStr = localStorage.getItem('user')
    if (userStr) {
      try {
        const user = JSON.parse(userStr)
        return user.id
      } catch (e) {
        return null
      }
    }
    return null
  }

  const initDefaultNotifications = () => {
    addNotification({
      type: 'system',
      title: '欢迎使用电影票务系统',
      content: '感谢您使用我们的服务，祝您观影愉快！'
    })
    addNotification({
      type: 'promotion',
      title: '新用户专享优惠',
      content: '首次购票立减10元，快来选购您喜欢的电影吧！'
    })
  }

  const notifyOrderCreated = (orderNo: string, filmTitle: string) => {
    addNotification({
      type: 'order',
      title: '订单创建成功',
      content: `您购买的《${filmTitle}》订单已创建，订单号：${orderNo}，请尽快完成支付。`,
      data: { orderNo }
    })
  }

  const notifyOrderPaid = (orderNo: string, filmTitle: string, showTime: string) => {
    addNotification({
      type: 'order',
      title: '支付成功',
      content: `您购买的《${filmTitle}》已支付成功，场次时间：${showTime}，请准时观影。`,
      data: { orderNo }
    })
  }

  const notifyMovieReminder = (filmTitle: string, showTime: string) => {
    addNotification({
      type: 'reminder',
      title: '观影提醒',
      content: `您预约的《${filmTitle}》将于${showTime}开始，请提前到达影院。`
    })
  }

  return {
    notifications,
    unreadCount,
    hasUnread,
    allNotifications,
    getNotificationsByType,
    addNotification,
    markAsRead,
    markAllAsRead,
    removeNotification,
    clearAll,
    clearRead,
    loadFromStorage,
    notifyOrderCreated,
    notifyOrderPaid,
    notifyMovieReminder
  }
})
