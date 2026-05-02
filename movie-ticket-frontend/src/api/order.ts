import request from '@/utils/request'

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

export interface OrderItem {
  id: number
  orderId: number
  scheduleId: number
  seatId: number
  seatCode: string
  price: number
  createdTime?: string
}

export interface CreateOrderRequest {
  scheduleId: number
  seatIds: number[]
  paymentAmount: number
}

export interface OrderQuery {
  status?: number
  page?: number
  size?: number
}

export interface PageResult<T> {
  total: number
  pages: number
  list: T[]
}

export interface RefundRequest {
  orderId: number
  reason: string
  refundAmount: number
}

export const orderApi = {
  getList: (params: OrderQuery = {}) => {
    return request.get<PageResult<Order>>('/orders', { params })
  },

  getDetail: (id: number) => {
    return request.get<Order>(`/orders/${id}`)
  },

  create: (data: CreateOrderRequest) => {
    return request.post<Order>('/orders', data)
  },

  pay: (orderNo: string, paymentMethod: string) => {
    return request.post<{ success: boolean; ticketQrCode: string }>(
      `/orders/${orderNo}/pay`,
      null,
      {
        params: { paymentMethod }
      }
    )
  },

  cancel: (id: number) => {
    return request.post(`/orders/${id}/cancel`)
  },

  refund: (data: RefundRequest) => {
    return request.post('/refunds', data)
  }
}
