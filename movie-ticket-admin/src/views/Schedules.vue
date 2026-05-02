<template>
  <div class="schedule-management">
    <div class="page-header">
      <div class="header-content">
        <div class="header-title">
          <el-icon class="title-icon">
            <Tickets />
          </el-icon>
          <h2>排片管理</h2>
        </div>
        <p class="header-desc">管理影片排期，设置场次时间和票价，监控上座率数据</p>
      </div>
      <div class="header-actions">
        <div class="view-switch">
          <el-tooltip content="表格视图" placement="top">
            <div class="view-btn" :class="{ active: viewMode === 'table' }" @click="viewMode = 'table'">
              <el-icon>
                <List />
              </el-icon>
            </div>
          </el-tooltip>
          <el-tooltip content="时间线视图" placement="top">
            <div class="view-btn" :class="{ active: viewMode === 'timeline' }" @click="viewMode = 'timeline'">
              <el-icon>
                <DataLine />
              </el-icon>
            </div>
          </el-tooltip>
        </div>
        <el-button type="primary" class="add-btn" @click="handleAdd">
          <el-icon>
            <Plus />
          </el-icon>
          添加排片
        </el-button>
      </div>
    </div>

    <div class="stats-section">
      <div class="stat-card" v-for="(stat, index) in statsData" :key="index" :style="{ '--stat-color': stat.color }">
        <div class="stat-icon-wrapper">
          <el-icon class="stat-icon">
            <component :is="stat.icon" />
          </el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stat.value }}</div>
          <div class="stat-label">{{ stat.label }}</div>
        </div>
        <div class="stat-trend" v-if="stat.trend">
          <el-icon :class="stat.trend > 0 ? 'up' : 'down'">
            <component :is="stat.trend > 0 ? 'Top' : 'Bottom'" />
          </el-icon>
          <span>{{ Math.abs(stat.trend) }}%</span>
        </div>
      </div>
    </div>

    <el-card class="main-card">
      <div class="search-section">
        <div class="quick-filters">
          <div class="filter-label">快速筛选</div>
          <div class="filter-tags">
            <el-tag v-for="tag in quickDateTags" :key="tag.value" :type="activeQuickDate === tag.value ? '' : 'info'"
              :effect="activeQuickDate === tag.value ? 'dark' : 'plain'" @click="handleQuickDate(tag.value)"
              class="filter-tag">
              {{ tag.label }}
            </el-tag>
          </div>
        </div>

        <div class="search-divider"></div>

        <div class="search-form-wrapper">
          <div class="search-title">
            <el-icon>
              <Search />
            </el-icon>
            <span>高级筛选</span>
          </div>
          <el-form :inline="true" :model="queryParams" class="search-form">
            <el-form-item label="影院">
              <el-select v-model="queryParams.cinemaId" placeholder="请选择影院" clearable filterable>
                <el-option v-for="cinema in cinemaList" :key="cinema.id" :label="cinema.name" :value="cinema.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="影片">
              <el-select v-model="queryParams.filmId" placeholder="请选择影片" clearable filterable>
                <el-option v-for="film in filmList" :key="film.id" :label="film.title" :value="film.id" />
              </el-select>
            </el-form-item>
            <el-form-item label="日期">
              <el-date-picker v-model="queryParams.date" type="date" placeholder="请选择日期" format="YYYY-MM-DD"
                value-format="YYYY-MM-DD" clearable @change="activeQuickDate = ''" />
            </el-form-item>
            <el-form-item label="状态">
              <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
                <el-option label="全部" :value="undefined" />
                <el-option label="正常" :value="1">
                  <div class="status-option">
                    <span class="status-dot normal"></span>
                    正常
                  </div>
                </el-option>
                <el-option label="已取消" :value="0">
                  <div class="status-option">
                    <span class="status-dot cancelled"></span>
                    已取消
                  </div>
                </el-option>
              </el-select>
            </el-form-item>
            <el-form-item class="search-buttons">
              <el-button type="primary" @click="handleQuery">
                <el-icon>
                  <Search />
                </el-icon>
                查询
              </el-button>
              <el-button @click="handleReset">
                <el-icon>
                  <Refresh />
                </el-icon>
                重置
              </el-button>
            </el-form-item>
          </el-form>
        </div>
      </div>

      <div class="batch-actions" v-if="selectedRows.length > 0">
        <div class="batch-info">
          <el-icon>
            <InfoFilled />
          </el-icon>
          已选择 <span class="count">{{ selectedRows.length }}</span> 项
        </div>
        <div class="batch-buttons">
          <el-button type="success" size="small" @click="handleBatchStatus(1)">
            <el-icon>
              <CircleCheck />
            </el-icon>
            批量恢复
          </el-button>
          <el-button type="warning" size="small" @click="handleBatchStatus(0)">
            <el-icon>
              <CircleClose />
            </el-icon>
            批量取消
          </el-button>
          <el-button type="danger" size="small" @click="handleBatchDelete">
            <el-icon>
              <Delete />
            </el-icon>
            批量删除
          </el-button>
        </div>
      </div>

      <div class="table-section" v-show="viewMode === 'table'">
        <el-table ref="tableRef" :data="scheduleList" v-loading="loading" class="schedule-table"
          :header-cell-style="{ background: '#fafafa', color: '#606266', fontWeight: '600' }"
          @selection-change="handleSelectionChange" row-key="id">
          <el-table-column type="selection" width="50" align="center" />
          <el-table-column prop="id" label="ID" width="70" align="center">
            <template #default="{ row }">
              <span class="id-badge">#{{ row.id }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="filmId" label="影片信息" min-width="160">
            <template #default="{ row }">
              <div class="film-cell">
                <div class="film-poster">
                  <img :src="getFilmPoster(row.filmId)" :alt="getFilmTitle(row.filmId)" />
                  <div class="film-rating" v-if="getFilmRating(row.filmId)">
                    {{ getFilmRating(row.filmId) }}
                  </div>
                </div>
                <div class="film-info">
                  <div class="film-title">{{ getFilmTitle(row.filmId) }}</div>
                  <div class="film-meta">
                    <span class="film-duration" v-if="getFilmDuration(row.filmId)">
                      <el-icon>
                        <Timer />
                      </el-icon>
                      {{ getFilmDuration(row.filmId) }}分钟
                    </span>
                    <span class="film-genre" v-if="getFilmGenre(row.filmId)">
                      {{ getFilmGenre(row.filmId) }}
                    </span>
                  </div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="cinemaId" label="影院/影厅" width="220">
            <template #default="{ row }">
              <div class="cinema-hall-cell">
                <div class="cinema-name">
                  <el-icon>
                    <OfficeBuilding />
                  </el-icon>
                  {{ getCinemaName(row.cinemaId) }}
                </div>
                <div class="hall-name">
                  <el-icon>
                    <VideoCamera />
                  </el-icon>
                  {{ getHallName(row.hallId) }}
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="放映时间" width="200">
            <template #default="{ row }">
              <div class="time-cell">
                <div class="time-main">
                  <el-icon>
                    <Clock />
                  </el-icon>
                  <span class="time-range">
                    {{ formatTime(row.startTime) }} - {{ formatTime(row.endTime) }}
                  </span>
                </div>
                <div class="time-date" :class="{ 'is-today': isToday(row.startTime) }">
                  <el-icon>
                    <Calendar />
                  </el-icon>
                  {{ formatDate(row.startTime) }}
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="price" label="票价" width="120" align="center">
            <template #default="{ row }">
              <div class="price-cell">
                <span class="price-symbol">¥</span>
                <span class="price-value">{{ row.price?.toFixed(0) }}</span>
                <span class="price-unit">/张</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="座位销售" width="200" align="center">
            <template #default="{ row }">
              <div class="seat-sales-cell">
                <div class="seat-numbers">
                  <span class="sold">{{ row.bookedSeats || 0 }}</span>
                  <span class="separator">/</span>
                  <span class="total">{{ row.totalSeats || (row.bookedSeats + row.remainingSeats) || 0 }}</span>
                  <span class="unit">座</span>
                </div>
                <div class="occupancy-bar">
                  <div class="occupancy-fill" :style="{
                    width: calculateOccupancy(row) + '%',
                    background: getOccupancyGradient(calculateOccupancy(row))
                  }"></div>
                </div>
                <div class="occupancy-text" :style="{ color: getOccupancyColor(calculateOccupancy(row)) }">
                  <el-icon>
                    <TrendCharts />
                  </el-icon>
                  {{ calculateOccupancy(row).toFixed(1) }}% 上座率
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100" align="center">
            <template #default="{ row }">
              <div class="status-cell" :class="row.status === 1 ? 'normal' : 'cancelled'">
                <span class="status-indicator"></span>
                <span class="status-text">{{ row.status === 1 ? '正常' : '已取消' }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right" align="center">
            <template #default="{ row }">
              <div class="action-buttons">
                <el-tooltip content="编辑" placement="top">
                  <el-button type="primary" size="small" class="action-btn icon-btn" @click="handleEdit(row)">
                    <el-icon>
                      <Edit />
                    </el-icon>
                  </el-button>
                </el-tooltip>
                <el-tooltip :content="row.status === 0 ? '恢复' : '取消'" placement="top">
                  <el-button :type="row.status === 0 ? 'success' : 'warning'" size="small" class="action-btn icon-btn"
                    @click="handleUpdateStatus(row)">
                    <el-icon>
                      <component :is="row.status === 0 ? 'CircleCheck' : 'CircleClose'" />
                    </el-icon>
                  </el-button>
                </el-tooltip>
                <el-tooltip content="删除" placement="top">
                  <el-button type="danger" size="small" class="action-btn icon-btn" @click="handleDelete(row)">
                    <el-icon>
                      <Delete />
                    </el-icon>
                  </el-button>
                </el-tooltip>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-container">
          <el-pagination v-model:current-page="queryParams.page" v-model:page-size="queryParams.size"
            :page-sizes="[10, 20, 50, 100]" :total="total" layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange" @current-change="handleCurrentChange" />
        </div>
      </div>

      <div class="timeline-section" v-show="viewMode === 'timeline'">
        <div class="timeline-header">
          <div class="timeline-nav">
            <el-button circle @click="navigateTimeline(-1)">
              <el-icon>
                <ArrowLeft />
              </el-icon>
            </el-button>
            <div class="timeline-date">
              <el-icon>
                <Calendar />
              </el-icon>
              {{ timelineDateLabel }}
            </div>
            <el-button circle @click="navigateTimeline(1)">
              <el-icon>
                <ArrowRight />
              </el-icon>
            </el-button>
          </div>
          <el-button @click="goToToday" :disabled="isTimelineToday">
            <el-icon>
              <Clock />
            </el-icon>
            回到今天
          </el-button>
        </div>

        <div class="timeline-body" v-loading="loading">
          <div class="timeline-hours">
            <div class="hour-label" v-for="hour in 24" :key="hour">
              {{ String(hour - 1).padStart(2, '0') }}:00
            </div>
          </div>
          <div class="timeline-content">
            <div class="timeline-grid">
              <div class="grid-line" v-for="hour in 24" :key="hour"></div>
            </div>
            <div class="timeline-halls">
              <div class="hall-lane" v-for="hall in timelineHalls" :key="hall.id">
                <div class="hall-lane-header">
                  <el-icon>
                    <VideoCamera />
                  </el-icon>
                  {{ hall.name }}
                </div>
                <div class="hall-lane-body">
                  <div class="schedule-block" v-for="schedule in getSchedulesByHall(hall.id)" :key="schedule.id"
                    :style="getScheduleBlockStyle(schedule)" :class="{ cancelled: schedule.status === 0 }"
                    @click="handleEdit(schedule)">
                    <div class="block-film">{{ getFilmTitle(schedule.filmId) }}</div>
                    <div class="block-time">
                      {{ formatTime(schedule.startTime) }} - {{ formatTime(schedule.endTime) }}
                    </div>
                    <div class="block-price">¥{{ schedule.price?.toFixed(0) }}</div>
                  </div>
                </div>
              </div>
            </div>
            <div class="timeline-empty" v-if="timelineHalls.length === 0">
              <el-empty description="请选择影院查看排片时间线" />
            </div>
          </div>
        </div>
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="650px" class="schedule-dialog"
      @close="handleDialogClose">
      <template #header>
        <div class="dialog-header">
          <el-icon class="dialog-icon">
            <Tickets />
          </el-icon>
          <span>{{ dialogTitle }}</span>
        </div>
      </template>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" class="schedule-form">
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="影片" prop="filmId">
              <el-select v-model="form.filmId" placeholder="请选择影片" filterable style="width: 100%">
                <el-option v-for="film in filmList" :key="film.id" :label="film.title" :value="film.id">
                  <div class="film-option">
                    <span class="film-option-title">{{ film.title }}</span>
                    <span class="film-option-duration">{{ film.duration }}分钟</span>
                  </div>
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="影院" prop="cinemaId">
              <el-select v-model="form.cinemaId" placeholder="请选择影院" @change="handleCinemaChange" style="width: 100%">
                <el-option v-for="cinema in cinemaList" :key="cinema.id" :label="cinema.name" :value="cinema.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="影厅" prop="hallId">
              <el-select v-model="form.hallId" placeholder="请选择影厅" :disabled="!form.cinemaId" style="width: 100%">
                <el-option v-for="hall in hallList" :key="hall.id" :label="hall.name" :value="hall.id">
                  <div class="hall-option">
                    <span>{{ hall.name }}</span>
                    <span class="hall-type-tag">{{ hall.type || '普通厅' }}</span>
                  </div>
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="开始时间" prop="startTime">
              <el-date-picker v-model="form.startTime" type="datetime" placeholder="请选择开始时间" format="YYYY-MM-DD HH:mm"
                value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="结束时间" prop="endTime">
              <el-date-picker v-model="form.endTime" type="datetime" placeholder="请选择结束时间" format="YYYY-MM-DD HH:mm"
                value-format="YYYY-MM-DD HH:mm:ss" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="票价" prop="price">
              <el-input-number v-model="form.price" :min="0.01" :precision="2" :step="10" style="width: 100%"
                :formatter="value => `¥ ${value}`" :parser="value => value.replace(/¥\s?/g, '')" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="正常" :value="1">
                  <div class="status-option">
                    <span class="status-dot normal"></span>
                    正常
                  </div>
                </el-option>
                <el-option label="已取消" :value="0">
                  <div class="status-option">
                    <span class="status-dot cancelled"></span>
                    已取消
                  </div>
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
            <el-icon>
              <Check />
            </el-icon>
            确定保存
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, watch, markRaw } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  Tickets, Plus, Search, Refresh, OfficeBuilding, VideoCamera,
  Edit, Delete, Check, CircleCheck, CircleClose, Clock, Timer,
  TrendCharts, User, Money, List, DataLine, Calendar, ArrowLeft,
  ArrowRight, InfoFilled, Top, Bottom
} from '@element-plus/icons-vue'
import { scheduleApi } from '@/api/schedule'
import { cinemaApi } from '@/api/cinema'
import { hallApi } from '@/api/hall'
import { filmApi } from '@/api/film'
import type { Schedule } from '@/api/schedule'
import type { Cinema } from '@/api/cinema'
import type { Hall } from '@/api/hall'
import type { Film } from '@/types/film'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref<FormInstance>()
const tableRef = ref()
const scheduleList = ref<Schedule[]>([])
const cinemaList = ref<Cinema[]>([])
const filmList = ref<Film[]>([])
const hallList = ref<Hall[]>([])
const allHalls = ref<Hall[]>([])
const total = ref(0)
const selectedRows = ref<Schedule[]>([])
const viewMode = ref<'table' | 'timeline'>('table')
const activeQuickDate = ref('')
const timelineDate = ref(new Date())

