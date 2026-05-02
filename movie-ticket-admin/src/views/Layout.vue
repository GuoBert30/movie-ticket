<template>
  <el-container class="admin-layout">
    <el-aside width="200px" class="admin-sidebar">
      <div class="logo">
        <h3>电影票务系统</h3>
        <p>管理员后台</p>
      </div>
      <el-menu :default-active="activeMenu" router background-color="#304156" text-color="#bfcbd9"
        active-text-color="#409eff">
        <el-menu-item index="/dashboard">
          <el-icon>
            <Odometer />
          </el-icon>
          <span>数据概览</span>
        </el-menu-item>
        <el-menu-item index="/films">
          <el-icon>
            <Film />
          </el-icon>
          <span>影片管理</span>
        </el-menu-item>
        <el-menu-item index="/cinemas">
          <el-icon>
            <OfficeBuilding />
          </el-icon>
          <span>影院管理</span>
        </el-menu-item>
        <el-menu-item index="/halls">
          <el-icon>
            <Grid />
          </el-icon>
          <span>影厅管理</span>
        </el-menu-item>
        <el-menu-item index="/schedules">
          <el-icon>
            <Calendar />
          </el-icon>
          <span>排片管理</span>
        </el-menu-item>
        <el-menu-item index="/orders">
          <el-icon>
            <Tickets />
          </el-icon>
          <span>订单管理</span>
        </el-menu-item>
        <el-menu-item index="/refunds">
          <el-icon>
            <RefreshLeft />
          </el-icon>
          <span>退票管理</span>
        </el-menu-item>
        <el-menu-item index="/users">
          <el-icon>
            <User />
          </el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/admins">
          <el-icon>
            <UserFilled />
          </el-icon>
          <span>管理员管理</span>
        </el-menu-item>
        <el-menu-item index="/banners">
          <el-icon>
            <Picture />
          </el-icon>
          <span>轮播图管理</span>
        </el-menu-item>
        <el-menu-item index="/system">
          <el-icon>
            <Setting />
          </el-icon>
          <span>系统配置</span>
        </el-menu-item>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="admin-header">
        <div class="header-left">
          <el-icon class="collapse-icon" @click="toggleSidebar">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentPageTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="el-dropdown-link">
              <el-avatar :size="32" :src="admin?.avatar || ''">
                {{ admin?.realName?.charAt(0) || 'A' }}
              </el-avatar>
              <span class="username">{{ admin?.realName || admin?.username }}</span>
              <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">个人信息</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="admin-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useAdminStore } from '@/store/admin'

const router = useRouter()
const route = useRoute()
const adminStore = useAdminStore()

const isCollapse = ref(false)
const admin = computed(() => adminStore.admin)

const activeMenu = computed(() => route.path)

const currentPageTitle = computed(() => {
  const titleMap: Record<string, string> = {
    '/dashboard': '数据概览',
    '/films': '影片管理',
    '/cinemas': '影院管理',
    '/halls': '影厅管理',
    '/schedules': '排片管理',
    '/orders': '订单管理',
    '/refunds': '退票管理',
    '/users': '用户管理',
    '/admins': '管理员管理',
    '/banners': '轮播图管理',
    '/system': '系统配置'
  }
  return titleMap[route.path] || '数据概览'
})

const toggleSidebar = () => {
  isCollapse.value = !isCollapse.value
}

const handleCommand = async (command: string) => {
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗?', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      adminStore.logout()
      ElMessage.success('退出成功')
      router.push('/login')
    } catch {

    }
  } else if (command === 'profile') {
    ElMessage.info('个人信息功能开发中')
  }
}
</script>

<style scoped>
.admin-layout {
  height: 100vh;
}

.admin-sidebar {
  background-color: #304156;
  overflow-x: hidden;
  transition: width 0.3s;
}

.logo {
  height: 60px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: #fff;
  border-bottom: 1px solid #1f2d3d;
}

.logo h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
}

.logo p {
  margin: 4px 0 0 0;
  font-size: 12px;
  color: #bfcbd9;
}

.admin-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #fff;
  border-bottom: 1px solid #e6e6e6;
  padding: 0 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 20px;
}

.collapse-icon {
  font-size: 20px;
  cursor: pointer;
  color: #606266;
}

.collapse-icon:hover {
  color: #409eff;
}

.header-right {
  display: flex;
  align-items: center;
}

.el-dropdown-link {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #606266;
}

.username {
  font-size: 14px;
}

.admin-main {
  background-color: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}
</style>
