<template>
  <div class="dashboard" v-loading="loading">
    <div class="welcome-section">
      <div class="welcome-content">
        <h1 class="welcome-title">
          <span class="greeting">{{ greetingText }}</span>
          <span class="admin-name">{{ admin?.realName || admin?.username || '管理员' }}</span>
        </h1>
        <p class="welcome-subtitle">欢迎回到电影票务管理系统，今天也要加油哦！</p>
      </div>
      <div class="welcome-date">
        <div class="date-main">{{ currentDate }}</div>
        <div class="date-week">{{ currentWeek }}</div>
      </div>
    </div>

    <el-row :gutter="20" class="stat-row">
      <el-col :xs="24" :sm="12" :md="6" v-for="(item, index) in statCards" :key="index">
        <div class="stat-card" :style="{ '--card-gradient': item.gradient }">
          <div class="stat-card-bg">
            <component :is="item.icon" class="stat-bg-icon" />
          </div>
          <div class="stat-card-content">
            <div class="stat-icon-wrapper">
              <component :is="item.icon" class="stat-icon" />
            </div>
            <div class="stat-info">
              <div class="stat-value">
                <span class="value-number">{{ animatedValues[index] }}</span>
                <span class="value-unit">{{ item.unit }}</span>
              </div>
              <div class="stat-label">{{ item.label }}</div>
            </div>
            <div class="stat-trend" :class="item.trend > 0 ? 'up' : 'down'">
              <el-icon>
                <component :is="item.trend > 0 ? 'Top' : 'Bottom'" />
              </el-icon>
              <span>{{ Math.abs(item.trend).toFixed(1) }}%</span>
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :lg="16">
        <el-card class="chart-card order-trend-card">
          <template #header>
            <div class="card-header">
              <div class="card-title">
                <el-icon class="title-icon">
                  <TrendCharts />
                </el-icon>
                <span>订单趋势</span>
              </div>
              <div class="card-actions">
                <el-radio-group v-model="orderTrendRange" size="small">
                  <el-radio-button value="7">近7天</el-radio-button>
                  <el-radio-button value="30">近30天</el-radio-button>
                  <el-radio-button value="custom">自定义</el-radio-button>
                </el-radio-group>
                <el-date-picker
                  v-if="orderTrendRange === 'custom'"
                  v-model="customDateRange"
                  type="daterange"
                  range-separator="至"
                  start-placeholder="开始日期"
                  end-placeholder="结束日期"
                  size="small"
                  :shortcuts="dateShortcuts"
                  :disabled-date="disabledDate"
                  value-format="YYYY-MM-DD"
                  class="custom-date-picker"
                />
              </div>
            </div>
          </template>
          <div ref="orderChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="8">
        <el-card class="chart-card film-type-card">
          <template #header>
            <div class="card-header">
              <div class="card-title">
                <el-icon class="title-icon">
                  <PieChart />
                </el-icon>
                <span>影片类型分布</span>
              </div>
            </div>
          </template>
          <div ref="filmTypeChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :lg="12">
        <el-card class="chart-card cinema-rank-card">
          <template #header>
            <div class="card-header">
              <div class="card-title">
                <el-icon class="title-icon">
                  <Histogram />
                </el-icon>
                <span>影院票房排行</span>
              </div>
            </div>
          </template>
          <div ref="cinemaRankChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card class="quick-actions-card">
          <template #header>
            <div class="card-header">
              <div class="card-title">
                <el-icon class="title-icon">
                  <Operation />
                </el-icon>
                <span>快捷操作</span>
              </div>
            </div>
          </template>
          <div class="quick-actions">
            <div v-for="(action, index) in quickActions" :key="index" class="quick-action-item"
              :style="{ '--action-color': action.color }" @click="$router.push(action.path)">
              <div class="action-icon">
                <el-icon>
                  <component :is="action.icon" />
                </el-icon>
              </div>
              <div class="action-info">
                <div class="action-title">{{ action.title }}</div>
                <div class="action-desc">{{ action.desc }}</div>
              </div>
              <el-icon class="action-arrow">
                <ArrowRight />
              </el-icon>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="chart-row">
      <el-col :xs="24" :lg="12">
        <el-card class="recent-orders-card">
          <template #header>
            <div class="card-header">
              <div class="card-title">
                <el-icon class="title-icon">
                  <List />
                </el-icon>
                <span>最近订单</span>
              </div>
              <el-button type="primary" link size="small" @click="$router.push('/orders')">
                查看全部
              </el-button>
            </div>
          </template>
          <div class="recent-orders">
            <div v-for="(order, index) in recentOrders" :key="index" class="order-item">
              <div class="order-film">{{ order.filmName }}</div>
              <div class="order-info">
                <span class="order-cinema">{{ order.cinemaName }}</span>
                <span class="order-time">{{ formatOrderTime(order.paymentTime) }}</span>
              </div>
              <div class="order-price">{{ order.paymentAmount }}元</div>
              <el-tag :type="order.status === 1 ? 'success' : 'warning'" size="small">
                {{ order.status === 1 ? '已完成' : '待支付' }}
              </el-tag>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :xs="24" :lg="12">
        <el-card class="hot-films-card">
          <template #header>
            <div class="card-header">
              <div class="card-title">
                <el-icon class="title-icon">
                  <Star />
                </el-icon>
                <span>热门影片</span>
              </div>
            </div>
          </template>
          <div class="hot-films">
            <div v-for="(film, index) in hotFilms" :key="index" class="film-item">
              <div class="film-rank" :class="{ top: index < 3 }">{{ index + 1 }}</div>
              <div class="film-poster">
                <img :src="film.posterUrl || defaultPoster" :alt="film.title" />
              </div>
              <div class="film-info">
                <div class="film-name">{{ film.title }}</div>
                <div class="film-stats">
                  <span class="film-score">
                    <el-icon>
                      <Star />
                    </el-icon>
                    {{ film.rating || '-' }}
                  </span>
                  <span class="film-boxoffice">票房 {{ formatBoxOffice(film.boxOffice) }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, shallowRef, watch, markRaw } from 'vue'
