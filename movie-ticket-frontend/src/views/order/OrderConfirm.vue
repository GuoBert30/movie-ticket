<template>
  <div class="order-confirm" v-loading="loading">
    <el-steps :active="currentStep" align-center class="order-steps">
      <el-step title="确认订单" />
      <el-step title="选择支付" />
      <el-step title="完成支付" />
    </el-steps>

    <div class="order-content" v-if="schedule && selectedSeats.length > 0">
      <el-card class="order-info-card">
        <h3 class="card-title">
          <el-icon><Tickets /></el-icon>
          订单信息
        </h3>
        <div class="order-details">
          <div class="detail-item">
            <span class="label">影片：</span>
            <span class="value">{{ schedule.filmTitle }}</span>
          </div>
          <div class="detail-item">
            <span class="label">影院：</span>
            <span class="value">{{ schedule.cinemaName }}</span>
          </div>
          <div class="detail-item">
            <span class="label">影厅：</span>
            <span class="value">{{ schedule.hallName }}</span>
          </div>
          <div class="detail-item">
            <span class="label">场次：</span>
            <span class="value"
              >{{ formatDate(schedule.startTime) }} {{ formatTime(schedule.startTime) }} -
              {{ formatTime(schedule.endTime) }}</span
            >
          </div>
          <div class="detail-item seats-info">
            <span class="label">座位：</span>
            <div class="seats-list">
              <el-tag v-for="seat in selectedSeats" :key="seat.id" :type="getTagType(seat.type)">
                {{ seat.seatCode }} ({{ getSeatTypeName(seat.type) }})
              </el-tag>
            </div>
          </div>
        </div>
      </el-card>

      <el-card class="payment-card">
        <h3 class="card-title">
          <el-icon><Money /></el-icon>
          支付信息
        </h3>
        <div class="payment-details">
          <div class="price-item" v-for="(seats, type) in getSeatsByType" :key="type">
            <span class="label">{{ getSeatTypeName(Number(type)) }}：</span>
            <span class="value">¥{{ getSeatPrice(seats).toFixed(2) }} × {{ seats.length }}张</span>
          </div>
          <div class="price-item">
            <span class="label">小计：</span>
            <span class="value">¥{{ subTotal.toFixed(2) }}</span>
          </div>
          <div class="price-item discount" v-if="discount > 0">
            <span class="label">优惠：</span>
            <span class="value">-¥{{ discount.toFixed(2) }}</span>
            <el-tag size="small" type="success" style="margin-left: 8px">{{
              discountReason
            }}</el-tag>
          </div>
          <div class="price-item total">
            <span class="label">应付金额：</span>
            <span class="value price-highlight">¥{{ totalAmount.toFixed(2) }}</span>
          </div>
        </div>
      </el-card>

      <el-card class="countdown-card" v-if="currentStep === 0 && countdown > 0">
        <div class="countdown-content">
          <el-icon class="countdown-icon"><Clock /></el-icon>
          <span class="countdown-text"
            >请在 <strong>{{ formatCountdown(countdown) }}</strong> 内完成支付</span
          >
        </div>
      </el-card>

      <el-card class="payment-method-card" v-if="currentStep >= 1">
        <h3 class="card-title">
          <el-icon><Wallet /></el-icon>
          选择支付方式
        </h3>
        <div class="payment-methods">
          <el-radio-group v-model="paymentMethod" class="payment-group">
            <el-radio value="alipay" class="payment-option">
              <div class="payment-content">
                <el-icon class="payment-icon alipay"><Wallet /></el-icon>
                <div class="payment-info">
                  <span class="payment-name">支付宝</span>
                  <span class="payment-desc">推荐使用支付宝支付</span>
                </div>
              </div>
            </el-radio>
            <el-radio value="wechat" class="payment-option">
              <div class="payment-content">
                <el-icon class="payment-icon wechat"><ChatDotRound /></el-icon>
                <div class="payment-info">
                  <span class="payment-name">微信支付</span>
                  <span class="payment-desc">安全快捷的支付方式</span>
                </div>
              </div>
            </el-radio>
            <el-radio value="card" class="payment-option">
              <div class="payment-content">
                <el-icon class="payment-icon card"><Postcard /></el-icon>
                <div class="payment-info">
                  <span class="payment-name">银行卡</span>
                  <span class="payment-desc">支持各大银行储蓄卡</span>
                </div>
              </div>
            </el-radio>
          </el-radio-group>
        </div>
      </el-card>

      <div class="order-actions">
        <el-button v-if="currentStep === 0" size="large" @click="handleBack"> 返回 </el-button>
        <el-button
          v-if="currentStep === 0"
          type="primary"
          size="large"
          @click="handleCreateOrder"
          :loading="creatingOrder"
        >
          创建订单
        </el-button>
        <el-button v-if="currentStep === 1" size="large" @click="handleBack"> 上一步</el-button>
        <el-button
          v-if="currentStep === 1"
          type="primary"
          size="large"
          @click="handlePay"
          :loading="paying"
          :disabled="!paymentMethod"
        >
          立即支付
        </el-button>
        <el-button v-if="currentStep === 2" type="success" size="large" @click="handleViewOrder">
          查看订单
        </el-button>
      </div>
    </div>

    <el-empty
      v-if="!loading && (!schedule || selectedSeats.length === 0)"
      description="订单信息不完整"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Tickets, Money, Wallet, Postcard, Clock, ChatDotRound } from '@element-plus/icons-vue'
