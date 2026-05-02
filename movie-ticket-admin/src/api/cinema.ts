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

export interface Cinema {
  id: number
  name: string
  address: string
  phone?: string
  city: string
  district?: string
  longitude?: number
  latitude?: number
  facilities?: string
  description?: string
  hallCount?: number
  status: number
  createdTime?: string
  updatedTime?: string
  halls?: Hall[]
}

export interface CinemaQuery {
  page?: number
  size?: number
  name?: string
  city?: string
  district?: string
  status?: number
}

export const cinemaApi = {
  getCinemasList: (params: CinemaQuery = {}) => {
    return request.get<PageResult<Cinema>>('/v1/cinemas', { params })
  },

  getCinemaById: (id: number) => {
    return request.get<Cinema>(`/v1/cinemas/${id}`)
  },

  addCinema: (data: Partial<Cinema>) => {
    return request.post<Cinema>('/v1/cinemas', data)
  },

  updateCinema: (data: Partial<Cinema>) => {
    return request.put<Cinema>('/v1/cinemas', data)
  },

  deleteCinema: (id: number) => {
    return request.delete(`/v1/cinemas/${id}`)
  },

  updateCinemaStatus: (id: number, status: number) => {
    return request.put(`/v1/cinemas/${id}/status`, null, { params: { status } })
  }
}
