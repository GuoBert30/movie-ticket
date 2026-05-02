<template>
  <div class="film-list">
    <div class="filter-section">
      <el-card>
        <el-form :inline="true" :model="queryParams" class="filter-form">
          <el-form-item label="影片类型">
            <el-select
              v-model="queryParams.type"
              placeholder="全部类型"
              clearable
              @change="handleSearch"
            >
              <el-option label="全部" value="" />
              <el-option label="动作" value="动作" />
              <el-option label="喜剧" value="喜剧" />
              <el-option label="爱情" value="爱情" />
              <el-option label="科幻" value="科幻" />
              <el-option label="恐怖" value="恐怖" />
              <el-option label="悬疑" value="悬疑" />
              <el-option label="动画" value="动画" />
              <el-option label="纪录片" value="纪录片" />
              <el-option label="战争" value="战争" />
              <el-option label="犯罪" value="犯罪" />
            </el-select>
          </el-form-item>
          <el-form-item label="上映年份">
            <el-select
              v-model="queryParams.year"
              placeholder="全部年份"
              clearable
              @change="handleSearch"
            >
              <el-option label="全部" value="" />
              <el-option v-for="year in years" :key="year" :label="year" :value="year" />
            </el-select>
          </el-form-item>
          <el-form-item label="国家/地区">
            <el-select
              v-model="queryParams.country"
              placeholder="全部地区"
              clearable
              @change="handleSearch"
            >
              <el-option label="全部" value="" />
              <el-option label="中国" value="中国" />
              <el-option label="美国" value="美国" />
              <el-option label="日本" value="日本" />
              <el-option label="韩国" value="韩国" />
              <el-option label="英国" value="英国" />
              <el-option label="法国" value="法国" />
              <el-option label="德国" value="德国" />
              <el-option label="其他" value="其他" />
            </el-select>
          </el-form-item>
          <el-form-item label="影片状态">
            <el-select
              v-model="queryParams.status"
              placeholder="全部状态"
              clearable
              @change="handleSearch"
            >
              <el-option label="全部" :value="undefined" />
              <el-option label="上映中" :value="1" />
              <el-option label="即将上映" :value="2" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>

    <Skeleton v-if="loading" type="film-list" :count="12" />

    <div class="film-grid" v-else>
      <div class="film-card" v-for="film in filmList" :key="film.id" @click="handleFilmClick(film)">
        <div class="film-poster">
          <img v-lazy-load="film.posterUrl || '/placeholder.jpg'" :alt="film.title" />
          <div class="film-rating" v-if="film.rating">
            <el-icon><Star /></el-icon>
            <span>{{ film.rating.toFixed(1) }}</span>
          </div>
          <div class="film-status" :class="`status-${film.status}`">
            {{ getStatusText(film.status) }}
          </div>
          <div class="film-favorite" @click.stop="handleToggleFavorite(film)">
            <el-icon :class="{ 'is-favorite': isFavorite(film.id) }">
              <StarFilled v-if="isFavorite(film.id)" />
              <Star v-else />
            </el-icon>
          </div>
        </div>
        <div class="film-info">
          <h3 class="film-title" :title="film.title">{{ film.title }}</h3>
          <p class="film-meta">
            <span>{{ film.type }}</span>
            <span>{{ film.duration }}分钟</span>
          </p>
          <p class="film-detail">
            <span>{{ film.director }}</span>
            <span>{{ film.releaseDate }}</span>
          </p>
        </div>
      </div>
    </div>

    <div class="pagination-section" v-if="total > 0">
      <Pagination
        v-model:current="queryParams.page"
        v-model:pageSize="queryParams.size"
        :total="total"
        @change="handlePageChange"
      />
    </div>

    <el-empty v-if="!loading && filmList.length === 0" description="暂无影片数据" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Star, StarFilled } from '@element-plus/icons-vue'
import { useFilmStore } from '@/store/film'
import { useFavoriteStore } from '@/store/favorite'
import { Pagination, Skeleton } from '@/components'
import type { Film, FilmQuery } from '@/types/film'

const router = useRouter()
const route = useRoute()
const filmStore = useFilmStore()
const favoriteStore = useFavoriteStore()

const loading = ref(false)
const queryParams = ref<FilmQuery>({
  page: 1,
  size: 12,
  status: undefined,
  type: '',
  year: '',
  country: ''
})

const years = computed(() => {
  const currentYear = new Date().getFullYear()
  const years = []
  for (let i = currentYear; i >= currentYear - 10; i--) {
    years.push(i)
  }
  return years
})

const filmList = computed(() => filmStore.films)
const total = computed(() => filmStore.total)

const isFavorite = (filmId: number) => favoriteStore.isFavorite(filmId)

const handleToggleFavorite = (film: Film) => {
  const result = favoriteStore.toggleFavorite({
    id: film.id,
    title: film.title,
    posterUrl: film.posterUrl || '',
    rating: film.rating,
    type: film.type,
    duration: film.duration
  })
  ElMessage.success(result ? '收藏成功' : '已取消收藏')
}

