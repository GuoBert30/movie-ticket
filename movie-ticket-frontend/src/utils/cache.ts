interface CacheItem<T> {
  data: T
  timestamp: number
  expire: number
}

class RequestCache {
  private cache: Map<string, CacheItem<any>> = new Map()
  private defaultExpire: number = 5 * 60 * 1000

  set<T>(key: string, data: T, expire?: number): void {
    const cacheItem: CacheItem<T> = {
      data,
      timestamp: Date.now(),
      expire: expire || this.defaultExpire
    }
    this.cache.set(key, cacheItem)
  }

  get<T>(key: string): T | null {
    const cacheItem = this.cache.get(key)

    if (!cacheItem) {
      return null
    }

    const now = Date.now()
    if (now - cacheItem.timestamp > cacheItem.expire) {
      this.cache.delete(key)
      return null
    }

    return cacheItem.data
  }

  has(key: string): boolean {
    return this.cache.has(key) && this.get(key) !== null
  }

  delete(key: string): void {
    this.cache.delete(key)
  }

  clear(): void {
    this.cache.clear()
  }

  clearExpired(): void {
    const now = Date.now()
    this.cache.forEach((item, key) => {
      if (now - item.timestamp > item.expire) {
        this.cache.delete(key)
      }
    })
  }
}

export const requestCache = new RequestCache()

export const withCache = <T>(
  key: string,
  fetchFn: () => Promise<T>,
  expire?: number
): Promise<T> => {
  const cachedData = requestCache.get<T>(key)

  if (cachedData !== null) {
    return Promise.resolve(cachedData)
  }

  return fetchFn().then(data => {
    requestCache.set(key, data, expire)
    return data
  })
}

export const clearCache = (key?: string) => {
  if (key) {
    requestCache.delete(key)
  } else {
    requestCache.clear()
  }
}