import { useAdminStore } from '@/store/admin'
import { statsApi, type DashboardStats, type OrderTrend, type CinemaBoxOffice, type FilmTypeStats, type RecentOrder, type HotFilm } from '@/api/stats'
import * as echarts from 'echarts'
import {
  Film, OfficeBuilding, Tickets, User, TrendCharts, PieChart,
  Operation, ArrowRight, List, Star, Top, Bottom, Histogram
} from '@element-plus/icons-vue'

const adminStore = useAdminStore()
const admin = computed(() => adminStore.admin)

const loading = ref(true)

const greetingText = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) return '夜深了，'
  if (hour < 9) return '早上好，'
  if (hour < 12) return '上午好，'
  if (hour < 14) return '中午好，'
  if (hour < 18) return '下午好，'
  if (hour < 22) return '晚上好，'
  return '夜深了，'
})

const currentDate = computed(() => {
  const now = new Date()
  return now.getFullYear() + '年' + (now.getMonth() + 1) + '月' + now.getDate() + '日'
})

const currentWeek = computed(() => {
  const weeks = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六']
  return weeks[new Date().getDay()]
})

const dashboardStats = ref<DashboardStats | null>(null)
const animatedValues = ref(['0', '0', '0', '0'])

const statCards = computed(() => {
  const stats = dashboardStats.value
  return [
    {
      label: '影片总数',
      value: stats?.filmCount || 0,
      unit: '部',
      icon: markRaw(Film),
      gradient: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
      trend: stats?.orderGrowthRate || 0
    },
    {
      label: '影院总数',
      value: stats?.cinemaCount || 0,
      unit: '家',
      icon: markRaw(OfficeBuilding),
      gradient: 'linear-gradient(135deg, #11998e 0%, #38ef7d 100%)',
      trend: 8.3
    },
    {
      label: '订单总数',
      value: stats?.orderCount || 0,
      unit: '单',
      icon: markRaw(Tickets),
      gradient: 'linear-gradient(135deg, #fc4a1a 0%, #f7b733 100%)',
      trend: stats?.orderGrowthRate || 0
    },
    {
      label: '用户总数',
      value: stats?.userCount || 0,
      unit: '人',
      icon: markRaw(User),
      gradient: 'linear-gradient(135deg, #ee0979 0%, #ff6a00 100%)',
      trend: stats?.userGrowthRate || 0
    }
  ]
})

