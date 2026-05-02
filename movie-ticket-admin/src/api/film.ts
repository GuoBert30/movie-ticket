import request from '@/utils/request'
import type { Film, FilmQuery, PageResult } from '@/types/film'

export const filmApi = {
  getFilmsList: (params: FilmQuery = {}): Promise<PageResult<Film>> => {
    return request.get('/v1/films', { params })
  },

  getFilmById: (id: number): Promise<Film> => {
    return request.get(`/v1/films/${id}`)
  },

  addFilm: (data: Partial<Film>): Promise<Film> => {
    return request.post('/v1/films', data)
  },

  updateFilm: (data: Partial<Film>): Promise<Film> => {
    return request.put('/v1/films', data)
  },

  deleteFilm: (id: number): Promise<void> => {
    return request.delete(`/v1/films/${id}`)
  },

  updateFilmStatus: (id: number, status: number): Promise<void> => {
    return request.put(`/v1/films/${id}/status`, null, { params: { status } })
  },

  batchDeleteFilms: (ids: number[]): Promise<void> => {
    return request.delete('/v1/films/batch', { data: { ids } })
  },

  batchUpdateStatus: (ids: number[], status: number): Promise<void> => {
    return request.put('/v1/films/batch/status', { ids, status })
  },

  exportFilms: (params: FilmQuery = {}): Promise<Blob> => {
    return request.get('/v1/films/export', {
      params,
      responseType: 'blob'
    })
  },

  importFilms: (file: File): Promise<{ count: number }> => {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/v1/films/import', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },

  getFilmTemplate: (): Promise<Blob> => {
    return request.get('/v1/films/template', {
      responseType: 'blob'
    })
  }
}
