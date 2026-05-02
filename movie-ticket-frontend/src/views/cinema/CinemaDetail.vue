<template>
  <div class="cinema-detail" v-loading="loading">
    <div class="detail-header" v-if="cinema">
      <div class="cinema-info">
        <h1 class="cinema-name">{{ cinema.name }}</h1>
        <div class="cinema-meta">
          <p class="cinema-address">
            <el-icon>
              <Location />
            </el-icon>
            {{ cinema.address }}
          </p>
          <p class="cinema-phone" v-if="cinema.phone">
            <el-icon>
              <Phone />
            </el-icon>
            {{ cinema.phone }}
          </p>
          <p class="cinema-location">
            <el-icon>
              <Position />
            </el-icon>
            {{ cinema.city }} {{ cinema.district || '' }}
          </p>
        </div>
        <div class="cinema-actions">
          <el-button type="primary" size="large" @click="handleViewSchedules">
            <el-icon>
              <Calendar />
            </el-icon>
            查看排片
          </el-button>
          <el-button size="large" @click="handleShowMap">
            <el-icon>
              <MapLocation />
            </el-icon>
            地图定位
          </el-button>
        </div>
      </div>
    </div>

    <div class="detail-content" v-if="cinema">
      <el-row :gutter="20">
        <el-col :xs="24" :md="16">
          <el-card class="content-card">
            <h3 class="card-title">
              <el-icon>
                <InfoFilled />
              </el-icon>
              影院信息
            </h3>
            <div class="cinema-details">
              <div class="detail-item" v-if="cinema.description">
                <span class="detail-label">简介：</span>
                <span class="detail-value">{{ cinema.description }}</span>
              </div>
              <div class="detail-item" v-if="cinema.hallCount">
                <span class="detail-label">影厅数量：</span>
                <span class="detail-value">{{ cinema.hallCount }}个</span>
              </div>
              <div class="detail-item" v-if="cinema.facilities">
                <span class="detail-label">影院设施：</span>
                <div class="facilities-list">
                  <el-tag v-for="(facility, index) in parseFacilities(cinema.facilities)" :key="index" type="info">
                    {{ facility }}
                  </el-tag>
                </div>
              </div>
              <div class="detail-item">
                <span class="detail-label">营业状态：</span>
                <el-tag :type="cinema.status === 1 ? 'success' : 'danger'">
                  {{ cinema.status === 1 ? '营业中' : '已关闭' }}
                </el-tag>
              </div>
            </div>
          </el-card>

          <el-card class="content-card schedule-card">
            <template #header>
              <div class="card-header">
                <h3 class="card-title">
                  <el-icon>
                    <VideoCamera />
                  </el-icon>
                  今日热映
                </h3>
                <el-button type="primary" link @click="handleViewSchedules">
                  查看全部排片 <el-icon>
                    <ArrowRight />
                  </el-icon>
                </el-button>
              </div>
            </template>
            <div class="schedule-list" v-loading="scheduleLoading">
              <div v-if="todaySchedules.length === 0" class="empty-tip">
                <el-empty description="暂无排片信息" :image-size="100" />
              </div>
              <div v-else class="schedule-grid">
                <div v-for="schedule in todaySchedules" :key="schedule.id" class="schedule-item"
                  @click="handleScheduleClick(schedule)">
                  <div class="film-poster">
                    <el-image :src="schedule.filmPoster || '/placeholder.png'" fit="cover">
                      <template #error>
                        <div class="image-placeholder">
                          <el-icon>
                            <Picture />
                          </el-icon>
                        </div>
                      </template>
                    </el-image>
                  </div>
                  <div class="schedule-info">
                    <h4 class="film-title">{{ schedule.filmTitle }}</h4>
                    <div class="schedule-meta">
                      <span class="hall-name">{{ schedule.hallName }}</span>
                      <el-tag size="small" type="info">{{ schedule.hallType === 1 ? '3D' : '2D' }}</el-tag>
                    </div>
                    <div class="schedule-time">
                      <el-icon>
                        <Clock />
                      </el-icon>
                      {{ formatTime(schedule.startTime) }}
                    </div>
                    <div class="schedule-price">
                      <span class="price">¥{{ schedule.price }}</span>
                      <span class="remaining" v-if="schedule.remainingSeats">
                        余{{ schedule.remainingSeats }}座
                      </span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :md="8">
          <el-card class="content-card">
            <h3 class="card-title">
              <el-icon>
                <OfficeBuilding />
              </el-icon>
              影厅列表
            </h3>
            <div class="hall-list" v-loading="hallLoading">
              <div v-if="halls.length === 0" class="empty-tip">
                <el-empty description="暂无影厅信息" :image-size="80" />
              </div>
              <div v-for="hall in halls" :key="hall.id" class="hall-item">
                <div class="hall-header">
                  <div class="hall-info">
                    <h4 class="hall-name">{{ hall.name }}</h4>
                    <div class="hall-meta">
                      <el-tag size="small" :type="getHallTypeTag(hall.type)">
                        {{ hall.type || '普通厅' }}
                      </el-tag>
                      <el-tag size="small" type="success">{{ hall.totalSeats }}座</el-tag>
                    </div>
                  </div>
                </div>
                <div class="hall-layout" v-if="hall.rowCount && hall.colCount">
                  <el-icon>
                    <Grid />
                  </el-icon>
                  <span>{{ hall.rowCount }}排 × {{ hall.colCount }}列</span>
                </div>
                <div class="hall-facilities" v-if="hall.facilities">
                  <span v-for="(facility, index) in parseFacilities(hall.facilities)" :key="index"
                    class="facility-item">
                    {{ facility }}
                  </span>
                </div>
                <el-button type="primary" size="small" class="hall-action" @click="handleViewHallSchedules(hall)">
                  查看排片
                </el-button>
              </div>
            </div>
          </el-card>

          <el-card class="content-card services-card">
            <h3 class="card-title">
              <el-icon>
                <Service />
              </el-icon>
              特色服务
            </h3>
            <div class="services-list">
              <div class="service-item">
                <el-icon class="service-icon">
                  <Ticket />
                </el-icon>
                <div class="service-info">
                  <h5>在线选座</h5>
                  <p>自助选座购票</p>
                </div>
              </div>
              <div class="service-item">
                <el-icon class="service-icon">
                  <CreditCard />
                </el-icon>
                <div class="service-info">
                  <h5>便捷支付</h5>
                  <p>支持多种支付方式</p>
                </div>
              </div>
              <div class="service-item">
                <el-icon class="service-icon">
                  <Van />
                </el-icon>
                <div class="service-info">
                  <h5>停车服务</h5>
                  <p>周边停车位充足</p>
                </div>
              </div>
              <div class="service-item">
                <el-icon class="service-icon">
                  <Coffee />
                </el-icon>
                <div class="service-info">
                  <h5>餐饮服务</h5>
                  <p>爆米花饮品供应</p>
                </div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>

    <el-dialog v-model="mapDialogVisible" title="影院位置" width="800px">
      <div class="map-container">
        <div class="map-placeholder">
          <el-icon>
            <Location />
          </el-icon>
          <p>地图功能开发中</p>
          <p class="map-info">
            地址：{{ cinema?.address }}<br />
            城市：{{ cinema?.city }} {{ cinema?.district || '' }}
          </p>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import {
  Location,
  Phone,
  Position,
  Calendar,
  MapLocation,
  InfoFilled,
  OfficeBuilding,
  VideoCamera,
  ArrowRight,
  Clock,
  Picture,
  Grid,
  Service,
  Ticket,
  CreditCard,
  Van,
  Coffee
} from '@element-plus/icons-vue'
import { cinemaApi } from '@/api/cinema'
import { hallApi } from '@/api/hall'
import { scheduleApi } from '@/api/schedule'
import type { Cinema } from '@/types/cinema'
import type { Schedule } from '@/api/schedule'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const hallLoading = ref(false)
const scheduleLoading = ref(false)
const mapDialogVisible = ref(false)

