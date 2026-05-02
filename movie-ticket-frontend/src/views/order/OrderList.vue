<template>
  <div class="order-list">
    <el-card>
      <h2 class="page-title">我的订单</h2>
      <div class="filter-section">
        <el-radio-group v-model="statusFilter" @change="handleStatusChange">
          <el-radio-button :value="undefined">全部</el-radio-button>
          <el-radio-button :value="0">待支付</el-radio-button>
          <el-radio-button :value="1">已支付</el-radio-button>
          <el-radio-button :value="5">退款中</el-radio-button>
          <el-radio-button :value="3">已退款</el-radio-button>
        </el-radio-group>
      </div>

      <div class="order-list-content" v-loading="loading">
        <div v-if="orderList.length === 0" class="empty-tip">
          <el-empty description="暂无订单" />
        </div>
        <div v-for="order in orderList" :key="order.id" class="order-item" @click="handleOrderClick(order)">
          <div class="order-header">
            <div class="order-info">
              <h3 class="film-title">{{ order.filmTitle }}</h3>
              <p class="order-no">订单号：{{ order.orderNo }}</p>
            </div>
            <el-tag :type="getStatusType(order.status)" size="large">
              {{ getStatusText(order.status) }}
            </el-tag>
          </div>
          <div class="order-body">
            <div class="order-detail">
              <div class="detail-row">
                <span class="label">影院：</span>
                <span class="value">{{ order.cinemaName }}</span>
              </div>
              <div class="detail-row">
                <span class="label">影厅：</span>
                <span class="value">{{ order.hallName }}</span>
              </div>
              <div class="detail-row">
                <span class="label">场次：</span>
                <span class="value">{{ formatDateTime(order.startTime) }}</span>
              </div>
              <div class="detail-row">
                <span class="label">座位：</span>
                <span class="value">{{ order.seats }}</span>
              </div>
            </div>
            <div class="order-price">
              <span class="price">¥{{ order.paymentAmount.toFixed(2) }}</span>
              <span class="count">{{ order.seatCount }}张</span>
            </div>
          </div>
          <div class="order-footer">
            <span class="order-time">下单时间：{{ formatDateTime(order.createdTime) }}</span>
            <div class="order-actions">
              <el-button type="primary" size="small" @click.stop="handleViewDetail(order)">
                查看详情
              </el-button>
              <el-button v-if="order.status === 0" type="warning" size="small" @click.stop="handlePay(order)">
                去支付
              </el-button>
              <el-button v-if="order.status === 0" type="danger" size="small" @click.stop="handleCancel(order)">
                取消订单
              </el-button>
              <el-button v-if="order.status === 1 && order.refundable === 1" type="info" size="small"
                @click.stop="handleRefund(order)">
                申请退票
              </el-button>
              <el-button v-if="order.status === 5" type="warning" size="small" disabled>
                退款中
              </el-button>
            </div>
          </div>
        </div>
      </div>

      <div class="pagination-section" v-if="total > 0">
        <Pagination v-model:current="queryParams.page" v-model:pageSize="queryParams.size" :total="total"
          @change="handlePageChange" />
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Pagination } from '@/components'
import { orderApi } from '@/api/order'
import type { Order } from '@/api/order'

const router = useRouter()

const loading = ref(false)
const statusFilter = ref<number | undefined>(undefined)
const queryParams = ref({
  page: 1,
  size: 10,
  status: undefined as number | undefined
})

const orderList = ref<Order[]>([])
const total = ref(0)

const fetchOrders = async () => {
  loading.value = true
  try {
    const res = await orderApi.getList(queryParams.value)
    orderList.value = res.list || []
    total.value = res.total || 0
  } catch (error) {
    console.error('获取订单列表失败:', error)
    ElMessage.error('获取订单列表失败')
  } finally {
    loading.value = false
  }
}

const handleStatusChange = () => {
  queryParams.value.status = statusFilter.value
  queryParams.value.page = 1
  fetchOrders()
}

const handlePageChange = (page: number, pageSize: number) => {
  queryParams.value.page = page
  queryParams.value.size = pageSize
  fetchOrders()
}