const quickActions = [
  { title: '添加影片', desc: '录入新影片信息', icon: markRaw(Film), path: '/films', color: '#667eea' },
  { title: '添加影院', desc: '录入新影院信息', icon: markRaw(OfficeBuilding), path: '/cinemas', color: '#11998e' },
  { title: '添加排片', desc: '设置影片排期', icon: markRaw(Tickets), path: '/schedules', color: '#fc4a1a' },
  { title: '系统配置', desc: '管理系统设置', icon: markRaw(Operation), path: '/system', color: '#ee0979' }
]

const recentOrders = ref<RecentOrder[]>([])
const hotFilms = ref<HotFilm[]>([])

const orderTrendRange = ref('7')
const customDateRange = ref<[string, string] | null>(null)
const orderTrendData = ref<OrderTrend[]>([])
const cinemaRankData = ref<CinemaBoxOffice[]>([])
const filmTypeData = ref<FilmTypeStats[]>([])

const orderChartRef = shallowRef<HTMLElement>()
const filmTypeChartRef = shallowRef<HTMLElement>()
const cinemaRankChartRef = shallowRef<HTMLElement>()

let orderChart: echarts.ECharts | null = null
let filmTypeChart: echarts.ECharts | null = null
let cinemaRankChart: echarts.ECharts | null = null

const animateNumber = (target: number, index: number) => {
  const duration = 1500
  const startTime = Date.now()
  const startValue = 0

  const animate = () => {
    const elapsed = Date.now() - startTime
    const progress = Math.min(elapsed / duration, 1)
    const easeProgress = 1 - Math.pow(1 - progress, 3)
    const currentValue = Math.floor(startValue + (target - startValue) * easeProgress)
    animatedValues.value[index] = currentValue.toLocaleString()

    if (progress < 1) {
      requestAnimationFrame(animate)
    }
  }

  requestAnimationFrame(animate)
}

const initOrderChart = () => {
  if (!orderChartRef.value) return

  if (orderChart) {
    orderChart.dispose()
  }
  orderChart = echarts.init(orderChartRef.value)

  const dates = orderTrendData.value.map(item => item.date)
  const orderCounts = orderTrendData.value.map(item => item.orderCount)
  const boxOffices = orderTrendData.value.map(item => item.boxOffice)

  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#eee',
      borderWidth: 1,
      textStyle: { color: '#333' }
    },
    legend: {
      data: ['订单数', '票房'],
      right: '5%',
      top: '0%'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: dates,
      axisLine: { lineStyle: { color: '#e0e0e0' } },
      axisLabel: { color: '#666' }
    },
    yAxis: [
      {
        type: 'value',
        name: '订单数',
        axisLine: { show: false },
        axisTick: { show: false },
        splitLine: { lineStyle: { color: '#f0f0f0', type: 'dashed' } },
        axisLabel: { color: '#666' }
      },
      {
        type: 'value',
        name: '票房(元)',
        axisLine: { show: false },
        axisTick: { show: false },
        splitLine: { show: false },
        axisLabel: { color: '#666' }
      }
    ],
    series: [
      {
        name: '订单数',
        data: orderCounts,
        type: 'line',
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        lineStyle: {
          width: 3,
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: '#667eea' },
            { offset: 1, color: '#764ba2' }
          ])
        },
        itemStyle: {
          color: '#667eea',
          borderColor: '#fff',
          borderWidth: 2
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(102, 126, 234, 0.3)' },
            { offset: 1, color: 'rgba(102, 126, 234, 0.05)' }
          ])
        }
      },
      {
        name: '票房',
        data: boxOffices,
        type: 'line',
        yAxisIndex: 1,
        smooth: true,
        symbol: 'circle',
        symbolSize: 6,
        lineStyle: {
          width: 2,
          color: '#f7b733'
        },
        itemStyle: {
          color: '#f7b733',
          borderColor: '#fff',
          borderWidth: 2
        }
      }
    ]
  }

  orderChart.setOption(option)
}

