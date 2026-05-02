export interface Banner {
  id?: number
  title: string
  description?: string
  imageUrl: string
  linkUrl?: string
  filmId?: number
  sort?: number
  status?: number
  createdTime?: string
  updatedTime?: string
}

export const BANNER_STATUS = {
  DISABLED: 0,
  ENABLED: 1
} as const

export const BANNER_STATUS_TEXT: Record<number, string> = {
  [BANNER_STATUS.DISABLED]: '已禁用',
  [BANNER_STATUS.ENABLED]: '已启用'
}
