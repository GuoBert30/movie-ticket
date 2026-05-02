import request from '@/utils/request'
import type { PageResult } from '@/types/film'

export interface Order {
  id: number
  orderNo: string
  userId: number
  scheduleId: number
  totalAmount: number
  paymentAmount: number
  discountAmount: number
  status: number
  paymentMethod?: string
  paymentTime?: string
  expireTime?: string
  ticketQrCode?: string
  refundable: number
  createdTime?: string
  updatedTime?: string
  username?: string
  nickname?: string
  phone?: string
  avatar?: string
  filmTitle?: string
  filmType?: string
  filmDuration?: number
  filmRating?: number
  filmDescription?: string
  posterUrl?: string
  cinemaName?: string
  hallName?: string
  cinemaAddress?: string
  cinemaPhone?: string
  startTime?: string
  endTime?: string
  unitPrice?: number
  seatCount?: number
  seats?: string
}

export interface OrderQuery {
  current?: number
  size?: number
  orderNo?: string
  username?: string
  status?: number
}

export const orderApi = {
  getList: (params: OrderQuery = {}) => {
    return request.get<PageResult<Order>>('/v1/admin/orders', { params })
  },

  getDetail: (id: number) => {
    return request.get<Order>(`/v1/admin/orders/${id}`)
  }
}
