<template>
  <div class="schedule-list">
    <div class="film-info" v-if="film && !cinemaId">
      <el-card>
        <div class="film-header">
          <img :src="film.posterUrl || '/placeholder.svg'" :alt="film.title" class="film-poster" />
          <div class="film-details">
            <h2 class="film-title">{{ film.title }}</h2>
            <div class="film-meta">
              <el-tag type="info">{{ film.type }}</el-tag>
              <el-tag>{{ film.duration }}分钟</el-tag>
              <el-tag type="success">{{ film.rating?.toFixed(1) }}分</el-tag>
            </div>
            <p class="film-description">{{ film.description || '暂无简介' }}</p>
          </div>
        </div>
      </el-card>
    </div>

    <div class="cinema-info" v-if="cinema">
      <el-card>
        <div class="cinema-header">
          <div class="cinema-details">
            <h2 class="cinema-title">{{ cinema.name }}</h2>
            <div class="cinema-meta">
              <el-tag type="info">
                <el-icon>
                  <Location />
                </el-icon>
                {{ cinema.address }}
              </el-tag>
              <el-tag v-if="cinema.phone">
                <el-icon>
                  <Phone />
                </el-icon>
                {{ cinema.phone }}
              </el-tag>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <div class="filter-section">
      <el-card>
        <el-form :inline="true" :model="queryParams" class="filter-form">
          <el-form-item label="选择日期" v-if="!cinemaId">
            <el-date-picker v-model="queryParams.date" type="date" placeholder="选择日期" :clearable="true"
              @change="handleDateChange" :disabled-date="disabledDates" value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="选择日期" v-else>
            <el-date-picker v-model="queryParams.date" type="date" placeholder="选择日期" :clearable="true"
              @change="handleDateChange" :disabled-date="disabledDates" value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="选择影厅" v-if="cinemaId && halls.length > 0">
            <el-select v-model="queryParams.hallId" placeholder="全部影厅" clearable @change="handleHallChange">
              <el-option v-for="hall in halls" :key="hall.id" :label="hall.name" :value="hall.id" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>

    <div class="schedule-content" v-loading="loading">
      <div v-if="schedules.length === 0" class="empty-tip">
        <el-empty description="暂无排片信息" :image-size="120" />
      </div>
      <div v-else class="schedule-grid">
        <div v-for="schedule in schedules" :key="schedule.id" class="schedule-item">
          <div class="schedule-film" v-if="cinemaId">
            <div class="film-poster-small">
              <el-image :src="schedule.filmPoster || '/placeholder.svg'" fit="cover">
                <template #error>
                  <div class="image-placeholder">
                    <el-icon>
                      <Picture />
                    </el-icon>
                  </div>
                </template>
              </el-image>
            </div>
            <div class="film-info-small">
              <h4 class="film-title-small">{{ schedule.filmTitle || '未知影片' }}</h4>
              <div class="film-tags">
                <el-tag size="small" type="info">{{ schedule.hallType === '3D' || schedule.hallType === 'IMAX' ? '3D' :
                  '2D'
                }}</el-tag>
                <el-tag size="small" effect="plain">{{ schedule.filmType || '剧情' }}</el-tag>
                <el-tag size="small" type="warning" effect="plain" v-if="schedule.filmDuration">
                  <el-icon>
                    <Timer />
                  </el-icon>
                  {{ schedule.filmDuration }}分钟
                </el-tag>
              </div>
              <div class="film-meta" v-if="schedule.filmDirector || schedule.filmRating">
                <span class="director" v-if="schedule.filmDirector">
                  <el-icon>
                    <VideoCamera />
                  </el-icon>
                  导演：{{ schedule.filmDirector }}
                </span>
                <span class="rating" v-if="schedule.filmRating && schedule.filmRating > 0">
                  <el-icon>
                    <Star />
                  </el-icon>
                  {{ schedule.filmRating.toFixed(1) }}分
                </span>
              </div>
              <p class="film-actors" v-if="schedule.filmActors">
                <el-icon>
                  <User />
                </el-icon>
                主演：{{ truncateText(schedule.filmActors, 20) }}
              </p>
            </div>
          </div>
          <div class="schedule-header" v-else>
            <div class="schedule-cinema">
              <el-icon>
                <OfficeBuilding />
              </el-icon>
              <span class="cinema-name">{{ schedule.cinemaName || '未知影院' }}</span>
            </div>
            <div class="schedule-hall">
              <el-icon>
                <Monitor />
              </el-icon>
              <span class="hall-name">{{ schedule.hallName || '未知影厅' }}</span>
            </div>
          </div>
          <div class="schedule-body">
            <div class="schedule-hall-info" v-if="cinemaId">
              <el-icon>
                <Monitor />
              </el-icon>
              <span>{{ schedule.hallName || '未知影厅' }}</span>
            </div>
            <div class="schedule-time">
              <el-icon>
                <Clock />
              </el-icon>
              <div class="time-content">
                <span class="time-text">{{ formatDateTime(schedule.startTime) }}</span>
                <span class="date-text" v-if="schedule.startTime">{{ formatDate(schedule.startTime) }}</span>
              </div>
            </div>
            <div class="schedule-price">
              <el-icon>
                <Money />
              </el-icon>
              <div class="price-content">
                <span class="price-text">¥{{ schedule.price?.toFixed(2) || '0.00' }}</span>
                <span class="seats-info" :class="{ 'seats-warning': (schedule.remainingSeats || 0) < 20 }">
                  <el-icon v-if="schedule.remainingSeats && schedule.remainingSeats < 20">
                    <WarningFilled />
                  </el-icon>
                  余{{ schedule.remainingSeats || 0 }}座
                </span>
              </div>
            </div>
            <div class="schedule-features" v-if="cinemaId">
              <el-tag size="small" type="warning" effect="plain" round>可退改</el-tag>
              <el-tag size="small" type="success" effect="plain" round>在线选座</el-tag>
            </div>
          </div>
          <el-button type="primary" size="large" @click="handleSelectSeat(schedule)"
            :disabled="!schedule.remainingSeats || schedule.remainingSeats === 0" class="select-seat-btn">
            选座购票
          </el-button>
        </div>
      </div>
    </div>

    <div class="pagination-section" v-if="total > 0">
      <Pagination v-model:current="queryParams.page" v-model:pageSize="queryParams.size" :total="total"
        @change="handlePageChange" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { OfficeBuilding, Monitor, Clock, Money, Location, Phone, Picture, WarningFilled, Timer, VideoCamera, Star, User } from '@element-plus/icons-vue'
