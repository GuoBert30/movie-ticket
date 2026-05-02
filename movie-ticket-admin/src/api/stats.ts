import request from '@/utils/request'

export interface DashboardStats {
  filmCount: number
  cinemaCount: number
  orderCount: number
  userCount: number
  todayOrderCount: number
  todayBoxOffice: number
  weekOrderCount: number
  weekBoxOffice: number
  orderGrowthRate: number
  userGrowthRate: number
}

export interface OrderTrend {
  date: string
  orderCount: number
  boxOffice: number
  ticketCount: number
}

export interface CinemaBoxOffice {
  cinemaId: number
  cinemaName: string
  orderCount: number
  boxOffice: number
  rank: number
}

export interface FilmTypeStats {
  typeName: string
  filmCount: number
  percentage: number
}

export interface RecentOrder {
  id: number
  orderNo: string
  filmName: string
  cinemaName: string
  hallName: string
  startTime: string
  paymentAmount: number
  status: number
  seatCode: string
  paymentTime: string
  username: string
}

export interface HotFilm {
  id: number
  title: string
  posterUrl: string
  rating: number
  orderCount: number
  boxOffice: number
  rank: number
}

export const statsApi = {
  getDashboardStats() {
    return request.get<DashboardStats>('/v1/stats/dashboard')
  },

  getOrderTrend(days: number = 7) {
    return request.get<OrderTrend[]>('/v1/stats/order-trend', { params: { days } })
  },

  getOrderTrendByDateRange(startDate: string, endDate: string) {
    return request.get<OrderTrend[]>('/v1/stats/order-trend', { params: { startDate, endDate } })
  },

  getCinemaBoxOfficeRank(startDate?: string, endDate?: string, limit: number = 5) {
    const params: Record<string, any> = { limit }
    if (startDate) params.startDate = startDate
    if (endDate) params.endDate = endDate
    return request.get<CinemaBoxOffice[]>('/v1/stats/cinema-rank', { params })
  },

  getFilmTypeStats() {
    return request.get<FilmTypeStats[]>('/v1/stats/film-types')
  },

  getRecentOrders(limit: number = 5) {
    return request.get<RecentOrder[]>('/v1/stats/recent-orders', { params: { limit } })
  },

  getHotFilms(limit: number = 5) {
    return request.get<HotFilm[]>('/v1/stats/hot-films', { params: { limit } })
  }
}
