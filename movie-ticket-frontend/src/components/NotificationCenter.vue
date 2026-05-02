<template>
  <div class="notification-center">
    <el-popover placement="bottom" :width="380" trigger="click" v-model:visible="popoverVisible">
      <template #reference>
        <div class="notification-trigger">
          <el-badge :value="unreadCount" :hidden="unreadCount === 0" :max="99">
            <el-button :icon="Bell" circle />
          </el-badge>
        </div>
      </template>

      <div class="notification-panel">
        <div class="panel-header">
          <h3>消息通知</h3>
          <div class="header-actions">
            <el-button
              v-if="unreadCount > 0"
              type="primary"
              link
              size="small"
              @click="handleMarkAllRead"
            >
              全部已读
            </el-button>
            <el-button
              v-if="notifications.length > 0"
              type="danger"
              link
              size="small"
              @click="handleClearRead"
            >
              清除已读
            </el-button>
          </div>
        </div>

        <el-tabs v-model="activeTab" class="notification-tabs">
          <el-tab-pane label="全部" name="all">
            <span slot="label">
              全部
              <el-badge v-if="unreadCount > 0" :value="unreadCount" class="tab-badge" />
            </span>
          </el-tab-pane>
          <el-tab-pane label="订单" name="order" />
          <el-tab-pane label="系统" name="system" />
          <el-tab-pane label="活动" name="promotion" />
        </el-tabs>

        <div class="notification-list" v-loading="loading">
          <template v-if="filteredNotifications.length > 0">
            <div
              v-for="notification in filteredNotifications"
              :key="notification.id"
              class="notification-item"
              :class="{ unread: !notification.isRead }"
              @click="handleNotificationClick(notification)"
            >
              <div class="notification-icon" :class="notification.type">
                <el-icon v-if="notification.type === 'system'"><Setting /></el-icon>
                <el-icon v-else-if="notification.type === 'order'"><Tickets /></el-icon>
                <el-icon v-else-if="notification.type === 'promotion'"><Present /></el-icon>
                <el-icon v-else><Bell /></el-icon>
              </div>
              <div class="notification-content">
                <div class="notification-title">{{ notification.title }}</div>
                <div class="notification-text">{{ notification.content }}</div>
                <div class="notification-time">{{ formatTime(notification.createdAt) }}</div>
              </div>
              <el-button
                type="danger"
                :icon="Delete"
                circle
                size="small"
                class="delete-btn"
                @click.stop="handleDelete(notification.id)"
              />
            </div>
          </template>
          <el-empty v-else description="暂无消息" :image-size="80" />
        </div>
      </div>
    </el-popover>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { Bell, Setting, Tickets, Present, Delete } from '@element-plus/icons-vue'
import {
  useNotificationStore,
  type Notification,
  type NotificationType
} from '@/store/notification'

const router = useRouter()
const notificationStore = useNotificationStore()

const popoverVisible = ref(false)
const activeTab = ref<NotificationType | 'all'>('all')
const loading = ref(false)

const notifications = computed(() => notificationStore.allNotifications)
const unreadCount = computed(() => notificationStore.unreadCount)

const filteredNotifications = computed(() => {
  if (activeTab.value === 'all') {
    return notifications.value
  }
  return notifications.value.filter(n => n.type === activeTab.value)
})

const handleNotificationClick = (notification: Notification) => {
  notificationStore.markAsRead(notification.id)

  if (notification.type === 'order' && notification.data?.orderNo) {
    popoverVisible.value = false
    router.push('/orders')
  }
}

const handleMarkAllRead = () => {
  notificationStore.markAllAsRead()
}

const handleClearRead = () => {
  notificationStore.clearRead()
}

const handleDelete = (id: string) => {
  notificationStore.removeNotification(id)
}

const formatTime = (timestamp: number) => {
  const date = new Date(timestamp)
  const now = new Date()
  const diff = now.getTime() - date.getTime()

  const minutes = Math.floor(diff / (1000 * 60))
  const hours = Math.floor(diff / (1000 * 60 * 60))
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))

  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`

  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

onMounted(() => {
  notificationStore.loadFromStorage()
})
</script>

<style scoped lang="scss">
@import '@/styles/variables.scss';

.notification-center {
  .notification-trigger {
    :deep(.el-button) {
      background: transparent;
      border: none;

      &:hover {
        background: rgba($primary-color, 0.1);
      }
    }
  }
}

.notification-panel {
  .panel-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-bottom: 12px;
    border-bottom: 1px solid #eee;
    margin-bottom: 12px;

    h3 {
      margin: 0;
      font-size: 16px;
      font-weight: bold;
      color: $text-primary;
    }

    .header-actions {
      display: flex;
      gap: 8px;
    }
  }

  .notification-tabs {
    :deep(.el-tabs__header) {
      margin-bottom: 12px;
    }

    :deep(.el-tabs__item) {
      font-size: 13px;
      padding: 0 12px;
    }

    .tab-badge {
      margin-left: 4px;

      :deep(.el-badge__content) {
        font-size: 10px;
        height: 14px;
        line-height: 14px;
        padding: 0 4px;
      }
    }
  }

  .notification-list {
    max-height: 400px;
    overflow-y: auto;

    .notification-item {
      display: flex;
      gap: 12px;
      padding: 12px;
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.2s;
      position: relative;

      &:hover {
        background: #f5f7fa;

        .delete-btn {
          opacity: 1;
        }
      }

      &.unread {
        background: rgba($primary-color, 0.05);

        .notification-title {
          font-weight: bold;
        }

        &::before {
          content: '';
          position: absolute;
          left: 4px;
          top: 50%;
          transform: translateY(-50%);
          width: 6px;
          height: 6px;
          background: $danger-color;
          border-radius: 50%;
        }
      }

      .notification-icon {
        width: 36px;
        height: 36px;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        flex-shrink: 0;

        &.system {
          background: rgba(#409eff, 0.1);
          color: #409eff;
        }

        &.order {
          background: rgba(#67c23a, 0.1);
          color: #67c23a;
        }

        &.promotion {
          background: rgba(#e6a23c, 0.1);
          color: #e6a23c;
        }

        &.reminder {
          background: rgba(#f56c6c, 0.1);
          color: #f56c6c;
        }
      }

      .notification-content {
        flex: 1;
        min-width: 0;

        .notification-title {
          font-size: 14px;
          color: $text-primary;
          margin-bottom: 4px;
        }

        .notification-text {
          font-size: 13px;
          color: $text-secondary;
          line-height: 1.5;
          display: -webkit-box;
          -webkit-line-clamp: 2;
          -webkit-box-orient: vertical;
          overflow: hidden;
          margin-bottom: 4px;
        }

        .notification-time {
          font-size: 12px;
          color: $text-placeholder;
        }
      }

      .delete-btn {
        opacity: 0;
        transition: opacity 0.2s;
        flex-shrink: 0;
      }
    }
  }
}
</style>
