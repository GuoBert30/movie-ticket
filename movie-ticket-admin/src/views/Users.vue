<template>
  <div class="user-management">
    <div class="page-header">
      <div class="header-content">
        <div class="header-title">
          <el-icon class="title-icon">
            <User />
          </el-icon>
          <h2>用户管理</h2>
        </div>
        <p class="header-desc">管理系统用户信息，查看用户详情并进行启用或禁用操作</p>
      </div>
      <div class="header-stats">
        <div class="stat-item">
          <span class="stat-value">{{ total }}</span>
          <span class="stat-label">用户总数</span>
        </div>
      </div>
    </div>

    <div class="stats-section">
      <div class="stat-card" v-for="(stat, index) in statsData" :key="index" :style="{ '--stat-color': stat.color }">
        <div class="stat-icon-wrapper">
          <el-icon class="stat-icon">
            <component :is="stat.icon" />
          </el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stat.value }}</div>
          <div class="stat-label">{{ stat.label }}</div>
        </div>
        <div class="stat-bg">
          <el-icon>
            <component :is="stat.icon" />
          </el-icon>
        </div>
      </div>
    </div>

    <el-card class="main-card">
      <div class="search-section">
        <div class="search-title">
          <el-icon>
            <Search />
          </el-icon>
          <span>筛选条件</span>
        </div>
        <el-form :inline="true" :model="queryParams" class="search-form">
          <el-form-item label="用户名">
            <el-input v-model="queryParams.username" placeholder="请输入用户名" clearable @keyup.enter="handleQuery">
              <template #prefix>
                <el-icon>
                  <User />
                </el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="手机号">
            <el-input v-model="queryParams.phone" placeholder="请输入手机号" clearable @keyup.enter="handleQuery">
              <template #prefix>
                <el-icon>
                  <Phone />
                </el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
              <el-option label="全部" :value="undefined" />
              <el-option v-for="(text, value) in STATUS_TEXT" :key="value" :label="text" :value="Number(value)">
                <div class="status-option">
                  <span class="status-dot" :class="getStatusClass(Number(value))"></span>
                  {{ text }}
                </div>
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item class="search-buttons">
            <el-button type="primary" @click="handleQuery">
              <el-icon>
                <Search />
              </el-icon>
              查询
            </el-button>
            <el-button @click="handleReset">
              <el-icon>
                <Refresh />
              </el-icon>
              重置
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="table-section">
        <el-table :data="userList" border v-loading="loading" class="user-table"
          :header-cell-style="{ background: '#fafafa', color: '#606266', fontWeight: '600', textAlign: 'center' }">
          <el-table-column prop="id" label="ID" width="70" align="center">
            <template #default="{ row }">
              <span class="id-badge">#{{ row.id }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="username" label="用户信息" min-width="140">
            <template #default="{ row }">
              <div class="user-cell">
                <div class="user-avatar" :style="{ background: getAvatarColor(row.username) }">
                  <span class="avatar-text">{{ getAvatarText(row.username) }}</span>
                </div>
                <div class="user-info">
                  <span class="user-name">{{ row.username }}</span>
                  <span class="user-nickname">{{ row.nickname || '未设置昵称' }}</span>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="phone" label="手机号" width="130">
            <template #default="{ row }">
              <div class="phone-cell" v-if="row.phone">
                <el-icon>
                  <Phone />
                </el-icon>
                <span>{{ row.phone }}</span>
              </div>
              <span v-else class="no-data">-</span>
            </template>
          </el-table-column>
          <el-table-column prop="email" label="邮箱" width="200" show-overflow-tooltip>
            <template #default="{ row }">
              <div class="email-cell" v-if="row.email">
                <el-icon>
                  <Message />
                </el-icon>
                <span>{{ row.email }}</span>
              </div>
              <span v-else class="no-data">-</span>
            </template>
          </el-table-column>
          <el-table-column prop="gender" label="性别" width="80" align="center">
            <template #default="{ row }">
              <div class="gender-cell" :class="getGenderClass(row.gender)">
                <el-icon>
                  <component :is="getGenderIcon(row.gender)" />
                </el-icon>
                <span>{{ getGenderText(row.gender) }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100" align="center">
            <template #default="{ row }">
              <div class="status-cell" :class="getStatusClass(row.status)">
                <span class="status-indicator"></span>
                <span class="status-text">{{ getStatusText(row.status) }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="lastLoginTime" label="最后登录" width="170" show-overflow-tooltip>
            <template #default="{ row }">
              <div v-if="row.lastLoginTime" class="time-cell">
                <el-icon>
                  <Clock />
                </el-icon>
                <span>{{ formatDateTime(row.lastLoginTime) }}</span>
              </div>
              <span v-else class="no-data">从未登录</span>
            </template>
          </el-table-column>
          <el-table-column prop="createdTime" label="注册时间" width="170" show-overflow-tooltip>
            <template #default="{ row }">
              <div class="time-cell">
                <el-icon>
                  <Calendar />
                </el-icon>
                <span>{{ formatDateTime(row.createdTime) }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160" fixed="right" align="center">
            <template #default="{ row }">
              <el-button-group class="action-group">
                <el-tooltip content="查看详情" placement="top">
                  <el-button type="primary" size="small" class="action-btn icon-only view" @click="handleViewDetail(row)">
                    <el-icon>
                      <View />
                    </el-icon>
                  </el-button>
                </el-tooltip>
                <el-tooltip :content="row.status === 0 ? '启用用户' : '禁用用户'" placement="top">
                  <el-button :type="row.status === 0 ? 'success' : 'warning'" size="small"
                    class="action-btn icon-only" :class="row.status === 0 ? 'enable' : 'disable'"
                    @click="handleUpdateStatus(row)">
                    <el-icon>
                      <component :is="row.status === 0 ? 'CircleCheck' : 'CircleClose'" />
                    </el-icon>
                  </el-button>
                </el-tooltip>
                <el-tooltip content="删除用户" placement="top">
                  <el-button type="danger" size="small" class="action-btn icon-only delete" @click="handleDelete(row)">
                    <el-icon>
                      <Delete />
                    </el-icon>
                  </el-button>
                </el-tooltip>
              </el-button-group>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-container">
          <el-pagination v-model:current-page="queryParams.page" v-model:page-size="queryParams.size"
            :page-sizes="[10, 20, 50, 100]" :total="total" layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange" @current-change="handleCurrentChange" />
        </div>
      </div>
    </el-card>

    <el-dialog v-model="detailDialogVisible" title="用户详情" width="700px" destroy-on-close class="user-detail-dialog">
      <template #header>
        <div class="dialog-header">
          <el-icon class="dialog-icon">
            <User />
          </el-icon>
          <span>用户详情</span>
        </div>
      </template>

      <div v-if="currentUser" class="detail-content">
        <div class="detail-header">
          <div class="user-avatar-large" :style="{ background: getAvatarColor(currentUser.username) }">
            <span class="avatar-text-large">{{ getAvatarText(currentUser.username) }}</span>
          </div>
          <div class="user-basic-info">
            <div class="user-name-large">{{ currentUser.username }}</div>
            <div class="user-nickname-large">{{ currentUser.nickname || '未设置昵称' }}</div>
            <div class="user-status-section">
              <div class="status-badge" :class="getStatusClass(currentUser.status)">
                <el-icon>
                  <component :is="currentUser.status === 1 ? 'CircleCheck' : 'CircleClose'" />
                </el-icon>
                <span>{{ getStatusText(currentUser.status) }}</span>
              </div>
            </div>
          </div>
        </div>

        <div class="detail-sections">
          <div class="detail-section">
            <h4 class="section-title">
              <el-icon>
                <User />
              </el-icon>
              基本信息
            </h4>
            <div class="section-content">
              <div class="info-grid">
                <div class="info-item">
                  <span class="info-label">用户ID</span>
                  <span class="info-value">#{{ currentUser.id }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">用户名</span>
                  <span class="info-value">{{ currentUser.username }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">昵称</span>
                  <span class="info-value">{{ currentUser.nickname || '-' }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">性别</span>
                  <span class="info-value">{{ getGenderText(currentUser.gender) }}</span>
                </div>
              </div>
            </div>
          </div>

          <div class="detail-section">
            <h4 class="section-title">
              <el-icon>
                <Phone />
              </el-icon>
              联系方式
            </h4>
            <div class="section-content">
              <div class="info-grid">
                <div class="info-item">
                  <span class="info-label">手机号</span>
                  <span class="info-value">{{ currentUser.phone || '-' }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">邮箱</span>
                  <span class="info-value">{{ currentUser.email || '-' }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">出生日期</span>
                  <span class="info-value">{{ currentUser.birthDate || '-' }}</span>
                </div>
              </div>
            </div>
          </div>

          <div class="detail-section">
            <h4 class="section-title">
              <el-icon>
                <Clock />
              </el-icon>
              时间信息
            </h4>
            <div class="section-content">
              <div class="info-grid">
                <div class="info-item">
                  <span class="info-label">注册时间</span>
                  <span class="info-value">{{ formatDateTime(currentUser.createdTime) }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">最后登录</span>
                  <span class="info-value">{{ formatDateTime(currentUser.lastLoginTime) || '从未登录' }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">更新时间</span>
                  <span class="info-value">{{ formatDateTime(currentUser.updatedTime) }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div v-if="currentUser.status === 0" class="detail-actions">
          <el-button type="success" @click="handleUpdateStatusFromDetail(1)">
            <el-icon>
              <CircleCheck />
            </el-icon>
            启用用户
          </el-button>
        </div>
        <div v-else class="detail-actions">
          <el-button type="warning" @click="handleUpdateStatusFromDetail(0)">
            <el-icon>
              <CircleClose />
            </el-icon>
            禁用用户
          </el-button>
        </div>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, markRaw } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  User, Search, Refresh, Phone, Message, Clock, Calendar, View,
  CircleCheck, CircleClose, Delete, Male, Female
} from '@element-plus/icons-vue'
import { userApi, type User as UserType, type UserStatusStats } from '@/api/user'

const STATUS_TEXT: Record<number, string> = {
  0: '禁用',
  1: '正常'
}

const loading = ref(false)
const userList = ref<UserType[]>([])
const total = ref(0)
const detailDialogVisible = ref(false)
const currentUser = ref<UserType | null>(null)
const statusStats = ref<UserStatusStats>({
  normalCount: 0,
  disabledCount: 0,
  neverLoginCount: 0,
  totalCount: 0
})

const queryParams = reactive({
  page: 1,
  size: 10,
  username: '',
  phone: '',
  status: undefined as number | undefined
})

const statsData = computed(() => {
  return [
    {
      label: '正常用户',
      value: statusStats.value.normalCount,
      icon: markRaw(CircleCheck),
      color: '#67c23a'
    },
    {
      label: '禁用用户',
      value: statusStats.value.disabledCount,
      icon: markRaw(CircleClose),
      color: '#f56c6c'
    },
    {
      label: '从未登录',
      value: statusStats.value.neverLoginCount,
      icon: markRaw(Clock),
      color: '#e6a23c'
    },
    {
      label: '用户总数',
      value: statusStats.value.totalCount,
      icon: markRaw(User),
      color: '#409eff'
    }
  ]
})

const formatDateTime = (dateTime: string | undefined) => {
  if (!dateTime) return ''
  return dateTime.replace('T', ' ').substring(0, 19)
}

const getStatusText = (status: number) => {
  return STATUS_TEXT[status] || '未知'
}

const getStatusClass = (status: number) => {
  const classes: Record<number, string> = {
    0: 'disabled',
    1: 'normal'
  }
  return classes[status] || 'disabled'
}

const getGenderText = (gender: number) => {
  const texts: Record<number, string> = {
    0: '未知',
    1: '男',
    2: '女'
  }
  return texts[gender] || '未知'
}

const getGenderClass = (gender: number) => {
  const classes: Record<number, string> = {
    0: 'unknown',
    1: 'male',
    2: 'female'
  }
  return classes[gender] || 'unknown'
}

const getGenderIcon = (gender: number) => {
  const icons: Record<number, any> = {
    0: User,
    1: Male,
    2: Female
  }
  return icons[gender] || User
}

const getAvatarText = (username: string) => {
  if (!username) return '?'
  return username.charAt(0).toUpperCase()
}

const getAvatarColor = (username: string) => {
  const colors = [
    'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
    'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
    'linear-gradient(135deg, #fa709a 0%, #fee140 100%)',
    'linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%)',
    'linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%)',
    'linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%)',
  ]
  if (!username) return colors[0]
  let hash = 0
  for (let i = 0; i < username.length; i++) {
    hash = username.charCodeAt(i) + ((hash << 5) - hash)
  }
  return colors[Math.abs(hash) % colors.length]
}

const getUserList = async () => {
  loading.value = true
  try {
    const res = await userApi.getUserList(queryParams)
    userList.value = res.list || []
    total.value = res.total || 0
  } catch (error: any) {
    ElMessage.error(error.message || '获取用户列表失败')
  } finally {
    loading.value = false
  }
}

const getStatusStats = async () => {
  try {
    const res = await userApi.getUserStatusStats()
    statusStats.value = res
  } catch (error: any) {
    ElMessage.error(error.message || '获取用户统计失败')
  }
}

const handleQuery = () => {
  queryParams.page = 1
  getUserList()
}

const handleReset = () => {
  queryParams.username = ''
  queryParams.phone = ''
  queryParams.status = undefined
  queryParams.page = 1
  getUserList()
}

const handleViewDetail = (row: UserType) => {
  currentUser.value = row
  detailDialogVisible.value = true
}

const handleUpdateStatus = async (row: UserType) => {
  const newStatus = row.status === 0 ? 1 : 0
  const statusText = newStatus === 1 ? '启用' : '禁用'

  try {
    await ElMessageBox.confirm(`确定要${statusText}该用户吗?`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await userApi.updateUserStatus(row.id, newStatus)
    ElMessage.success(`${statusText}成功`)
    getUserList()
    getStatusStats()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

const handleUpdateStatusFromDetail = async (newStatus: number) => {
  if (!currentUser.value) return
  const statusText = newStatus === 1 ? '启用' : '禁用'

  try {
    await ElMessageBox.confirm(`确定要${statusText}该用户吗?`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await userApi.updateUserStatus(currentUser.value.id, newStatus)
    ElMessage.success(`${statusText}成功`)
    detailDialogVisible.value = false
    getUserList()
    getStatusStats()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

const handleDelete = async (row: UserType) => {
  try {
    await ElMessageBox.confirm('确定要删除该用户吗? 此操作不可恢复!', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await userApi.deleteUser(row.id)
    ElMessage.success('删除成功')
    getUserList()
    getStatusStats()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

const handleSizeChange = (size: number) => {
  queryParams.size = size
  getUserList()
}

const handleCurrentChange = (page: number) => {
  queryParams.page = page
  getUserList()
}

onMounted(() => {
  getUserList()
  getStatusStats()
})
</script>

<style scoped>
.user-management {
  padding: 20px;
  background: linear-gradient(180deg, #f5f7fa 0%, #fff 100%);
  min-height: calc(100vh - 60px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  color: #fff;
  box-shadow: 0 10px 40px rgba(102, 126, 234, 0.25);
}

.header-content {
  flex: 1;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.title-icon {
  font-size: 28px;
}

.header-title h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
}

.header-desc {
  margin: 0;
  opacity: 0.9;
  font-size: 14px;
}

.header-stats {
  display: flex;
  gap: 24px;
}

.stat-item {
  text-align: center;
  padding: 12px 24px;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 12px;
  backdrop-filter: blur(10px);
}

.stat-item .stat-value {
  display: block;
  font-size: 28px;
  font-weight: 700;
}

.stat-item .stat-label {
  font-size: 12px;
  opacity: 0.9;
}

.stats-section {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  position: relative;
  background: #fff;
  border-radius: 16px;
  padding: 20px 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  overflow: hidden;
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
}

.stat-icon-wrapper {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  background: linear-gradient(135deg, var(--stat-color) 0%, var(--stat-color) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 26px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.stat-info {
  flex: 1;
  position: relative;
  z-index: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.stat-bg {
  position: absolute;
  right: -10px;
  bottom: -10px;
  font-size: 80px;
  color: var(--stat-color);
  opacity: 0.08;
}

.main-card {
  border-radius: 16px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.main-card :deep(.el-card__body) {
  padding: 0;
}

.search-section {
  padding: 20px 24px;
  border-bottom: 1px solid #f0f0f0;
  background: #fafafa;
  border-radius: 16px 16px 0 0;
}

.search-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.search-title .el-icon {
  color: #667eea;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.search-form :deep(.el-form-item) {
  margin-bottom: 0;
  margin-right: 0;
}

.search-form :deep(.el-input),
.search-form :deep(.el-select) {
  width: 180px;
}

.search-buttons {
  margin-left: auto;
}

.table-section {
  padding: 20px 24px;
}

.user-table {
  width: 100%;
}

.id-badge {
  display: inline-block;
  padding: 2px 8px;
  background: #f0f2f5;
  border-radius: 4px;
  font-size: 12px;
  color: #606266;
  font-weight: 500;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-avatar {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.avatar-text {
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  text-transform: uppercase;
}

.user-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.user-name {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.user-nickname {
  font-size: 12px;
  color: #909399;
}

.phone-cell,
.email-cell {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #606266;
}

.phone-cell .el-icon,
.email-cell .el-icon {
  color: #909399;
}

.no-data {
  color: #c0c4cc;
}

.gender-cell {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
}

.gender-cell.male {
  color: #409eff;
}

.gender-cell.female {
  color: #f56c6c;
}

.gender-cell.unknown {
  color: #909399;
}

.status-cell {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.status-cell.normal {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.status-cell.disabled {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.status-indicator {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.status-cell.normal .status-indicator {
  background: #67c23a;
  box-shadow: 0 0 8px rgba(103, 194, 58, 0.5);
}

.status-cell.disabled .status-indicator {
  background: #f56c6c;
}

.status-option {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.status-dot.normal {
  background: #67c23a;
}

.status-dot.disabled {
  background: #f56c6c;
}

.time-cell {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #606266;
  font-size: 13px;
}

.time-cell .el-icon {
  color: #909399;
}

.action-group {
  display: flex;
  justify-content: center;
  gap: 0;
}

.action-group :deep(.el-button) {
  margin: 0 !important;
  border-radius: 0;
}

.action-group :deep(.el-button:first-child) {
  border-radius: 6px 0 0 6px;
}

.action-group :deep(.el-button:last-child) {
  border-radius: 0 6px 6px 0;
}

.action-group :deep(.el-button:only-child) {
  border-radius: 6px;
}

.action-btn.icon-only {
  padding: 5px 10px;
  font-size: 14px;
  border: none;
  transition: all 0.2s ease;
}

.action-btn.icon-only.view {
  background: rgba(102, 126, 234, 0.1);
  color: #667eea;
}

.action-btn.icon-only.view:hover {
  background: #667eea;
  color: #fff;
}

.action-btn.icon-only.enable {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.action-btn.icon-only.enable:hover {
  background: #67c23a;
  color: #fff;
}

.action-btn.icon-only.disable {
  background: rgba(230, 162, 60, 0.1);
  color: #e6a23c;
}

.action-btn.icon-only.disable:hover {
  background: #e6a23c;
  color: #fff;
}

.action-btn.icon-only.delete {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.action-btn.icon-only.delete:hover {
  background: #f56c6c;
  color: #fff;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.user-detail-dialog :deep(.el-dialog__header) {
  padding: 20px 24px;
  border-bottom: 1px solid #f0f0f0;
  margin: 0;
}

.dialog-header {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.dialog-icon {
  font-size: 22px;
  color: #667eea;
}

.user-detail-dialog :deep(.el-dialog__body) {
  padding: 0;
}

.detail-content {
  padding: 24px;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 24px;
  background: linear-gradient(135deg, #f8f9fa 0%, #fff 100%);
  border-radius: 12px;
  margin-bottom: 24px;
  border: 1px solid #ebeef5;
}

.user-avatar-large {
  width: 80px;
  height: 80px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  flex-shrink: 0;
}

.avatar-text-large {
  color: #fff;
  font-size: 32px;
  font-weight: 600;
  text-transform: uppercase;
}

.user-basic-info {
  flex: 1;
}

.user-name-large {
  font-size: 22px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.user-nickname-large {
  font-size: 14px;
  color: #909399;
  margin-bottom: 12px;
}

.user-status-section {
  display: flex;
  gap: 12px;
}

.status-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
}

.status-badge.normal {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.status-badge.disabled {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.detail-sections {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.detail-section {
  background: #fff;
  border-radius: 12px;
  border: 1px solid #ebeef5;
  overflow: hidden;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0;
  padding: 14px 16px;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  background: #fafafa;
  border-bottom: 1px solid #ebeef5;
}

.section-title .el-icon {
  color: #667eea;
}

.section-content {
  padding: 16px;
}

.info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: #909399;
}

.info-value {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.detail-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-top: 24px;
  padding-top: 24px;
  border-top: 1px solid #ebeef5;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

@media (max-width: 1200px) {
  .stats-section {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    text-align: center;
    gap: 16px;
  }

  .header-stats {
    width: 100%;
    justify-content: center;
  }

  .stats-section {
    grid-template-columns: 1fr;
  }

  .search-form {
    flex-direction: column;
  }

  .search-form :deep(.el-input),
  .search-form :deep(.el-select) {
    width: 100%;
  }

  .search-buttons {
    margin-left: 0;
    width: 100%;
  }

  .search-buttons :deep(.el-form-item__content) {
    justify-content: center;
  }

  .info-grid {
    grid-template-columns: 1fr;
  }

  .detail-header {
    flex-direction: column;
    text-align: center;
  }
}
</style>