import { scheduleApi } from '@/api/schedule'
import { filmApi } from '@/api/film'
import { cinemaApi } from '@/api/cinema'
import { hallApi } from '@/api/hall'
import { Pagination } from '@/components'
import type { Schedule } from '@/api/schedule'
import type { Film } from '@/types/film'
import type { Cinema } from '@/types/cinema'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const queryParams = ref({
  current: 1,
  size: 10,
  date: '',
  filmId: undefined as number | undefined,
  cinemaId: undefined as number | undefined,
  hallId: undefined as number | undefined
})

const film = ref<Film | null>(null)
const cinema = ref<Cinema | null>(null)
const halls = ref<any[]>([])
const schedules = ref<Schedule[]>([])
const total = ref(0)

const cinemaId = computed(() => queryParams.value.cinemaId)

const disabledDates = (time: Date) => {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  return time < today
}

const fetchFilmDetail = async () => {
  if (!queryParams.value.filmId) return
  try {
    const res = await filmApi.getDetail(queryParams.value.filmId)
    film.value = res
  } catch (error) {
    console.error('获取影片详情失败:', error)
  }
}

const fetchCinemaDetail = async () => {
  if (!queryParams.value.cinemaId) return
  try {
    const res = await cinemaApi.getCinemaById(queryParams.value.cinemaId)
    cinema.value = res
  } catch (error) {
    console.error('获取影院详情失败:', error)
  }
}

const fetchHalls = async () => {
  if (!queryParams.value.cinemaId) return
  try {
    const res = await hallApi.getHallsList({ cinemaId: queryParams.value.cinemaId, status: 1 })
    halls.value = res.list || []
  } catch (error) {
    console.error('获取影厅列表失败:', error)
  }
}

