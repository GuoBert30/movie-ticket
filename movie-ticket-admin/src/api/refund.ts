import request from '@/utils/request'
import type { PageResult } from '@/types/film'

export interface Refund {
  id?: number
  orderId: number
  userId: number
  username?: string
  orderNo?: string
  reason: string
  status?: number
  refundAmount?: number
  processorId?: number
  processorName?: string
  processedTime?: string
  createdTime?: string
  updatedTime?: string
}

export interface RefundQuery {
  current?: number
  size?: number
  username?: string
  orderNo?: string
  status?: number
}

export const refundApi = {
  getList: (params: RefundQuery = {}) => {
    return request.get<PageResult<Refund>>('/v1/refunds', { params })
  },

  getById: (id: number) => {
    return request.get<Refund>(`/v1/refunds/${id}`)
  },

  process: (id: number, status: number) => {
    return request.put<void>(`/v1/refunds/${id}/process`, null, {
      params: { status, processorId: 1 }
    })
  }
}
