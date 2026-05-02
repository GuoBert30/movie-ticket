import request from '@/utils/request'
import type { PageResult } from '@/types/film'

export interface User {
  id: number
  username: string
  phone?: string
  email?: string
  nickname?: string
  avatar?: string
  gender?: number
  birthDate?: string
  status?: number
  lastLoginTime?: string
  createdTime?: string
  updatedTime?: string
}

export interface UserListParams {
  current?: number
  size?: number
  username?: string
  phone?: string
  status?: number
}

export interface UserStatusStats {
  normalCount: number
  disabledCount: number
  neverLoginCount: number
  totalCount: number
}

export const userApi = {
  getUserList: (params: UserListParams) => {
    return request.get<PageResult<User>>('/v1/users/admin/list', { params })
  },

  updateUserStatus: (id: number, status: number) => {
    return request.put<void>(`/v1/users/admin/${id}/status`, null, {
      params: { status }
    })
  },

  deleteUser: (id: number) => {
    return request.delete<void>(`/v1/users/admin/${id}`)
  },

  getUserStatusStats: () => {
    return request.get<UserStatusStats>('/v1/users/admin/stats')
  }
}