const fetchFilms = async () => {
  loading.value = true
  try {
    await filmStore.fetchFilms(queryParams.value)
  } catch (error) {
    console.error('获取影片列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.value.page = 1
  fetchFilms()
}

const handleReset = () => {
  queryParams.value = {
    page: 1,
    size: 12,
    status: undefined,
    type: '',
    year: '',
    country: ''
  }
  fetchFilms()
}

const handlePageChange = (page: number, pageSize: number) => {
  queryParams.value.page = page
  queryParams.value.size = pageSize
  fetchFilms()
}

const handleFilmClick = (film: Film) => {
  router.push(`/films/${film.id}`)
}

const getStatusText = (status: number) => {
  const statusMap: Record<number, string> = {
    0: '已下架',
    1: '上映中',
    2: '即将上映'
  }
  return statusMap[status] || '未知'
}

watch(
  () => route.query,
  newQuery => {
    if (newQuery.status) {
      queryParams.value.status = Number(newQuery.status) as any
    }
    if (newQuery.type) {
      queryParams.value.type = newQuery.type as string
    }
    if (newQuery.keyword) {
      queryParams.value.keyword = newQuery.keyword as string
    }
    fetchFilms()
  },
  { immediate: true }
)

onMounted(() => {
  favoriteStore.loadFromStorage()
  if (!route.query.status && !route.query.type && !route.query.keyword) {
    fetchFilms()
  }
})
</script>

<style scoped lang="scss">
@import '@/styles/variables.scss';

.film-list {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;

  .filter-section {
    margin-bottom: 24px;

    .filter-form {
      display: flex;
      flex-wrap: wrap;
      align-items: flex-end;

      :deep(.el-form-item) {
        margin-bottom: 12px;
        margin-right: 16px;
      }

      :deep(.el-select) {
        width: 200px;
      }
    }
  }

  .film-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
    gap: 20px;
    margin-bottom: 32px;
    min-height: 400px;

    .film-card {
      background: #fff;
      border-radius: 8px;
      overflow: hidden;
      cursor: pointer;
      transition: all 0.3s;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);

      &:hover {
        transform: translateY(-8px);
        box-shadow: 0 8px 16px rgba(0, 0, 0, 0.15);

        .film-favorite {
          opacity: 1;
        }
      }

      .film-poster {
        position: relative;
        width: 100%;
        padding-top: 150%;
        overflow: hidden;

        img {
          position: absolute;
          top: 0;
          left: 0;
          width: 100%;
          height: 100%;
          object-fit: cover;
        }

        .film-rating {
          position: absolute;
          top: 12px;
          right: 12px;
          background: rgba(255, 193, 7, 0.95);
          color: #fff;
          padding: 6px 12px;
          border-radius: 20px;
          display: flex;
          align-items: center;
          gap: 4px;
          font-weight: bold;
          font-size: 14px;
          box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
        }

        .film-status {
          position: absolute;
          top: 12px;
          left: 12px;
          padding: 6px 12px;
          border-radius: 20px;
          font-weight: bold;
          font-size: 12px;
          box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);

          &.status-0 {
            background: rgba(144, 147, 153, 0.95);
          }

          &.status-1 {
            background: rgba(103, 194, 58, 0.95);
          }

          &.status-2 {
            background: rgba(64, 158, 255, 0.95);
          }
        }

        .film-favorite {
          position: absolute;
          bottom: 12px;
          right: 12px;
          width: 36px;
          height: 36px;
          background: rgba(255, 255, 255, 0.9);
          border-radius: 50%;
          display: flex;
          align-items: center;
          justify-content: center;
          cursor: pointer;
          opacity: 0;
          transition: all 0.3s;

          .el-icon {
            font-size: 18px;
            color: $text-secondary;
            transition: all 0.3s;

            &.is-favorite {
              color: #f56c6c;
            }
          }

          &:hover {
            transform: scale(1.1);
          }
        }
      }

      .film-info {
        padding: 16px;

        .film-title {
          font-size: 16px;
          font-weight: 500;
          color: $text-primary;
          margin: 0 0 8px 0;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .film-meta {
          display: flex;
          gap: 12px;
          font-size: 13px;
          color: $text-secondary;
          margin: 0 0 8px 0;
        }

        .film-detail {
          display: flex;
          justify-content: space-between;
          font-size: 12px;
          color: $text-secondary;
          margin: 0;
        }
      }
    }
  }

  .pagination-section {
    display: flex;
    justify-content: center;
    margin-top: 32px;
  }
}

@media (max-width: 768px) {
  .film-list {
    padding: 16px;

    .filter-section {
      .filter-form {
        :deep(.el-form-item) {
          width: 100%;
          margin-right: 0;
        }
      }
    }

    .film-grid {
      grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
      gap: 16px;
    }
  }
}
</style>