const quickDateTags = [
  { label: '今日', value: 'today' },
  { label: '明日', value: 'tomorrow' },
  { label: '本周', value: 'week' },
  { label: '下周', value: 'nextWeek' }
]

const queryParams = reactive({
  page: 1,
  size: 10,
  cinemaId: undefined as number | undefined,
  filmId: undefined as number | undefined,
  date: '',
  status: undefined as number | undefined
})

const form = reactive<Partial<Schedule>>({
  cinemaId: undefined,
  hallId: undefined,
  filmId: undefined,
  startTime: '',
  endTime: '',
  price: 50,
  status: 1
})

const rules: FormRules = {
  cinemaId: [{ required: true, message: '请选择影院', trigger: 'change' }],
  hallId: [{ required: true, message: '请选择影厅', trigger: 'change' }],
  filmId: [{ required: true, message: '请选择影片', trigger: 'change' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }],
  price: [{ required: true, message: '请输入票价', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const statsData = computed(() => {
  const totalSchedules = total.value
  const normalSchedules = scheduleList.value.filter(s => s.status === 1).length
  const cancelledSchedules = scheduleList.value.filter(s => s.status === 0).length
  const avgOccupancy = scheduleList.value.length > 0
    ? scheduleList.value.reduce((sum, s) => sum + calculateOccupancy(s), 0) / scheduleList.value.length
    : 0

  return [
    {
      label: '排片总数',
      value: totalSchedules,
      icon: markRaw(Tickets),
      color: '#fc4a1a',
      trend: 12
    },
    {
      label: '正常场次',
      value: normalSchedules,
      icon: markRaw(CircleCheck),
      color: '#67c23a',
      trend: 8
    },
    {
      label: '已取消',
      value: cancelledSchedules,
      icon: markRaw(CircleClose),
      color: '#f56c6c',
      trend: -5
    },
    {
      label: '平均上座率',
      value: avgOccupancy.toFixed(1) + '%',
      icon: markRaw(TrendCharts),
      color: '#e6a23c',
      trend: 15
    }
  ]
})

const timelineDateLabel = computed(() => {
  const date = timelineDate.value
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  const weekday = weekdays[date.getDay()]
  return `${year}年${month}月${day}日 ${weekday}`
})

const isTimelineToday = computed(() => {
  const today = new Date()
  return timelineDate.value.toDateString() === today.toDateString()
})

const timelineHalls = computed(() => {
  if (!queryParams.cinemaId) return []
  return allHalls.value.filter(h => h.cinemaId === queryParams.cinemaId)
})

const calculateOccupancy = (schedule: Schedule) => {
  const total = schedule.totalSeats || (schedule.bookedSeats + schedule.remainingSeats) || 0
  if (total === 0) return 0
  return ((schedule.bookedSeats || 0) / total) * 100
}

const getOccupancyColor = (occupancy: number) => {
  if (occupancy >= 80) return '#67c23a'
  if (occupancy >= 50) return '#e6a23c'
  if (occupancy >= 30) return '#409eff'
  return '#909399'
}

const getOccupancyGradient = (occupancy: number) => {
  if (occupancy >= 80) return 'linear-gradient(90deg, #67c23a, #85ce61)'
  if (occupancy >= 50) return 'linear-gradient(90deg, #e6a23c, #f0c78a)'
  if (occupancy >= 30) return 'linear-gradient(90deg, #409eff, #79bbff)'
  return 'linear-gradient(90deg, #909399, #c0c4cc)'
}

const parseDateTime = (datetime: string) => {
  if (!datetime) return null
  return new Date(datetime.replace(' ', 'T'))
}

const formatTime = (datetime: string) => {
  if (!datetime) return '-'
  const date = parseDateTime(datetime)
  if (!date) return '-'
  return date.getHours().toString().padStart(2, '0') + ':' + date.getMinutes().toString().padStart(2, '0')
}

const formatDate = (datetime: string) => {
  if (!datetime) return '-'
  const date = parseDateTime(datetime)
  if (!date) return '-'
  const now = new Date()
  const isToday = date.toDateString() === now.toDateString()
  const tomorrow = new Date(now)
  tomorrow.setDate(tomorrow.getDate() + 1)
  const isTomorrow = date.toDateString() === tomorrow.toDateString()

  const month = (date.getMonth() + 1).toString().padStart(2, '0')
  const day = date.getDate().toString().padStart(2, '0')
  const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']
  const weekday = weekdays[date.getDay()]

  if (isToday) return `今天 ${weekday}`
  if (isTomorrow) return `明天 ${weekday}`
  return `${month}-${day} ${weekday}`
}

const isToday = (datetime: string) => {
  if (!datetime) return false
  const date = parseDateTime(datetime)
  if (!date) return false
  const now = new Date()
  return date.toDateString() === now.toDateString()
}

const handleQuickDate = (value: string) => {
  activeQuickDate.value = value
  const today = new Date()
  let targetDate: Date

  switch (value) {
    case 'today':
      targetDate = today
      break
    case 'tomorrow':
      targetDate = new Date(today)
      targetDate.setDate(targetDate.getDate() + 1)
      break
    case 'week':
      targetDate = today
      break
    case 'nextWeek':
      targetDate = new Date(today)
      targetDate.setDate(targetDate.getDate() + 7)
      break
    default:
      return
  }

  queryParams.date = targetDate.toISOString().split('T')[0]
  handleQuery()
}

const handleSelectionChange = (rows: Schedule[]) => {
  selectedRows.value = rows
}

const handleBatchStatus = async (status: number) => {
  const statusText = status === 1 ? '恢复' : '取消'
  try {
    await ElMessageBox.confirm(`确定要批量${statusText} ${selectedRows.value.length} 个排片吗?`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await Promise.all(
      selectedRows.value.map(row =>
        scheduleApi.updateScheduleStatus(row.id!, status)
      )
    )

    ElMessage.success(`批量${statusText}成功`)
    selectedRows.value = []
    tableRef.value?.clearSelection()
    getScheduleList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(`确定要批量删除 ${selectedRows.value.length} 个排片吗？删除后无法恢复。`, '删除确认', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await Promise.all(
      selectedRows.value.map(row =>
        scheduleApi.deleteSchedule(row.id!)
      )
    )

    ElMessage.success('批量删除成功')
    selectedRows.value = []
    tableRef.value?.clearSelection()
    getScheduleList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

const navigateTimeline = (direction: number) => {
  const newDate = new Date(timelineDate.value)
  newDate.setDate(newDate.getDate() + direction)
  timelineDate.value = newDate
}

const goToToday = () => {
  timelineDate.value = new Date()
}

const getSchedulesByHall = (hallId: number) => {
  return scheduleList.value.filter(s => s.hallId === hallId)
}

const getScheduleBlockStyle = (schedule: Schedule) => {
  const startTime = parseDateTime(schedule.startTime!)
  const endTime = parseDateTime(schedule.endTime!)
  
  if (!startTime || !endTime) {
    return { left: '0%', width: '0%' }
  }

  const startMinutes = startTime.getHours() * 60 + startTime.getMinutes()
  const endMinutes = endTime.getHours() * 60 + endTime.getMinutes()
  const duration = endMinutes - startMinutes

  const left = (startMinutes / (24 * 60)) * 100
  const width = (duration / (24 * 60)) * 100

  return {
    left: `${left}%`,
    width: `${Math.max(width, 3)}%`
  }
}

const getScheduleList = async () => {
  loading.value = true
  try {
    const res = await scheduleApi.getSchedulesList(queryParams)
    scheduleList.value = res.list || []
    total.value = res.total || 0
  } catch (error: any) {
    ElMessage.error(error.message || '获取排片列表失败')
  } finally {
    loading.value = false
  }
}

const getCinemaList = async () => {
  try {
    const res = await cinemaApi.getCinemasList({ page: 1, size: 100 })
    cinemaList.value = res.list || []
  } catch (error) {
    console.error('获取影院列表失败:', error)
  }
}

const getFilmList = async () => {
  try {
    const res = await filmApi.getFilmsList({ page: 1, size: 100 })
    filmList.value = res.list || []
  } catch (error) {
    console.error('获取影片列表失败:', error)
  }
}

const loadAllHalls = async () => {
  try {
    for (const cinema of cinemaList.value) {
      const halls = await hallApi.getHallsByCinemaId(cinema.id)
      if (halls && halls.length > 0) {
        allHalls.value.push(...halls)
      }
    }
  } catch (error) {
    console.error('获取影厅列表失败:', error)
  }
}

const getHallList = async (cinemaId: number) => {
  try {
    const halls = await hallApi.getHallsByCinemaId(cinemaId)
    hallList.value = halls || []
  } catch (error) {
    hallList.value = []
  }
}

const handleCinemaChange = (cinemaId: number) => {
  form.hallId = undefined
  hallList.value = []
  if (cinemaId) {
    getHallList(cinemaId)
  }
}

const handleQuery = () => {
  queryParams.page = 1
  getScheduleList()
}

const handleReset = () => {
  queryParams.cinemaId = undefined
  queryParams.filmId = undefined
  queryParams.date = ''
  queryParams.status = undefined
  queryParams.page = 1
  activeQuickDate.value = ''
  getScheduleList()
}

const handleAdd = () => {
  dialogTitle.value = '添加排片'
  dialogVisible.value = true
}

const handleEdit = (row: Schedule) => {
  dialogTitle.value = '编辑排片'
  Object.assign(form, row)
  dialogVisible.value = true
  if (row.cinemaId) {
    getHallList(row.cinemaId)
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitLoading.value = true
    try {
      if (form.id) {
        await scheduleApi.updateSchedule(form as Schedule)
        ElMessage.success('更新成功')
      } else {
        await scheduleApi.addSchedule(form as Schedule)
        ElMessage.success('添加成功')
      }
      dialogVisible.value = false
      getScheduleList()
    } catch (error: any) {
      ElMessage.error(error.message || '操作失败')
    } finally {
      submitLoading.value = false
    }
  })
}

const handleUpdateStatus = async (row: Schedule) => {
  const newStatus = row.status === 0 ? 1 : 0
  const statusText = newStatus === 1 ? '恢复' : '取消'

  try {
    await ElMessageBox.confirm(`确定要${statusText}该排片吗?`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await scheduleApi.updateScheduleStatus(row.id!, newStatus)
    ElMessage.success(`${statusText}成功`)
    getScheduleList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

const handleDelete = async (row: Schedule) => {
  try {
    await ElMessageBox.confirm('确定要删除该排片吗？删除后无法恢复。', '删除确认', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await scheduleApi.deleteSchedule(row.id!)
    ElMessage.success('删除成功')
    getScheduleList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
  Object.assign(form, {
    cinemaId: undefined,
    hallId: undefined,
    filmId: undefined,
    startTime: '',
    endTime: '',
    price: 50,
    status: 1
  })
  hallList.value = []
}

const handleSizeChange = (size: number) => {
  queryParams.size = size
  getScheduleList()
}

const handleCurrentChange = (page: number) => {
  queryParams.page = page
  getScheduleList()
}

const getFilmTitle = (filmId: number) => {
  const film = filmList.value.find(f => f.id === filmId)
  return film?.title || '未知'
}

const getFilmPoster = (filmId: number) => {
  const film = filmList.value.find(f => f.id === filmId)
  return film?.posterUrl || 'https://via.placeholder.com/40x56?text=No'
}

const getFilmDuration = (filmId: number) => {
  const film = filmList.value.find(f => f.id === filmId)
  return film?.duration
}

const getFilmRating = (filmId: number) => {
  const film = filmList.value.find(f => f.id === filmId)
  return film?.rating?.toFixed(1)
}

const getFilmGenre = (filmId: number) => {
  const film = filmList.value.find(f => f.id === filmId)
  return film?.genre
}

const getCinemaName = (cinemaId: number) => {
  const cinema = cinemaList.value.find(c => c.id === cinemaId)
  return cinema?.name || '未知'
}

const getHallName = (hallId: number) => {
  const hall = allHalls.value.find(h => h.id === hallId)
  return hall?.name || '未知'
}

watch(viewMode, (newMode) => {
  if (newMode === 'timeline') {
    queryParams.size = 100
    getScheduleList()
  }
})

onMounted(async () => {
  await getCinemaList()
  await loadAllHalls()
  getScheduleList()
  getFilmList()
})
</script>

<style scoped>
.schedule-management {
  padding: 20px;
  background: linear-gradient(180deg, #f5f7fa 0%, #fff 100%);
  min-height: calc(100vh - 60px);
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 24px;
  background: linear-gradient(135deg, #fc4a1a 0%, #f7b733 100%);
  border-radius: 16px;
  color: #fff;
  box-shadow: 0 10px 40px rgba(252, 74, 26, 0.25);
}

.header-content {
  flex: 1;
}

.header-title {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.title-icon {
  font-size: 28px;
}

.header-title h2 {
  margin: 0;
  font-size: 24px;
  font-weight: 600;
}

.header-desc {
  margin: 0;
  opacity: 0.9;
  font-size: 14px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 16px;
}

.view-switch {
  display: flex;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 10px;
  padding: 4px;
  backdrop-filter: blur(10px);
}

.view-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  color: rgba(255, 255, 255, 0.8);
}

.view-btn:hover {
  background: rgba(255, 255, 255, 0.2);
}

.view-btn.active {
  background: rgba(255, 255, 255, 0.3);
  color: #fff;
}

.add-btn {
  padding: 12px 24px;
  font-size: 15px;
  border-radius: 10px;
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  backdrop-filter: blur(10px);
}

.add-btn:hover {
  background: rgba(255, 255, 255, 0.3);
  border-color: rgba(255, 255, 255, 0.5);
}

.stats-section {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  position: relative;
  background: #fff;
  border-radius: 16px;
  padding: 20px 24px;
  display: flex;
  align-items: center;
  gap: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  overflow: hidden;
  transition: all 0.3s ease;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.1);
}

.stat-icon-wrapper {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  background: linear-gradient(135deg, var(--stat-color) 0%, var(--stat-color) 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 26px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.stat-info {
  flex: 1;
  position: relative;
  z-index: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
  line-height: 1.2;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 12px;
  padding: 4px 8px;
  border-radius: 12px;
}

.stat-trend .up {
  color: #67c23a;
}

.stat-trend .down {
  color: #f56c6c;
}

.stat-trend:has(.up) {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.stat-trend:has(.down) {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.main-card {
  border-radius: 16px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.main-card :deep(.el-card__body) {
  padding: 0;
}

.search-section {
  padding: 20px 24px;
  border-bottom: 1px solid #f0f0f0;
  background: #fafafa;
  border-radius: 16px 16px 0 0;
}

.quick-filters {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.filter-label {
  font-size: 14px;
  font-weight: 500;
  color: #606266;
}

.filter-tags {
  display: flex;
  gap: 8px;
}

.filter-tag {
  cursor: pointer;
  transition: all 0.3s ease;
}

.filter-tag:hover {
  transform: translateY(-2px);
}

.search-divider {
  height: 1px;
  background: #e4e7ed;
  margin: 16px 0;
}

.search-form-wrapper {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
}

.search-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 500;
  color: #606266;
  margin-bottom: 16px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.search-form .el-form-item {
  margin-bottom: 0;
}

.search-buttons {
  margin-left: auto;
}

.batch-actions {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 24px;
  background: linear-gradient(135deg, #e8f4fd 0%, #d4e8fc 100%);
  border-radius: 10px;
  margin: 16px 24px;
}

.batch-info {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #409eff;
  font-size: 14px;
}

.batch-info .count {
  font-weight: 600;
  font-size: 16px;
}

.batch-buttons {
  display: flex;
  gap: 8px;
}

.table-section {
  padding: 0 24px 24px;
}

.schedule-table {
  border-radius: 12px;
  overflow: hidden;
}

.id-badge {
  display: inline-block;
  padding: 2px 8px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.film-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.film-poster {
  position: relative;
  width: 48px;
  height: 64px;
  border-radius: 6px;
  overflow: hidden;
  flex-shrink: 0;
}

.film-poster img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.film-rating {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.8));
  color: #f7ba2a;
  font-size: 10px;
  font-weight: 600;
  text-align: center;
  padding: 2px;
}

.film-info {
  flex: 1;
  min-width: 0;
}

.film-title {
  font-weight: 600;
  font-size: 14px;
  color: #303133;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.film-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #909399;
}

.film-duration {
  display: flex;
  align-items: center;
  gap: 2px;
}

.film-genre {
  padding: 1px 6px;
  background: #f0f2f5;
  border-radius: 4px;
}

.cinema-hall-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.cinema-name {
  display: flex;
  align-items: center;
  gap: 4px;
  font-weight: 500;
  color: #303133;
}

.hall-name {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
}

.time-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.time-main {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 500;
  color: #303133;
}

.time-range {
  font-size: 13px;
}

.time-date {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
}

.time-date.is-today {
  color: #409eff;
}

.price-cell {
  display: flex;
  align-items: baseline;
  justify-content: center;
}

.price-symbol {
  font-size: 12px;
  color: #f56c6c;
  font-weight: 500;
}

.price-value {
  font-size: 18px;
  font-weight: 700;
  color: #f56c6c;
}

.price-unit {
  font-size: 11px;
  color: #909399;
  margin-left: 2px;
}

.seat-sales-cell {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
}

.seat-numbers {
  font-size: 13px;
}

.seat-numbers .sold {
  font-weight: 600;
  color: #67c23a;
}

.seat-numbers .separator {
  color: #dcdfe6;
  margin: 0 2px;
}

.seat-numbers .total {
  color: #909399;
}

.seat-numbers .unit {
  font-size: 11px;
  color: #c0c4cc;
  margin-left: 2px;
}

.occupancy-bar {
  width: 80px;
  height: 6px;
  background: #f0f2f5;
  border-radius: 3px;
  overflow: hidden;
}

.occupancy-fill {
  height: 100%;
  border-radius: 3px;
  transition: width 0.3s ease;
}

.occupancy-text {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 11px;
  font-weight: 500;
}

.status-cell {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}

.status-indicator {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.status-cell.normal .status-indicator {
  background: #67c23a;
  box-shadow: 0 0 6px rgba(103, 194, 58, 0.5);
}

.status-cell.cancelled .status-indicator {
  background: #f56c6c;
  box-shadow: 0 0 6px rgba(245, 108, 108, 0.5);
}

.status-text {
  font-size: 12px;
  font-weight: 500;
}

.status-cell.normal .status-text {
  color: #67c23a;
}

.status-cell.cancelled .status-text {
  color: #f56c6c;
}

.action-buttons {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}

.action-btn {
  padding: 6px !important;
}

.icon-btn {
  width: 28px;
  height: 28px;
  padding: 0 !important;
  border-radius: 6px;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.timeline-section {
  padding: 24px;
}

.timeline-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.timeline-nav {
  display: flex;
  align-items: center;
  gap: 16px;
}

.timeline-date {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.timeline-body {
  min-height: 400px;
  position: relative;
}

.timeline-hours {
  position: absolute;
  left: 0;
  top: 0;
  bottom: 0;
  width: 60px;
  border-right: 1px solid #e4e7ed;
  background: #fafafa;
  z-index: 10;
}

.hour-label {
  height: 60px;
  display: flex;
  align-items: center;
  padding-left: 8px;
  font-size: 11px;
  color: #909399;
  border-bottom: 1px solid #f0f0f0;
}

.timeline-content {
  margin-left: 60px;
  position: relative;
}

.timeline-grid {
  position: absolute;
  left: 0;
  right: 0;
  top: 0;
  bottom: 0;
}

.grid-line {
  height: 60px;
  border-bottom: 1px solid #f0f0f0;
}

.timeline-halls {
  position: relative;
}

.hall-lane {
  display: flex;
  margin-bottom: 16px;
}

.hall-lane-header {
  width: 120px;
  padding: 8px 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  border-radius: 8px 0 0 8px;
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  font-weight: 500;
}

.hall-lane-body {
  flex: 1;
  height: 48px;
  position: relative;
  background: #f5f7fa;
  border-radius: 0 8px 8px 0;
}

.schedule-block {
  position: absolute;
  top: 4px;
  height: 40px;
  background: linear-gradient(135deg, #409eff 0%, #66b1ff 100%);
  border-radius: 6px;
  padding: 4px 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  overflow: hidden;
  color: #fff;
}

.schedule-block:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
}

.schedule-block.cancelled {
  background: linear-gradient(135deg, #c0c4cc 0%, #dcdfe6 100%);
  opacity: 0.7;
}

.block-film {
  font-size: 11px;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.block-time {
  font-size: 10px;
  opacity: 0.9;
}

.block-price {
  font-size: 10px;
  font-weight: 500;
  margin-top: 2px;
}

.timeline-empty {
  padding: 60px;
  text-align: center;
}

.schedule-dialog .dialog-header {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
}

.dialog-icon {
  color: #fc4a1a;
  font-size: 22px;
}

.schedule-form {
  padding: 10px 0;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.film-option {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.film-option-title {
  font-weight: 500;
}

.film-option-duration {
  font-size: 12px;
  color: #909399;
}

.hall-option {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.hall-type-tag {
  font-size: 11px;
  padding: 2px 6px;
  background: #f0f2f5;
  border-radius: 4px;
  color: #909399;
}

.status-option {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.status-dot.normal {
  background: #67c23a;
}

.status-dot.cancelled {
  background: #f56c6c;
}
</style>