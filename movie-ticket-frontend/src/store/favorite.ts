import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

interface FavoriteFilm {
  id: number
  title: string
  posterUrl: string
  rating?: number
  type?: string
  duration?: number
  addedAt: number
}

export const useFavoriteStore = defineStore('favorite', () => {
  const favorites = ref<FavoriteFilm[]>([])

  const favoriteIds = computed(() => favorites.value.map(f => f.id))

  const total = computed(() => favorites.value.length)

  const isFavorite = (filmId: number) => {
    return favoriteIds.value.includes(filmId)
  }

  const addFavorite = (film: Omit<FavoriteFilm, 'addedAt'>) => {
    if (!isFavorite(film.id)) {
      favorites.value.unshift({
        ...film,
        addedAt: Date.now()
      })
      saveToStorage()
      return true
    }
    return false
  }

  const removeFavorite = (filmId: number) => {
    const index = favorites.value.findIndex(f => f.id === filmId)
    if (index !== -1) {
      favorites.value.splice(index, 1)
      saveToStorage()
      return true
    }
    return false
  }

  const toggleFavorite = (film: Omit<FavoriteFilm, 'addedAt'>) => {
    if (isFavorite(film.id)) {
      removeFavorite(film.id)
      return false
    } else {
      addFavorite(film)
      return true
    }
  }

  const clearFavorites = () => {
    favorites.value = []
    saveToStorage()
  }

  const saveToStorage = () => {
    const userId = getCurrentUserId()
    if (userId) {
      localStorage.setItem(`favorites_${userId}`, JSON.stringify(favorites.value))
    }
  }

  const loadFromStorage = () => {
    const userId = getCurrentUserId()
    if (userId) {
      const saved = localStorage.getItem(`favorites_${userId}`)
      if (saved) {
        try {
          favorites.value = JSON.parse(saved)
        } catch (e) {
          favorites.value = []
        }
      } else {
        favorites.value = []
      }
    } else {
      favorites.value = []
    }
  }

  const getCurrentUserId = () => {
    const userStr = localStorage.getItem('user')
    if (userStr) {
      try {
        const user = JSON.parse(userStr)
        return user.id
      } catch (e) {
        return null
      }
    }
    return null
  }

  return {
    favorites,
    favoriteIds,
    total,
    isFavorite,
    addFavorite,
    removeFavorite,
    toggleFavorite,
    clearFavorites,
    loadFromStorage
  }
})