const handleOrderClick = (order: Order) => {
  router.push(`/orders/${order.id}`)
}

const handleViewDetail = (order: Order) => {
  router.push(`/orders/${order.id}`)
}

const handlePay = (order: Order) => {
  router.push({
    path: '/orders/confirm',
    query: {
      scheduleId: order.scheduleId
    }
  })
}

const handleCancel = async (order: Order) => {
  try {
    await ElMessageBox.confirm('确认取消该订单？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await orderApi.cancel(order.id)
    ElMessage.success('订单已取消')
    fetchOrders()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消订单失败:', error)
      ElMessage.error('取消订单失败')
    }
  }
}

const handleRefund = (order: Order) => {
  router.push({
    path: '/refund/apply',
    query: { orderId: order.id }
  })
}

const getStatusText = (status: number) => {
  const statusMap: Record<number, string> = {
    0: '待支付',
    1: '已支付',
    2: '已取票',
    3: '已退款',
    4: '已完成',
    5: '退款中'
  }
  return statusMap[status] || '未知'
}

const getStatusType = (status: number) => {
  const typeMap: Record<number, any> = {
    0: 'warning',
    1: 'success',
    2: 'info',
    3: 'danger',
    4: 'success',
    5: 'warning'
  }
  return typeMap[status] || 'info'
}

const formatDateTime = (dateStr?: string) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped lang="scss">
@import '@/styles/variables.scss';

.order-list {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;

  .page-title {
    font-size: 24px;
    font-weight: bold;
    color: $text-primary;
    margin: 0 0 24px 0;
  }

  .filter-section {
    margin-bottom: 24px;
    padding-bottom: 24px;
    border-bottom: 1px solid $border-lighter;
  }

  .order-list-content {
    min-height: 400px;

    .empty-tip {
      padding: 60px 0;
    }

    .order-item {
      background: #fff;
      border: 1px solid $border-lighter;
      border-radius: 8px;
      padding: 20px;
      margin-bottom: 16px;
      cursor: pointer;
      transition: all 0.3s;

      &:hover {
        border-color: $primary-color;
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
      }

      .order-header {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        margin-bottom: 16px;

        .order-info {
          flex: 1;

          .film-title {
            font-size: 18px;
            font-weight: bold;
            color: $text-primary;
            margin: 0 0 8px 0;
          }

          .order-no {
            font-size: 14px;
            color: $text-secondary;
            margin: 0;
          }
        }
      }

      .order-body {
        display: flex;
        justify-content: space-between;
        margin-bottom: 16px;

        .order-detail {
          flex: 1;

          .detail-row {
            display: flex;
            margin-bottom: 8px;
            font-size: 14px;

            .label {
              color: $text-secondary;
              min-width: 60px;
            }

            .value {
              color: $text-primary;
              font-weight: 500;
            }
          }
        }

        .order-price {
          text-align: right;

          .price {
            display: block;
            font-size: 24px;
            font-weight: bold;
            color: $danger-color;
            margin-bottom: 4px;
          }

          .count {
            font-size: 14px;
            color: $text-secondary;
          }
        }
      }

      .order-footer {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding-top: 16px;
        border-top: 1px solid $border-lighter;

        .order-time {
          font-size: 13px;
          color: $text-secondary;
        }

        .order-actions {
          display: flex;
          gap: 8px;
        }
      }
    }
  }

  .pagination-section {
    display: flex;
    justify-content: center;
    margin-top: 32px;
  }
}

@media (max-width: 768px) {
  .order-list {
    padding: 16px;

    .page-title {
      font-size: 20px;
    }

    .order-list-content {
      .order-item {
        padding: 16px;

        .order-header {
          flex-direction: column;
          gap: 12px;
        }

        .order-body {
          flex-direction: column;
          gap: 12px;

          .order-price {
            text-align: left;

            .price {
              font-size: 20px;
            }
          }
        }

        .order-footer {
          flex-direction: column;
          gap: 12px;
          align-items: flex-start;

          .order-actions {
            width: 100%;
            justify-content: flex-start;
            flex-wrap: wrap;
          }
        }
      }
    }
  }
}
</style>
