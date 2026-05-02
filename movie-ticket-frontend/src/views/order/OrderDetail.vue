<template>
  <div class="order-detail" v-loading="loading">
    <el-card class="order-status-card" v-if="order">
      <div class="status-header">
        <el-icon class="status-icon" :class="getStatusIconClass(order.status)">
          <CircleCheckFilled v-if="order.status === 1" />
          <CircleCloseFilled v-else-if="order.status === 2" />
          <Clock v-else-if="order.status === 0" />
          <WarningFilled v-else />
        </el-icon>
        <div class="status-info">
          <h2 class="status-title">{{ getStatusText(order.status) }}</h2>
          <p class="status-desc">{{ getStatusDesc(order.status) }}</p>
        </div>
      </div>
    </el-card>

    <el-card class="order-info-card" v-if="order">
      <h3 class="card-title">
        <el-icon>
          <Tickets />
        </el-icon>
        订单信息
      </h3>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单号">{{ order.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="下单时间">{{
          formatDateTime(order.createdTime)
          }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">
          {{ order.paymentTime ? formatDateTime(order.paymentTime) : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="支付方式">
          {{ getPaymentMethodText(order.paymentMethod) }}
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card class="film-info-card" v-if="order && order.filmTitle">
      <h3 class="card-title">
        <el-icon>
          <VideoCamera />
        </el-icon>
        影片信息
      </h3>
      <div class="film-detail">
        <div class="film-poster">
          <img :src="order.posterUrl || '/placeholder.jpg'" :alt="order.filmTitle" />
        </div>
        <div class="film-content">
          <h4 class="film-title">{{ order.filmTitle }}</h4>
          <div class="film-meta">
            <el-tag type="info" v-if="order.filmType">{{ order.filmType }}</el-tag>
            <el-tag v-if="order.filmDuration">{{ order.filmDuration }}分钟</el-tag>
            <el-tag type="success" v-if="order.filmRating">{{ order.filmRating }}分</el-tag>
          </div>
          <p class="film-description">{{ order.filmDescription || '暂无简介' }}</p>
        </div>
      </div>
    </el-card>

    <el-card class="cinema-info-card" v-if="order && order.cinemaName">
      <h3 class="card-title">
        <el-icon>
          <OfficeBuilding />
        </el-icon>
        影院信息
      </h3>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="影院名称">{{ order.cinemaName }}</el-descriptions-item>
        <el-descriptions-item label="影厅名称">{{ order.hallName }}</el-descriptions-item>
        <el-descriptions-item label="影院地址">{{ order.cinemaAddress }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ order.cinemaPhone || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card class="schedule-info-card" v-if="order && order.startTime">
      <h3 class="card-title">
        <el-icon>
          <Calendar />
        </el-icon>
        场次信息
      </h3>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="放映日期">{{
          formatDate(order.startTime)
          }}</el-descriptions-item>
        <el-descriptions-item label="放映时间">
          {{ formatTime(order.startTime) }} - {{ formatTime(order.endTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="座位信息">{{ order.seats || '-' }}</el-descriptions-item>
        <el-descriptions-item label="座位数量">{{ order.seatCount || '-' }}张</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card class="price-info-card" v-if="order">
      <h3 class="card-title">
        <el-icon>
          <Money />
        </el-icon>
        价格信息
      </h3>
      <div class="price-details">
        <div class="price-item" v-if="order.unitPrice">
          <span class="label">票价：</span>
          <span class="value">¥{{ order.unitPrice.toFixed(2) }} × {{ order.seatCount }}张</span>
        </div>
        <div class="price-item">
          <span class="label">小计：</span>
          <span class="value">¥{{ (order.totalAmount || 0).toFixed(2) }}</span>
        </div>
        <div class="price-item discount" v-if="order.discountAmount && order.discountAmount > 0">
          <span class="label">优惠：</span>
          <span class="value">-¥{{ order.discountAmount.toFixed(2) }}</span>
        </div>
        <div class="price-item total">
          <span class="label">实付金额：</span>
          <span class="value price-highlight">¥{{ (order.paymentAmount || 0).toFixed(2) }}</span>
        </div>
      </div>
    </el-card>

    <div class="e-ticket-section" v-if="order && order.status === 1">
      <div class="section-title">
        <el-icon>
          <Ticket />
        </el-icon>
        <span>电子票</span>
      </div>

      <div class="ticket-wrapper">
        <div class="ticket-card">
          <div class="ticket-main">
            <div class="ticket-left">
              <div class="poster-wrapper">
                <img :src="order.posterUrl || '/placeholder.jpg'" :alt="order.filmTitle" />
              </div>
              <div class="movie-basic">
                <h3 class="movie-name">{{ order.filmTitle || '电影票' }}</h3>
                <div class="movie-tags">
                  <span class="tag" v-if="order.filmType">{{ order.filmType }}</span>
                  <span class="tag" v-if="order.filmDuration">{{ order.filmDuration }}分钟</span>
                </div>
              </div>
            </div>

            <div class="ticket-tear">
              <div class="tear-hole tear-hole-top"></div>
              <div class="tear-line"></div>
              <div class="tear-hole tear-hole-bottom"></div>
            </div>

            <div class="ticket-right">
              <div class="ticket-details">
                <div class="detail-row">
                  <div class="detail-item">
                    <span class="item-label">影院</span>
                    <span class="item-value">{{ order.cinemaName || '-' }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="item-label">影厅</span>
                    <span class="item-value hall">{{ order.hallName || '-' }}</span>
                  </div>
                </div>
                <div class="detail-row">
                  <div class="detail-item">
                    <span class="item-label">日期</span>
                    <span class="item-value">{{ formatDate(order.startTime) }}</span>
                  </div>
                  <div class="detail-item">
                    <span class="item-label">时间</span>
                    <span class="item-value time">{{ formatTime(order.startTime) }}</span>
                  </div>
                </div>
                <div class="detail-row seats-row">
                  <div class="detail-item full-width">
                    <span class="item-label">座位</span>
                    <span class="item-value seats">{{ order.seats || '-' }}</span>
                  </div>
                </div>
              </div>

              <div class="qr-area">
                <div class="qr-box" v-if="order.ticketQrCode">
                  <img :src="order.ticketQrCode" alt="电子票二维码" />
                </div>
                <div class="qr-info">
                  <p class="qr-text">扫码入场</p>
                  <p class="order-text">{{ order.orderNo }}</p>
                </div>
              </div>
            </div>
          </div>

          <div class="ticket-bottom">
            <div class="cinema-info">
              <el-icon>
                <Location />
              </el-icon>
              <span>{{ order.cinemaAddress || '暂无地址' }}</span>
            </div>
            <div class="cinema-info" v-if="order.cinemaPhone">
              <el-icon>
                <Phone />
              </el-icon>
              <span>{{ order.cinemaPhone }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="ticket-actions">
        <el-button type="primary" size="large" @click="handleDownloadTicket">
          <el-icon>
            <Download />
          </el-icon>
          保存电子票
        </el-button>
      </div>
    </div>

    <div class="order-actions" v-if="order">
      <el-button @click="handleBack">返回</el-button>
      <el-button v-if="order.status === 0" type="warning" @click="handlePay"> 去支付</el-button>
      <el-button v-if="order.status === 0" type="danger" @click="handleCancel">
        取消订单
      </el-button>
      <el-button v-if="order.status === 1 && order.refundable === 1" type="info" @click="handleRefund">
        申请退票
      </el-button>
      <el-button v-if="order.status === 5" type="warning" disabled> 退款申请处理中 </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox, ElLoading } from 'element-plus'
import {
  CircleCheckFilled,
  CircleCloseFilled,
  Clock,
  WarningFilled,
  Tickets,
  VideoCamera,
  OfficeBuilding,
  Calendar,
  Money,
  Ticket,
  Location,
  Phone,
  Download
} from '@element-plus/icons-vue'
import { useOrderStore } from '@/store/order'
import { orderApi } from '@/api/order'
import type { Order } from '@/api/order'

const router = useRouter()
const route = useRoute()
const orderStore = useOrderStore()

const loading = ref(false)

const order = ref<Order | null>(null)

const fetchOrderDetail = async () => {
  const orderId = Number(route.params.id)
  if (!orderId) {
    ElMessage.error('订单ID不存在')
    router.push('/orders')
    return
  }

  loading.value = true
  try {
    const orderDetail = await orderApi.getDetail(orderId)
    order.value = orderDetail
    orderStore.setCurrentOrder(order.value)
  } catch (error) {
    console.error('获取订单详情失败:', error)
    ElMessage.error('获取订单详情失败')
  } finally {
    loading.value = false
  }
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

const getStatusDesc = (status: number) => {
  const descMap: Record<number, string> = {
    0: '订单已创建，请在30分钟内完成支付',
    1: '订单已支付成功，请凭电子票入场观影',
    2: '订单已取票',
    3: '退款已处理',
    4: '订单已完成',
    5: '退款申请处理中，请耐心等待'
  }
  return descMap[status] || ''
}

const getStatusIconClass = (status: number) => {
  const classMap: Record<number, string> = {
    0: 'status-pending',
    1: 'status-success',
    2: 'status-fail',
    3: 'status-warning',
    4: 'status-success',
    5: 'status-warning'
  }
  return classMap[status] || 'status-default'
}

const getPaymentMethodText = (method?: string) => {
  const methodMap: Record<string, string> = {
    alipay: '支付宝',
    wechat: '微信支付',
    card: '银行卡'
  }
  return methodMap[method] || '-'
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

const formatDate = (dateStr?: string) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const formatTime = (timeStr?: string) => {
  if (!timeStr) return ''
  const date = new Date(timeStr)
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${hours}:${minutes}`
}

const handleBack = () => {
  router.push('/orders')
}

const handlePay = () => {
  if (!order.value) return
  router.push({
    path: '/orders/confirm',
    query: {
      scheduleId: order.value.scheduleId
    }
  })
}

const handleCancel = async () => {
  if (!order.value) return
  try {
    await ElMessageBox.confirm('确认取消该订单？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await orderApi.cancel(order.value.id)
    ElMessage.success('订单已取消')
    fetchOrderDetail()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('取消订单失败:', error)
      ElMessage.error('取消订单失败')
    }
  }
}

const handleRefund = () => {
  if (!order.value) return
  router.push({
    path: '/refund/apply',
    query: { orderId: order.value.id }
  })
}

const handleDownloadTicket = async () => {
  if (!order.value) {
    ElMessage.warning('订单信息不存在')
    return
  }

  const ticketElement = document.querySelector('.ticket-card') as HTMLElement
  if (!ticketElement) {
    ElMessage.error('电子票元素未找到')
    return
  }

  let loadingInstance = null

  try {
    loadingInstance = ElLoading.service({
      lock: true,
      text: '正在生成电子票...',
      background: 'rgba(0, 0, 0, 0.7)'
    })

    const html2canvas = (await import('html2canvas')).default
    const canvas = await html2canvas(ticketElement, {
      backgroundColor: '#ffffff',
      scale: 2,
      useCORS: true,
      logging: false,
      onclone: (clonedDoc) => {
        const clonedTicket = clonedDoc.querySelector('.ticket-card') as HTMLElement
        if (clonedTicket) {
          clonedTicket.style.transform = 'none'
          clonedTicket.style.boxShadow = 'none'
        }
      }
    })

    const link = document.createElement('a')
    link.download = `电影票-${order.value.orderNo}.png`
    link.href = canvas.toDataURL('image/png')
    link.click()

    ElMessage.success('电子票下载成功')
  } catch (error) {
    console.error('下载电子票失败:', error)
    ElMessage.error('下载电子票失败，请重试')
  } finally {
    if (loadingInstance) {
      loadingInstance.close()
    }
  }
}

onMounted(() => {
  fetchOrderDetail()
})
</script>

<style scoped lang="scss">
@import '@/styles/variables.scss';

.order-detail {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;

  .order-status-card {
    margin-bottom: 24px;

    .status-header {
      display: flex;
      align-items: center;
      gap: 24px;
      padding: 32px;

      .status-icon {
        font-size: 64px;

        &.status-success {
          color: $success-color;
        }

        &.status-fail {
          color: $danger-color;
        }

        &.status-pending {
          color: $warning-color;
        }

        &.status-warning {
          color: $info-color;
        }
      }

      .status-info {
        flex: 1;

        .status-title {
          font-size: 28px;
          font-weight: bold;
          margin: 0 0 12px 0;
        }

        &.status-success .status-title {
          color: $success-color;
        }

        &.status-fail .status-title {
          color: $danger-color;
        }

        &.status-pending .status-title {
          color: $warning-color;
        }

        .status-desc {
          font-size: 16px;
          color: $text-secondary;
          margin: 0;
        }
      }
    }
  }

  .order-info-card,
  .film-info-card,
  .cinema-info-card,
  .schedule-info-card,
  .price-info-card {
    margin-bottom: 24px;

    .card-title {
      font-size: 18px;
      font-weight: bold;
      color: $text-primary;
      margin: 0 0 20px 0;
      display: flex;
      align-items: center;
      gap: 8px;
    }
  }

  .film-info-card {
    .film-detail {
      display: flex;
      gap: 24px;

      .film-poster {
        width: 200px;
        flex-shrink: 0;

        img {
          width: 100%;
          border-radius: 8px;
          box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
        }
      }

      .film-content {
        flex: 1;

        .film-title {
          font-size: 20px;
          font-weight: bold;
          color: $text-primary;
          margin: 0 0 12px 0;
        }

        .film-meta {
          display: flex;
          gap: 8px;
          margin-bottom: 16px;
        }

        .film-description {
          font-size: 15px;
          color: $text-regular;
          line-height: 1.6;
          margin: 0;
        }
      }
    }
  }

  .price-info-card {
    .price-details {
      .price-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 16px 0;
        border-bottom: 1px solid $border-lighter;
        font-size: 16px;

        &:last-child {
          border-bottom: none;
        }

        .label {
          color: $text-secondary;
        }

        .value {
          color: $text-primary;
          font-weight: 500;
        }

        &.discount .value {
          color: $success-color;
        }

        &.total {
          padding-top: 16px;
          border-top: 2px solid $border-lighter;
          margin-top: 8px;
          font-size: 18px;

          .label {
            font-weight: bold;
          }

          .price-highlight {
            color: $danger-color;
            font-size: 24px;
            font-weight: bold;
          }
        }
      }
    }
  }

  .e-ticket-section {
    margin-bottom: 24px;

    .section-title {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 18px;
      font-weight: bold;
      color: $text-primary;
      margin-bottom: 20px;

      .el-icon {
        font-size: 20px;
        color: #667eea;
      }
    }

    .ticket-wrapper {
      perspective: 1000px;

      .ticket-card {
        background: #fff;
        border-radius: 16px;
        overflow: hidden;
        box-shadow: 0 10px 40px rgba(0, 0, 0, 0.15);
        transition: transform 0.3s ease;

        &:hover {
          transform: translateY(-4px);
        }

        .ticket-main {
          display: flex;
          min-height: 280px;

          .ticket-left {
            width: 280px;
            background: #fff;
            padding: 30px;
            display: flex;
            flex-direction: column;
            align-items: center;
            justify-content: center;
            color: #333;
            position: relative;
            border-right: 1px solid #eee;

            .poster-wrapper {
              width: 160px;
              height: 220px;
              border-radius: 10px;
              overflow: hidden;
              box-shadow: 0 8px 20px rgba(0, 0, 0, 0.3);
              margin-bottom: 20px;

              img {
                width: 100%;
                height: 100%;
                object-fit: cover;
              }
            }

            .movie-basic {
              text-align: center;

              .movie-name {
                font-size: 20px;
                font-weight: bold;
                margin: 0 0 10px 0;
                line-height: 1.4;
              }

              .movie-tags {
                display: flex;
                gap: 8px;
                justify-content: center;
                flex-wrap: wrap;

                .tag {
                  font-size: 12px;
                  padding: 4px 10px;
                  background: #f0f0f0;
                  color: #666;
                  border-radius: 12px;
                }
              }
            }
          }

          .ticket-tear {
            position: relative;
            width: 32px;
            background: #fff;
            display: flex;
            flex-direction: column;
            align-items: center;

            .tear-hole {
              position: absolute;
              width: 28px;
              height: 28px;
              border-radius: 50%;
              background: #f5f7fa;
              left: 50%;
              transform: translateX(-50%);

              &.tear-hole-top {
                top: -14px;
              }

              &.tear-hole-bottom {
                bottom: -14px;
              }
            }

            .tear-line {
              width: 1px;
              flex: 1;
              background: repeating-linear-gradient(to bottom,
                  #ddd 0,
                  #ddd 6px,
                  transparent 6px,
                  transparent 12px);
              margin: 24px 0;
            }
          }

          .ticket-right {
            flex: 1;
            padding: 30px;
            display: flex;
            flex-direction: column;
            justify-content: space-between;

            .ticket-details {
              .detail-row {
                display: flex;
                gap: 30px;
                margin-bottom: 16px;

                &.seats-row {
                  margin-bottom: 0;
                }

                .detail-item {
                  flex: 1;

                  &.full-width {
                    flex: none;
                    width: 100%;
                  }

                  .item-label {
                    display: block;
                    font-size: 13px;
                    color: #999;
                    margin-bottom: 6px;
                  }

                  .item-value {
                    font-size: 16px;
                    font-weight: 600;
                    color: #333;

                    &.hall {
                      color: #667eea;
                    }

                    &.time {
                      color: #f56c6c;
                      font-size: 18px;
                    }

                    &.seats {
                      color: #667eea;
                      font-size: 18px;
                    }
                  }
                }
              }
            }

            .qr-area {
              display: flex;
              align-items: center;
              gap: 20px;
              padding-top: 20px;
              border-top: 2px dashed #e8e8e8;

              .qr-box {
                width: 100px;
                height: 100px;
                padding: 8px;
                background: #fff;
                border: 2px solid #eee;
                border-radius: 10px;

                img {
                  width: 100%;
                  height: 100%;
                  object-fit: contain;
                }
              }

              .qr-info {
                .qr-text {
                  font-size: 16px;
                  font-weight: bold;
                  color: #667eea;
                  margin: 0 0 8px 0;
                }

                .order-text {
                  font-size: 13px;
                  color: #999;
                  margin: 0;
                  font-family: 'Courier New', monospace;
                }
              }
            }
          }
        }

        .ticket-bottom {
          display: flex;
          justify-content: center;
          gap: 40px;
          padding: 20px;
          background: #f9f9f9;
          border-top: 1px solid #eee;

          .cinema-info {
            display: flex;
            align-items: center;
            gap: 8px;
            font-size: 14px;
            color: #666;

            .el-icon {
              color: #667eea;
              font-size: 16px;
            }
          }
        }
      }
    }

    .ticket-actions {
      display: flex;
      justify-content: center;
      margin-top: 24px;

      .el-button {
        min-width: 180px;
        height: 48px;
        font-size: 16px;
        border-radius: 24px;

        .el-icon {
          margin-right: 8px;
        }
      }
    }
  }

  .order-actions {
    display: flex;
    justify-content: center;
    gap: 16px;
    padding: 32px 0;
  }
}

@media (max-width: 768px) {
  .order-detail {
    padding: 16px;

    .order-status-card {
      .status-header {
        flex-direction: column;
        padding: 24px;

        .status-icon {
          font-size: 48px;
        }

        .status-info {
          text-align: center;

          .status-title {
            font-size: 24px;
          }
        }
      }
    }

    .film-info-card {
      .film-detail {
        flex-direction: column;

        .film-poster {
          width: 100%;
          max-width: 200px;
        }
      }
    }

    .e-ticket-section {
      .ticket-wrapper {
        .ticket-card {
          .ticket-main {
            flex-direction: column;

            .ticket-left {
              width: 100%;
              padding: 24px;

              .poster-wrapper {
                width: 120px;
                height: 165px;
              }
            }

            .ticket-tear {
              width: 100%;
              height: 32px;
              flex-direction: row;

              .tear-hole {
                &.tear-hole-top {
                  left: -14px;
                  top: 50%;
                  transform: translateY(-50%);
                }

                &.tear-hole-bottom {
                  right: -14px;
                  left: auto;
                  top: 50%;
                  transform: translateY(-50%);
                }
              }

              .tear-line {
                width: 100%;
                height: 1px;
                background: repeating-linear-gradient(to right,
                    #ddd 0,
                    #ddd 6px,
                    transparent 6px,
                    transparent 12px);
                margin: 0 24px;
              }
            }

            .ticket-right {
              padding: 24px;

              .ticket-details {
                .detail-row {
                  flex-direction: column;
                  gap: 16px;
                }
              }

              .qr-area {
                flex-direction: column;
                text-align: center;
              }
            }
          }

          .ticket-bottom {
            flex-direction: column;
            gap: 12px;
            align-items: center;
          }
        }
      }
    }

    .order-actions {
      flex-direction: column;

      .el-button {
        width: 100%;
      }
    }
  }
}
</style>
