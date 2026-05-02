<template>
  <div class="film-detail" v-loading="loading">
    <div class="detail-header" v-if="film">
      <div class="header-content">
        <div class="poster-section">
          <img v-lazy-load="film.posterUrl || '/placeholder.svg'" :alt="film.title" class="film-poster" />
          <div class="rating-badge" v-if="film.rating">
            <span class="rating-value">{{ film.rating.toFixed(1) }}</span>
            <span class="rating-text">分</span>
          </div>
        </div>
        <div class="info-section">
          <div class="title-area">
            <h1 class="film-title">{{ film.title }}</h1>
            <p class="film-original-title" v-if="film.originalTitle">{{ film.originalTitle }}</p>
          </div>
          <div class="film-meta">
            <div class="meta-item" v-if="film.type">
              <el-icon><FilmIcon /></el-icon>
              <span>{{ film.type }}</span>
            </div>
            <div class="meta-item" v-if="film.duration">
              <el-icon><Clock /></el-icon>
              <span>{{ film.duration }}分钟</span>
            </div>
            <div class="meta-item" v-if="film.releaseDate">
              <el-icon><Calendar /></el-icon>
              <span>{{ formatDate(film.releaseDate) }}</span>
            </div>
            <div class="meta-item" v-if="film.country">
              <el-icon><Location /></el-icon>
              <span>{{ film.country }}</span>
            </div>
            <div class="meta-item" v-if="film.language">
              <el-icon><ChatDotRound /></el-icon>
              <span>{{ film.language }}</span>
            </div>
          </div>
          <div class="film-crew">
            <div class="crew-item" v-if="film.director">
              <span class="crew-label">导演：</span>
              <span class="crew-value">{{ film.director }}</span>
            </div>
            <div class="crew-item" v-if="film.actors">
              <span class="crew-label">主演：</span>
              <span class="crew-value">{{ film.actors }}</span>
            </div>
          </div>
          <div class="film-stats-compact">
            <div class="stat-badge" v-if="film.playCount">
              <el-icon><View /></el-icon>
              <span>{{ formatPlayCount(film.playCount) }}次播放</span>
            </div>
            <div class="stat-badge rating" v-if="film.rating">
              <el-icon><Star /></el-icon>
              <span>{{ film.rating.toFixed(1) }}分</span>
            </div>
          </div>
          <div class="film-actions">
            <el-button type="primary" class="buy-btn" @click="handleBuyTicket">
              <el-icon><Tickets /></el-icon>
              <span>立即购票</span>
            </el-button>
            <el-button class="wishlist-btn" @click="handleAddWishlist">
              <el-icon><Star /></el-icon>
              <span>想看</span>
            </el-button>
            <el-button class="action-btn" circle @click="handleShare" title="分享">
              <el-icon><Share /></el-icon>
            </el-button>
            <el-button class="action-btn" circle v-if="film.trailerUrl" @click="showTrailerDialog = true" title="预告片">
              <el-icon><VideoPlay /></el-icon>
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <div class="detail-content" v-if="film">
      <el-card class="content-card description-card">
        <template #header>
          <div class="card-header">
            <h3 class="card-title">
              <el-icon><Document /></el-icon>
              剧情简介
            </h3>
          </div>
        </template>
        <p class="film-description" :class="{ expanded: descExpanded }">
          {{ film.description || '暂无简介' }}
        </p>
        <div class="expand-btn" v-if="film.description && film.description.length > 150" @click="descExpanded = !descExpanded">
          <span>{{ descExpanded ? '收起' : '展开全部' }}</span>
          <el-icon :class="{ rotated: descExpanded }"><ArrowDown /></el-icon>
        </div>
      </el-card>
    </div>

    <div class="schedule-section" v-if="film">
      <el-card>
        <template #header>
          <div class="section-header">
            <h3 class="card-title">
              <el-icon><Calendar /></el-icon>
              排片信息
            </h3>
            <el-button type="primary" size="small" @click="handleBuyTicket">查看全部排片</el-button>
          </div>
        </template>
        <div class="schedule-list" v-loading="scheduleLoading">
          <div v-if="schedules.length === 0" class="empty-tip">暂无排片信息</div>
          <div v-for="schedule in schedules" :key="schedule.id" class="schedule-item">
            <div class="schedule-info">
              <div class="schedule-cinema">
                <el-icon><Location /></el-icon>
                <span>{{ schedule.cinemaName }}</span>
              </div>
              <div class="schedule-time">
                <el-icon><Clock /></el-icon>
                <span>{{ formatTime(schedule.startTime) }} - {{ formatTime(schedule.endTime) }}</span>
              </div>
              <div class="schedule-price">
                <span class="price">¥{{ schedule.price.toFixed(0) }}</span>
              </div>
              <div class="schedule-seats">
                <span>余座 {{ schedule.remainingSeats }}</span>
              </div>
            </div>
            <el-button type="primary" size="small" @click="handleSelectSeat(schedule)" :disabled="schedule.remainingSeats === 0">
              选座
            </el-button>
          </div>
        </div>
      </el-card>
    </div>

    <div class="reviews-section" v-if="film">
      <el-card>
        <template #header>
          <div class="section-header">
            <h3 class="card-title">
              <el-icon><ChatDotRound /></el-icon>
              影片评价
            </h3>
            <el-button type="primary" size="small" @click="handleWriteReview">写评价</el-button>
          </div>
        </template>
        <div class="review-summary" v-if="film.rating">
          <div class="rating-summary">
            <span class="rating-score">{{ film.rating?.toFixed(1) }}</span>
            <span class="rating-label">分</span>
          </div>
        </div>
        <div class="review-list" v-loading="reviewLoading">
          <div v-if="reviews.length === 0" class="empty-tip">暂无评价</div>
          <div v-for="review in reviews" :key="review.id" class="review-item">
            <div class="review-header">
              <div class="review-user">
                <el-avatar :size="32" :src="review.avatar">
                  <el-icon><User /></el-icon>
                </el-avatar>
                <div class="user-info">
                  <span class="username">{{ review.username }}</span>
                  <span class="review-date">{{ formatDate(review.createdAt) }}</span>
                </div>
              </div>
              <div class="review-rating">
                <el-rate v-model="review.rating" disabled />
              </div>
            </div>
            <p class="review-content">{{ review.content }}</p>
          </div>
        </div>
      </el-card>
    </div>

    <el-dialog v-model="shareDialogVisible" title="分享影片" width="400px">
      <div class="share-content">
        <el-input v-model="shareUrl" readonly>
          <template #append>
            <el-button @click="handleCopyUrl">
              <el-icon>
                <DocumentCopy />
              </el-icon>
              复制
            </el-button>
          </template>
        </el-input>
        <div class="share-buttons">
          <el-button @click="handleShareToWechat">
            <el-icon>
              <ChatDotRound />
            </el-icon>
            微信
          </el-button>
          <el-button @click="handleShareToWeibo">
            <el-icon>
              <Promotion />
            </el-icon>
            微博
          </el-button>
          <el-button @click="handleShareToQQ">
            <el-icon>
              <ChatLineSquare />
            </el-icon>
            QQ
          </el-button>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="showTrailerDialog" title="预告片" width="640px" class="trailer-dialog" @close="handleTrailerClose" destroy-on-close>
      <div class="trailer-container">
        <div class="landscape-hint" v-if="isMobile">
          <el-icon><Iphone /></el-icon>
          <span>建议横屏观看以获得更好体验</span>
        </div>
        <div class="trailer-video-wrapper" v-if="film && film.trailerUrl">
          <video ref="trailerVideoRef" :src="film.trailerUrl" controls class="trailer-video" playsinline />
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Star,
  Tickets,
  Share,
  VideoPlay,
  Calendar,
  Location,
  Clock,
  ChatDotRound,
  User,
  DocumentCopy,
  Promotion,
  ChatLineSquare,
  View,
  Film as FilmIcon,
  Document,
  ArrowDown,
  Iphone
} from '@element-plus/icons-vue'
import { useFilmStore } from '@/store/film'
import type { Film } from '@/types/film'
import { scheduleApi } from '@/api/schedule'

