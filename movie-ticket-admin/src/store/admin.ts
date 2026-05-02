import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import type { Administrator } from '@/api/admin'

export const useAdminStore = defineStore('admin', () => {
  const token = ref<string>('')
  const admin = ref<Administrator | null>(null)

  const isLogin = computed(() => !!token.value)

  const setToken = (newToken: string) => {
    token.value = newToken
    localStorage.setItem('adminToken', newToken)
  }

  const setAdmin = (newAdmin: Administrator) => {
    admin.value = newAdmin
    localStorage.setItem('admin', JSON.stringify(newAdmin))
  }

  const logout = () => {
    token.value = ''
    admin.value = null
    localStorage.removeItem('adminToken')
    localStorage.removeItem('admin')
  }

  const loadFromStorage = () => {
    const savedToken = localStorage.getItem('adminToken')
    const savedAdmin = localStorage.getItem('admin')
    if (savedToken) token.value = savedToken
    if (savedAdmin) admin.value = JSON.parse(savedAdmin)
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
      
      return true
    } catch (error) {
      logout()
      return false
    }
  }

  return {
    token,
    admin,
    isLogin,
    setToken,
    setAdmin,
    logout,
    loadFromStorage,
    checkTokenExpiry
  }
})
