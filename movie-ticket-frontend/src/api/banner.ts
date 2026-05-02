import request from '@/utils/request'
import { withCache } from '@/utils/cache'
import type { Banner } from '@/types/banner'

export const bannerApi = {
  getActiveBanners: () => {
    return withCache('banners_active', () => request.get<Banner[]>('/banners/active'), 60000)
  },

  getAllBanners: () => {
    return request.get<Banner[]>('/banners')
  },

  getBannerById: (id: number) => {
    return request.get<Banner>(`/banners/${id}`)
  },

  addBanner: (data: Partial<Banner>) => {
    return request.post<Banner>('/banners', data)
  },

  updateBanner: (data: Partial<Banner>) => {
    return request.put<Banner>('/banners', data)
  },

  deleteBanner: (id: number) => {
    return request.delete(`/banners/${id}`)
  },

  updateBannerStatus: (id: number, status: number) => {
    return request.put(`/banners/${id}/status`, null, { params: { status } })
  },

  updateBannerSort: (id: number, sort: number) => {
    return request.put(`/banners/${id}/sort`, null, { params: { sort } })
  }
}
