<template>
  <header class="app-header">
    <div class="header-content">
      <div class="logo" @click="handleLogoClick">
        <el-icon class="logo-icon"><VideoCamera /></el-icon>
        <span class="logo-text">电影票务系统</span>
      </div>
      <nav class="header-nav">
        <el-menu
          mode="horizontal"
          :default-active="activeMenu"
          router
          class="nav-menu"
          :ellipsis="false"
        >
          <el-menu-item index="/">首页</el-menu-item>
          <el-menu-item index="/films">影片</el-menu-item>
          <el-menu-item index="/cinemas">影院</el-menu-item>
          <el-menu-item index="/orders" v-if="userStore.token">我的订单</el-menu-item>
          <el-menu-item index="/profile" v-if="userStore.token">个人中心</el-menu-item>
          <el-menu-item index="/admin" @click="goToAdmin">管理后台</el-menu-item>
        </el-menu>
      </nav>
      <div class="header-actions">
        <div class="search-box" v-if="showSearch">
          <SearchBox @search="handleSearch" @select="handleSelectSuggestion" />
        </div>
        <template v-if="userStore.token">
          <NotificationCenter class="notification-icon" />
          <el-dropdown @command="handleUserCommand">
            <div class="user-info">
              <el-avatar :size="32" :src="getAvatarUrl(userStore.user?.avatar)">
                <el-icon><User /></el-icon>
              </el-avatar>
              <span class="username">{{ userStore.user?.nickname || '用户' }}</span>
              <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  个人中心
                </el-dropdown-item>
                <el-dropdown-item command="orders">
                  <el-icon><Tickets /></el-icon>
                  我的订单
                </el-dropdown-item>
                <el-dropdown-item command="favorites">
                  <el-icon><Star /></el-icon>
                  我的收藏
                </el-dropdown-item>
                <el-dropdown-item command="password">
                  <el-icon><Lock /></el-icon>
                  修改密码
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <el-button type="primary" @click="handleLogin">登录</el-button>
          <el-button @click="handleRegister">注册</el-button>
        </template>
      </div>
    </div>
  </header>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/user'
import { useFavoriteStore } from '@/store/favorite'

import { useNotificationStore } from '@/store/notification'
import { useSearchStore } from '@/store/search'
import {
  User,
  Lock,
  Tickets,
  VideoCamera,
  Star,
  SwitchButton,
  ArrowDown
} from '@element-plus/icons-vue'
import SearchBox from './SearchBox.vue'
import NotificationCenter from './NotificationCenter.vue'

interface Props {
  showSearch?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  showSearch: true
})

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()
const favoriteStore = useFavoriteStore()
const notificationStore = useNotificationStore()
const searchStore = useSearchStore()

const activeMenu = computed(() => route.path)

const handleLogoClick = () => {
  router.push('/')
}

const handleSearch = (keyword: string) => {
  router.push({
    path: '/films',
    query: { keyword }
  })
}

const handleSelectSuggestion = (item: any) => {
  router.push(`/films/${item.id}`)
}

const handleLogin = () => {
  router.push('/login')
}

const handleRegister = () => {
  router.push('/register')
}

const handleUserCommand = (command: string) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'orders':
      router.push('/orders')
      break
    case 'favorites':
      router.push('/favorites')
      break
    case 'password':
      router.push('/password')
      break
    case 'logout':
      userStore.logout()
      favoriteStore.loadFromStorage()
      notificationStore.loadFromStorage()
      searchStore.loadFromStorage()
      router.push('/login')
      break
  }
}

const goToAdmin = () => {
  window.location.href = 'http://localhost:3001'
}

const getAvatarUrl = (avatar?: string) => {
  if (!avatar) return ''
  if (avatar.startsWith('http://') || avatar.startsWith('https://')) {
    return avatar
  }
  return avatar
}
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.app-header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  height: 60px;

  .header-content {
    max-width: 1200px;
    margin: 0 auto;
    display: flex;
    align-items: center;
    height: 100%;
    padding: 0 20px;
  }

  .logo {
    display: flex;
    align-items: center;
    gap: 8px;
    cursor: pointer;
    transition: opacity 0.3s;

    &:hover {
      opacity: 0.8;
    }

    .logo-icon {
      font-size: 28px;
      color: $primary-color;
    }

    .logo-text {
      font-size: 20px;
      font-weight: bold;
      color: $text-primary;
      white-space: nowrap;
    }
  }

  .header-nav {
    flex: 1;
    margin-left: 60px;

    .nav-menu {
      border: none;
      background: transparent;

      :deep(.el-menu-item) {
        font-size: 16px;
        height: 60px;
        line-height: 60px;
        color: $text-regular;

        &:hover {
          color: $primary-color;
          background: rgba($primary-color, 0.05);
        }

        &.is-active {
          color: $primary-color;
          border-bottom: 2px solid $primary-color;
        }
      }
    }
  }

  .header-actions {
    display: flex;
    align-items: center;
    gap: 12px;

    .search-box {
      width: 240px;
    }

    .notification-icon {
      margin-right: 8px;
    }

    .user-info {
      display: flex;
      align-items: center;
      gap: 8px;
      padding: 6px 12px;
      border-radius: 20px;
      cursor: pointer;
      transition: background 0.3s;

      &:hover {
        background: $background-base;
      }

      .username {
        font-size: 14px;
        color: $text-regular;
        max-width: 100px;
        overflow: hidden;
        text-overflow: ellipsis;
        white-space: nowrap;
      }

      .dropdown-icon {
        font-size: 12px;
        color: $text-secondary;
      }
    }
  }
}

@media (max-width: 768px) {
  .app-header {
    .header-content {
      padding: 0 12px;
    }

    .logo {
      .logo-text {
        display: none;
      }
    }

    .header-nav {
      margin-left: 20px;

      .nav-menu {
        :deep(.el-menu-item) {
          font-size: 14px;
          padding: 0 12px;
        }
      }
    }

    .header-actions {
      .search-box {
        display: none;
      }
    }
  }
}
</style>
