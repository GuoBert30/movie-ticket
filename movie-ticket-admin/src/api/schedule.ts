import request from '@/utils/request'
import type { PageResult } from '@/types/film'

export interface Schedule {
  id?: number
  cinemaId?: number
  hallId?: number
  filmId?: number
  startTime?: string
  endTime?: string
  price?: number
  bookedSeats?: number
  remainingSeats?: number
  totalSeats?: number
  status?: number
  createdTime?: string
  updatedTime?: string
}

export interface ScheduleQuery {
  current?: number
  size?: number
  cinemaId?: number
  hallId?: number
  filmId?: number
  date?: string
  status?: number
}

export const scheduleApi = {
  getSchedulesList: (params: ScheduleQuery = {}) => {
    return request.get<PageResult<Schedule>>('/v1/schedules', { params })
  },

  getScheduleById: (id: number) => {
    return request.get<Schedule>(`/v1/schedules/${id}`)
  },

  addSchedule: (data: Schedule) => {
    return request.post<void>('/v1/schedules', data)
  },

  updateSchedule: (data: Schedule) => {
    return request.put<void>('/v1/schedules', data)
  },

  deleteSchedule: (id: number) => {
    return request.delete<void>(`/v1/schedules/${id}`)
  },

  updateScheduleStatus: (id: number, status: number) => {
    return request.put<void>(`/v1/schedules/${id}/status`, null, {
      params: { status }
    })
  }
}
