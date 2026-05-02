<template>
  <div class="refund-management">
    <div class="page-header">
      <div class="header-content">
        <div class="header-title">
          <el-icon class="title-icon">
            <RefreshLeft />
          </el-icon>
          <h2>退票管理</h2>
        </div>
        <p class="header-desc">处理用户退票申请，审核退票原因并进行批准或拒绝操作</p>
      </div>
      <div class="header-stats">
        <div class="stat-item">
          <span class="stat-value">{{ total }}</span>
          <span class="stat-label">申请总数</span>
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
          <el-form-item label="订单号">
            <el-input v-model="queryParams.orderNo" placeholder="请输入订单号" clearable @keyup.enter="handleQuery">
              <template #prefix>
                <el-icon>
                  <Tickets />
                </el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
              <el-option label="全部" :value="undefined" />
              <el-option v-for="(text, value) in REFUND_STATUS_TEXT" :key="value" :label="text" :value="Number(value)">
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
        <el-table :data="refundList" border v-loading="loading" class="refund-table"
          :header-cell-style="{ background: '#fafafa', color: '#606266', fontWeight: '600', textAlign: 'center' }">
          <el-table-column prop="id" label="ID" width="70" align="center">
            <template #default="{ row }">
              <span class="id-badge">#{{ row.id }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="orderNo" label="订单号" width="220" show-overflow-tooltip>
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
          <el-table-column prop="reason" label="退票原因" min-width="120" show-overflow-tooltip>
            <template #default="{ row }">
              <div class="reason-cell">
                <el-icon>
                  <Document />
                </el-icon>
                <span>{{ row.reason }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="refundAmount" label="退款金额" width="100" align="right">
            <template #default="{ row }">
              <span class="refund-amount">¥{{ row.refundAmount?.toFixed(2) || '0.00' }}</span>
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
          <el-table-column prop="processorName" label="处理人" width="100" align="center" show-overflow-tooltip>
            <template #default="{ row }">
              <span v-if="row.processorName" class="processor-name">{{ row.processorName }}</span>
              <span v-else class="no-data">-</span>
            </template>
          </el-table-column>
          <el-table-column prop="processedTime" label="处理时间" width="170" show-overflow-tooltip>
            <template #default="{ row }">
              <div v-if="row.processedTime" class="time-cell">
                <el-icon>
                  <Clock />
                </el-icon>
                <span>{{ formatDateTime(row.processedTime) }}</span>
              </div>
              <span v-else class="no-data">-</span>
            </template>
          </el-table-column>
          <el-table-column prop="createdTime" label="申请时间" width="170" show-overflow-tooltip>
            <template #default="{ row }">
              <div class="time-cell">
                <el-icon>
                  <Clock />
                </el-icon>
                <span>{{ formatDateTime(row.createdTime) }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="140" fixed="right" align="center">
            <template #default="{ row }">
              <el-button-group class="action-group">
                <el-tooltip content="批准退票" placement="top" v-if="row.status === 0">
                  <el-button type="success" size="small" class="action-btn icon-only approve"
                    @click="handleProcess(row, 1)">
                    <el-icon>
                      <CircleCheck />
                    </el-icon>
                  </el-button>
                </el-tooltip>
                <el-tooltip content="拒绝退票" placement="top" v-if="row.status === 0">
                  <el-button type="danger" size="small" class="action-btn icon-only reject" @click="handleReject(row)">
                    <el-icon>
                      <CircleClose />
                    </el-icon>
                  </el-button>
                </el-tooltip>
                <el-tooltip content="查看详情" placement="top">
                  <el-button type="primary" size="small" class="action-btn icon-only view" @click="handleView(row)">
                    <el-icon>
                      <View />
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

    <el-dialog v-model="detailDialogVisible" title="退票申请详情" width="700px" destroy-on-close class="refund-detail-dialog">
      <template #header>
        <div class="dialog-header">
          <el-icon class="dialog-icon">
            <RefreshLeft />
          </el-icon>
          <span>退票申请详情</span>
        </div>
      </template>

      <div v-if="currentRefund" class="detail-content">
        <div class="detail-header">
          <div class="refund-status-section">
            <div class="status-badge" :class="getStatusClass(currentRefund.status)">
              <el-icon>
                <component :is="getStatusIcon(currentRefund.status)" />
              </el-icon>
              <span>{{ getStatusText(currentRefund.status) }}</span>
            </div>
            <div class="order-no">订单号: {{ currentRefund.orderNo }}</div>
          </div>
          <div class="refund-amount-section">
            <div class="amount-label">退款金额</div>
            <div class="amount-value">¥{{ currentRefund.refundAmount?.toFixed(2) || '0.00' }}</div>
          </div>
        </div>

        <div class="detail-sections">
          <div class="detail-section">
            <h4 class="section-title">
              <el-icon>
                <Document />
              </el-icon>
              退票原因
            </h4>
            <div class="section-content">
              <div class="reason-box">
                <p class="reason-text">{{ currentRefund.reason || '未填写退票原因' }}</p>
              </div>
            </div>
          </div>

          <div class="detail-section">
            <h4 class="section-title">
              <el-icon>
                <User />
              </el-icon>
              申请信息
            </h4>
            <div class="section-content">
              <div class="info-grid">
                <div class="info-item">
                  <span class="info-label">申请ID</span>
                  <span class="info-value">#{{ currentRefund.id }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">订单号</span>
                  <span class="info-value">{{ currentRefund.orderNo }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">申请人</span>
                  <span class="info-value">{{ currentRefund.username }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">申请时间</span>
                  <span class="info-value">{{ formatDateTime(currentRefund.createdTime) }}</span>
                </div>
              </div>
            </div>
          </div>

          <div class="detail-section">
            <h4 class="section-title">
              <el-icon>
                <Wallet />
              </el-icon>
              退款信息
            </h4>
            <div class="section-content">
              <div class="info-grid">
                <div class="info-item">
                  <span class="info-label">退款金额</span>
                  <span class="info-value highlight">¥{{ currentRefund.refundAmount?.toFixed(2) || '0.00' }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">当前状态</span>
                  <el-tag :type="getStatusTagType(currentRefund.status)" effect="dark" size="small">
                    {{ getStatusText(currentRefund.status) }}
                  </el-tag>
                </div>
              </div>
            </div>
          </div>

          <div v-if="currentRefund.status !== 0" class="detail-section">
            <h4 class="section-title">
              <el-icon>
                <Setting />
              </el-icon>
              处理信息
            </h4>
            <div class="section-content">
              <div class="info-grid">
                <div class="info-item">
                  <span class="info-label">处理人</span>
                  <span class="info-value">{{ currentRefund.processorName || '-' }}</span>
                </div>
                <div class="info-item">
                  <span class="info-label">处理时间</span>
                  <span class="info-value">{{ formatDateTime(currentRefund.processedTime) || '-' }}</span>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div v-if="currentRefund.status === 0" class="detail-actions">
          <el-button type="success" @click="handleProcess(currentRefund, 1)">
            <el-icon>
              <CircleCheck />
            </el-icon>
            批准退票
          </el-button>
          <el-button type="danger" @click="handleReject(currentRefund)">
            <el-icon>
              <CircleClose />
            </el-icon>
            拒绝退票
          </el-button>
        </div>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="detailDialogVisible = false">关闭</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="rejectDialogVisible" title="拒绝退票" width="500px" destroy-on-close class="reject-dialog">
      <template #header>
        <div class="dialog-header">
          <el-icon class="dialog-icon warning">
            <Warning />
          </el-icon>
          <span>拒绝退票申请</span>
        </div>
      </template>

      <div class="reject-content">
        <div class="reject-warning">
          <el-icon>
            <WarningFilled />
          </el-icon>
          <span>拒绝后用户将无法再次申请退票，请确认操作。</span>
        </div>
        <el-form :model="rejectForm" label-position="top">
          <el-form-item label="拒绝原因（选填）">
            <el-input v-model="rejectForm.reason" type="textarea" :rows="3" placeholder="请输入拒绝原因，将通知用户" maxlength="200"
              show-word-limit />
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="rejectDialogVisible = false">取消</el-button>
          <el-button type="danger" @click="confirmReject" :loading="rejectLoading">
            确认拒绝
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, markRaw } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  RefreshLeft, Search, Refresh, User, Tickets, Document, Clock, View,
  CircleCheck, CircleClose, Wallet, Setting, Warning, WarningFilled
} from '@element-plus/icons-vue'
import { refundApi } from '@/api/refund'
import type { Refund } from '@/api/refund'

const REFUND_STATUS_TEXT: Record<number, string> = {
  0: '待处理',
  1: '已批准',
  2: '已拒绝'
}

const loading = ref(false)
const rejectLoading = ref(false)
const detailDialogVisible = ref(false)
const rejectDialogVisible = ref(false)
const refundList = ref<Refund[]>([])
const currentRefund = ref<Refund | null>(null)
const total = ref(0)

const rejectForm = reactive({
  reason: ''
})

const queryParams = reactive({
  page: 1,
  size: 10,
  username: '',
  orderNo: '',
  status: undefined as number | undefined
})

const statsData = computed(() => {
  const pending = refundList.value.filter((r: Refund) => r.status === 0).length
  const approved = refundList.value.filter((r: Refund) => r.status === 1).length
  const rejected = refundList.value.filter((r: Refund) => r.status === 2).length
  const totalAmount = refundList.value
    .filter((r: Refund) => r.status === 1)
    .reduce((sum: number, r: Refund) => sum + (r.refundAmount || 0), 0)

  return [
    {
      label: '待处理',
      value: pending,
      icon: markRaw(Clock),
      color: '#e6a23c'
    },
    {
      label: '已批准',
      value: approved,
      icon: markRaw(CircleCheck),
      color: '#67c23a'
    },
    {
      label: '已拒绝',
      value: rejected,
      icon: markRaw(CircleClose),
      color: '#f56c6c'
    },
    {
      label: '退款总额',
      value: `¥${totalAmount.toFixed(2)}`,
      icon: markRaw(Wallet),
      color: '#409eff'
    }
  ]
})

const formatDateTime = (dateTime: string | undefined) => {
  if (!dateTime) return ''
  return dateTime.replace('T', ' ').substring(0, 19)
}

const getStatusText = (status: number) => {
  return REFUND_STATUS_TEXT[status] || '未知'
}

const getStatusClass = (status: number) => {
  const classes: Record<number, string> = {
    0: 'pending',
    1: 'approved',
    2: 'rejected'
  }
  return classes[status] || 'pending'
}

const getStatusIcon = (status: number) => {
  const icons: Record<number, any> = {
    0: Clock,
    1: CircleCheck,
    2: CircleClose
  }
  return icons[status] || Clock
}

const getStatusTagType = (status: number) => {
  const types: Record<number, string> = {
    0: 'warning',
    1: 'success',
    2: 'danger'
  }
  return types[status] || 'info'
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

const getRefundList = async () => {
  loading.value = true
  try {
    const res = await refundApi.getList(queryParams)
    refundList.value = res.list || []
    total.value = res.total || 0
  } catch (error: any) {
    ElMessage.error(error.message || '获取退票列表失败')
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.page = 1
  getRefundList()
}

const handleReset = () => {
  queryParams.username = ''
  queryParams.orderNo = ''
  queryParams.status = undefined
  queryParams.page = 1
  getRefundList()
}

const handleProcess = async (row: Refund, status: number) => {
  const statusText = status === 1 ? '批准' : '拒绝'

  try {
    await ElMessageBox.confirm(
      `确定要${statusText}该退票申请吗？退款金额：¥${row.refundAmount?.toFixed(2) || '0.00'}`,
      '确认操作',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await refundApi.process(row.id!, status)
    ElMessage.success(`${statusText}成功`)
    detailDialogVisible.value = false
    getRefundList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

const handleReject = (row: Refund) => {
  currentRefund.value = row
  rejectForm.reason = ''
  rejectDialogVisible.value = true
}

const confirmReject = async () => {
  if (!currentRefund.value) return

  rejectLoading.value = true
  try {
    await refundApi.process(currentRefund.value.id!, 2)
    ElMessage.success('已拒绝退票申请')
    rejectDialogVisible.value = false
    detailDialogVisible.value = false
    getRefundList()
  } catch (error: any) {
    ElMessage.error(error.message || '操作失败')
  } finally {
    rejectLoading.value = false
  }
}

const handleView = (row: Refund) => {
  currentRefund.value = row
  detailDialogVisible.value = true
}

const handleSizeChange = (size: number) => {
  queryParams.size = size
  getRefundList()
}

const handleCurrentChange = (page: number) => {
  queryParams.page = page
  getRefundList()
}

onMounted(() => {
  getRefundList()
})
</script>

<style scoped>
.refund-management {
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
  background: linear-gradient(135deg, #f56c6c 0%, #e6a23c 100%);
  border-radius: 16px;
  color: #fff;
  box-shadow: 0 10px 40px rgba(245, 108, 108, 0.25);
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
  color: #f56c6c;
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

.refund-table {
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
  color: #f56c6c;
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

.user-name {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.reason-cell {
  display: flex;
  align-items: flex-start;
  gap: 6px;
  color: #606266;
}

.reason-cell .el-icon {
  color: #909399;
  margin-top: 2px;
  flex-shrink: 0;
}

.refund-amount {
  font-family: 'Monaco', 'Menlo', monospace;
  font-weight: 600;
  color: #f56c6c;
}

.processor-name {
  color: #606266;
  font-weight: 500;
}

.no-data {
  color: #c0c4cc;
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

.status-cell.pending {
  background: rgba(230, 162, 60, 0.1);
  color: #e6a23c;
}

.status-cell.approved {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.status-cell.rejected {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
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

.status-cell.approved .status-indicator {
  background: #67c23a;
  box-shadow: 0 0 8px rgba(103, 194, 58, 0.5);
}

.status-cell.rejected .status-indicator {
  background: #f56c6c;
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

.status-dot.approved {
  background: #67c23a;
}

.status-dot.rejected {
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

.action-btn.icon-only.approve {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.action-btn.icon-only.approve:hover {
  background: #67c23a;
  color: #fff;
}

.action-btn.icon-only.reject {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.action-btn.icon-only.reject:hover {
  background: #f56c6c;
  color: #fff;
}

.action-btn.icon-only.view {
  background: rgba(102, 126, 234, 0.1);
  color: #667eea;
}

.action-btn.icon-only.view:hover {
  background: #667eea;
  color: #fff;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.refund-detail-dialog :deep(.el-dialog__header) {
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
  color: #f56c6c;
}

.dialog-icon.warning {
  color: #e6a23c;
}

.refund-detail-dialog :deep(.el-dialog__body) {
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

.refund-status-section {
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

.status-badge.approved {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.status-badge.rejected {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.order-no {
  font-size: 13px;
  color: #909399;
  font-family: 'Monaco', 'Menlo', monospace;
}

.refund-amount-section {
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
  color: #f56c6c;
}

.section-content {
  padding: 16px;
}

.reason-box {
  padding: 16px;
  background: #fafafa;
  border-radius: 8px;
  border-left: 4px solid #f56c6c;
}

.reason-text {
  margin: 0;
  font-size: 14px;
  color: #606266;
  line-height: 1.8;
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
  color: #f56c6c;
  font-weight: 600;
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

.reject-dialog :deep(.el-dialog__header) {
  padding: 20px 24px;
  border-bottom: 1px solid #f0f0f0;
  margin: 0;
}

.reject-dialog :deep(.el-dialog__body) {
  padding: 24px;
}

.reject-content {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.reject-warning {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: rgba(230, 162, 60, 0.1);
  border-radius: 8px;
  color: #e6a23c;
  font-size: 14px;
}

.reject-warning .el-icon {
  font-size: 18px;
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
}
</style>