const cinema = ref<Cinema | null>(null)
const halls = ref<any[]>([])
const todaySchedules = ref<Schedule[]>([])

const fetchCinemaDetail = async () => {
  loading.value = true
  try {
    const res = await cinemaApi.getCinemaById(Number(route.params.id))
    cinema.value = res
  } catch (error) {
    console.error('获取影院详情失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchHalls = async () => {
  if (!cinema.value) return
  hallLoading.value = true
  try {
    const res = await hallApi.getHallsList({ cinemaId: cinema.value.id, status: 1 })
    halls.value = res.list || []
  } catch (error) {
    console.error('获取影厅列表失败:', error)
  } finally {
    hallLoading.value = false
  }
}

const fetchTodaySchedules = async () => {
  if (!cinema.value) return
  scheduleLoading.value = true
  try {
    const today = new Date().toISOString().split('T')[0]
    const res = await scheduleApi.getSchedulesList({
      cinemaId: cinema.value.id,
      date: today,
      status: 1,
      current: 1,
      size: 6
    })
    todaySchedules.value = res.list || []
  } catch (error) {
    console.error('获取排片信息失败:', error)
  } finally {
    scheduleLoading.value = false
  }
}

const parseFacilities = (facilities?: string) => {
  if (!facilities) return []
  try {
    return JSON.parse(facilities)
  } catch {
    return facilities.split(',').map(f => f.trim())
  }
}

const formatTime = (time?: string) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' })
}

const getHallTypeTag = (type?: string) => {
  const typeMap: Record<string, string> = {
    'IMAX': 'danger',
    '3D': 'warning',
    '杜比': 'success',
    '普通厅': 'info'
  }
  return typeMap[type || '普通厅'] || 'info'
}

const handleViewSchedules = () => {
  if (!cinema.value) return
  router.push({ path: '/schedules', query: { cinemaId: cinema.value.id } })
}

const handleViewHallSchedules = (hall: any) => {
  router.push({ path: '/schedules', query: { cinemaId: cinema.value?.id, hallId: hall.id } })
}

const handleScheduleClick = (schedule: Schedule) => {
  router.push(`/schedule/${schedule.id}/seats`)
}

const handleShowMap = () => {
  mapDialogVisible.value = true
}

onMounted(async () => {
  await fetchCinemaDetail()
  await Promise.all([fetchHalls(), fetchTodaySchedules()])
})
</script>

<style scoped lang="scss">
@import '@/styles/variables.scss';

.cinema-detail {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;

  .detail-header {
    margin-bottom: 32px;
    padding: 24px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 12px;
    box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);

    .cinema-info {
      .cinema-name {
        font-size: 32px;
        font-weight: bold;
        color: #fff;
        margin: 0 0 16px 0;
        text-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
      }

      .cinema-meta {
        p {
          display: inline-flex;
          align-items: center;
          gap: 8px;
          font-size: 15px;
          color: rgba(255, 255, 255, 0.9);
          margin: 0 16px 12px 0;
          vertical-align: middle;
          white-space: nowrap;

          .el-icon {
            display: inline-flex;
            align-items: center;
            vertical-align: middle;
          }
        }
      }

      .cinema-actions {
        display: flex;
        gap: 12px;
        margin-top: 24px;
        flex-wrap: wrap;

        .el-button {
          border-radius: 20px;
          padding: 12px 24px;
          display: inline-flex;
          align-items: center;
          justify-content: center;

          .el-icon {
            margin-right: 6px;
          }
        }
      }
    }
  }

  .detail-content {
    margin-bottom: 32px;

    .content-card {
      margin-bottom: 20px;
      border-radius: 12px;
      overflow: hidden;

      .card-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
      }

      .card-title {
        font-size: 20px;
        font-weight: bold;
        color: $text-primary;
        margin: 0;
        display: flex;
        align-items: center;
        gap: 8px;
      }

      .cinema-details {
        .detail-item {
          margin-bottom: 20px;
          font-size: 15px;
          display: flex;
          align-items: flex-start;

          .detail-label {
            color: $text-secondary;
            margin-right: 12px;
            min-width: 100px;
            display: inline-block;
            line-height: 1.5;
          }

          .detail-value {
            color: $text-primary;
            font-weight: 500;
            display: inline-block;
            line-height: 1.5;
            flex: 1;
          }

          .facilities-list {
            display: inline-block;

            .el-tag {
              margin-right: 8px;
              margin-bottom: 8px;
            }
          }
        }
      }

      &.schedule-card {
        :deep(.el-card__header) {
          padding: 16px 20px;
          border-bottom: 1px solid $border-lighter;
        }

        .schedule-list {
          min-height: 200px;

          .schedule-grid {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
            gap: 16px;
          }

          .schedule-item {
            display: flex;
            gap: 12px;
            padding: 12px;
            border: 1px solid $border-lighter;
            border-radius: 8px;
            cursor: pointer;
            transition: all 0.3s;

            &:hover {
              border-color: $primary-color;
              box-shadow: 0 4px 12px rgba(64, 158, 255, 0.15);
              transform: translateY(-2px);
            }

            .film-poster {
              width: 80px;
              height: 110px;
              flex-shrink: 0;
              border-radius: 6px;
              overflow: hidden;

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
                background: $background-base;
                color: $text-secondary;
              }
            }

            .schedule-info {
              flex: 1;
              min-width: 0;

              .film-title {
                font-size: 16px;
                font-weight: bold;
                color: $text-primary;
                margin: 0 0 8px 0;
                overflow: hidden;
                text-overflow: ellipsis;
                white-space: nowrap;
              }

              .schedule-meta {
                display: flex;
                align-items: center;
                gap: 8px;
                margin-bottom: 6px;

                .hall-name {
                  font-size: 13px;
                  color: $text-secondary;
                }
              }

              .schedule-time {
                display: flex;
                align-items: center;
                gap: 4px;
                font-size: 14px;
                color: $text-regular;
                margin-bottom: 6px;
              }

              .schedule-price {
                display: flex;
                align-items: baseline;
                gap: 8px;

                .price {
                  font-size: 18px;
                  font-weight: bold;
                  color: $danger-color;
                }

                .remaining {
                  font-size: 12px;
                  color: $text-secondary;
                }
              }
            }
          }
        }
      }

      .hall-list {
        max-height: 500px;
        overflow-y: auto;

        .hall-item {
          padding: 16px;
          border: 1px solid $border-lighter;
          border-radius: 8px;
          margin-bottom: 12px;
          transition: all 0.3s;
          background: #fff;

          &:hover {
            border-color: $primary-color;
            background: rgba($primary-color, 0.02);
            box-shadow: 0 2px 8px rgba(64, 158, 255, 0.1);
          }

          .hall-header {
            display: flex;
            justify-content: space-between;
            align-items: flex-start;
            margin-bottom: 10px;

            .hall-info {
              flex: 1;

              .hall-name {
                font-size: 18px;
                font-weight: bold;
                color: $text-primary;
                margin: 0 0 8px 0;
              }

              .hall-meta {
                display: flex;
                gap: 8px;
              }
            }
          }

          .hall-layout {
            display: flex;
            align-items: center;
            gap: 6px;
            font-size: 13px;
            color: $text-secondary;
            margin-bottom: 10px;
          }

          .hall-facilities {
            margin-bottom: 12px;
            min-height: 24px;
            display: flex;
            flex-wrap: wrap;
            gap: 8px;

            .facility-item {
              display: inline-block;
              padding: 2px 8px;
              font-size: 12px;
              color: $text-secondary;
              background: $background-base;
              border-radius: 4px;
            }
          }

          .hall-action {
            width: 100%;
          }
        }
      }

      &.services-card {
        .services-list {
          .service-item {
            display: flex;
            align-items: center;
            gap: 12px;
            padding: 12px 0;
            border-bottom: 1px solid $border-lighter;

            &:last-child {
              border-bottom: none;
            }

            .service-icon {
              font-size: 24px;
              color: $primary-color;
              background: rgba($primary-color, 0.1);
              padding: 10px;
              border-radius: 8px;
            }

            .service-info {
              h5 {
                font-size: 15px;
                font-weight: bold;
                color: $text-primary;
                margin: 0 0 4px 0;
              }

              p {
                font-size: 13px;
                color: $text-secondary;
                margin: 0;
              }
            }
          }
        }
      }
    }
  }

  .empty-tip {
    text-align: center;
    padding: 40px 0;
    color: $text-secondary;
  }

  .map-container {
    .map-placeholder {
      text-align: center;
      padding: 60px 20px;
      color: $text-secondary;

      .el-icon {
        font-size: 64px;
        color: $primary-color;
        margin-bottom: 16px;
      }

      p {
        font-size: 16px;
        margin: 8px 0;
      }

      .map-info {
        font-size: 14px;
        line-height: 1.8;
        color: $text-regular;
      }
    }
  }
}

@media (max-width: 768px) {
  .cinema-detail {
    padding: 16px;

    .detail-header {
      padding: 16px;

      .cinema-info {
        .cinema-name {
          font-size: 24px;
        }

        .cinema-actions {
          flex-direction: column;
        }
      }
    }

    .detail-content {
      :deep(.el-row) {
        flex-direction: column;

        .el-col {
          width: 100% !important;
        }
      }

      .content-card.schedule-card {
        .schedule-list .schedule-grid {
          grid-template-columns: 1fr;
        }
      }
    }
  }
}
</style>
