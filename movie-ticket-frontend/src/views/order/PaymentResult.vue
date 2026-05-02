<template>
  <div class="payment-result">
    <div class="result-header" :class="resultClass">
      <div class="header-bg"></div>
      <div class="header-content">
        <div class="result-icon">
          <el-icon v-if="success" class="success-icon"><CircleCheckFilled /></el-icon>
          <el-icon v-else class="fail-icon"><CircleCloseFilled /></el-icon>
        </div>
        <h2 class="result-title">{{ resultTitle }}</h2>
        <p class="result-message">{{ resultMessage }}</p>
      </div>
    </div>

    <div class="result-body" v-if="order">
      <div class="order-summary">
        <div class="summary-item">
          <span class="label">订单号</span>
          <span class="value order-no">{{ order.orderNo }}</span>
        </div>
        <div class="summary-item">
          <span class="label">支付金额</span>
          <span class="value price">¥{{ order.paymentAmount.toFixed(2) }}</span>
        </div>
        <div class="summary-item" v-if="order.paymentTime">
          <span class="label">支付时间</span>
          <span class="value">{{ formatDateTime(order.paymentTime) }}</span>
        </div>
      </div>

      <div class="ticket-container" v-if="success && order.ticketQrCode">
        <div class="ticket">
          <div class="ticket-left">
            <div class="movie-poster">
              <img :src="order.posterUrl || '/placeholder.jpg'" :alt="order.filmTitle" />
            </div>
            <div class="movie-info">
              <h3 class="movie-title">{{ order.filmTitle || '电影票' }}</h3>
              <div class="info-row">
                <el-icon><VideoCamera /></el-icon>
                <span>{{ order.filmType || '未知类型' }}</span>
              </div>
              <div class="info-row" v-if="order.filmDuration">
                <el-icon><Clock /></el-icon>
                <span>{{ order.filmDuration }}分钟</span>
              </div>
            </div>
          </div>

          <div class="ticket-divider">
            <div class="divider-circle top"></div>
            <div class="divider-line"></div>
            <div class="divider-circle bottom"></div>
          </div>

          <div class="ticket-right">
            <div class="show-info">
              <div class="info-block">
                <span class="block-label">影院</span>
                <span class="block-value">{{ order.cinemaName || '-' }}</span>
              </div>
              <div class="info-block">
                <span class="block-label">影厅</span>
                <span class="block-value">{{ order.hallName || '-' }}</span>
              </div>
              <div class="info-block">
                <span class="block-label">场次</span>
                <span class="block-value">{{ formatShowTime(order.startTime) }}</span>
              </div>
              <div class="info-block">
                <span class="block-label">座位</span>
                <span class="block-value seat-value">{{ order.seats || '-' }}</span>
              </div>
            </div>

            <div class="qr-section">
              <div class="qr-code">
                <img :src="order.ticketQrCode" alt="电子票二维码" />
              </div>
              <p class="qr-tip">扫码入场</p>
            </div>
          </div>
        </div>

        <div class="ticket-footer">
          <div class="footer-item">
            <el-icon><Location /></el-icon>
            <span>{{ order.cinemaAddress || '暂无地址' }}</span>
          </div>
          <div class="footer-item" v-if="order.cinemaPhone">
            <el-icon><Phone /></el-icon>
            <span>{{ order.cinemaPhone }}</span>
          </div>
        </div>
      </div>

      <div class="ticket-actions">
        <el-button type="primary" size="large" @click="handleDownloadTicket">
          <el-icon><Download /></el-icon>
          保存电子票
        </el-button>
      </div>

      <div class="result-actions">
        <el-button type="primary" size="large" @click="handleViewOrder">
          <el-icon><View /></el-icon>
          查看订单详情
        </el-button>
        <el-button size="large" @click="handleContinueShopping" v-if="success">
          <el-icon><ShoppingCart /></el-icon>
          继续购票
        </el-button>
        <el-button size="large" @click="handleRetry" v-if="!success">
          <el-icon><RefreshRight /></el-icon>
          重新支付
        </el-button>
      </div>
    </div>

    <el-card class="tips-card" v-if="success">
      <template #header>
        <div class="tips-header">
          <el-icon><InfoFilled /></el-icon>
          <span>观影须知</span>
        </div>
      </template>
      <div class="tips-grid">
        <div class="tip-item">
          <el-icon class="tip-icon"><Clock /></el-icon>
          <div class="tip-content">
            <h4>提前到场</h4>
            <p>建议提前30分钟到达影院</p>
          </div>
        </div>
        <div class="tip-item">
          <el-icon class="tip-icon"><Ticket /></el-icon>
          <div class="tip-content">
            <h4>凭证入场</h4>
            <p>请出示电子票二维码验票入场</p>
          </div>
        </div>
        <div class="tip-item">
          <el-icon class="tip-icon"><RefreshLeft /></el-icon>
          <div class="tip-content">
            <h4>退票规则</h4>
            <p>开场前2小时可申请退票</p>
          </div>
        </div>
        <div class="tip-item">
          <el-icon class="tip-icon"><Service /></el-icon>
          <div class="tip-content">
            <h4>客服支持</h4>
            <p>如有疑问请联系400-888-8888</p>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElLoading } from 'element-plus'
