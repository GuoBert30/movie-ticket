<template>
  <div class="cinema-list">
    <div class="filter-section">
      <el-card>
        <el-form :inline="true" :model="queryParams" class="filter-form">
          <el-form-item label="城市">
            <el-select v-model="queryParams.city" placeholder="全部城市" clearable @change="handleCityChange">
              <el-option label="全部" value="" />
              <el-option v-for="city in cities" :key="city" :label="city" :value="city" />
            </el-select>
          </el-form-item>
          <el-form-item label="区域">
            <el-select v-model="queryParams.district" placeholder="全部区域" clearable @change="handleSearch">
              <el-option label="全部" value="" />
              <el-option v-for="district in districts" :key="district" :label="district" :value="district" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">搜索</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>

    <div class="cinema-grid" v-loading="loading">
      <div class="cinema-card" v-for="cinema in cinemaList" :key="cinema.id" @click="handleCinemaClick(cinema)">
        <div class="cinema-info">
          <h3 class="cinema-name">{{ cinema.name }}</h3>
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
          <div class="cinema-meta">
            <el-tag type="info" v-if="cinema.hallCount">
              <el-icon>
                <OfficeBuilding />
              </el-icon>
              {{ cinema.hallCount }}个影厅
            </el-tag>
            <el-tag type="success" v-if="cinema.status === 1">营业中</el-tag>
            <el-tag type="danger" v-if="cinema.status === 0">已关闭</el-tag>
          </div>
        </div>
      </div>
    </div>

    <div class="pagination-section" v-if="total > 0">
      <Pagination v-model:current="queryParams.page" v-model:pageSize="queryParams.size" :total="total"
        @change="handlePageChange" />
    </div>

    <el-empty v-if="!loading && cinemaList.length === 0" description="暂无影院数据" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Location, Phone, OfficeBuilding } from '@element-plus/icons-vue'
import { cinemaApi } from '@/api/cinema'
import { Pagination } from '@/components'
import type { Cinema, CinemaQuery } from '@/types/cinema'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const queryParams = ref<CinemaQuery>({
  page: 1,
  size: 12,
  city: '',
  district: '',
  status: 1
})

const cinemaList = ref<Cinema[]>([])
const total = ref(0)
const cities = ref<string[]>([])
const districts = ref<string[]>([])

const fetchCities = async () => {
  try {
    const res = await cinemaApi.getCities()
    cities.value = res || []
  } catch (error) {
    console.error('获取城市列表失败:', error)
  }
}

const fetchDistricts = async (city: string) => {
  if (!city) {
    districts.value = []
    return
  }
  try {
    const res = await cinemaApi.getDistrictsByCity(city)
    districts.value = res || []
  } catch (error) {
    console.error('获取区域列表失败:', error)
    districts.value = []
  }
}

const handleCityChange = (city: string) => {
  queryParams.value.district = ''
  if (city) {
    fetchDistricts(city)
  } else {
    districts.value = []
  }
  handleSearch()
}

const fetchCinemas = async () => {
  loading.value = true
  try {
    const res = await cinemaApi.getCinemasList(queryParams.value)
    cinemaList.value = res.list || []
    total.value = res.total || 0
  } catch (error) {
    console.error('获取影院列表失败:', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  queryParams.value.page = 1
  fetchCinemas()
}

const handleReset = () => {
  queryParams.value = {
    page: 1,
    size: 12,
    city: '',
    district: '',
    status: 1
  }
  fetchCinemas()
}

const handlePageChange = (page: number, pageSize: number) => {
  queryParams.value.page = page
  queryParams.value.size = pageSize
  fetchCinemas()
}

const handleCinemaClick = (cinema: Cinema) => {
  router.push(`/cinemas/${cinema.id}`)
}

watch(
  () => route.query,
  newQuery => {
    if (newQuery.city) {
      queryParams.value.city = newQuery.city as string
    }
    if (newQuery.district) {
      queryParams.value.district = newQuery.district as string
    }
    fetchCinemas()
  },
  { immediate: true }
)

onMounted(() => {
  fetchCities()
  if (!route.query.city && !route.query.district) {
    fetchCinemas()
  } else {
    if (route.query.city) {
      fetchDistricts(route.query.city as string)
    }
  }
})
</script>

<style scoped lang="scss">
@import '@/styles/variables.scss';

.cinema-list {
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

  .cinema-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
    gap: 20px;
    margin-bottom: 32px;
    min-height: 400px;

    .cinema-card {
      background: #fff;
      border-radius: 8px;
      overflow: hidden;
      cursor: pointer;
      transition: all 0.3s;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);

      &:hover {
        transform: translateY(-4px);
        box-shadow: 0 8px 16px rgba(0, 0, 0, 0.15);
      }

      .cinema-info {
        padding: 20px;

        .cinema-name {
          font-size: 18px;
          font-weight: bold;
          color: $text-primary;
          margin: 0 0 12px 0;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .cinema-address,
        .cinema-phone {
          display: flex;
          align-items: center;
          gap: 6px;
          font-size: 14px;
          color: $text-secondary;
          margin: 0 0 8px 0;
        }

        .cinema-meta {
          display: flex;
          flex-wrap: wrap;
          gap: 8px;
          margin-top: 12px;

          :deep(.el-tag) {
            display: flex !important;
            flex-direction: row !important;
            align-items: center !important;
            line-height: 1 !important;

            .el-icon {
              display: inline-flex;
              align-items: center;
              margin-right: 4px;
              line-height: 1;
            }
          }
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
  .cinema-list {
    padding: 16px;

    .filter-section {
      .filter-form {
        :deep(.el-form-item) {
          width: 100%;
          margin-right: 0;
        }
      }
    }

    .cinema-grid {
      grid-template-columns: 1fr;
      gap: 16px;
    }
  }
}
</style>
