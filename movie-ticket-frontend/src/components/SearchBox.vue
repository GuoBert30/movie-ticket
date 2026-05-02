<template>
  <div class="search-box" ref="searchBoxRef">
    <el-input
      v-model="keyword"
      :placeholder="placeholder"
      :prefix-icon="Search"
      clearable
      @keyup.enter="handleSearch"
      @focus="handleFocus"
      @input="handleInput"
    >
      <template #suffix>
        <el-icon class="search-icon" @click="handleSearch">
          <Search />
        </el-icon>
      </template>
    </el-input>

    <Transition name="slide">
      <div v-show="showDropdown" class="search-dropdown">
        <div v-if="keyword && suggestions.length > 0" class="suggestion-section">
          <div class="section-title">搜索建议</div>
          <div
            v-for="item in suggestions"
            :key="item.id"
            class="suggestion-item"
            @click="handleSelectSuggestion(item)"
          >
            <el-icon><VideoCamera /></el-icon>
            <span class="suggestion-text" v-html="highlightKeyword(item.title)"></span>
            <el-tag size="small" type="info">{{ item.type }}</el-tag>
          </div>
        </div>

        <div v-if="showHistory" class="history-section">
          <div class="section-header">
            <span class="section-title">搜索历史</span>
            <el-button type="danger" link size="small" @click="clearHistory">
              <el-icon><Delete /></el-icon>
              清空
            </el-button>
          </div>
          <div class="history-tags">
            <el-tag
              v-for="(item, index) in searchHistory"
              :key="index"
              class="history-tag"
              closable
              @click="handleHistoryClick(item)"
              @close="removeHistory(index)"
            >
              {{ item }}
            </el-tag>
          </div>
        </div>

        <div v-if="hotKeywords.length > 0" class="hot-section">
          <div class="section-title">
            <el-icon><TrendCharts /></el-icon>
            热门搜索
          </div>
          <div class="hot-list">
            <div
              v-for="(item, index) in hotKeywords"
              :key="index"
              class="hot-item"
              @click="handleHotClick(item)"
            >
              <span class="hot-rank" :class="{ 'top-three': index < 3 }">{{ index + 1 }}</span>
              <span class="hot-text">{{ item.keyword }}</span>
              <el-tag v-if="item.isHot" type="danger" size="small" effect="dark" class="hot-badge"
                >热</el-tag
              >
            </div>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { Search, VideoCamera, Delete, TrendCharts } from '@element-plus/icons-vue'
import { useSearchStore } from '@/store/search'

interface Suggestion {
  id: number
  title: string
  type: string
}

interface Props {
  placeholder?: string
  maxHistory?: number
}

const props = withDefaults(defineProps<Props>(), {
  placeholder: '搜索影片或影院',
  maxHistory: 10
})

const emit = defineEmits<{
  (e: 'search', keyword: string): void
  (e: 'select', item: Suggestion): void
}>()

const searchStore = useSearchStore()
const keyword = ref('')
const showDropdown = ref(false)
const searchBoxRef = ref<HTMLElement | null>(null)
const suggestions = ref<Suggestion[]>([])

const searchHistory = computed(() => searchStore.history)
const hotKeywords = computed(() => searchStore.hotKeywords)

const showHistory = computed(() => !keyword.value && searchHistory.value.length > 0)

const handleFocus = () => {
  showDropdown.value = true
}

const handleInput = () => {
  if (keyword.value.trim()) {
    fetchSuggestions()
  } else {
    suggestions.value = []
  }
}

const fetchSuggestions = async () => {
  try {
    const { filmApi } = await import('@/api')
    const res = await filmApi.getList({ keyword: keyword.value, page: 1, size: 5 })
    suggestions.value = (res.records || res.list || []).map((film: any) => ({
      id: film.id,
      title: film.title,
      type: film.type || '电影'
    }))
  } catch (error) {
    console.error('获取搜索建议失败:', error)
    suggestions.value = []
  }
}

