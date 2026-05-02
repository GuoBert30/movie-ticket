<template>
  <div class="seat-selection" v-loading="loading">
    <div class="schedule-info" v-if="schedule">
      <el-card>
        <div class="info-header">
          <h2 class="schedule-title">{{ schedule.filmTitle }}</h2>
          <div class="schedule-meta">
            <div class="meta-item">
              <el-icon><Calendar /></el-icon>
              <span>{{ formatDate(schedule.startTime) }}</span>
            </div>
            <div class="meta-item">
              <el-icon><Clock /></el-icon>
              <span>{{ formatTime(schedule.startTime) }} - {{ formatTime(schedule.endTime) }}</span>
            </div>
            <div class="meta-item">
              <el-icon><OfficeBuilding /></el-icon>
              <span>{{ schedule.hallName }}</span>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <div class="seat-tip" v-if="schedule">
      <el-alert type="info" :closable="false">
        <template #title>
          <span class="tip-text"
            >最多可选择 {{ MAX_SELECT_SEATS }} 个座位，当前已选 {{ seatCount }} 个</span
          >
        </template>
      </el-alert>
    </div>

    <div class="seat-map-container" v-if="schedule">
      <el-card>
        <div class="screen">银幕</div>
        <div class="seat-map" :style="seatMapStyle">
          <div
            v-for="seat in seats"
            :key="seat.id"
            class="seat"
            :class="getSeatClass(seat)"
            :style="getSeatStyle(seat)"
            @click="handleSeatClick(seat)"
            @mouseenter="handleSeatHover(seat)"
            @mouseleave="handleSeatLeave"
          >
            <div class="seat-number">{{ seat.seatCode }}</div>
            <div class="seat-type-icon" v-if="seat.type !== 1">
              <el-icon v-if="seat.type === 2"><User /></el-icon>
              <el-icon v-if="seat.type === 3"><Star /></el-icon>
            </div>
            <el-tooltip
              v-if="hoverSeat && hoverSeat.id === seat.id"
              :content="getSeatTooltip(seat)"
              placement="top"
              effect="light"
            >
              <span></span>
            </el-tooltip>
          </div>
        </div>
      </el-card>
    </div>

    <div class="selection-summary" v-if="selectedSeats.length > 0">
      <el-card>
        <div class="summary-header">
          <h3>
            已选座位
            <span class="seat-count">({{ selectedSeats.length }}/{{ MAX_SELECT_SEATS }})</span>
          </h3>
          <el-button type="danger" size="small" @click="handleClearSeats">清空</el-button>
        </div>
        <div class="selected-seats">
          <el-tag
            v-for="seat in selectedSeats"
            :key="seat.id"
            closable
            @close="handleRemoveSeat(seat)"
            class="seat-tag"
            :type="getTagType(seat.type)"
          >
            <span class="seat-tag-content">
              {{ seat.seatCode }}
              <span class="seat-type-label">({{ getSeatTypeName(seat.type) }})</span>
            </span>
          </el-tag>
        </div>
        <div class="price-detail">
          <div class="price-row" v-for="(seats, type) in getSeatsByType" :key="type">
            <span class="price-label"
              >{{ getSeatTypeName(Number(type)) }} × {{ seats.length }}</span
            >
            <span class="price-value">¥{{ calculateTypePrice(seats).toFixed(2) }}</span>
          </div>
        </div>
        <div class="summary-footer">
          <div class="total-price">
            <span>总计：</span>
            <span class="price">¥{{ totalPrice.toFixed(2) }}</span>
          </div>
          <el-button
            type="primary"
            size="large"
            @click="handleConfirmSelection"
            :disabled="selectedSeats.length === 0"
          >
            确认选座
          </el-button>
        </div>
      </el-card>
    </div>

    <el-dialog v-model="confirmDialogVisible" title="确认选座" width="500px">
      <div class="confirm-content">
        <div class="confirm-info">
          <p>
            您已选择 <strong>{{ selectedSeats.length }}</strong> 个座位
          </p>
          <p>
            座位号：<strong>{{ selectedSeats.map(s => s.seatCode).join('、') }}</strong>
          </p>
          <p>
            总价：<strong class="price-highlight">¥{{ totalPrice.toFixed(2) }}</strong>
          </p>
        </div>
        <div class="confirm-actions">
          <el-button @click="confirmDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleConfirmOrder" :loading="confirming"
            >确认订单</el-button
          >
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Calendar, Clock, OfficeBuilding, User, Star } from '@element-plus/icons-vue'
import { useSeatStore, MAX_SELECT_SEATS, SEAT_TYPE_NAMES } from '@/store/seat'
import { scheduleApi } from '@/api/schedule'
import { seatApi } from '@/api/seat'
import type { Schedule } from '@/api/schedule'
import type { ScheduleSeat } from '@/api/seat'
import SockJS from 'sockjs-client'
import { Client } from '@stomp/stompjs'