import { useOrderStore } from '@/store/order'
import { useSeatStore, SEAT_TYPE_NAMES } from '@/store/seat'
import { scheduleApi } from '@/api/schedule'
import type { Schedule } from '@/api/schedule'

const router = useRouter()
const route = useRoute()
const orderStore = useOrderStore()
const seatStore = useSeatStore()

const loading = ref(false)
const creatingOrder = ref(false)
const paying = ref(false)
const currentStep = ref(0)
const paymentMethod = ref('')
const countdown = ref(0)
const countdownTimer = ref<number | null>(null)

const schedule = ref<Schedule | null>(null)
const selectedSeats = computed(() => seatStore.selectedSeats)
const getSeatsByType = computed(() => seatStore.getSeatsByType)

const getSeatTypeName = (type: number) => {
  return SEAT_TYPE_NAMES[type] || '未知'
}

const getTagType = (type: number) => {
  switch (type) {
    case 2:
      return 'warning'
    case 3:
      return 'success'
    default:
      return 'info'
  }
}

const getSeatPrice = (seats: any[]) => {
  if (seats.length === 0) return 0
  return seats[0].price
}

const subTotal = computed(() => {
  return selectedSeats.value.reduce((sum, seat) => sum + seat.price, 0)
})

const discount = computed(() => {
  if (subTotal.value >= 200) {
    return subTotal.value * 0.15
  }
  if (subTotal.value >= 100) {
    return subTotal.value * 0.1
  }
  return 0
})

const discountReason = computed(() => {
  if (subTotal.value >= 200) {
    return '满200减15%'
  }
  if (subTotal.value >= 100) {
    return '满100减10%'
  }
  return ''
})

const totalAmount = computed(() => {
  return Math.max(0, subTotal.value - discount.value)
})

const fetchScheduleDetail = async () => {
  const scheduleId = Number(route.query.scheduleId)
  if (!scheduleId) {
    ElMessage.error('缺少场次信息')
    router.push('/films')
    return
  }

  loading.value = true
  try {
    const res = await scheduleApi.getDetail(scheduleId)
    schedule.value = res
  } catch (error) {
    console.error('获取场次详情失败:', error)
    ElMessage.error('获取场次信息失败')
  } finally {
    loading.value = false
  }
}

const formatDate = (dateStr: string) => {
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const formatTime = (timeStr: string) => {
  const date = new Date(timeStr)
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${hours}:${minutes}`
}

const formatCountdown = (seconds: number) => {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins}分${secs}秒`
}

const startCountdown = () => {
  countdown.value = 15 * 60
  countdownTimer.value = window.setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      stopCountdown()
      ElMessage.warning('订单已超时，请重新选座')
      router.push('/films')
    }
  }, 1000)
}