const initFilmTypeChart = () => {
  if (!filmTypeChartRef.value) return

  if (filmTypeChart) {
    filmTypeChart.dispose()
  }
  filmTypeChart = echarts.init(filmTypeChartRef.value)

  const colors = ['#667eea', '#f7b733', '#38ef7d', '#ee0979', '#764ba2', '#909399', '#fc4a1a', '#11998e', '#636e72', '#e17055', '#00b894', '#0984e3']
  const sortedData = [...filmTypeData.value].sort((a, b) => b.filmCount - a.filmCount)
  const maxDisplayCount = 8
  const displayData = sortedData.slice(0, maxDisplayCount)
  const otherData = sortedData.slice(maxDisplayCount)
  const otherCount = otherData.reduce((sum, item) => sum + item.filmCount, 0)

  const finalData = [...displayData]
  if (otherCount > 0) {
    finalData.push({
      typeName: '其他',
      filmCount: otherCount,
      percentage: parseFloat(((otherCount / sortedData.reduce((sum, item) => sum + item.filmCount, 0)) * 100).toFixed(2))
    })
  }

  const data = finalData.map((item, index) => ({
    value: item.filmCount,
    name: item.typeName || '其他',
    itemStyle: { color: colors[index % colors.length] }
  }))

  const option = {
    tooltip: {
      trigger: 'item',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#eee',
      borderWidth: 1,
      textStyle: { color: '#333' },
      formatter: '{b}: {c}部 ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: '5%',
      top: 'center',
      itemWidth: 12,
      itemHeight: 12,
      itemGap: 12,
      textStyle: { color: '#666', fontSize: 12 },
      type: 'scroll',
      pageTextStyle: { color: '#909399' }
    },
    series: [{
      type: 'pie',
      radius: ['45%', '70%'],
      center: ['35%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 8,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: { show: false },
      emphasis: {
        label: {
          show: true,
          fontSize: 14,
          fontWeight: 'bold'
        },
        itemStyle: {
          shadowBlur: 10,
          shadowOffsetX: 0,
          shadowColor: 'rgba(0, 0, 0, 0.2)'
        }
      },
      data: data
    }]
  }

  filmTypeChart.setOption(option)
}

const initCinemaRankChart = () => {
  if (!cinemaRankChartRef.value) return

  if (cinemaRankChart) {
    cinemaRankChart.dispose()
  }
  cinemaRankChart = echarts.init(cinemaRankChartRef.value)

  const cinemaNames = cinemaRankData.value.map(item => item.cinemaName)
  const boxOffices = cinemaRankData.value.map(item => item.boxOffice)

  const option = {
    tooltip: {
      trigger: 'axis',
      backgroundColor: 'rgba(255, 255, 255, 0.95)',
      borderColor: '#eee',
      borderWidth: 1,
      textStyle: { color: '#333' },
      axisPointer: { type: 'shadow' }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      top: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'value',
      axisLine: { show: false },
      axisTick: { show: false },
      splitLine: { lineStyle: { color: '#f0f0f0', type: 'dashed' } },
      axisLabel: { color: '#666' }
    },
    yAxis: {
      type: 'category',
      data: cinemaNames,
      axisLine: { lineStyle: { color: '#e0e0e0' } },
      axisLabel: { color: '#666' }
    },
    series: [{
      type: 'bar',
      data: boxOffices,
      barWidth: '50%',
      itemStyle: {
        borderRadius: [0, 6, 6, 0],
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
          { offset: 0, color: '#11998e' },
          { offset: 1, color: '#38ef7d' }
        ])
      },
      label: {
        show: true,
        position: 'right',
        formatter: '{c}元',
        color: '#666'
      }
    }]
  }

  cinemaRankChart.setOption(option)
}

const handleResize = () => {
  orderChart?.resize()
  filmTypeChart?.resize()
  cinemaRankChart?.resize()
}

const loadDashboardData = async () => {
  try {
    loading.value = true

    const stats = await statsApi.getDashboardStats()
    dashboardStats.value = stats

    statCards.value.forEach((card, index) => {
      setTimeout(() => animateNumber(card.value, index), index * 150)
    })
  } catch (error) {
    console.error('加载仪表盘数据失败:', error)
  }
}

const loadOrderTrend = async () => {
  try {
    if (orderTrendRange.value === 'custom' && customDateRange.value && customDateRange.value.length === 2) {
      const [startDate, endDate] = customDateRange.value
      orderTrendData.value = await statsApi.getOrderTrendByDateRange(startDate, endDate)
    } else {
      const days = parseInt(orderTrendRange.value)
      orderTrendData.value = await statsApi.getOrderTrend(days)
    }
    initOrderChart()
  } catch (error) {
    console.error('加载订单趋势失败:', error)
  }
}

