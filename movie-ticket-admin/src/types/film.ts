export interface Film {
  id?: number
  title: string
  originalTitle?: string
  director?: string
  actors?: string
  type?: string
  duration?: number
  releaseDate?: string
  country?: string
  language?: string
  posterUrl?: string
  coverUrl?: string
  trailerUrl?: string
  description?: string
  rating?: number
  status?: number
  createdTime?: string
  updatedTime?: string
}

export interface FilmQuery {
  page?: number
  size?: number
  title?: string
  type?: string
  status?: number
  year?: number
  country?: string
}

export interface PageResult<T> {
  total: number
  pages: number
  list: T[]
}

export const FILM_STATUS = {
  OFFLINE: 0,
  SHOWING: 1,
  COMING: 2
} as const

export const FILM_STATUS_TEXT: Record<number, string> = {
  [FILM_STATUS.OFFLINE]: '下架',
  [FILM_STATUS.SHOWING]: '上映中',
  [FILM_STATUS.COMING]: '即将上映'
}

export const FILM_TYPES = [
  '动作', '喜剧', '爱情', '科幻', '悬疑', '恐怖', '动画', '纪录片',
  '剧情', '冒险', '奇幻', '犯罪', '战争', '历史', '传记', '音乐',
  '家庭', '运动', '西部', '惊悚'
] as const

export const COUNTRIES = [
  '中国大陆', '中国香港', '中国台湾', '美国', '日本', '韩国',
  '英国', '法国', '德国', '印度', '泰国', '其他'
] as const

export const LANGUAGES = [
  '普通话', '粤语', '英语', '日语', '韩语', '法语', '德语',
  '西班牙语', '印地语', '泰语', '其他'
] as const
