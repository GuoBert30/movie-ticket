import request from '@/utils/request'
import { withCache } from '@/utils/cache'
import type { Film, FilmQuery, PageResult } from '@/types/film'

export const filmApi = {
  getFilmsList: (params: FilmQuery = {}) => {
    const cacheKey = `films_${JSON.stringify(params)}`
    return withCache(cacheKey, () => request.get<PageResult<Film>>('/films', { params }), 30000)
  },

  getFilmById: (id: number) => {
    const cacheKey = `film_${id}`
    return withCache(cacheKey, () => request.get<Film>(`/films/${id}`), 60000)
  },

  addFilm: (data: Partial<Film>) => {
    return request.post<Film>('/films', data)
  },

  updateFilm: (data: Partial<Film>) => {
    return request.put<Film>('/films', data)
  },

  deleteFilm: (id: number) => {
    return request.delete(`/films/${id}`)
  },

  updateFilmStatus: (id: number, status: number) => {
    return request.put(`/films/${id}/status`, null, { params: { status } })
  }
}
