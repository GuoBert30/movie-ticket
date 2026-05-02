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

export interface UpdateUserRequest {
  nickname?: string
  avatar?: string
  gender?: number
  birthDate?: string
}

export interface ChangePasswordRequest {
  oldPassword: string
  newPassword: string
}

export interface UserListParams {
  current?: number
  size?: number
  username?: string
  phone?: string
  status?: number
}

export const userApi = {
  getMe: () => {
    return request.get<User>('/users/me')
  },

  updateMe: (data: UpdateUserRequest) => {
    return request.put<User>('/users/me', data)
  },

  changePassword: (data: ChangePasswordRequest) => {
    return request.put('/users/password', data)
  },

  uploadAvatar: (file: File) => {
    const formData = new FormData()
    formData.append('file', file)
    return request.post<{ url: string }>('/upload/avatar', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  },

  getUserList: (params: UserListParams) => {
    return request.get<PageResult<User>>('/users/admin/list', { params })
  },

  updateUserStatus: (id: number, status: number) => {
    return request.put<void>(`/users/admin/${id}/status`, null, {
      params: { status }
    })
  },

  deleteUser: (id: number) => {
    return request.delete<void>(`/users/admin/${id}`)
  }
}
