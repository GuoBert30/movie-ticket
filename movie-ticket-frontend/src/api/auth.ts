import request from '@/utils/request'

export interface LoginRequest {
  username: string
  password: string
}

export interface RegisterRequest {
  username: string
  password: string
  phone?: string
  email?: string
  nickname?: string
}

export interface LoginResponse {
  id: number
  username: string
  nickname: string
  token: string
  expireTime: number
}

export const authApi = {
  login: (data: LoginRequest) => {
    return request.post<LoginResponse>('/auth/login', data)
  },

  register: (data: RegisterRequest) => {
    return request.post<LoginResponse>('/auth/register', data)
  },

  logout: () => {
    return request.post('/auth/logout')
  },

  refreshToken: () => {
    return request.post<{ token: string; expireTime: number }>('/auth/refresh')
  }
}
