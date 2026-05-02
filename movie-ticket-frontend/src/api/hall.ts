import request from '@/utils/request'
import type { Hall } from './cinema'

export interface HallQuery {
  current?: number
  size?: number
  cinemaId?: number
  name?: string
  status?: number
}

export interface PageResult<T> {
  total: number
  pages: number
  list: T[]
}

export const hallApi = {
  getHallsList: (params: HallQuery = {}) => {
    return request.get<PageResult<Hall>>('/halls', { params })
  },

  getHallById: (id: number) => {
    return request.get<Hall>(`/halls/${id}`)
  },

  getHallsByCinemaId: (cinemaId: number) => {
    return request.get<Hall[]>(`/halls/cinema/${cinemaId}`)
  },

  addHall: (data: Partial<Hall>) => {
    return request.post<Hall>('/halls', data)
  },

  updateHall: (data: Partial<Hall>) => {
    return request.put<Hall>('/halls', data)
  },

  deleteHall: (id: number) => {
    return request.delete(`/halls/${id}`)
  },

  updateHallStatus: (id: number, status: number) => {
    return request.put(`/halls/${id}/status`, null, { params: { status } })
  }
}
