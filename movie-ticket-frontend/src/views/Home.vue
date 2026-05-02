<template>
  <div class="home">
    <div class="banner-section">
      <Skeleton v-if="bannerLoading" type="banner" />
      <el-carousel v-else-if="bannerList.length > 0" :interval="5000" arrow="always" :height="carouselHeight"
        indicator-position="outside">
        <el-carousel-item v-for="item in bannerList" :key="item.id">
          <div class="banner-item" :style="{ backgroundImage: `url(${item.imageUrl})` }"
            @click="handleBannerClick(item)">
            <div class="banner-content">
              <h3 class="banner-title">{{ item.title }}</h3>
              <p class="banner-desc">{{ item.description }}</p>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
      <div v-else class="banner-empty">
        <el-empty description="暂无轮播图" />
      </div>
    </div>

    <div class="content-section">
      <div class="section-header">
        <h2 class="section-title">热门影片</h2>
        <el-link type="primary" @click="handleViewMore('hot')">查看更多</el-link>
      </div>
      <Skeleton v-if="hotFilmsLoading" type="film-list" :count="8" />
      <el-row :gutter="20" v-else>
        <el-col :xs="12" :sm="8" :md="6" :lg="4" v-for="film in hotFilms" :key="film.id">
          <div class="film-card" @click="handleFilmClick(film)">
            <div class="film-poster">
              <img v-lazy-load="film.posterUrl || '/placeholder.jpg'" :alt="film.title" />
              <div class="film-rating" v-if="film.rating">
                <el-icon>
                  <Star />
                </el-icon>
                <span>{{ film.rating.toFixed(1) }}</span>
              </div>
            </div>
            <div class="film-info">
              <h3 class="film-title" :title="film.title">{{ film.title }}</h3>
              <p class="film-meta">
                <span>{{ film.type }}</span>
                <span>{{ film.duration }}分钟</span>
              </p>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <div class="content-section">
      <div class="section-header">
        <h2 class="section-title">即将上映</h2>
        <el-link type="primary" @click="handleViewMore('coming')">查看更多</el-link>
      </div>
      <Skeleton v-if="comingFilmsLoading" type="film-list" :count="8" />
      <el-row :gutter="20" v-else>
        <el-col :xs="12" :sm="8" :md="6" :lg="4" v-for="film in comingFilms" :key="film.id">
          <div class="film-card" @click="handleFilmClick(film)">
            <div class="film-poster">
              <img v-lazy-load="film.posterUrl || '/placeholder.jpg'" :alt="film.title" />
              <div class="film-coming-badge">即将上映</div>
            </div>
            <div class="film-info">
              <h3 class="film-title" :title="film.title">{{ film.title }}</h3>
              <p class="film-release-date">
                <el-icon>
                  <Calendar />
                </el-icon>
                {{ formatDate(film.releaseDate) }}
              </p>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { Star, Calendar } from '@element-plus/icons-vue'
import { useFavoriteStore } from '@/store/favorite'
import { useNotificationStore } from '@/store/notification'
import { filmApi } from '@/api/film'
import { bannerApi } from '@/api/banner'
import { Skeleton } from '@/components'
import type { Film } from '@/types/film'
import type { Banner } from '@/types/banner'

const router = useRouter()
const favoriteStore = useFavoriteStore()
const notificationStore = useNotificationStore()

const bannerList = ref<Banner[]>([])
const bannerLoading = ref(false)
const autoPlay = ref(true)

const carouselHeight = computed(() => {
  if (typeof window !== 'undefined') {
    return window.innerWidth < 768 ? '250px' : '400px'
  }
  return '400px'
})

const fetchBanners = async () => {
  bannerLoading.value = true
  try {
    bannerList.value = await bannerApi.getActiveBanners()
  } catch (error) {
    console.error('获取轮播图失败:', error)
  } finally {
    bannerLoading.value = false
  }
}

const hotFilms = ref<Film[]>([])
const comingFilms = ref<Film[]>([])
const hotFilmsLoading = ref(false)
const comingFilmsLoading = ref(false)

const fetchHotFilms = async () => {
  hotFilmsLoading.value = true
  try {
    const res = await filmApi.getFilmsList({ status: 1, page: 1, size: 8 })
    hotFilms.value = (res.list || []).slice(0, 8)
  } catch (error) {
    console.error('获取热门影片失败:', error)
  } finally {
    hotFilmsLoading.value = false
  }
}