const highlightKeyword = (text: string) => {
  if (!keyword.value) return text
  const regex = new RegExp(`(${keyword.value})`, 'gi')
  return text.replace(regex, '<span class="highlight">$1</span>')
}

const handleSearch = () => {
  if (keyword.value.trim()) {
    searchStore.addHistory(keyword.value.trim())
    showDropdown.value = false
    emit('search', keyword.value.trim())
  }
}

const handleSelectSuggestion = (item: Suggestion) => {
  keyword.value = item.title
  searchStore.addHistory(item.title)
  showDropdown.value = false
  emit('select', item)
}

const handleHistoryClick = (item: string) => {
  keyword.value = item
  showDropdown.value = false
  emit('search', item)
}

const handleHotClick = (item: { keyword: string }) => {
  keyword.value = item.keyword
  searchStore.addHistory(item.keyword)
  showDropdown.value = false
  emit('search', item.keyword)
}

const removeHistory = (index: number) => {
  searchStore.removeHistory(index)
}

const clearHistory = () => {
  searchStore.clearHistory()
}

const handleClickOutside = (event: MouseEvent) => {
  if (searchBoxRef.value && !searchBoxRef.value.contains(event.target as Node)) {
    showDropdown.value = false
  }
}

onMounted(() => {
  document.addEventListener('click', handleClickOutside)
  searchStore.loadFromStorage()
})

onUnmounted(() => {
  document.removeEventListener('click', handleClickOutside)
})

defineExpose({
  keyword,
  focus: () => {
    showDropdown.value = true
  }
})
</script>

<style scoped lang="scss">
@import '@/styles/variables.scss';

.search-box {
  position: relative;
  width: 100%;

  .search-icon {
    cursor: pointer;
    transition: color 0.3s;

    &:hover {
      color: $primary-color;
    }
  }

  .search-dropdown {
    position: absolute;
    top: calc(100% + 8px);
    left: 0;
    right: 0;
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 4px 16px rgba(0, 0, 0, 0.12);
    z-index: 100;
    padding: 12px 0;
    max-height: 400px;
    overflow-y: auto;

    .section-title {
      font-size: 13px;
      color: $text-secondary;
      padding: 8px 16px;
      display: flex;
      align-items: center;
      gap: 4px;
    }

    .section-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      padding: 0 16px;
      margin-bottom: 8px;

      .section-title {
        padding: 0;
      }
    }

    .suggestion-section {
      .suggestion-item {
        display: flex;
        align-items: center;
        gap: 8px;
        padding: 10px 16px;
        cursor: pointer;
        transition: background 0.2s;

        &:hover {
          background: #f5f7fa;
        }

        .suggestion-text {
          flex: 1;
          font-size: 14px;
          color: $text-primary;

          :deep(.highlight) {
            color: $primary-color;
            font-weight: bold;
          }
        }
      }
    }

    .history-section {
      padding: 8px 0;
      border-bottom: 1px solid #eee;

      .history-tags {
        padding: 0 16px;
        display: flex;
        flex-wrap: wrap;
        gap: 8px;

        .history-tag {
          cursor: pointer;
          transition: all 0.2s;

          &:hover {
            background: $primary-color;
            color: #fff;
            border-color: $primary-color;
          }
        }
      }
    }

    .hot-section {
      .hot-list {
        .hot-item {
          display: flex;
          align-items: center;
          gap: 12px;
          padding: 10px 16px;
          cursor: pointer;
          transition: background 0.2s;

          &:hover {
            background: #f5f7fa;
          }

          .hot-rank {
            width: 20px;
            height: 20px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 12px;
            font-weight: bold;
            color: $text-secondary;
            background: #f0f0f0;
            border-radius: 4px;

            &.top-three {
              background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
              color: #fff;
            }
          }

          .hot-text {
            flex: 1;
            font-size: 14px;
            color: $text-primary;
          }

          .hot-badge {
            font-size: 10px;
          }
        }
      }
    }
  }
}

.slide-enter-active,
.slide-leave-active {
  transition: all 0.2s ease;
}

.slide-enter-from,
.slide-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
</style>
