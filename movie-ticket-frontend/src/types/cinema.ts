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
  imageUrl?: string
  status: number
  createdTime?: string
  updatedTime?: string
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