const router = useRouter()
const route = useRoute()
const seatStore = useSeatStore()

const loading = ref(false)
const confirming = ref(false)
const confirmDialogVisible = ref(false)

const schedule = ref<Schedule | null>(null)
const seats = ref<ScheduleSeat[]>([])
const hoverSeat = ref<ScheduleSeat | null>(null)
const refreshTimer = ref<number | null>(null)
const wsConnected = ref(false)

const selectedSeats = computed(() => seatStore.selectedSeats)
const totalPrice = computed(() => seatStore.totalPrice)
const seatCount = computed(() => seatStore.seatCount)
const getSeatsByType = computed(() => seatStore.getSeatsByType)

const seatMapStyle = computed(() => {
  if (seats.value.length === 0) return {}
  const maxCol = Math.max(...seats.value.map(s => s.colNum))
  const maxRow = Math.max(...seats.value.map(s => s.rowNum))
  return {
    gridTemplateColumns: `repeat(${maxCol}, 50px)`,
    gridTemplateRows: `repeat(${maxRow}, 50px)`
  }
})

const fetchScheduleDetail = async () => {
  loading.value = true
  try {
    const res = await scheduleApi.getDetail(Number(route.params.scheduleId))
    schedule.value = res
    seatStore.setScheduleId(res.id)
    await fetchScheduleSeats()
  } catch (error) {
    console.error('获取排片详情失败:', error)
    ElMessage.error('获取排片信息失败')
  } finally {
    loading.value = false
  }
}

const fetchScheduleSeats = async () => {
  if (!schedule.value) return
  try {
    const res = await seatApi.getScheduleSeats(schedule.value.id)
    console.log('获取到的座位数据:', res)
    seats.value = res || []
  } catch (error) {
    console.error('获取座位列表失败:', error)
    ElMessage.error('获取座位列表失败')
  }
}

const startAutoRefresh = () => {
  refreshTimer.value = window.setInterval(() => {
    fetchScheduleSeats()
  }, 30000)
}

const stopAutoRefresh = () => {
  if (refreshTimer.value) {
    clearInterval(refreshTimer.value)
    refreshTimer.value = null
  }
}

const handleSeatStatusUpdate = (message: any) => {
  console.log('收到座位状态更新', message)

  if (message.seatIds && message.seatIds.length > 0) {
    message.seatIds.forEach((seatId: number) => {
      const seat = seats.value.find(s => s.id === seatId)
      if (seat) {
        seat.status = message.status
      }

      if (message.status === 2 || message.status === 3) {
        if (seatStore.selectedSeats.some(s => s.id === seatId)) {
          seatStore.removeSeat(seatId)
          ElMessage.warning(`座位已被其他用户选中，请重新选择`)
        }
      }
    })
  }
}

let stompClient: ReturnType<typeof Client> | null = null

const connectWebSocket = () => {
  if (!schedule.value) return

  try {
    const socket = new SockJS('http://localhost:8080/api/ws')
    stompClient = new Client({
      webSocketFactory: () => socket as any,
      reconnectDelay: 5000,
      onConnect: () => {
        wsConnected.value = true
        console.log('WebSocket 连接成功')

        stompClient?.subscribe('/topic/seat-status', message => {
          try {
            const data = JSON.parse(message.body)
            if (data.scheduleId === schedule.value?.id) {
              handleSeatStatusUpdate(data)
            }
          } catch (e) {
            console.error('解析WebSocket消息失败:', e)
          }
        })
      },
      onDisconnect: () => {
        wsConnected.value = false
        console.log('WebSocket 连接关闭')
      },
      onStompError: frame => {
        console.error('STOMP 错误:', frame)
        wsConnected.value = false
      }
    })

    stompClient.activate()
  } catch (error) {
    console.error('WebSocket 连接失败:', error)
  }
}

const getSeatClass = (seat: ScheduleSeat) => {
  const isSelected = selectedSeats.value.some(s => s.id === seat.id)
  const classes = ['seat']

  if (seat.status === 0) {
    classes.push('broken')
  } else if (seat.status === 3) {
    classes.push('sold')
  } else if (seat.status === 2) {
    classes.push('locked')
  } else if (isSelected) {
    classes.push('selected')
  } else {
    classes.push('available')
  }

  if (seat.type === 2) {
    classes.push('couple-seat')
  } else if (seat.type === 3) {
    classes.push('vip-seat')
  }

  return classes.join(' ')
}