const dateShortcuts = [
  {
    text: '最近一周',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 6)
      return [start, end]
    }
  },
  {
    text: '最近一个月',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 29)
      return [start, end]
    }
  },
  {
    text: '最近三个月',
    value: () => {
      const end = new Date()
      const start = new Date()
      start.setTime(start.getTime() - 3600 * 1000 * 24 * 89)
      return [start, end]
    }
  }
]

const disabledDate = (time: Date) => {
  return time.getTime() > Date.now()
}

const loadCinemaRank = async () => {
  try {
    cinemaRankData.value = await statsApi.getCinemaBoxOfficeRank()
    initCinemaRankChart()
  } catch (error) {
    console.error('加载影院排行失败:', error)
  }
}

const loadFilmTypeStats = async () => {
  try {
    filmTypeData.value = await statsApi.getFilmTypeStats()
    initFilmTypeChart()
  } catch (error) {
    console.error('加载影片类型统计失败:', error)
  }
}

const loadRecentOrders = async () => {
  try {
    recentOrders.value = await statsApi.getRecentOrders(5)
  } catch (error) {
    console.error('加载最近订单失败:', error)
  }
}

const loadHotFilms = async () => {
  try {
    hotFilms.value = await statsApi.getHotFilms(5)
  } catch (error) {
    console.error('加载热门影片失败:', error)
  }
}

const defaultPoster = 'https://via.placeholder.com/60x80?text=No+Image'

const formatOrderTime = (time: string) => {
  if (!time) return ''
  const date = new Date(time)
  const now = new Date()
  const isToday = date.toDateString() === now.toDateString()
  const yesterday = new Date(now)
  yesterday.setDate(yesterday.getDate() - 1)
  const isYesterday = date.toDateString() === yesterday.toDateString()

  const timeStr = date.getHours().toString().padStart(2, '0') + ':' + date.getMinutes().toString().padStart(2, '0')

  if (isToday) return '今天 ' + timeStr
  if (isYesterday) return '昨天 ' + timeStr
  return (date.getMonth() + 1) + '月' + date.getDate() + '日 ' + timeStr
}

const formatBoxOffice = (amount: number) => {
  if (!amount) return '0元'
  if (amount >= 10000) {
    return (amount / 10000).toFixed(1) + '万'
  }
  return amount.toFixed(0) + '元'
}

watch(orderTrendRange, () => {
  if (orderTrendRange.value !== 'custom') {
    loadOrderTrend()
  }
})

watch(customDateRange, () => {
  if (orderTrendRange.value === 'custom' && customDateRange.value && customDateRange.value.length === 2) {
    loadOrderTrend()
  }
})

onMounted(async () => {
  await loadDashboardData()

  setTimeout(async () => {
    await Promise.all([
      loadOrderTrend(),
      loadCinemaRank(),
      loadFilmTypeStats(),
      loadRecentOrders(),
      loadHotFilms()
    ])
    loading.value = false
  }, 100)

  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  orderChart?.dispose()
  filmTypeChart?.dispose()
  cinemaRankChart?.dispose()
})
</script>

<style scoped>
.dashboard {
  padding: 20px;
  background: linear-gradient(180deg, #f0f2f5 0%, #fff 100%);
  min-height: calc(100vh - 60px);
}

.welcome-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 24px 30px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  margin-bottom: 24px;
  color: #fff;
  box-shadow: 0 10px 40px rgba(102, 126, 234, 0.3);
}

.welcome-title {
  font-size: 28px;
  font-weight: 600;
  margin: 0 0 8px 0;
}

.greeting {
  opacity: 0.9;
}

.admin-name {
  color: #ffd700;
}

.welcome-subtitle {
  margin: 0;
  opacity: 0.85;
  font-size: 14px;
}

.welcome-date {
  text-align: right;
}

.date-main {
  font-size: 18px;
  font-weight: 500;
}

.date-week {
  font-size: 14px;
  opacity: 0.8;
  margin-top: 4px;
}

.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  position: relative;
  background: var(--card-gradient);
  border-radius: 16px;
  padding: 20px;
  color: #fff;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  margin-bottom: 20px;
}

