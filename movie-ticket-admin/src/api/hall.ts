import request from '@/utils/request'
import type { PageResult } from '@/types/film'

export interface Hall {
  id: number
  cinemaId: number
  name: string
  totalSeats: number
  rowCount: number
  colCount: number
  layoutConfig?: string
  facilities?: string
  type?: string
  status: number
  createdTime?: string
  updatedTime?: string
}

export interface HallQuery {
  current?: number
  size?: number
  cinemaId?: number
  name?: string
  status?: number
}

export const hallApi = {
  getHallsList: (params: HallQuery = {}) => {
    return request.get<PageResult<Hall>>('/v1/halls', { params })
  },

  getHallById: (id: number) => {
    return request.get<Hall>(`/v1/halls/${id}`)
  },

  getHallsByCinemaId: (cinemaId: number) => {
    return request.get<Hall[]>(`/v1/halls/cinema/${cinemaId}`)
  },

  addHall: (data: Partial<Hall>) => {
    return request.post<Hall>('/v1/halls', data)
  },

  updateHall: (data: Partial<Hall>) => {
    return request.put<Hall>('/v1/halls', data)
  },

  deleteHall: (id: number) => {
    return request.delete(`/v1/halls/${id}`)
  },

  updateHallStatus: (id: number, status: number) => {
    return request.put(`/v1/halls/${id}/status`, null, { params: { status } })
  },

  generateSeats: (id: number) => {
    return request.post(`/v1/halls/${id}/seats/generate`)
  },

  regenerateSeats: (id: number) => {
    return request.post(`/v1/halls/${id}/seats/regenerate`)
  },

  checkSeatsStatus: (id: number) => {
    return request.get<boolean>(`/v1/halls/${id}/seats/status`)
  }
}
