import request from '@/utils/request'
import type { PageResult } from '@/types/film'

export interface SystemConfig {
  id?: number
  key: string
  value: string
  description?: string
  type?: string
  status?: number
  createdTime?: string
  updatedTime?: string
}

export const systemConfigApi = {
  getConfigList(params?: { current?: number; size?: number; key?: string; status?: number }) {
    return request.get<PageResult<SystemConfig>>('/system/configs', { params })
  },

  getConfigById(id: number) {
    return request.get<SystemConfig>(`/system/configs/${id}`)
  },

  getConfigByKey(key: string) {
    return request.get<SystemConfig>(`/system/configs/key/${key}`)
  },

  getAllConfigs() {
    return request.get<SystemConfig[]>('/system/configs/all')
  },

  getConfigValue(key: string) {
    return request.get<string>(`/system/configs/value/${key}`)
  },

  addConfig(data: SystemConfig) {
    return request.post<void>('/system/configs', data)
  },

  updateConfig(data: SystemConfig) {
    return request.put<void>('/system/configs', data)
  },

  updateConfigValue(key: string, value: string) {
    return request.put<void>('/system/configs/value', null, {
      params: { key, value }
    })
  },

  deleteConfig(id: number) {
    return request.delete<void>(`/system/configs/${id}`)
  },

  updateConfigStatus(id: number, status: number) {
    return request.put<void>(`/system/configs/${id}/status`, null, {
      params: { status }
    })
  }
}