const stopCountdown = () => {
  if (countdownTimer.value) {
    clearInterval(countdownTimer.value)
    countdownTimer.value = null
  }
}

const handleBack = () => {
  if (currentStep.value > 0) {
    currentStep.value--
  } else {
    router.back()
  }
}

const handleCreateOrder = async () => {
  if (!schedule.value || selectedSeats.value.length === 0) {
    ElMessage.warning('请先选择座位')
    return
  }

  creatingOrder.value = true
  try {
    const res = await orderStore.createOrder({
      scheduleId: schedule.value.id,
      seatIds: selectedSeats.value.map(s => s.id),
      paymentAmount: totalAmount.value
    })

    orderStore.setCurrentOrder(res)

    ElMessage.success('订单创建成功')
    currentStep.value = 1
    startCountdown()
  } catch (error: any) {
    console.error('创建订单失败:', error)
    const errorMsg = error?.response?.data?.message || '创建订单失败，请重试'
    ElMessage.error(errorMsg)

    if (errorMsg.includes('座位') || errorMsg.includes('占用')) {
      router.push({
        path: `/seat/${schedule.value.id}`
      })
    }
  } finally {
    creatingOrder.value = false
  }
}

const handlePay = async () => {
  if (!paymentMethod.value) {
    ElMessage.warning('请选择支付方式')
    return
  }

  if (!orderStore.currentOrder) {
    ElMessage.error('订单信息不存在')
    return
  }

  const orderId = orderStore.currentOrder.id
  const orderNo = orderStore.currentOrder.orderNo

  paying.value = true
  try {
    await new Promise(resolve => setTimeout(resolve, 2000))

    const res = await orderStore.payOrder(orderNo, paymentMethod.value)

    console.log('支付结果:', res)

    if (res && res.success) {
      stopCountdown()
      ElMessage.success('支付成功')
      currentStep.value = 2
      seatStore.clearSeats()

      setTimeout(() => {
        router.push({
          path: '/orders/result',
          query: {
            orderId: orderId,
            success: 'true'
          }
        })
      }, 1500)
    } else {
      ElMessage.error('支付失败')
    }
  } catch (error: any) {
    console.error('支付失败:', error)
    const errorMsg = error?.response?.data?.message || '支付失败，请重试'
    ElMessage.error(errorMsg)
  } finally {
    paying.value = false
  }
}

const handleViewOrder = () => {
  if (orderStore.currentOrder) {
    router.push(`/orders/${orderStore.currentOrder.id}`)
  }
}

onMounted(() => {
  if (selectedSeats.value.length === 0) {
    ElMessage.warning('请先选择座位')
    router.push('/films')
    return
  }
  fetchScheduleDetail()
})

onUnmounted(() => {
  stopCountdown()
})
</script>

<style scoped lang="scss">
@import '@/styles/variables.scss';

