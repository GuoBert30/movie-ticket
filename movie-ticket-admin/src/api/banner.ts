import request from '@/utils/request'
import type { Banner } from '@/types/banner'

export const bannerApi = {
  getAllBanners: (): Promise<Banner[]> => {
    return request.get('/v1/banners')
  },

  getBannerById: (id: number): Promise<Banner> => {
    return request.get(`/v1/banners/${id}`)
  },

  addBanner: (data: Partial<Banner>): Promise<Banner> => {
    return request.post('/v1/banners', data)
  },

  updateBanner: (data: Partial<Banner>): Promise<Banner> => {
    return request.put('/v1/banners', data)
  },

  deleteBanner: (id: number): Promise<void> => {
    return request.delete(`/v1/banners/${id}`)
  },

  updateBannerStatus: (id: number, status: number): Promise<void> => {
    return request.put(`/v1/banners/${id}/status`, null, { params: { status } })
  },

  updateBannerSort: (id: number, sort: number): Promise<void> => {
    return request.put(`/v1/banners/${id}/sort`, null, { params: { sort } })
  }
}
