<template>
  <div class="order-management">
    <div class="page-header">
      <div class="header-content">
        <div class="header-title">
          <el-icon class="title-icon">
            <Tickets />
          </el-icon>
          <h2>订单管理</h2>
        </div>
        <p class="header-desc">管理所有订单信息，包括订单状态、支付信息、座位详情等</p>
      </div>
      <div class="header-stats">
        <div class="stat-item">
          <span class="stat-value">{{ total }}</span>
          <span class="stat-label">订单总数</span>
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
          <el-form-item label="订单号">
            <el-input v-model="queryParams.orderNo" placeholder="请输入订单号" clearable @keyup.enter="handleQuery">
              <template #prefix>
                <el-icon>
                  <Tickets />
                </el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="用户名">
            <el-input v-model="queryParams.username" placeholder="请输入用户名" clearable @keyup.enter="handleQuery">
              <template #prefix>
                <el-icon>
                  <User />
                </el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
              <el-option label="全部" :value="undefined" />
              <el-option v-for="(text, value) in ORDER_STATUS_TEXT" :key="value" :label="text" :value="Number(value)">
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
        <el-table :data="orderList" border v-loading="loading" class="order-table"
          :header-cell-style="{ background: '#fafafa', color: '#606266', fontWeight: '600', textAlign: 'center' }">
          <el-table-column prop="id" label="ID" width="65" align="center">
            <template #default="{ row }">
              <span class="id-badge">#{{ row.id }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="orderNo" label="订单号" min-width="120" show-overflow-tooltip>
            <template #default="{ row }">
              <div class="order-no-cell">
                <el-icon class="order-icon">
                  <Tickets />
                </el-icon>
                <span class="order-no-text">{{ row.orderNo }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="username" label="用户" width="100" show-overflow-tooltip>
            <template #default="{ row }">
              <div class="user-cell">
                <div class="user-avatar" :style="{ background: getAvatarColor(row.username) }">
                  <span class="avatar-text">{{ getAvatarText(row.username) }}</span>
                </div>
                <span class="user-name">{{ row.username }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="filmTitle" label="影片" min-width="110" show-overflow-tooltip>
            <template #default="{ row }">
              <div class="film-cell">
                <span class="film-title-text">{{ row.filmTitle }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="cinemaName" label="影院" min-width="100" show-overflow-tooltip>
            <template #default="{ row }">
              <div class="cinema-cell">
                <el-icon>
                  <OfficeBuilding />
                </el-icon>
                <span>{{ row.cinemaName }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="hallName" label="影厅" width="100" align="center">
            <template #default="{ row }">
              <el-tag size="small" effect="plain">{{ row.hallName }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="seats" label="座位" width="150" show-overflow-tooltip>
            <template #default="{ row }">
              <div class="seats-cell">
                <el-icon>
                  <Location />
                </el-icon>
                <span>{{ row.seats }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="totalAmount" label="总金额" width="85" align="right">
            <template #default="{ row }">
              <span class="amount-cell">¥{{ row.totalAmount?.toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="paymentAmount" label="实付金额" width="85" align="right">
            <template #default="{ row }">
              <span class="payment-amount">¥{{ row.paymentAmount?.toFixed(2) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="paymentMethod" label="支付方式" width="85" align="center">
            <template #default="{ row }">
              <el-tag v-if="row.paymentMethod" size="small" :type="getPaymentMethodType(row.paymentMethod)">
                {{ row.paymentMethod }}
              </el-tag>
              <span v-else class="no-data">-</span>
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
          <el-table-column prop="createdTime" label="创建时间" min-width="95" show-overflow-tooltip>
            <template #default="{ row }">
              <div class="time-cell">
                <el-icon>
                  <Clock />
                </el-icon>
                <span>{{ formatDateTime(row.createdTime) }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="70" fixed="right" align="center">
            <template #default="{ row }">
              <el-tooltip content="查看详情" placement="top">
                <el-button type="primary" size="small" class="action-btn view" @click="handleView(row)">
                  <el-icon>
                    <View />
                  </el-icon>
                </el-button>
              </el-tooltip>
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

    <el-dialog v-model="detailDialogVisible" title="订单详情" width="800px" destroy-on-close class="order-detail-dialog">
      <template #header>
        <div class="dialog-header">
          <el-icon class="dialog-icon">
            <Tickets />
          </el-icon>
          <span>订单详情</span>
        </div>
      </template>

      <div v-if="currentOrder" class="detail-content">
        <div class="detail-header">
          <div class="order-status-section">
            <div class="status-badge" :class="getStatusClass(currentOrder.status)">
              <el-icon>
                <component :is="getStatusIcon(currentOrder.status)" />
              </el-icon>
              <span>{{ getStatusText(currentOrder.status) }}</span>
            </div>
            <div class="order-no">订单号: {{ currentOrder.orderNo }}</div>
          </div>
          <div class="order-amount-section">
            <div class="amount-label">实付金额</div>
            <div class="amount-value">¥{{ currentOrder.paymentAmount?.toFixed(2) || '0.00' }}</div>
          </div>
        </div>

        <div class="detail-sections">
          <div class="detail-section">
            <h4 class="section-title">
              <el-icon>
                <Film />
              </el-icon>
              影片信息
            </h4>
            <div class="section-content">
              <div class="film-info-card">
                <el-image v-if="currentOrder.posterUrl" :src="currentOrder.posterUrl" fit="cover" class="film-poster">
                  <template #error>
                    <div class="poster-placeholder">
                      <el-icon>
                        <Picture />
                      </el-icon>
                    </div>
                  </template>
                </el-image>
                <div v-else class="poster-placeholder">
                  <el-icon>
                    <Picture />
                  </el-icon>
                </div>
                <div class="film-details">
                  <h3 class="film-title">{{ currentOrder.filmTitle }}</h3>
                  <div class="film-meta">
                    <span v-if="currentOrder.filmType" class="meta-item">
                      <el-tag size="small" effect="plain">{{ currentOrder.filmType }}</el-tag>
                    </span>
                    <span v-if="currentOrder.filmDuration" class="meta-item">
                      <el-icon>
                        <Timer />
                      </el-icon>
                      {{ currentOrder.filmDuration }}分钟
                    </span>
                    <span v-if="currentOrder.filmRating" class="meta-item rating">
                      <el-icon class="star-icon">
                        <StarFilled />
                      </el-icon>
                      {{ currentOrder.filmRating?.toFixed(1) }}
                    </span>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="detail-section">
            <h4 class="section-title">
              <el-icon>
                <OfficeBuilding />
              </el-icon>
              场次信息
            </h4>
            <div class="section-content">
              <div class="info-grid">
                <div class="info-item">
                  <span class="info-label">影院</span>
                  <span class="info-value">{{ currentOrder.cinemaName }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">影厅</span>
                  <span class="info-value">{{ currentOrder.hallName }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">座位</span>
                  <span class="info-value highlight">{{ currentOrder.seats }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">开场时间</span>
                  <span class="info-value">{{ formatDateTime(currentOrder.startTime) }}</span>
                </div>
              </div>
            </div>
          </div>

          <div class="detail-section">
            <h4 class="section-title">
              <el-icon>
                <User />
              </el-icon>
              用户信息
            </h4>
            <div class="section-content">
              <div class="user-detail-card">
                <div class="user-detail-avatar" :style="{ background: getAvatarColor(currentOrder.username) }">
                  <span class="detail-avatar-text">{{ getAvatarText(currentOrder.username) }}</span>
                </div>
                <div class="user-detail-info">
                  <div class="user-detail-row">
                    <span class="detail-label">用户名</span>
                    <span class="detail-value">{{ currentOrder.username }}</span>
                  </div>
                  <div class="user-detail-row"
                    v-if="currentOrder.nickname && currentOrder.nickname !== currentOrder.username">
                    <span class="detail-label">昵称</span>
                    <span class="detail-value">{{ currentOrder.nickname }}</span>
                  </div>
                  <div class="user-detail-row" v-if="currentOrder.phone">
                    <span class="detail-label">手机号</span>
                    <span class="detail-value">{{ currentOrder.phone }}</span>
                  </div>
                  <div class="user-detail-row">
                    <span class="detail-label">用户ID</span>
                    <span class="detail-value">#{{ currentOrder.userId }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="detail-section">
            <h4 class="section-title">
              <el-icon>
                <Wallet />
              </el-icon>
              支付信息
            </h4>
            <div class="section-content">
              <div class="payment-info">
                <div class="payment-row">
                  <span class="payment-label">票价总额</span>
                  <span class="payment-value">¥{{ currentOrder.totalAmount?.toFixed(2) || '0.00' }}</span>
                </div>
                <div class="payment-row" v-if="currentOrder.discountAmount && currentOrder.discountAmount > 0">
                  <span class="payment-label discount">优惠金额</span>
                  <span class="payment-value discount">-¥{{ currentOrder.discountAmount?.toFixed(2) }}</span>
                </div>
                <div class="payment-row total">
                  <span class="payment-label">实付金额</span>
                  <span class="payment-value">¥{{ currentOrder.paymentAmount?.toFixed(2) || '0.00' }}</span>
                </div>
                <div class="payment-row" v-if="currentOrder.paymentMethod">
                  <span class="payment-label">支付方式</span>
                  <el-tag size="small" :type="getPaymentMethodType(currentOrder.paymentMethod)">
                    {{ currentOrder.paymentMethod }}
                  </el-tag>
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
                  <span class="info-label">创建时间</span>
                  <span class="info-value">{{ formatDateTime(currentOrder.createdTime) }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">支付时间</span>
                  <span class="info-value">{{ formatDateTime(currentOrder.paymentTime) || '-' }}</span>
                </div>
              </div>
            </div>
          </div>

          <div v-if="currentOrder.ticketQrCode" class="detail-section">
            <h4 class="section-title">
              <el-icon>
                <Ticket />
              </el-icon>
              电子票
            </h4>
            <div class="section-content qr-section">
              <div class="qr-code-wrapper">
                <el-image :src="currentOrder.ticketQrCode" class="qr-code" />
                <p class="qr-hint">扫码验票入场</p>
              </div>
            </div>
          </div>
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
import { ElMessage } from 'element-plus'
import {
  Tickets, Search, Refresh, User, OfficeBuilding, Location, Clock, View,
  Film, Timer, StarFilled, Wallet, Picture, Ticket,
  CircleCheck, CircleClose, Warning, Loading
} from '@element-plus/icons-vue'
import { orderApi } from '@/api/order'
import type { Order } from '@/api/order'

const ORDER_STATUS_TEXT: Record<number, string> = {
  0: '待支付',
  1: '已支付',
  2: '已取消',
  3: '已退款',
  4: '已完成'
}

const loading = ref(false)
const detailDialogVisible = ref(false)
const orderList = ref<Order[]>([])
const currentOrder = ref<Order | null>(null)
const total = ref(0)

const queryParams = reactive({
  page: 1,
  size: 10,
  orderNo: '',
  username: '',
  status: undefined as number | undefined
})

const statsData = computed(() => {
  const pending = orderList.value.filter((o: Order) => o.status === 0).length
  const paid = orderList.value.filter((o: Order) => o.status === 1).length
  const completed = orderList.value.filter((o: Order) => o.status === 4).length
  const refunded = orderList.value.filter((o: Order) => o.status === 3).length

  return [
    {
      label: '待支付',
      value: pending,
      icon: markRaw(Loading),
      color: '#e6a23c'
    },
    {
      label: '已支付',
      value: paid,
      icon: markRaw(CircleCheck),
      color: '#67c23a'
    },
    {
      label: '已完成',
      value: completed,
      icon: markRaw(CircleCheck),
      color: '#409eff'
    },
    {
      label: '已退款',
      value: refunded,
      icon: markRaw(CircleClose),
      color: '#f56c6c'
    }
  ]
})

const formatDateTime = (dateTime: string | undefined) => {
  if (!dateTime) return ''
  return dateTime.replace('T', ' ').substring(0, 19)
}

const getStatusText = (status: number) => {
  return ORDER_STATUS_TEXT[status] || '未知'
}

const getStatusClass = (status: number) => {
  const classes: Record<number, string> = {
    0: 'pending',
    1: 'paid',
    2: 'cancelled',
    3: 'refunded',
    4: 'completed'
  }
  return classes[status] || 'pending'
}

const getStatusIcon = (status: number) => {
  const icons: Record<number, any> = {
    0: Loading,
    1: CircleCheck,
    2: CircleClose,
    3: Warning,
    4: CircleCheck
  }
  return icons[status] || Loading
}

const getPaymentMethodType = (method: string) => {
  const types: Record<string, string> = {
    '支付宝': 'primary',
    '微信支付': 'success',
    '银行卡': 'warning'
  }
  return types[method] || 'info'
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

const getOrderList = async () => {
  loading.value = true
  try {
    const res = await orderApi.getList(queryParams)
    orderList.value = res.list || []
    total.value = res.total || 0
  } catch (error: any) {
    ElMessage.error(error.message || '获取订单列表失败')
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.page = 1
  getOrderList()
}

const handleReset = () => {
  queryParams.orderNo = ''
  queryParams.username = ''
  queryParams.status = undefined
  queryParams.page = 1
  getOrderList()
}

const handleView = (row: Order) => {
  currentOrder.value = row
  detailDialogVisible.value = true
}

const handleSizeChange = (size: number) => {
  queryParams.size = size
  getOrderList()
}

const handleCurrentChange = (page: number) => {
  queryParams.page = page
  getOrderList()
}

onMounted(() => {
  getOrderList()
})
</script>

<style scoped>
.order-management {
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

.order-table {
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

.order-no-cell {
  display: flex;
  align-items: center;
  gap: 6px;
}

.order-icon {
  color: #667eea;
  font-size: 14px;
}

.order-no-text {
  font-family: 'Monaco', 'Menlo', monospace;
  font-size: 13px;
  color: #303133;
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-avatar {
  width: 28px;
  height: 28px;
  border-radius: 8px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.avatar-text {
  color: #fff;
  font-size: 12px;
  font-weight: 600;
  text-transform: uppercase;
}

.user-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.user-nickname {
  font-size: 12px;
  color: #909399;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.film-cell {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
  width: 100%;
}

.film-title-text {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  display: block;
}

.cinema-cell {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #606266;
}

.cinema-cell .el-icon {
  color: #909399;
}

.seats-cell {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #606266;
}

.seats-cell .el-icon {
  color: #667eea;
}

.amount-cell {
  font-family: 'Monaco', 'Menlo', monospace;
  color: #606266;
}

.payment-amount {
  font-family: 'Monaco', 'Menlo', monospace;
  font-weight: 600;
  color: #f56c6c;
}

.no-data {
  color: #c0c4cc;
}

.status-cell {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 8px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.status-cell.pending {
  background: rgba(230, 162, 60, 0.1);
  color: #e6a23c;
}

.status-cell.paid {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.status-cell.cancelled {
  background: rgba(144, 147, 153, 0.1);
  color: #909399;
}

.status-cell.refunded {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.status-cell.completed {
  background: rgba(64, 158, 255, 0.1);
  color: #409eff;
}

.status-indicator {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.status-cell.pending .status-indicator {
  background: #e6a23c;
  animation: pulse 2s infinite;
}

.status-cell.paid .status-indicator {
  background: #67c23a;
  box-shadow: 0 0 8px rgba(103, 194, 58, 0.5);
  animation: pulse 2s infinite;
}

.status-cell.cancelled .status-indicator {
  background: #909399;
}

.status-cell.refunded .status-indicator {
  background: #f56c6c;
}

.status-cell.completed .status-indicator {
  background: #409eff;
}

@keyframes pulse {

  0%,
  100% {
    opacity: 1;
  }

  50% {
    opacity: 0.5;
  }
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

.status-dot.pending {
  background: #e6a23c;
}

.status-dot.paid {
  background: #67c23a;
}

.status-dot.cancelled {
  background: #909399;
}

.status-dot.refunded {
  background: #f56c6c;
}

.status-dot.completed {
  background: #409eff;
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

.action-btn {
  padding: 5px 8px;
  border-radius: 6px;
  font-size: 12px;
}

.action-btn.view {
  background: rgba(102, 126, 234, 0.1);
  border-color: transparent;
  color: #667eea;
}

.action-btn.view:hover {
  background: #667eea;
  color: #fff;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.order-detail-dialog :deep(.el-dialog__header) {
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

.order-detail-dialog :deep(.el-dialog__body) {
  padding: 0;
}

.detail-content {
  padding: 24px;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  background: linear-gradient(135deg, #f8f9fa 0%, #fff 100%);
  border-radius: 12px;
  margin-bottom: 24px;
  border: 1px solid #ebeef5;
}

.order-status-section {
  display: flex;
  flex-direction: column;
  gap: 8px;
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

.status-badge.pending {
  background: rgba(230, 162, 60, 0.1);
  color: #e6a23c;
}

.status-badge.paid {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.status-badge.cancelled {
  background: rgba(144, 147, 153, 0.1);
  color: #909399;
}

.status-badge.refunded {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.status-badge.completed {
  background: rgba(64, 158, 255, 0.1);
  color: #409eff;
}

.order-no {
  font-size: 13px;
  color: #909399;
  font-family: 'Monaco', 'Menlo', monospace;
}

.order-amount-section {
  text-align: right;
}

.amount-label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 4px;
}

.amount-value {
  font-size: 28px;
  font-weight: 700;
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

.film-info-card {
  display: flex;
  gap: 16px;
}

.film-poster {
  width: 80px;
  height: 110px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}

.poster-placeholder {
  width: 80px;
  height: 110px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  border-radius: 8px;
  color: #c0c4cc;
  font-size: 32px;
  flex-shrink: 0;
}

.film-details {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
  min-width: 0;
}

.film-title {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.film-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 13px;
  color: #606266;
}

.meta-item.rating {
  color: #f7ba2a;
  font-weight: 600;
}

.star-icon {
  color: #f7ba2a;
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

.info-value.highlight {
  color: #667eea;
}

.payment-info {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.payment-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 0;
  border-bottom: 1px dashed #ebeef5;
}

.payment-row:last-child {
  border-bottom: none;
}

.payment-row.total {
  padding-top: 12px;
  margin-top: 4px;
  border-top: 1px solid #ebeef5;
  border-bottom: none;
}

.payment-label {
  font-size: 14px;
  color: #606266;
}

.payment-label.discount {
  color: #67c23a;
}

.payment-value {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.payment-value.discount {
  color: #67c23a;
}

.payment-row.total .payment-label,
.payment-row.total .payment-value {
  font-weight: 600;
  font-size: 16px;
}

.payment-row.total .payment-value {
  color: #f56c6c;
}

.user-detail-card {
  display: flex;
  gap: 20px;
  padding: 16px;
  background: linear-gradient(135deg, #f8f9fa 0%, #fff 100%);
  border-radius: 12px;
  border: 1px solid #ebeef5;
}

.user-detail-avatar {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.detail-avatar-text {
  color: #fff;
  font-size: 22px;
  font-weight: 600;
  text-transform: uppercase;
}

.user-detail-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.user-detail-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.user-detail-row .detail-label {
  font-size: 13px;
  color: #909399;
  min-width: 60px;
}

.user-detail-row .detail-value {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.qr-section {
  display: flex;
  justify-content: center;
}

.qr-code-wrapper {
  text-align: center;
}

.qr-code {
  width: 150px;
  height: 150px;
  border-radius: 8px;
  border: 1px solid #ebeef5;
}

.qr-hint {
  margin: 12px 0 0;
  font-size: 12px;
  color: #909399;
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

  .film-info-card {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
}
</style>
