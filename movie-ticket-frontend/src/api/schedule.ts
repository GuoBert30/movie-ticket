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
  filmTitle?: string
  filmPoster?: string
  filmType?: string
  filmDuration?: number
  filmDirector?: string
  filmActors?: string
  filmRating?: number
  filmReleaseDate?: string
  cinemaName?: string
  cinemaAddress?: string
  hallName?: string
  hallType?: string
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
    return request.get<PageResult<Schedule>>('/schedules', { params })
  },

  getScheduleById: (id: number) => {
    return request.get<Schedule>(`/schedules/${id}`)
  },

  getDetail: (id: number) => {
    return request.get<Schedule>(`/schedules/${id}`)
  },

  addSchedule: (data: Schedule) => {
    return request.post<void>('/schedules', data)
  },

  updateSchedule: (data: Schedule) => {
    return request.put<void>('/schedules', data)
  },

  deleteSchedule: (id: number) => {
    return request.delete<void>(`/schedules/${id}`)
  },

  updateScheduleStatus: (id: number, status: number) => {
    return request.put<void>(`/schedules/${id}/status`, null, {
      params: { status }
    })
  }
}