const fetchSchedules = async () => {
  loading.value = true
  try {
    const params: any = {
      status: 1,
      current: queryParams.value.current,
      size: queryParams.value.size
    }

    if (queryParams.value.filmId) {
      params.filmId = queryParams.value.filmId
    }
    if (queryParams.value.cinemaId) {
      params.cinemaId = queryParams.value.cinemaId
    }
    if (queryParams.value.hallId) {
      params.hallId = queryParams.value.hallId
    }
    if (queryParams.value.date) {
      params.date = queryParams.value.date
    }

    const res = await scheduleApi.getSchedulesList(params)
    schedules.value = res.list || []
    total.value = res.total || 0
  } catch (error) {
    console.error('获取排片列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleDateChange = () => {
  queryParams.value.current = 1
  fetchSchedules()
}

const handleHallChange = () => {
  queryParams.value.current = 1
  fetchSchedules()
}

const handleSearch = () => {
  queryParams.value.current = 1
  fetchSchedules()
}

const handleReset = () => {
  const cinemaIdValue = queryParams.value.cinemaId
  queryParams.value = {
    page: 1,
    size: 10,
    date: '',
    filmId: undefined,
    cinemaId: cinemaIdValue,
    hallId: undefined
  }
  fetchSchedules()
}

const handlePageChange = (page: number, pageSize: number) => {
  queryParams.value.current = page
  queryParams.value.size = pageSize
  fetchSchedules()
}

const handleSelectSeat = (schedule: Schedule) => {
  router.push(`/seat/${schedule.id}`)
}

const formatDateTime = (dateStr: string) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${month}-${day} ${hours}:${minutes}`
}

const formatDate = (dateStr: string) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const weekDays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const week = weekDays[date.getDay()]
  return `${month}-${day} ${week}`
}

const truncateText = (text: string, maxLength: number) => {
  if (!text) return ''
  if (text.length <= maxLength) return text
  return text.substring(0, maxLength) + '...'
}

onMounted(async () => {
  if (route.query.filmId) {
    queryParams.value.filmId = Number(route.query.filmId)
    await fetchFilmDetail()
  }
  if (route.query.cinemaId) {
    queryParams.value.cinemaId = Number(route.query.cinemaId)
    await fetchCinemaDetail()
    await fetchHalls()
  }
  if (route.query.hallId) {
    queryParams.value.hallId = Number(route.query.hallId)
  }
  fetchSchedules()
})
</script>

<style scoped lang="scss">
@import '@/styles/variables.scss';

.schedule-list {
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px;

  .film-info {
    margin-bottom: 24px;

    .film-header {
      display: flex;
      gap: 24px;

      .film-poster {
        width: 200px;
        height: 300px;
        border-radius: 8px;
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
        object-fit: cover;
      }

      .film-details {
        flex: 1;

        .film-title {
          font-size: 24px;
          font-weight: bold;
          color: $text-primary;
          margin: 0 0 12px 0;
        }

        .film-meta {
          display: flex;
          gap: 8px;
          margin-bottom: 16px;
        }

        .film-description {
          font-size: 14px;
          line-height: 1.6;
          color: $text-regular;
          margin: 0;
        }
      }
    }
  }

  .cinema-info {
    margin-bottom: 24px;

    .cinema-header {
      .cinema-details {
        .cinema-title {
          font-size: 24px;
          font-weight: bold;
          color: $text-primary;
          margin: 0 0 12px 0;
        }

        .cinema-meta {
          display: flex;
          flex-wrap: wrap;
          gap: 12px;
          align-items: center;

          .el-tag {
            display: inline-flex;
            align-items: center;
            gap: 4px;
            white-space: nowrap;

            .el-icon {
              display: inline-flex;
              align-items: center;
            }
          }
        }
      }
    }
  }

  .filter-section {
    margin-bottom: 24px;

    .filter-form {
      :deep(.el-form-item) {
        margin-bottom: 12px;
      }

      :deep(.el-select) {
        width: 180px;
      }
    }
  }

  .schedule-content {
    min-height: 300px;

    .empty-tip {
      text-align: center;
      padding: 60px 20px;
    }

    .schedule-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
      gap: 20px;
    }

    .schedule-item {
      background: #fff;
      border-radius: 12px;
      padding: 20px;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
      transition: all 0.3s;
      border: 1px solid $border-lighter;
      display: flex;
      flex-direction: column;
      height: 100%;

      &:hover {
        box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
        transform: translateY(-4px);
        border-color: $primary-color;
      }

      .schedule-film {
        display: flex;
        gap: 12px;
        margin-bottom: 16px;
        padding-bottom: 16px;
        border-bottom: 1px solid $border-lighter;
        align-items: flex-start;
        flex-shrink: 0;

        .film-poster-small {
          width: 80px;
          height: 110px;
          border-radius: 8px;
          overflow: hidden;
          flex-shrink: 0;
          box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);

          .el-image {
            width: 100%;
            height: 100%;
          }

          .image-placeholder {
            width: 100%;
            height: 100%;
            display: flex;
            align-items: center;
            justify-content: center;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: #fff;
            font-size: 24px;
          }
        }

        .film-info-small {
          flex: 1;
          min-width: 0;
          height: 110px;
          display: flex;
          flex-direction: column;

          .film-title-small {
            font-size: 17px;
            font-weight: bold;
            color: $text-primary;
            margin: 0 0 10px 0;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
            flex-shrink: 0;
          }

          .film-tags {
            display: flex;
            flex-wrap: wrap;
            gap: 6px;
            margin-bottom: 10px;
            align-items: center;
            flex-shrink: 0;

            .el-tag {
              font-size: 11px;
              padding: 2px 6px;
              display: inline-flex;
              align-items: center;

              .el-icon {
                display: inline-flex;
                align-items: center;
                vertical-align: middle;
                margin-right: 2px;
              }
            }
          }

          .film-meta {
            display: flex;
            align-items: center;
            gap: 12px;
            margin-bottom: 8px;
            font-size: 12px;
            color: $text-secondary;
            flex-wrap: nowrap;
            flex-shrink: 0;
            min-height: 18px;

            .director {
              display: inline-flex;
              align-items: center;
              gap: 4px;
              white-space: nowrap;
              line-height: 1;
              overflow: hidden;
              text-overflow: ellipsis;
              flex: 1;
              min-width: 0;

              .el-icon {
                font-size: 13px;
                display: inline-flex;
                align-items: center;
                vertical-align: middle;
                flex-shrink: 0;
              }
            }

            .rating {
              display: inline-flex;
              align-items: center;
              gap: 4px;
              white-space: nowrap;
              line-height: 1;
              flex-shrink: 0;
              color: $warning-color;
              font-weight: 500;

              .el-icon {
                font-size: 13px;
                display: inline-flex;
                align-items: center;
                vertical-align: middle;
              }
            }
          }

          .film-actors {
            font-size: 12px;
            color: $text-secondary;
            margin: 0;
            display: inline-flex;
            align-items: flex-start;
            gap: 4px;
            line-height: 1.5;
            vertical-align: middle;
            flex: 1;
            overflow: hidden;

            .el-icon {
              font-size: 13px;
              flex-shrink: 0;
              display: inline-flex;
              align-items: center;
              vertical-align: middle;
              margin-top: 2px;
            }

            span {
              overflow: hidden;
              text-overflow: ellipsis;
              display: -webkit-box;
              -webkit-line-clamp: 2;
              -webkit-box-orient: vertical;
              word-break: break-all;
            }
          }
        }
      }

      .schedule-header {
        display: flex;
        flex-wrap: wrap;
        gap: 16px;
        margin-bottom: 16px;
        align-items: center;

        .schedule-cinema,
        .schedule-hall {
          display: inline-flex;
          align-items: center;
          gap: 6px;
          font-size: 14px;
          color: $text-regular;
          white-space: nowrap;

          .el-icon {
            display: inline-flex;
            align-items: center;
          }

          .cinema-name,
          .hall-name {
            font-weight: 500;
            color: $text-primary;
          }
        }
      }

      .schedule-body {
        .schedule-hall-info {
          display: flex;
          align-items: center;
          gap: 6px;
          font-size: 14px;
          color: $text-secondary;
          margin-bottom: 12px;
          padding: 8px;
          background: $background-base;
          border-radius: 6px;
        }

        .schedule-time,
        .schedule-price {
          display: flex;
          align-items: center;
          gap: 10px;
          font-size: 14px;
          color: $text-regular;
          margin-bottom: 14px;

          .el-icon {
            display: inline-flex;
            align-items: center;
            vertical-align: middle;
            flex-shrink: 0;
          }

          .time-content,
          .price-content {
            display: flex;
            flex-direction: column;
            gap: 4px;
            flex: 1;
          }

          .time-text {
            font-weight: bold;
            color: $text-primary;
            font-size: 20px;
            line-height: 1.2;
          }

          .date-text {
            font-size: 12px;
            color: $text-secondary;
          }

          .price-text {
            font-weight: bold;
            color: $danger-color;
            font-size: 22px;
            line-height: 1.2;
          }

          .seats-info {
            display: inline-flex;
            align-items: center;
            gap: 4px;
            color: $success-color;
            font-size: 13px;
            font-weight: 500;
            line-height: 1;

            &.seats-warning {
              color: $warning-color;
            }

            .el-icon {
              font-size: 14px;
              display: inline-flex;
              align-items: center;
            }
          }
        }

        .schedule-features {
          display: flex;
          gap: 8px;
          margin-top: auto;
          padding-top: 12px;
          border-top: 1px dashed $border-lighter;

          .el-tag {
            font-size: 12px;
          }
        }
      }

      .select-seat-btn {
        width: 100%;
        height: 44px;
        font-size: 15px;
        margin-top: 12px;
        flex-shrink: 0;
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
  .schedule-list {
    padding: 16px;

    .film-info {
      .film-header {
        flex-direction: column;

        .film-poster {
          width: 100%;
          max-width: 200px;
          height: 250px;
        }
      }
    }

    .filter-section {
      .filter-form {
        :deep(.el-form-item) {
          width: 100%;
          margin-right: 0;
        }
      }
    }

    .schedule-content {
      .schedule-grid {
        grid-template-columns: 1fr;
      }

      .schedule-item {
        padding: 16px;

        .schedule-header {
          flex-direction: column;
          gap: 12px;
        }

        .select-seat-btn {
          height: 44px;
          font-size: 14px;
        }
      }
    }
  }
}
</style>