import {
  CircleCheckFilled,
  CircleCloseFilled,
  InfoFilled,
  VideoCamera,
  Clock,
  Location,
  Phone,
  View,
  ShoppingCart,
  RefreshRight,
  Ticket,
  RefreshLeft,
  Service,
  Download
} from '@element-plus/icons-vue'
import { useOrderStore } from '@/store/order'

const router = useRouter()
const route = useRoute()
const orderStore = useOrderStore()

const success = ref(false)
const order = computed(() => orderStore.currentOrder)

const resultClass = computed(() => ({
  'result-success': success.value,
  'result-fail': !success.value
}))

const resultTitle = computed(() => {
  return success.value ? '支付成功' : '支付失败'
})

const resultMessage = computed(() => {
  if (success.value) {
    return '您的电影票已购买成功，请凭电子票入场观影'
  }
  return '支付遇到问题，请重新尝试或联系客服'
})

const formatDateTime = (dateStr: string) => {
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const seconds = String(date.getSeconds()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`
}

const formatShowTime = (dateStr?: string) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${month}-${day} ${hours}:${minutes}`
}

const handleViewOrder = () => {
  if (order.value) {
    router.push(`/orders/${order.value.id}`)
  } else {
    router.push('/orders')
  }
}

const handleContinueShopping = () => {
  router.push('/')
}

const handleRetry = () => {
  if (order.value) {
    router.push({
      path: '/orders/confirm',
      query: {
        scheduleId: order.value.scheduleId
      }
    })
  } else {
    router.push('/schedules')
  }
}

const handleDownloadTicket = async () => {
  if (!order.value) {
    ElMessage.warning('订单信息不存在')
    return
  }

  const ticketElement = document.querySelector('.ticket') as HTMLElement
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
        const clonedTicket = clonedDoc.querySelector('.ticket') as HTMLElement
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

onMounted(async () => {
  const successParam = route.query.success
  const orderId = route.query.orderId

  console.log('PaymentResult mounted:', { successParam, orderId })

  if (successParam === 'true' && orderId) {
    success.value = true
    try {
      await orderStore.getOrderDetail(Number(orderId))
    } catch (error) {
      console.error('获取订单详情失败:', error)
    }
  } else {
    success.value = false
  }
})
</script>

<style scoped lang="scss">
@import '@/styles/variables.scss';

.payment-result {
  max-width: 900px;
  margin: 0 auto;
  padding: 20px;

  .result-header {
    position: relative;
    padding: 24px 40px 30px;
    text-align: center;
    border-radius: 16px 16px 0 0;
    overflow: hidden;

    .header-bg {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      bottom: 0;
      opacity: 0.1;
      background-size: cover;
      background-position: center;
    }

    &.result-success {
      background: linear-gradient(135deg, #f0fdf4 0%, #dcfce7 100%);

      .header-content {
        color: #16a34a;
      }

      .success-icon {
        color: #22c55e;
      }
    }

    &.result-fail {
      background: linear-gradient(135deg, #fef2f2 0%, #fee2e2 100%);

      .header-content {
        color: #dc2626;
      }

      .fail-icon {
        color: #ef4444;
      }
    }

    .header-content {
      position: relative;
      z-index: 1;

      .result-icon {
        margin-bottom: 12px;

        .success-icon,
        .fail-icon {
          font-size: 48px;
          filter: drop-shadow(0 2px 4px rgba(0, 0, 0, 0.1));
        }
      }

      .result-title {
        font-size: 24px;
        font-weight: bold;
        margin: 0 0 8px 0;
      }

      .result-message {
        font-size: 14px;
        margin: 0;
        line-height: 1.5;
      }
    }
  }

  .result-body {
    background: #fff;
    border-radius: 0 0 16px 16px;
    padding: 0 0 40px;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);

    .order-summary {
      display: flex;
      justify-content: center;
      gap: 60px;
      padding: 20px 40px;
      border-bottom: 1px dashed #e0e0e0;
      margin: 0 40px;

      .summary-item {
        text-align: center;

        .label {
          display: block;
          font-size: 13px;
          color: #999;
          margin-bottom: 8px;
        }

        .value {
          font-size: 16px;
          font-weight: 600;
          color: #333;

          &.order-no {
            font-family: 'Courier New', monospace;
            letter-spacing: 1px;
          }

          &.price {
            color: #f56c6c;
            font-size: 24px;
            font-weight: bold;
          }
        }
      }
    }

    .ticket-container {
      padding: 30px 40px;

      .ticket {
        display: flex;
        background: #fff;
        border-radius: 12px;
        overflow: hidden;
        box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
        border: 1px solid #eee;

        .ticket-left {
          width: 240px;
          background: #fff;
          padding: 20px;
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          color: #333;
          border-right: 1px solid #eee;

          .movie-poster {
            width: 120px;
            height: 165px;
            border-radius: 8px;
            overflow: hidden;
            box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
            margin-bottom: 16px;

            img {
              width: 100%;
              height: 100%;
              object-fit: cover;
            }
          }

          .movie-info {
            text-align: center;
            width: 100%;

            .movie-title {
              font-size: 16px;
              font-weight: bold;
              margin: 0 0 10px 0;
              line-height: 1.4;
            }

            .info-row {
              display: flex;
              align-items: center;
              justify-content: center;
              gap: 6px;
              font-size: 12px;
              margin-bottom: 5px;
              color: #666;

              .el-icon {
                font-size: 14px;
                color: #667eea;
              }
            }
          }
        }

        .ticket-divider {
          position: relative;
          width: 30px;
          display: flex;
          flex-direction: column;
          align-items: center;
          background: #fff;

          .divider-circle {
            position: absolute;
            width: 24px;
            height: 24px;
            border-radius: 50%;
            background: #f5f7fa;
            left: 50%;
            transform: translateX(-50%);

            &.top {
              top: -12px;
            }

            &.bottom {
              bottom: -12px;
            }
          }

          .divider-line {
            width: 1px;
            flex: 1;
            background: repeating-linear-gradient(
              to bottom,
              #ddd 0,
              #ddd 8px,
              transparent 8px,
              transparent 16px
            );
            margin: 20px 0;
          }
        }

        .ticket-right {
          flex: 1;
          padding: 20px;
          display: flex;
          flex-direction: column;
          justify-content: space-between;

          .show-info {
            .info-block {
              display: flex;
              justify-content: space-between;
              align-items: center;
              padding: 10px 0;
              border-bottom: 1px solid #f0f0f0;

              &:last-child {
                border-bottom: none;
              }

              .block-label {
                font-size: 13px;
                color: #999;
              }

              .block-value {
                font-size: 14px;
                font-weight: 600;
                color: #333;

                &.seat-value {
                  color: #667eea;
                }
              }
            }
          }

          .qr-section {
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 16px;
            padding-top: 16px;
            margin-top: 16px;
            border-top: 1px dashed #e0e0e0;

            .qr-code {
              width: 90px;
              height: 90px;
              padding: 6px;
              background: #fff;
              border: 1px solid #eee;
              border-radius: 8px;

              img {
                width: 100%;
                height: 100%;
                object-fit: contain;
              }
            }

            .qr-tip {
              font-size: 13px;
              color: #667eea;
              font-weight: 600;
              margin: 0;
            }
          }
        }
      }

      .ticket-footer {
        display: flex;
        justify-content: center;
        gap: 40px;
        padding: 20px;
        margin-top: 20px;
        background: #f9f9f9;
        border-radius: 8px;

        .footer-item {
          display: flex;
          align-items: center;
          gap: 8px;
          font-size: 14px;
          color: #666;

          .el-icon {
            color: #667eea;
          }
        }
      }
    }

    .ticket-actions {
        display: flex;
        justify-content: center;
        padding: 20px 0 0;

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

      .result-actions {
        display: flex;
        justify-content: center;
        gap: 16px;
        padding: 24px 40px 0;

        .el-button {
          min-width: 140px;
          height: 44px;
          font-size: 15px;
          border-radius: 24px;

          .el-icon {
            margin-right: 6px;
          }
        }
      }
  }

  .tips-card {
    margin-top: 24px;
    border-radius: 12px;
    border: none;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);

    :deep(.el-card__header) {
      padding: 20px 24px;
      border-bottom: 1px solid #f0f0f0;
    }

    .tips-header {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 18px;
      font-weight: 600;
      color: #333;

      .el-icon {
        font-size: 20px;
        color: #667eea;
      }
    }

    .tips-grid {
      display: grid;
      grid-template-columns: repeat(2, 1fr);
      gap: 20px;

      .tip-item {
        display: flex;
        gap: 16px;
        padding: 16px;
        background: #f9f9f9;
        border-radius: 8px;
        transition: all 0.3s;

        &:hover {
          background: #f0f0f0;
          transform: translateY(-2px);
        }

        .tip-icon {
          font-size: 28px;
          color: #667eea;
          flex-shrink: 0;
        }

        .tip-content {
          h4 {
            font-size: 15px;
            font-weight: 600;
            color: #333;
            margin: 0 0 4px 0;
          }

          p {
            font-size: 13px;
            color: #999;
            margin: 0;
          }
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .payment-result {
    padding: 16px;

    .result-header {
      padding: 40px 24px 60px;

      .header-content {
        .result-icon {
          .success-icon,
          .fail-icon {
            font-size: 56px;
          }
        }

        .result-title {
          font-size: 28px;
        }

        .result-message {
          font-size: 14px;
        }
      }
    }

    .result-body {
      .order-summary {
        flex-direction: column;
        gap: 20px;
        padding: 24px 20px;
        margin: 0 20px;
      }

      .ticket-container {
        padding: 20px;

        .ticket {
          flex-direction: column;

          .ticket-left {
            width: 100%;
            padding: 20px;

            .movie-poster {
              width: 100px;
              height: 140px;
            }
          }

          .ticket-divider {
            width: 100%;
            height: 30px;
            flex-direction: row;

            .divider-circle {
              &.top {
                left: -12px;
                top: 50%;
                transform: translateY(-50%);
              }

              &.bottom {
                right: -12px;
                left: auto;
                top: 50%;
                transform: translateY(-50%);
              }
            }

            .divider-line {
              width: 100%;
              height: 1px;
              background: repeating-linear-gradient(
                to right,
                #ddd 0,
                #ddd 8px,
                transparent 8px,
                transparent 16px
              );
              margin: 0 20px;
            }
          }

          .ticket-right {
            .qr-section {
              flex-direction: column;
            }
          }
        }

        .ticket-footer {
          flex-direction: column;
          gap: 12px;
          align-items: center;
        }
      }

      .result-actions {
        flex-direction: column;
        padding: 20px;

        .el-button {
          width: 100%;
        }
      }
    }

    .tips-card {
      .tips-grid {
        grid-template-columns: 1fr;
      }
    }
  }
}
</style>
