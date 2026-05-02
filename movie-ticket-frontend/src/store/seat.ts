import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export interface Seat {
  id: number
  hallId: number
  rowNum: number
  colNum: number
  seatCode: string
  type: number
  status: number
}

export interface ScheduleSeat {
  id: number
  hallId: number
  rowNum: number
  colNum: number
  seatCode: string
  type: number
  status: number
  price: number
  isSelected: boolean
}

export interface SelectedSeat {
  id: number
  seatCode: string
  price: number
  type: number
  rowNum: number
  colNum: number
}

export const SEAT_TYPE_NAMES: Record<number, string> = {
  1: '普通座',
  2: '情侣座',
  3: 'VIP座'
}

export const SEAT_STATUS_NAMES: Record<number, string> = {
  0: '已损坏',
  1: '可选',
  2: '已锁定',
  3: '已售'
}

export const MAX_SELECT_SEATS = 6

export const useSeatStore = defineStore('seat', () => {
  const selectedSeats = ref<SelectedSeat[]>([])
  const scheduleId = ref<number | null>(null)
  const lockedSeatIds = ref<number[]>([])

  const addSeat = (seat: SelectedSeat) => {
    const index = selectedSeats.value.findIndex(s => s.id === seat.id)
    if (index === -1) {
      if (selectedSeats.value.length >= MAX_SELECT_SEATS) {
        return false
      }
      selectedSeats.value.push(seat)
      return true
    }
    return true
  }

  const removeSeat = (seatId: number) => {
    const index = selectedSeats.value.findIndex(s => s.id === seatId)
    if (index !== -1) {
      selectedSeats.value.splice(index, 1)
    }
  }

  const toggleSeat = (seat: SelectedSeat) => {
    const index = selectedSeats.value.findIndex(s => s.id === seat.id)
    if (index === -1) {
      if (selectedSeats.value.length >= MAX_SELECT_SEATS) {
        return false
      }
      selectedSeats.value.push(seat)
      return true
    } else {
      selectedSeats.value.splice(index, 1)
      return true
    }
  }

  const clearSeats = () => {
    selectedSeats.value = []
    lockedSeatIds.value = []
  }

  const setScheduleId = (id: number) => {
    scheduleId.value = id
  }

  const setLockedSeatIds = (ids: number[]) => {
    lockedSeatIds.value = ids
  }

  const totalPrice = computed(() => {
    return selectedSeats.value.reduce((sum, seat) => sum + seat.price, 0)
  })

  const seatCount = computed(() => selectedSeats.value.length)

  const canSelectMore = computed(() => selectedSeats.value.length < MAX_SELECT_SEATS)

  const getSeatTypeName = (type: number) => SEAT_TYPE_NAMES[type] || '未知'

  const getSeatsByType = computed(() => {
    const grouped: Record<number, SelectedSeat[]> = {}
    selectedSeats.value.forEach(seat => {
      if (!grouped[seat.type]) {
        grouped[seat.type] = []
      }
      grouped[seat.type].push(seat)
    })
    return grouped
  })

  return {
    selectedSeats,
    scheduleId,
    lockedSeatIds,
    totalPrice,
    seatCount,
    canSelectMore,
    getSeatsByType,
    addSeat,
    removeSeat,
    toggleSeat,
    clearSeats,
    setScheduleId,
    setLockedSeatIds,
    getSeatTypeName
  }
})
