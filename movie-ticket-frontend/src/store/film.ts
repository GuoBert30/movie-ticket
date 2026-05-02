import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { Film, FilmQuery } from '@/types/film'
import { filmApi } from '@/api/film'

export const useFilmStore = defineStore('film', () => {
  const films = ref<Film[]>([])
  const currentFilm = ref<Film | null>(null)
  const loading = ref(false)
  const total = ref(0)

  const fetchFilms = async (params: FilmQuery = {}) => {
    loading.value = true
    try {
      const res = await filmApi.getFilmsList(params)
      films.value = res.list || []
      total.value = res.total || 0
    } finally {
      loading.value = false
    }
  }

  const fetchFilmDetail = async (id: number) => {
    loading.value = true
    try {
      const res = await filmApi.getFilmById(id)
      currentFilm.value = res
    } finally {
      loading.value = false
    }
  }

  const setCurrentFilm = (film: Film | null) => {
    currentFilm.value = film
  }

  return {
    films,
    currentFilm,
    loading,
    total,
    fetchFilms,
    fetchFilmDetail,
    setCurrentFilm
  }
})
