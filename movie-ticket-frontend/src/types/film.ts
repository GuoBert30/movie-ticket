export interface Film {
  id: number
  title: string
  originalTitle?: string
  director?: string
  actors?: string
  type?: string
  duration?: number
  releaseDate?: string
  country?: string
  language?: string
  posterUrl?: string
  coverUrl?: string
  trailerUrl?: string
  description?: string
  rating?: number
  playCount?: number
  status: number
  createdTime?: string
  updatedTime?: string
}

export interface FilmQuery {
  page?: number
  size?: number
  status?: number
  type?: string
  year?: number | string
  country?: string
  keyword?: string
}

export interface PageResult<T> {
  total: number
  pages: number
  list: T[]
}