.stat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.15);
}

.stat-card-bg {
  position: absolute;
  right: -10px;
  bottom: -10px;
  opacity: 0.15;
}

.stat-bg-icon {
  width: 100px;
  height: 100px;
}

.stat-card-content {
  position: relative;
  display: flex;
  align-items: center;
  gap: 16px;
}

.stat-icon-wrapper {
  width: 56px;
  height: 56px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(10px);
}

.stat-icon {
  width: 28px;
  height: 28px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.value-number {
  font-size: 32px;
  font-weight: 700;
  line-height: 1;
}

.value-unit {
  font-size: 14px;
  opacity: 0.8;
}

.stat-label {
  font-size: 14px;
  opacity: 0.85;
  margin-top: 6px;
}

.stat-trend {
  display: flex;
  align-items: center;
  gap: 2px;
  font-size: 13px;
  padding: 4px 8px;
  border-radius: 20px;
  background: rgba(255, 255, 255, 0.2);
}

.stat-trend.up {
  color: #90EE90;
}

.stat-trend.down {
  color: #FFB6C1;
}

.chart-row {
  margin-bottom: 20px;
}

.chart-card {
  border-radius: 16px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  overflow: hidden;
}

.chart-card :deep(.el-card__header) {
  padding: 16px 20px;
  border-bottom: 1px solid #f0f0f0;
  background: #fafafa;
}

.chart-card :deep(.el-card__body) {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.card-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.title-icon {
  font-size: 20px;
  color: #667eea;
}

.card-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.custom-date-picker {
  width: 260px;
}

.chart-container {
  height: 300px;
}

.quick-actions-card {
  border-radius: 16px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  height: 100%;
}

.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.quick-action-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.quick-action-item:hover {
  background: #fff;
  border-color: var(--action-color);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transform: translateX(5px);
}

.action-icon {
  width: 48px;
  height: 48px;
  background: var(--action-color);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 22px;
}

.action-info {
  flex: 1;
}

.action-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.action-desc {
  font-size: 13px;
  color: #909399;
}

.action-arrow {
  color: #c0c4cc;
  transition: all 0.3s ease;
}

.quick-action-item:hover .action-arrow {
  color: var(--action-color);
  transform: translateX(5px);
}

.recent-orders-card,
.hot-films-card {
  border-radius: 16px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.recent-orders {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.order-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  background: #f8f9fa;
  border-radius: 10px;
  transition: all 0.2s ease;
}

.order-item:hover {
  background: #f0f2f5;
}

.order-film {
  font-weight: 600;
  color: #303133;
  min-width: 100px;
}

.order-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.order-cinema {
  font-size: 13px;
  color: #606266;
}

.order-time {
  font-size: 12px;
  color: #909399;
}

.order-price {
  font-weight: 600;
  color: #e6a23c;
  min-width: 60px;
  text-align: right;
}

.hot-films {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.film-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  background: #f8f9fa;
  border-radius: 10px;
  transition: all 0.2s ease;
}

.film-item:hover {
  background: #f0f2f5;
}

.film-rank {
  width: 24px;
  height: 24px;
  background: #c0c4cc;
  color: #fff;
  border-radius: 6px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  font-weight: 600;
}

.film-rank.top {
  background: linear-gradient(135deg, #ffd700 0%, #ffb347 100%);
}

.film-poster {
  width: 45px;
  height: 60px;
  border-radius: 6px;
  overflow: hidden;
  flex-shrink: 0;
}

.film-poster img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.film-info {
  flex: 1;
}

.film-name {
  font-weight: 600;
  color: #303133;
  margin-bottom: 6px;
}

.film-stats {
  display: flex;
  gap: 16px;
  font-size: 13px;
  color: #909399;
}

.film-score {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #e6a23c;
}

.film-score .el-icon {
  font-size: 14px;
}

@media (max-width: 768px) {
  .welcome-section {
    flex-direction: column;
    text-align: center;
    gap: 16px;
  }

  .welcome-date {
    text-align: center;
  }

  .stat-card-content {
    flex-wrap: wrap;
  }

  .stat-trend {
    position: absolute;
    top: 10px;
    right: 10px;
  }

  .chart-container {
    height: 250px;
  }
}
</style>
