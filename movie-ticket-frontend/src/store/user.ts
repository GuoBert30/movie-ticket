import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export interface User {
  id: number
  username: string
  nickname: string
  phone?: string
  email?: string
  avatar?: string
  gender?: number
  birthDate?: string
}

export const useUserStore = defineStore('user', () => {
  const token = ref<string>('')
  const user = ref<User | null>(null)

  const isLogin = computed(() => !!token.value)

  const setToken = (newToken: string) => {
    token.value = newToken
    localStorage.setItem('token', newToken)
  }

  const setUser = (newUser: User) => {
    user.value = newUser
    const userForStorage = { ...newUser }
    if (userForStorage.avatar && userForStorage.avatar.startsWith('data:')) {
      delete userForStorage.avatar
    }
    try {
      localStorage.setItem('user', JSON.stringify(userForStorage))
    } catch (e) {
      localStorage.setItem('user', JSON.stringify({ ...userForStorage, avatar: undefined }))
    }
  }

  const logout = () => {
    token.value = ''
    user.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('user')
    localStorage.removeItem('rememberMe')
  }

  const loadFromStorage = () => {
    const savedToken = localStorage.getItem('token')
    const savedUser = localStorage.getItem('user')
    if (savedToken) token.value = savedToken
    if (savedUser) {
      const parsedUser = JSON.parse(savedUser)
      user.value = parsedUser
    }
  }

  const updateAvatar = (avatarUrl: string) => {
    if (user.value) {
      user.value = { ...user.value, avatar: avatarUrl }
    }
  }

  const refreshToken = async () => {
    try {
      const { authApi } = await import('@/api')
      const res = await authApi.refreshToken()
      setToken(res.token)
      return true
    } catch (error) {
      logout()
      return false
    }
  }

  const checkTokenExpiry = () => {
    if (!token.value) return false

    try {
      const payload = JSON.parse(atob(token.value.split('.')[1]))
      const exp = payload.exp * 1000
      const now = Date.now()

      if (now >= exp) {
        logout()
        return false
      }

      const timeUntilExpiry = exp - now
      const fiveMinutes = 5 * 60 * 1000

      if (timeUntilExpiry < fiveMinutes && timeUntilExpiry > 0) {
        refreshToken()
      }

      return true
    } catch (error) {
      logout()
      return false
    }
  }

  return {
    token,
    user,
    isLogin,
    setToken,
    setUser,
    updateAvatar,
    logout,
    loadFromStorage,
    refreshToken,
    checkTokenExpiry
  }
})