.order-confirm {
  max-width: 1000px;
  margin: 0 auto;
  padding: 20px;

  .order-steps {
    margin-bottom: 40px;
  }

  .order-content {
    .order-info-card,
    .payment-card,
    .payment-method-card,
    .countdown-card {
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

    .order-info-card {
      .order-details {
        .detail-item {
          display: flex;
          align-items: flex-start;
          margin-bottom: 16px;
          font-size: 15px;

          .label {
            color: $text-secondary;
            min-width: 80px;
            font-weight: 500;
          }

          .value {
            color: $text-primary;
            font-weight: 500;
          }

          &.seats-info {
            align-items: flex-start;

            .seats-list {
              display: flex;
              flex-wrap: wrap;
              gap: 8px;
            }
          }
        }
      }
    }

    .payment-card {
      .payment-details {
        .price-item {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding: 12px 0;
          border-bottom: 1px solid $border-lighter;
          font-size: 15px;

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

          &.discount {
            .value {
              color: $success-color;
            }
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

    .countdown-card {
      .countdown-content {
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 12px;
        padding: 16px;
        background: linear-gradient(135deg, #fff5e6 0%, #ffe6cc 100%);
        border-radius: 8px;

        .countdown-icon {
          font-size: 24px;
          color: $warning-color;
        }

        .countdown-text {
          font-size: 16px;
          color: $text-primary;

          strong {
            color: $danger-color;
            font-size: 18px;
          }
        }
      }
    }

    .payment-method-card {
      .payment-methods {
        .payment-group {
          width: 100%;
          display: grid;
          grid-template-columns: repeat(3, 1fr);
          gap: 16px;

          :deep(.el-radio) {
            margin: 0;
            padding: 16px 12px;
            border: 2px solid #e8e8e8;
            border-radius: 12px;
            transition: all 0.3s;
            cursor: pointer;
            display: flex;
            align-items: center;
            justify-content: center;
            min-height: 140px;

            &:hover {
              border-color: $primary-color;
              box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
              transform: translateY(-2px);
            }

            &.is-checked {
              border-color: $primary-color;
              background: linear-gradient(135deg, rgba(103, 194, 58, 0.08) 0%, rgba(103, 194, 58, 0.02) 100%);
              box-shadow: 0 4px 12px rgba(103, 194, 58, 0.15);
            }

            .el-radio__input {
              display: none;
            }

            .el-radio__label {
              padding: 0;
              display: block;
              width: 100%;
            }
          }

          .payment-option {
            .payment-content {
              display: flex;
              flex-direction: column;
              align-items: center;
              gap: 10px;
              text-align: center;

              .payment-icon {
                width: 44px;
                height: 44px;
                font-size: 28px;
                display: flex;
                align-items: center;
                justify-content: center;
                border-radius: 10px;
                flex-shrink: 0;

                &.alipay {
                  color: #1677ff;
                  background: linear-gradient(135deg, #e6f4ff 0%, #d6e4ff 100%);
                }

                &.wechat {
                  color: #52c41a;
                  background: linear-gradient(135deg, #f6ffed 0%, #d9f7be 100%);
                }

                &.card {
                  color: #fa8c16;
                  background: linear-gradient(135deg, #fff7e6 0%, #ffe7ba 100%);
                }
              }

              .payment-info {
                display: flex;
                flex-direction: column;
                gap: 4px;
                width: 100%;
                align-items: center;

                .payment-name {
                  font-size: 15px;
                  font-weight: 600;
                  color: $text-primary;
                  white-space: nowrap;
                }

                .payment-desc {
                  font-size: 12px;
                  color: $text-secondary;
                  line-height: 1.4;
                  min-height: 16.8px;
                  display: flex;
                  align-items: center;
                  justify-content: center;
                  text-align: center;
                }
              }
            }
          }
        }
      }
    }

    .order-actions {
      display: flex;
      justify-content: center;
      gap: 16px;
      padding: 32px 0;

      .el-button {
        min-width: 160px;
        height: 48px;
        font-size: 16px;
      }
    }
  }
}

@media (max-width: 768px) {
  .order-confirm {
    padding: 16px;

    .order-content {
      .order-info-card {
        .order-details {
          .detail-item {
            flex-direction: column;
            align-items: flex-start;
            gap: 4px;

            .label {
              min-width: auto;
            }
          }
        }
      }

      .payment-card {
        .payment-details {
          .price-item {
            font-size: 14px;

            &.total {
              font-size: 16px;

              .price-highlight {
                font-size: 20px;
              }
            }
          }
        }
      }

      .payment-method-card {
        .payment-methods {
          .payment-group {
            grid-template-columns: 1fr;
            gap: 12px;

            :deep(.el-radio) {
              padding: 14px;
            }

            .payment-option {
              .payment-content {
                flex-direction: row;
                gap: 14px;
                text-align: left;

                .payment-icon {
                  width: 40px;
                  height: 40px;
                  font-size: 24px;
                }

                .payment-info {
                  align-items: flex-start;

                  .payment-name {
                    font-size: 15px;
                  }

                  .payment-desc {
                    font-size: 12px;
                  }
                }
              }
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
}
</style>
