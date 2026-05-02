import request from '@/utils/request'

export interface Seat {
  id: number
  hallId: number
  rowNum: number
  colNum: number
  seatCode: string
  type: number
  status: number
  createdTime?: string
  updatedTime?: string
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

export interface SeatTypePrice {
  type: number
  typeName: string
  priceMultiplier: number
  description: string
}

export interface SeatLockRequest {
  scheduleId: number
  seatIds: number[]
}

export const seatApi = {
  getList: (hallId: number) => {
    return request.get<Seat[]>('/seats', { params: { hallId } })
  },

  getDetail: (id: number) => {
    return request.get<Seat>(`/seats/${id}`)
  },

  getScheduleSeats: (scheduleId: number) => {
    return request.get<ScheduleSeat[]>(`/seats/schedule/${scheduleId}`)
  },

  getSeatTypes: () => {
    return request.get<SeatTypePrice[]>('/seats/types')
  },

  lockSeats: (data: SeatLockRequest) => {
    return request.post('/seats/lock-schedule', data)
  },

  unlockSeats: (data: SeatLockRequest) => {
    return request.post('/seats/unlock', data)
  }
}