const fetchComingFilms = async () => {
  comingFilmsLoading.value = true
  try {
    const res = await filmApi.getFilmsList({ status: 2, page: 1, size: 8 })
    comingFilms.value = (res.list || []).slice(0, 8)
  } catch (error) {
    console.error('获取即将上映影片失败:', error)
  } finally {
    comingFilmsLoading.value = false
  }
}

const formatDate = (dateStr?: string) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const handleBannerClick = (item: Banner) => {
  if (item.filmId) {
    router.push(`/films/${item.filmId}`)
  } else if (item.linkUrl) {
    window.open(item.linkUrl, '_blank')
  }
}

const handleFilmClick = (film: Film) => {
  router.push(`/films/${film.id}`)
}

const handleViewMore = (type: string) => {
  router.push({ path: '/films', query: { status: type === 'hot' ? 1 : 2 } })
}

onMounted(() => {
  favoriteStore.loadFromStorage()
  notificationStore.loadFromStorage()
  fetchBanners()
  fetchHotFilms()
  fetchComingFilms()
})
</script>

<style scoped lang="scss">
@import '@/styles/variables.scss';

.home {
  padding-bottom: 40px;

  .banner-section {
    margin-bottom: 40px;

    .banner-empty {
      height: 400px;
      display: flex;
      align-items: center;
      justify-content: center;
      background: #f5f7fa;
      border-radius: 8px;
    }

    .banner-item {
      width: 100%;
      height: 100%;
      background-size: cover;
      background-position: center;
      background-repeat: no-repeat;
      position: relative;
      cursor: pointer;

      &::before {
        content: '';
        position: absolute;
        top: 0;
        left: 0;
        right: 0;
        bottom: 0;
        background: rgba(0, 0, 0, 0.4);
      }

      .banner-content {
        position: relative;
        z-index: 1;
        padding: 60px;
        color: #fff;
        max-width: 600px;

        .banner-title {
          font-size: 36px;
          font-weight: bold;
          margin: 0 0 16px 0;
          text-shadow: 2px 2px 4px rgba(0, 0, 0, 0.5);
        }

        .banner-desc {
          font-size: 18px;
          margin: 0;
          line-height: 1.6;
          text-shadow: 1px 1px 2px rgba(0, 0, 0, 0.5);
        }
      }
    }
  }

  .content-section {
    max-width: 1200px;
    margin: 0 auto 40px;
    padding: 0 20px;

    .section-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 24px;

      .section-title {
        font-size: 28px;
        font-weight: bold;
        color: $text-primary;
        margin: 0;
        position: relative;
        padding-left: 16px;

        &::before {
          content: '';
          position: absolute;
          left: 0;
          top: 50%;
          transform: translateY(-50%);
          width: 4px;
          height: 24px;
          background: $primary-color;
          border-radius: 2px;
        }
      }
    }

    .film-card {
      background: #fff;
      border-radius: 8px;
      overflow: hidden;
      cursor: pointer;
      transition: all 0.3s;
      margin-bottom: 20px;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
      height: 100%;
      display: flex;
      flex-direction: column;

      &:hover {
        transform: translateY(-8px);
        box-shadow: 0 8px 16px rgba(0, 0, 0, 0.15);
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
          transition: transform 0.3s;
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

        .film-coming-badge {
          position: absolute;
          top: 12px;
          right: 12px;
          background: rgba(64, 158, 255, 0.95);
          color: #fff;
          padding: 6px 12px;
          border-radius: 20px;
          font-weight: bold;
          font-size: 14px;
          box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
        }
      }

      .film-info {
        padding: 12px;
        flex: 1;
        display: flex;
        flex-direction: column;
        justify-content: space-between;

        .film-title {
          font-size: 16px;
          font-weight: 500;
          color: $text-primary;
          margin: 0 0 4px 0;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
          min-height: 22px;
          line-height: 22px;
        }

        .film-meta {
          display: flex;
          gap: 12px;
          font-size: 13px;
          color: $text-secondary;
          margin: 0;
          min-height: 18px;
          line-height: 18px;
          flex-wrap: nowrap;

          span {
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
          }
        }

        .film-release-date {
          display: flex;
          align-items: center;
          gap: 4px;
          font-size: 13px;
          color: $text-secondary;
          margin: 0;
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .home {
    .banner-section {
      .banner-item {
        .banner-content {
          padding: 30px;

          .banner-title {
            font-size: 24px;
          }

          .banner-desc {
            font-size: 14px;
          }

          .banner-btn {
            font-size: 14px;
            padding: 10px 24px;
          }
        }
      }
    }

    .content-section {
      margin: 0 24px 32px;

      .section-header {
        .section-title {
          font-size: 22px;
        }
      }
    }
  }
}
</style>
