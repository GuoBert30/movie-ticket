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
  remark?: string
  contactPhone?: string
}

export interface CreateRefundRequest {
  orderId: number
  userId?: number
  reason: string
  refundAmount: number
  contactPhone?: string
  remark?: string
}

export interface RefundQuery {
  page?: number
  size?: number
  userId?: number
  status?: number
}

export const refundApi = {
  getList: (params: RefundQuery = {}) => {
    return request.get<PageResult<Refund>>('/refunds', { params })
  },

  getById: (id: number) => {
    return request.get<Refund>(`/refunds/${id}`)
  },

  getByUserId: (userId: number) => {
    return request.get<Refund[]>(`/refunds/user/${userId}`)
  },

  getByOrderId: (orderId: number) => {
    return request.get<Refund[]>(`/refunds/order/${orderId}`)
  },

  create: (data: CreateRefundRequest) => {
    return request.post<Refund>('/refunds', data)
  },

  process: (id: number, status: number, processorId: number = 1, remark?: string) => {
    return request.put<void>(`/refunds/${id}/process`, null, {
      params: { status, processorId, remark }
    })
  },

  updateStatus: (id: number, status: number) => {
    return request.put<void>(`/refunds/${id}/status`, null, {
      params: { status }
    })
  }
}
