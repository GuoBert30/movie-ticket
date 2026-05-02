import { defineStore } from 'pinia'
import { ref } from 'vue'

interface HotKeyword {
  keyword: string
  isHot?: boolean
}

export const useSearchStore = defineStore('search', () => {
  const history = ref<string[]>([])
  const hotKeywords = ref<HotKeyword[]>([
    { keyword: '热门电影', isHot: true },
    { keyword: '科幻', isHot: false },
    { keyword: '动作片', isHot: true },
    { keyword: '喜剧', isHot: false },
    { keyword: '爱情', isHot: false },
    { keyword: '悬疑', isHot: true },
    { keyword: '动画', isHot: false },
    { keyword: '恐怖', isHot: false }
  ])

  const maxHistory = 10

  const addHistory = (keyword: string) => {
    const index = history.value.indexOf(keyword)
    if (index !== -1) {
      history.value.splice(index, 1)
    }
    history.value.unshift(keyword)
    if (history.value.length > maxHistory) {
      history.value = history.value.slice(0, maxHistory)
    }
    saveToStorage()
  }

  const removeHistory = (index: number) => {
    history.value.splice(index, 1)
    saveToStorage()
  }

  const clearHistory = () => {
    history.value = []
    saveToStorage()
  }

  const saveToStorage = () => {
    localStorage.setItem('searchHistory', JSON.stringify(history.value))
  }

  const loadFromStorage = () => {
    const saved = localStorage.getItem('searchHistory')
    if (saved) {
      try {
        history.value = JSON.parse(saved)
      } catch (e) {
        history.value = []
      }
    }
  }

  const setHotKeywords = (keywords: HotKeyword[]) => {
    hotKeywords.value = keywords
  }

  return {
    history,
    hotKeywords,
    addHistory,
    removeHistory,
    clearHistory,
    loadFromStorage,
    setHotKeywords
  }
})