const getSeatStyle = (seat: ScheduleSeat) => {
  return {
    gridColumn: seat.colNum,
    gridRow: seat.rowNum
  }
}

const getSeatTooltip = (seat: ScheduleSeat) => {
  const typeName = SEAT_TYPE_NAMES[seat.type] || '未知'
  return `${seat.seatCode} - ${typeName} - ¥${seat.price.toFixed(2)}`
}

const handleSeatClick = (seat: ScheduleSeat) => {
  if (seat.status === 0) {
    ElMessage.warning('该座位已损坏')
    return
  }
  if (seat.status === 3) {
    ElMessage.warning('该座位已售出')
    return
  }
  if (seat.status === 2) {
    ElMessage.warning('该座位已被锁定')
    return
  }

  const success = seatStore.toggleSeat({
    id: seat.id,
    seatCode: seat.seatCode,
    price: seat.price,
    type: seat.type,
    rowNum: seat.rowNum,
    colNum: seat.colNum
  })

  if (!success) {
    ElMessage.warning(`最多只能选择 ${MAX_SELECT_SEATS} 个座位`)
  }
}

const handleSeatHover = (seat: ScheduleSeat) => {
  hoverSeat.value = seat
}

const handleSeatLeave = () => {
  hoverSeat.value = null
}

const handleRemoveSeat = (seat: any) => {
  seatStore.removeSeat(seat.id)
}

const handleClearSeats = () => {
  seatStore.clearSeats()
}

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

const calculateTypePrice = (seats: any[]) => {
  return seats.reduce((sum, seat) => sum + seat.price, 0)
}

const handleConfirmSelection = () => {
  if (selectedSeats.value.length === 0) {
    ElMessage.warning('请先选择座位')
    return
  }
  confirmDialogVisible.value = true
}

