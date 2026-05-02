import request from '@/utils/request'
import type { PageResult } from '@/types/film'

export interface Administrator {
  id?: number
  username: string
  password?: string
  realName?: string
  phone?: string
  email?: string
  role?: string
  status?: number
  lastLoginTime?: string
  createdTime?: string
  updatedTime?: string
}

export interface AdminLoginRequest {
  username: string
  password: string
}

export interface AdminLoginResponse {
  token: string
  admin: Administrator
}

export const adminApi = {
  login(data: AdminLoginRequest) {
    return request.post<AdminLoginResponse>('/v1/admin/administrators/login', data)
  },

  getAdminList(params?: {
    current?: number
    size?: number
    username?: string
    status?: number
  }) {
    return request.get<PageResult<Administrator>>('/v1/admin/administrators', { params })
  },

  getAdminById(id: number) {
    return request.get<Administrator>(`/v1/admin/administrators/${id}`)
  },

  getAllAdmins() {
    return request.get<Administrator[]>('/v1/admin/administrators/all')
  },

  addAdmin(data: Administrator) {
    return request.post<void>('/v1/admin/administrators', data)
  },

  updateAdmin(data: Administrator) {
    return request.put<void>('/v1/admin/administrators', data)
  },

  deleteAdmin(id: number) {
    return request.delete<void>(`/v1/admin/administrators/${id}`)
  },

  updateAdminStatus(id: number, status: number) {
    return request.put<void>(`/v1/admin/administrators/${id}/status`, null, {
      params: { status }
    })
  }
}