const router = useRouter()
const route = useRoute()
const filmStore = useFilmStore()

const loading = ref(false)
const scheduleLoading = ref(false)
const reviewLoading = ref(false)
const shareDialogVisible = ref(false)
const shareUrl = ref('')
const showTrailerDialog = ref(false)
const descExpanded = ref(false)
const trailerVideoRef = ref<HTMLVideoElement>()
const isMobile = ref(window.innerWidth <= 768)

const film = computed(() => filmStore.currentFilm)
const schedules = ref<any[]>([])
const reviews = ref<any[]>([])

const fetchFilmDetail = async () => {
  loading.value = true
  try {
    await filmStore.fetchFilmDetail(Number(route.params.id))
    shareUrl.value = window.location.href
  } catch (error) {
    console.error('获取影片详情失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchSchedules = async () => {
  if (!film.value) return
  scheduleLoading.value = true
  try {
    const res = await scheduleApi.getSchedulesList({ 
      filmId: film.value.id, 
      status: 1,
      current: 1,
      size: 100
    })
    schedules.value = res.list || []
  } catch (error) {
    console.error('获取排片信息失败:', error)
  } finally {
    scheduleLoading.value = false
  }
}

const fetchReviews = async () => {
  reviewLoading.value = true
  try {
    reviews.value = []
  } catch (error) {
    console.error('获取评价失败:', error)
  } finally {
    reviewLoading.value = false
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

const formatTime = (timeStr: string) => {
  const date = new Date(timeStr)
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${hours}:${minutes}`
}

const formatPlayCount = (count: number) => {
  if (count >= 10000) {
    return (count / 10000).toFixed(1) + '万'
  }
  return count.toString()
}

const handleBuyTicket = () => {
  if (!film.value) return
  router.push({ path: '/schedules', query: { filmId: film.value.id } })
}

const handleSelectSeat = (schedule: any) => {
  router.push(`/seat/${schedule.id}`)
}

const handleShare = () => {
  shareDialogVisible.value = true
}

const handleCopyUrl = () => {
  navigator.clipboard.writeText(shareUrl.value)
  ElMessage.success('链接已复制到剪贴板')
}

const handleShareToWechat = () => {
  ElMessage.info('分享到微信功能开发中')
}

const handleShareToWeibo = () => {
  ElMessage.info('分享到微博功能开发中')
}

const handleShareToQQ = () => {
  ElMessage.info('分享到QQ功能开发中')
}

const handleWriteReview = () => {
  ElMessage.info('写评价功能开发中')
}

const handleAddWishlist = () => {
  ElMessage.success('已添加到想看列表')
}

const handleTrailerClose = () => {
  if (trailerVideoRef.value) {
    trailerVideoRef.value.pause()
  }
}

onMounted(async () => {
  await fetchFilmDetail()
  fetchSchedules()
  fetchReviews()
})
</script>

<style scoped lang="scss">
@import '@/styles/variables.scss';

.film-detail {
  max-width: 1200px;
  margin: 0 auto;
  padding: 16px 24px;

  .detail-header {
    margin-bottom: 20px;
    border-radius: 12px;
    overflow: hidden;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    background: #fff;

    .header-content {
      display: flex;
      gap: 20px;
      padding: 20px;

      .poster-section {
        flex-shrink: 0;
        width: 180px;
        position: relative;

        .film-poster {
          width: 100%;
          border-radius: 8px;
          box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
        }

        .rating-badge {
          position: absolute;
          top: -6px;
          right: -6px;
          background: linear-gradient(135deg, #ff6b6b 0%, #ffa500 100%);
          color: #fff;
          padding: 6px 10px;
          border-radius: 12px;
          display: flex;
          align-items: center;
          gap: 2px;
          box-shadow: 0 2px 8px rgba(255, 107, 107, 0.4);
          font-size: 12px;
          font-weight: bold;

          .rating-value {
            font-size: 14px;
          }
        }
      }

      .info-section {
        flex: 1;
        display: flex;
        flex-direction: column;
        justify-content: center;
        min-width: 0;

        .title-area {
          margin-bottom: 12px;

          .film-title {
            font-size: 26px;
            font-weight: bold;
            color: $text-primary;
            margin: 0 0 4px 0;
            line-height: 1.3;
          }

          .film-original-title {
            font-size: 14px;
            color: $text-secondary;
            margin: 0;
            font-style: italic;
          }
        }

        .film-meta {
          display: flex;
          flex-wrap: wrap;
          gap: 8px;
          margin-bottom: 12px;

          .meta-item {
            display: flex;
            align-items: center;
            gap: 4px;
            padding: 4px 10px;
            background: rgba($primary-color, 0.06);
            border-radius: 12px;
            font-size: 12px;
            color: $text-regular;

            .el-icon {
              color: $primary-color;
              font-size: 12px;
            }
          }
        }

        .film-crew {
          margin-bottom: 12px;

          .crew-item {
            display: flex;
            margin-bottom: 4px;
            font-size: 13px;
            line-height: 1.5;

            .crew-label {
              color: $text-secondary;
              flex-shrink: 0;
            }

            .crew-value {
              color: $text-primary;
              flex: 1;
            }
          }
        }

        .film-stats-compact {
          display: flex;
          gap: 8px;
          margin-bottom: 16px;

          .stat-badge {
            display: flex;
            align-items: center;
            gap: 4px;
            padding: 4px 8px;
            background: rgba($text-secondary, 0.05);
            border-radius: 10px;
            font-size: 12px;
            color: $text-secondary;

            .el-icon {
              font-size: 12px;
            }

            &.rating {
              background: rgba($warning-color, 0.1);
              color: $warning-color;

              .el-icon {
                color: $warning-color;
              }
            }
          }
        }

        .film-actions {
          display: flex;
          gap: 8px;
          align-items: center;

          .buy-btn {
            height: 36px;
            padding: 0 20px;
            font-size: 14px;
            font-weight: 600;
            border-radius: 18px;
            background: linear-gradient(135deg, $primary-color 0%, lighten($primary-color, 10%) 100%);
            border: none;
            box-shadow: 0 2px 8px rgba($primary-color, 0.3);
            transition: all 0.3s ease;

            &:hover {
              transform: translateY(-1px);
              box-shadow: 0 4px 12px rgba($primary-color, 0.4);
            }
          }

          .wishlist-btn {
            height: 36px;
            padding: 0 16px;
            font-size: 14px;
            border-radius: 18px;
            border: 1px solid $border-base;
            background: #fff;
            transition: all 0.3s ease;

            &:hover {
              border-color: $warning-color;
              color: $warning-color;
              background: rgba($warning-color, 0.05);
            }
          }

          .action-btn {
            width: 36px;
            height: 36px;
            background: #fff;
            border: 1px solid $border-base;

            &:hover {
              background: $primary-color;
              border-color: $primary-color;
              color: #fff;
            }
          }
        }
      }
    }
  }

  .detail-content {
    margin-bottom: 20px;

    .content-card {
      border-radius: 12px;
      overflow: hidden;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);

      .card-header {
        .card-title {
          font-size: 16px;
          font-weight: bold;
          color: $text-primary;
          margin: 0;
          display: flex;
          align-items: center;
          gap: 6px;

          .el-icon {
            color: $primary-color;
          }
        }
      }

      &.description-card {
        .film-description {
          font-size: 14px;
          line-height: 1.7;
          color: $text-regular;
          margin: 0;
          max-height: 100px;
          overflow: hidden;
          transition: max-height 0.3s ease;

          &.expanded {
            max-height: 2000px;
          }
        }

        .expand-btn {
          display: flex;
          align-items: center;
          justify-content: center;
          gap: 4px;
          margin-top: 12px;
          padding: 6px;
          color: $primary-color;
          cursor: pointer;
          font-size: 13px;
          transition: all 0.3s ease;

          &:hover {
            background: rgba($primary-color, 0.05);
            border-radius: 6px;
          }

          .el-icon {
            transition: transform 0.3s ease;

            &.rotated {
              transform: rotate(180deg);
            }
          }
        }
      }
    }
  }

  .schedule-section,
  .reviews-section {
    margin-bottom: 20px;

    :deep(.el-card) {
      border-radius: 12px;
      box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
    }

    .section-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
    }

    .card-title {
      font-size: 16px;
      font-weight: bold;
      color: $text-primary;
      margin: 0;
      display: flex;
      align-items: center;
      gap: 6px;

      .el-icon {
        color: $primary-color;
      }
    }

    .empty-tip {
      text-align: center;
      padding: 40px 0;
      color: $text-secondary;
      font-size: 14px;
    }
  }

  .schedule-section {
    .schedule-list {
      .schedule-item {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 14px 16px;
        border: 1px solid $border-lighter;
        border-radius: 8px;
        margin-bottom: 10px;
        transition: all 0.3s ease;
        background: #fff;

        &:last-child {
          margin-bottom: 0;
        }

        &:hover {
          border-color: $primary-color;
          background: rgba($primary-color, 0.02);
        }

        .schedule-info {
          flex: 1;
          display: flex;
          align-items: center;
          gap: 20px;
          min-width: 0;

          .schedule-cinema,
          .schedule-time,
          .schedule-price,
          .schedule-seats {
            display: flex;
            align-items: center;
            gap: 6px;
            font-size: 13px;
            color: $text-regular;
            white-space: nowrap;

            .el-icon {
              color: $primary-color;
              font-size: 14px;
            }

            .price {
              color: $danger-color;
              font-size: 18px;
              font-weight: bold;
            }
          }

          .schedule-cinema {
            flex: 1;
            min-width: 120px;
            overflow: hidden;
            text-overflow: ellipsis;
          }
        }
      }
    }
  }

  .reviews-section {
    .review-summary {
      display: flex;
      align-items: center;
      gap: 8px;
      padding: 12px 16px;
      background: linear-gradient(135deg, rgba($primary-color, 0.05) 0%, rgba($primary-color, 0.02) 100%);
      border-radius: 8px;
      margin-bottom: 16px;

      .rating-summary {
        display: flex;
        align-items: baseline;
        gap: 2px;

        .rating-score {
          font-size: 28px;
          font-weight: bold;
          background: linear-gradient(135deg, $primary-color 0%, lighten($primary-color, 15%) 100%);
          -webkit-background-clip: text;
          -webkit-text-fill-color: transparent;
          background-clip: text;
        }

        .rating-label {
          font-size: 14px;
          color: $text-secondary;
        }
      }
    }

    .review-list {
      .review-item {
        padding: 16px;
        border-bottom: 1px solid $border-lighter;
        transition: all 0.3s ease;

        &:hover {
          background: rgba($background-base, 0.3);
          border-radius: 6px;
        }

        &:last-child {
          border-bottom: none;
        }

        .review-header {
          display: flex;
          justify-content: space-between;
          align-items: flex-start;
          margin-bottom: 10px;

          .review-user {
            display: flex;
            align-items: center;
            gap: 10px;

            .user-info {
              display: flex;
              flex-direction: column;
              gap: 2px;

              .username {
                font-size: 14px;
                font-weight: 500;
                color: $text-primary;
              }

              .review-date {
                font-size: 12px;
                color: $text-secondary;
              }
            }
          }
        }

        .review-content {
          font-size: 13px;
          line-height: 1.7;
          color: $text-regular;
          margin: 0;
        }
      }
    }
  }

  .share-content {
    .share-buttons {
      display: flex;
      gap: 10px;
      margin-top: 16px;
      justify-content: center;

      .el-button {
        flex: 1;
      }
    }
  }

  .trailer-dialog {
    :deep(.el-dialog) {
      max-width: 90vw;
      border-radius: 12px;
      overflow: hidden;
    }

    :deep(.el-dialog__header) {
      padding: 12px 16px;
      margin: 0;
      border-bottom: 1px solid $border-lighter;
    }

    :deep(.el-dialog__body) {
      padding: 0;
    }

    .trailer-container {
      background: #000;

      .landscape-hint {
        display: flex;
        align-items: center;
        justify-content: center;
        gap: 6px;
        padding: 10px;
        background: linear-gradient(135deg, rgba($primary-color, 0.9) 0%, rgba($primary-color, 0.7) 100%);
        color: #fff;
        font-size: 13px;
        animation: pulse 2s infinite;

        .el-icon {
          font-size: 16px;
        }
      }

      .trailer-video-wrapper {
        position: relative;
        width: 100%;
        padding-bottom: 56.25%;
        background: #000;

        .trailer-video {
          position: absolute;
          top: 0;
          left: 0;
          width: 100%;
          height: 100%;
          object-fit: contain;
          background: #000;
        }
      }
    }
  }

  @keyframes pulse {
    0%, 100% {
      opacity: 1;
    }
    50% {
      opacity: 0.7;
    }
  }
}

@media (max-width: 768px) {
  .film-detail {
    padding: 12px;

    .detail-header {
      border-radius: 10px;

      .header-content {
        flex-direction: column;
        padding: 16px;
        gap: 16px;

        .poster-section {
          width: 100%;
          max-width: 160px;
          margin: 0 auto;
        }

        .info-section {
          .title-area {
            .film-title {
              font-size: 20px;
            }

            .film-original-title {
              font-size: 13px;
            }
          }

          .film-meta {
            gap: 6px;

            .meta-item {
              font-size: 11px;
              padding: 3px 8px;
            }
          }

          .film-crew {
            .crew-item {
              font-size: 12px;
            }
          }

          .film-actions {
            flex-wrap: wrap;

            .buy-btn {
              flex: 1;
            }
          }
        }
      }
    }

    .schedule-section {
      .schedule-list {
        .schedule-item {
          flex-direction: column;
          align-items: stretch;
          gap: 10px;

          .schedule-info {
            flex-wrap: wrap;
            gap: 10px;

            .schedule-cinema {
              width: 100%;
            }
          }
        }
      }
    }

    .trailer-dialog {
      :deep(.el-dialog) {
        width: 95vw !important;
        max-width: 95vw;
        margin: 5vh auto !important;
      }

      .trailer-container {
        .landscape-hint {
          padding: 12px;
          font-size: 14px;
        }
      }
    }
  }
}

@media (min-width: 769px) and (max-width: 1024px) {
  .film-detail {
    padding: 16px;

    .header-content {
      gap: 16px;
      padding: 16px;

      .poster-section {
        width: 160px;
      }

      .info-section {
        .title-area {
          .film-title {
            font-size: 22px;
          }
        }
      }
    }

    .schedule-section {
      .schedule-list {
        .schedule-item {
          .schedule-info {
            gap: 12px;
          }
        }
      }
    }
  }
}
</style>
