import request from '@/utils/request'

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
  city?: string
  district?: string
  status?: number
}

export interface PageResult<T> {
  total: number
  pages: number
  list: T[]
}

export const cinemaApi = {
  getCinemasList: (params: CinemaQuery = {}) => {
    return request.get<PageResult<Cinema>>('/cinemas', { params })
  },

  getCinemaById: (id: number) => {
    return request.get<Cinema>(`/cinemas/${id}`)
  },

  addCinema: (data: Partial<Cinema>) => {
    return request.post<Cinema>('/cinemas', data)
  },

  updateCinema: (data: Partial<Cinema>) => {
    return request.put<Cinema>('/cinemas', data)
  },

  deleteCinema: (id: number) => {
    return request.delete(`/cinemas/${id}`)
  },

  updateCinemaStatus: (id: number, status: number) => {
    return request.put(`/cinemas/${id}/status`, null, { params: { status } })
  },

  getCities: () => {
    return request.get<string[]>('/cinemas/cities')
  },

  getDistrictsByCity: (city: string) => {
    return request.get<string[]>('/cinemas/districts', { params: { city } })
  }
}