const handleConfirmOrder = async () => {
  if (!schedule.value || selectedSeats.value.length === 0) {
    ElMessage.warning('请先选择座位')
    return
  }

  confirming.value = true
  try {
    await seatApi.lockSeats({
      scheduleId: schedule.value.id,
      seatIds: selectedSeats.value.map(s => s.id)
    })

    seatStore.setLockedSeatIds(selectedSeats.value.map(s => s.id))
    confirmDialogVisible.value = false

    router.push({
      path: '/orders/confirm',
      query: {
        scheduleId: schedule.value.id
      }
    })
  } catch (error: any) {
    console.error('锁定座位失败:', error)
    const errorMsg = error?.response?.data?.message || '座位锁定失败，请刷新后重试'
    ElMessage.error(errorMsg)
    await fetchScheduleSeats()
  } finally {
    confirming.value = false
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

onMounted(async () => {
  seatStore.clearSeats()
  await fetchScheduleDetail()
  startAutoRefresh()
  connectWebSocket()
})

onUnmounted(() => {
  stopAutoRefresh()
  if (stompClient) {
    stompClient.deactivate()
    stompClient = null
  }
})
</script>

<style scoped lang="scss">
@import '@/styles/variables.scss';

.seat-selection {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;

  .schedule-info {
    margin-bottom: 16px;

    .info-header {
      .schedule-title {
        font-size: 24px;
        font-weight: bold;
        color: $text-primary;
        margin: 0 0 16px 0;
      }

      .schedule-meta {
        display: flex;
        flex-wrap: wrap;
        gap: 24px;

        .meta-item {
          display: flex;
          align-items: center;
          gap: 8px;
          font-size: 15px;
          color: $text-regular;

          .el-icon {
            font-size: 18px;
            color: $primary-color;
          }

          span {
            font-weight: 500;
          }
        }
      }
    }
  }

  .seat-tip {
    margin-bottom: 16px;

    .tip-text {
      font-size: 14px;
    }
  }

  .seat-map-container {
    margin-bottom: 24px;

    .screen {
      text-align: center;
      padding: 16px;
      background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
      color: #fff;
      font-size: 20px;
      font-weight: bold;
      letter-spacing: 8px;
      border-radius: 0 0 0 50px;
      margin-bottom: 24px;
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
    }

    .seat-map {
      display: grid;
      gap: 12px;
      padding: 20px;
      background: #f5f7fa;
      border-radius: 8px;
      overflow-x: auto;
      justify-content: center;
    }

    .seat {
      width: 50px;
      height: 50px;
      display: flex;
      align-items: center;
      justify-content: center;
      border-radius: 8px;
      cursor: pointer;
      transition: all 0.3s;
      position: relative;
      background: #fff;
      border: 2px solid $border-base;

      &.available {
        &:hover {
          border-color: $primary-color;
          background: rgba($primary-color, 0.1);
          transform: scale(1.05);
        }
      }

      &.selected {
        background: $primary-color;
        border-color: $primary-color;
        color: #fff;

        .seat-number {
          color: #fff;
        }
      }

      &.sold {
        background: $text-placeholder;
        border-color: $text-placeholder;
        cursor: not-allowed;
        opacity: 0.6;

        .seat-number {
          color: $text-secondary;
        }
      }

      &.locked {
        background: $warning-color;
        border-color: $warning-color;
        cursor: not-allowed;
        opacity: 0.8;

        .seat-number {
          color: #fff;
        }
      }

      &.broken {
        background: #f56c6c;
        border-color: #f56c6c;
        cursor: not-allowed;
        opacity: 0.6;

        .seat-number {
          color: #fff;
          text-decoration: line-through;
        }
      }

      &.couple-seat {
        background: linear-gradient(135deg, #fff 0%, #ffe4e6 100%);
        border-color: #ff9a9e;

        &.selected {
          background: linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%);
          border-color: #ff9a9e;
        }

        &.available:hover {
          background: rgba(#ff9a9e, 0.2);
          border-color: #ff9a9e;
        }
      }

      &.vip-seat {
        background: linear-gradient(135deg, #fff 0%, #e8e4f0 100%);
        border-color: #667eea;

        &.selected {
          background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
          border-color: #667eea;
        }

        &.available:hover {
          background: rgba(#667eea, 0.2);
          border-color: #667eea;
        }
      }

      .seat-number {
        font-size: 14px;
        font-weight: bold;
        color: $text-primary;
      }

      .seat-type-icon {
        position: absolute;
        top: 2px;
        right: 2px;
        font-size: 12px;
        color: $text-secondary;

        .el-icon {
          font-size: 14px;
        }
      }
    }
  }

  .selection-summary {
    margin-bottom: 24px;

    .summary-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 20px;

      h3 {
        font-size: 18px;
        font-weight: bold;
        color: $text-primary;
        margin: 0;

        .seat-count {
          font-size: 14px;
          font-weight: normal;
          color: $text-secondary;
        }
      }
    }

    .selected-seats {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      margin-bottom: 20px;
      min-height: 40px;

      .seat-tag {
        font-size: 14px;
        padding: 8px 16px;
        font-weight: 500;

        .seat-tag-content {
          display: flex;
          align-items: center;
          gap: 4px;

          .seat-type-label {
            font-size: 12px;
            opacity: 0.8;
          }
        }
      }
    }

    .price-detail {
      margin-bottom: 16px;
      padding: 12px;
      background: #f5f7fa;
      border-radius: 8px;

      .price-row {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 8px 0;
        font-size: 14px;
        color: $text-regular;

        &:not(:last-child) {
          border-bottom: 1px dashed $border-base;
        }

        .price-label {
          font-weight: 500;
        }

        .price-value {
          font-weight: bold;
          color: $text-primary;
        }
      }
    }

    .summary-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding-top: 20px;
      border-top: 1px solid $border-lighter;

      .total-price {
        display: flex;
        align-items: center;
        gap: 12px;
        font-size: 16px;
        color: $text-regular;

        .price {
          font-size: 24px;
          font-weight: bold;
          color: $danger-color;
        }
      }
    }
  }

  .confirm-content {
    .confirm-info {
      margin-bottom: 24px;

      p {
        font-size: 15px;
        color: $text-regular;
        margin: 8px 0;
        line-height: 1.6;

        strong {
          color: $text-primary;
          font-weight: bold;
        }
      }

      .price-highlight {
        font-size: 28px;
        color: $danger-color;
      }
    }

    .confirm-actions {
      display: flex;
      justify-content: flex-end;
      gap: 12px;
    }
  }
}

@media (max-width: 768px) {
  .seat-selection {
    padding: 16px;

    .schedule-info {
      .info-header {
        .schedule-meta {
          flex-direction: column;
          gap: 12px;
        }
      }
    }

    .seat-map-container {
      .seat-map {
        gap: 8px;
        padding: 16px;
      }

      .seat {
        width: 40px;
        height: 40px;

        .seat-number {
          font-size: 12px;
        }
      }
    }

    .selection-summary {
      .summary-header {
        flex-direction: column;
        gap: 12px;
        align-items: flex-start;
      }

      .summary-footer {
        flex-direction: column;
        gap: 12px;
        align-items: stretch;
      }
    }
  }
}
</style>
