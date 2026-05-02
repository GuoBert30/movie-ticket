<template>
  <div class="film-management">
    <div class="page-header">
      <div class="header-content">
        <div class="header-title">
          <el-icon class="title-icon">
            <FilmIcon />
          </el-icon>
          <h2>影片管理</h2>
        </div>
        <p class="header-desc">管理所有影片信息，包括影片基本信息、上映状态和评分数据</p>
      </div>
      <div class="header-actions">
        <el-button-group class="view-toggle">
          <el-button :type="viewMode === 'table' ? 'primary' : 'default'" @click="viewMode = 'table'">
            <el-icon>
              <List />
            </el-icon>
          </el-button>
          <el-button :type="viewMode === 'card' ? 'primary' : 'default'" @click="viewMode = 'card'">
            <el-icon>
              <Grid />
            </el-icon>
          </el-button>
        </el-button-group>
        <el-button type="primary" class="add-btn" @click="handleAdd">
          <el-icon>
            <Plus />
          </el-icon>
          添加影片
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
        <div class="stat-bg">
          <el-icon>
            <component :is="stat.icon" />
          </el-icon>
        </div>
      </div>
    </div>

    <el-card class="main-card">
      <div class="search-section">
        <div class="search-title">
          <el-icon>
            <Search />
          </el-icon>
          <span>筛选条件</span>
        </div>
        <el-form :inline="true" :model="queryParams" class="search-form">
          <el-form-item label="影片名称">
            <el-input v-model="queryParams.title" placeholder="请输入影片名称" clearable @keyup.enter="handleQuery">
              <template #prefix>
                <el-icon>
                  <FilmIcon />
                </el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="影片类型">
            <el-select v-model="queryParams.type" placeholder="请选择类型" clearable filterable>
              <el-option v-for="type in FILM_TYPES" :key="type" :label="type" :value="type" />
            </el-select>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
              <el-option label="全部" :value="undefined" />
              <el-option v-for="(text, value) in FILM_STATUS_TEXT" :key="value" :label="text" :value="value">
                <div class="status-option">
                  <span class="status-dot" :class="getStatusClass(Number(value))"></span>
                  {{ text }}
                </div>
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item label="国家/地区">
            <el-select v-model="queryParams.country" placeholder="请选择" clearable filterable>
              <el-option v-for="country in COUNTRIES" :key="country" :label="country" :value="country" />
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

      <div class="table-section">
        <div class="toolbar">
          <div class="toolbar-left">
            <span v-if="selectedIds.length > 0" class="selected-count">
              <el-icon>
                <SelectIcon />
              </el-icon>
              已选择 <strong>{{ selectedIds.length }}</strong> 部影片
            </span>
            <span v-else class="selected-count placeholder">请选择要操作的影片</span>
          </div>
          <div class="toolbar-right">
            <template v-if="selectedIds.length > 0">
              <el-button size="small" type="success" @click="handleBatchStatus(FILM_STATUS.SHOWING)">
                <el-icon>
                  <CircleCheck />
                </el-icon>
                批量上架
              </el-button>
              <el-button size="small" type="warning" @click="handleBatchStatus(FILM_STATUS.OFFLINE)">
                <el-icon>
                  <CircleClose />
                </el-icon>
                批量下架
              </el-button>
              <el-button size="small" type="danger" @click="handleBatchDelete">
                <el-icon>
                  <Delete />
                </el-icon>
                批量删除
              </el-button>
              <el-button size="small" @click="cancelSelection">取消选择</el-button>
              <el-divider direction="vertical" />
            </template>
          </div>
        </div>

        <template v-if="viewMode === 'table'">
          <el-table ref="tableRef" :data="filmList" border v-loading="loading" @selection-change="handleSelectionChange"
            row-key="id" class="film-table"
            :header-cell-style="{ background: '#fafafa', color: '#606266', fontWeight: '600' }">
            <el-table-column type="selection" width="50" />
            <el-table-column prop="id" label="ID" width="80" align="center">
              <template #default="{ row }">
                <span class="id-badge">#{{ row.id }}</span>
              </template>
            </el-table-column>
            <el-table-column label="海报" width="100" align="center">
              <template #default="{ row }">
                <el-image v-if="row.posterUrl" :src="row.posterUrl" fit="cover" class="poster-image" lazy
                  @click="handleView(row)" style="cursor: pointer">
                  <template #error>
                    <div class="poster-placeholder">
                      <el-icon>
                        <Picture />
                      </el-icon>
                    </div>
                  </template>
                </el-image>
                <div v-else class="poster-placeholder" @click="handleView(row)" style="cursor: pointer">
                  <el-icon>
                    <Picture />
                  </el-icon>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="title" label="影片标题" min-width="180" show-overflow-tooltip>
              <template #default="{ row }">
                <div class="film-title-cell">
                  <span class="title-text">{{ row.title }}</span>
                  <span v-if="row.originalTitle && row.originalTitle !== row.title" class="original-title">
                    {{ row.originalTitle }}
                  </span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="type" label="类型" width="100" align="center">
              <template #default="{ row }">
                <el-tag size="small" effect="plain" class="type-tag">{{ row.type }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="director" label="导演" min-width="100" show-overflow-tooltip />
            <el-table-column prop="actors" label="主演" min-width="150" show-overflow-tooltip />
            <el-table-column prop="duration" label="时长" width="90" align="center">
              <template #default="{ row }">
                <div class="duration-cell">
                  <el-icon>
                    <Timer />
                  </el-icon>
                  <span>{{ row.duration }}分钟</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="releaseDate" label="上映日期" width="110" sortable show-overflow-tooltip />
            <el-table-column prop="rating" label="评分" width="100" align="center" sortable>
              <template #default="{ row }">
                <div class="rating-cell">
                  <el-icon class="rating-star">
                    <StarFilled />
                  </el-icon>
                  <span class="rating-value">{{ row.rating?.toFixed(1) || '0.0' }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="status" label="状态" width="100" align="center">
              <template #default="{ row }">
                <div class="status-cell" :class="getStatusClass(row.status)">
                  <span class="status-indicator"></span>
                  <span class="status-text">{{ FILM_STATUS_TEXT[row.status!] || '未知' }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right" align="center">
              <template #default="{ row }">
                <div class="action-buttons">
                  <el-tooltip content="查看详情" placement="top">
                    <el-button type="primary" size="small" class="action-btn view" @click="handleView(row)">
                      <el-icon>
                        <View />
                      </el-icon>
                      详情
                    </el-button>
                  </el-tooltip>
                  <el-tooltip content="编辑影片" placement="top">
                    <el-button type="warning" size="small" class="action-btn edit" @click="handleEdit(row)">
                      <el-icon>
                        <Edit />
                      </el-icon>
                      编辑
                    </el-button>
                  </el-tooltip>
                  <el-dropdown trigger="click" @command="(cmd: string) => handleCommand(cmd, row)">
                    <el-button type="info" size="small" class="action-btn more">
                      更多<el-icon class="el-icon--right">
                        <ArrowDown />
                      </el-icon>
                    </el-button>
                    <template #dropdown>
                      <el-dropdown-menu>
                        <el-dropdown-item :command="'status'" :icon="row.status === 0 ? CircleCheck : CircleClose">
                          {{ row.status === 0 ? '上架' : '下架' }}
                        </el-dropdown-item>
                        <el-dropdown-item :command="'delete'" divided>
                          <el-icon>
                            <Delete />
                          </el-icon>
                          <span style="color: var(--el-color-danger)">删除</span>
                        </el-dropdown-item>
                      </el-dropdown-menu>
                    </template>
                  </el-dropdown>
                </div>
              </template>
            </el-table-column>
          </el-table>
        </template>

        <template v-else>
          <div class="card-view" v-loading="loading">
            <el-checkbox-group v-model="selectedIds" class="film-cards">
              <div v-for="film in filmList" :key="film.id" class="film-card">
                <el-checkbox :value="film.id" class="card-checkbox">
                  <span class="sr-only">选择</span>
                </el-checkbox>
                <div class="card-poster" @click="handleView(film)">
                  <el-image v-if="film.posterUrl" :src="film.posterUrl" :preview-src-list="[film.posterUrl]" fit="cover"
                    class="poster-img" lazy>
                    <template #error>
                      <div class="poster-placeholder-large">
                        <el-icon>
                          <Picture />
                        </el-icon>
                      </div>
                    </template>
                  </el-image>
                  <div v-else class="poster-placeholder-large">
                    <el-icon>
                      <Picture />
                    </el-icon>
                  </div>
                  <div class="card-overlay">
                    <div class="status-cell" :class="getStatusClass(film.status)">
                      {{ FILM_STATUS_TEXT[film.status!] || '未知' }}
                    </div>
                    <div class="card-rating">
                      <el-icon>
                        <StarFilled />
                      </el-icon>
                      {{ film.rating?.toFixed(1) || '0.0' }}
                    </div>
                  </div>
                </div>
                <div class="card-info">
                  <h4 class="card-title" :title="film.title">{{ film.title }}</h4>
                  <div class="card-meta">
                    <el-tag size="small" effect="plain">{{ film.type }}</el-tag>
                    <span class="duration">{{ film.duration }}分钟</span>
                  </div>
                  <div class="card-actions">
                    <el-button size="small" type="primary" text @click.stop="handleEdit(film)">
                      <el-icon>
                        <Edit />
                      </el-icon>
                    </el-button>
                    <el-button size="small" :type="film.status === 0 ? 'success' : 'warning'" text
                      @click.stop="handleUpdateStatus(film)">
                      <el-icon>
                        <component :is="film.status === 0 ? 'CircleCheck' : 'CircleClose'" />
                      </el-icon>
                    </el-button>
                    <el-button size="small" type="danger" text @click.stop="handleDelete(film)">
                      <el-icon>
                        <Delete />
                      </el-icon>
                    </el-button>
                  </div>
                </div>
              </div>
            </el-checkbox-group>
          </div>
        </template>

        <div class="pagination-container">
          <el-pagination v-model:current-page="queryParams.page" v-model:page-size="queryParams.size"
            :page-sizes="[10, 20, 50, 100]" :total="total" layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange" @current-change="handleCurrentChange" />
        </div>
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px" @close="handleDialogClose" destroy-on-close
      class="film-dialog">
      <template #header>
        <div class="dialog-header">
          <el-icon class="dialog-icon">
            <FilmIcon />
          </el-icon>
          <span>{{ dialogTitle }}</span>
        </div>
      </template>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" class="film-form">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="影片标题" prop="title">
              <el-input v-model="form.title" placeholder="请输入影片标题" maxlength="100" show-word-limit>
                <template #prefix>
                  <el-icon>
                    <FilmIcon />
                  </el-icon>
                </template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="原版标题" prop="originalTitle">
              <el-input v-model="form.originalTitle" placeholder="请输入原版标题" maxlength="100" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="导演" prop="director">
              <el-input v-model="form.director" placeholder="请输入导演">
                <template #prefix>
                  <el-icon>
                    <User />
                  </el-icon>
                </template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="主演" prop="actors">
              <el-input v-model="form.actors" placeholder="多个演员用逗号分隔">
                <template #prefix>
                  <el-icon>
                    <Avatar />
                  </el-icon>
                </template>
              </el-input>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="影片类型" prop="type">
              <el-select v-model="form.type" placeholder="请选择类型" filterable style="width: 100%">
                <el-option v-for="type in FILM_TYPES" :key="type" :label="type" :value="type" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="评分" prop="rating">
              <el-input-number v-model="form.rating" :min="0" :max="10" :step="0.1" :precision="1"
                style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="8">
            <el-form-item label="时长(分钟)" prop="duration">
              <el-input-number v-model="form.duration" :min="1" :max="300" style="width: 100%"
                controls-position="right" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="上映日期" prop="releaseDate">
              <el-date-picker v-model="form.releaseDate" type="date" placeholder="请选择" value-format="YYYY-MM-DD"
                style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择" style="width: 100%">
                <el-option v-for="(text, value) in FILM_STATUS_TEXT" :key="value" :label="text"
                  :value="Number(value)" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="国家/地区" prop="country">
              <el-select v-model="form.country" placeholder="请选择" filterable style="width: 100%">
                <el-option v-for="country in COUNTRIES" :key="country" :label="country" :value="country" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="语言" prop="language">
              <el-select v-model="form.language" placeholder="请选择" filterable style="width: 100%">
                <el-option v-for="lang in LANGUAGES" :key="lang" :label="lang" :value="lang" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="海报URL" prop="posterUrl">
              <el-input v-model="form.posterUrl" placeholder="请输入海报图片URL" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="封面URL" prop="coverUrl">
              <el-input v-model="form.coverUrl" placeholder="请输入封面图片URL" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="预告片URL" prop="trailerUrl">
          <el-input v-model="form.trailerUrl" placeholder="请输入预告片视频URL" />
        </el-form-item>
        <el-form-item label="影片描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入影片描述" maxlength="500"
            show-word-limit />
        </el-form-item>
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

    <el-dialog v-model="detailVisible" :title="currentFilm?.title" width="800px" destroy-on-close
      class="film-detail-dialog">
      <div class="detail-content">
        <div class="detail-left">
          <div class="detail-poster-wrapper">
            <el-image v-if="currentFilm?.posterUrl" :src="currentFilm.posterUrl"
              :preview-src-list="[currentFilm.posterUrl]" fit="cover" class="detail-poster">
              <template #error>
                <div class="detail-poster-placeholder">
                  <el-icon>
                    <Picture />
                  </el-icon>
                  <span>暂无海报</span>
                </div>
              </template>
            </el-image>
            <div v-else class="detail-poster-placeholder">
              <el-icon>
                <Picture />
              </el-icon>
              <span>暂无海报</span>
            </div>
          </div>
          <div class="detail-rating">
            <span class="rating-label">影片评分</span>
            <div class="rating-value-large">
              <el-icon class="rating-star-large">
                <StarFilled />
              </el-icon>
              <span class="rating-number">{{ currentFilm?.rating?.toFixed(1) || '0.0' }}</span>
            </div>
            <el-rate :model-value="(currentFilm?.rating || 0) / 2" disabled size="small" class="rating-stars" />
          </div>
        </div>
        <div class="detail-right">
          <div class="detail-info-section">
            <h4 class="section-title">基本信息</h4>
            <div class="info-grid">
              <div class="info-item">
                <span class="info-label">原版标题</span>
                <span class="info-value">{{ currentFilm?.originalTitle || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">状态</span>
                <el-tag :type="getStatusType(currentFilm?.status)" effect="dark" size="small">
                  {{ FILM_STATUS_TEXT[currentFilm?.status!] || '未知' }}
                </el-tag>
              </div>
              <div class="info-item">
                <span class="info-label">类型</span>
                <el-tag size="small" effect="plain">{{ currentFilm?.type || '-' }}</el-tag>
              </div>
              <div class="info-item">
                <span class="info-label">时长</span>
                <span class="info-value">{{ currentFilm?.duration ? currentFilm.duration + '分钟' : '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">上映日期</span>
                <span class="info-value">{{ currentFilm?.releaseDate || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">国家/地区</span>
                <span class="info-value">{{ currentFilm?.country || '-' }}</span>
              </div>
              <div class="info-item">
                <span class="info-label">语言</span>
                <span class="info-value">{{ currentFilm?.language || '-' }}</span>
              </div>
            </div>
          </div>
          <div class="detail-info-section">
            <h4 class="section-title">演职人员</h4>
            <div class="info-grid">
              <div class="info-item full-width">
                <span class="info-label">导演</span>
                <span class="info-value">{{ currentFilm?.director || '-' }}</span>
              </div>
              <div class="info-item full-width">
                <span class="info-label">主演</span>
                <span class="info-value">{{ currentFilm?.actors || '-' }}</span>
              </div>
            </div>
          </div>
          <div class="detail-info-section">
            <h4 class="section-title">影片简介</h4>
            <p class="detail-description">{{ currentFilm?.description || '暂无简介' }}</p>
          </div>
          <div v-if="currentFilm?.trailerUrl" class="detail-info-section">
            <h4 class="section-title">预告片</h4>
            <el-link :href="currentFilm.trailerUrl" target="_blank" type="primary">
              <el-icon>
                <VideoPlay />
              </el-icon>
              观看预告片
            </el-link>
          </div>
        </div>
      </div>
      <template #footer>
        <div class="detail-footer">
          <el-button @click="detailVisible = false">关闭</el-button>
          <el-button type="warning" @click="handleUpdateStatus(currentFilm!)">
            <el-icon>
              <component :is="currentFilm?.status === 0 ? 'CircleCheck' : 'CircleClose'" />
            </el-icon>
            {{ currentFilm?.status === 0 ? '上架' : '下架' }}
          </el-button>
          <el-button type="primary" @click="handleEdit(currentFilm!); detailVisible = false">
            <el-icon>
              <Edit />
            </el-icon>
            编辑
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, markRaw } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  Plus, Search, Refresh, View, Edit, Delete,
  List, Grid, Picture, StarFilled, CircleCheck, CircleClose, ArrowDown, Select as SelectIcon, VideoPlay,
  Film as FilmIcon, Timer, User, Avatar, Check
} from '@element-plus/icons-vue'
import { filmApi } from '@/api/film'
import type { Film } from '@/types/film'
import { FILM_STATUS, FILM_STATUS_TEXT, FILM_TYPES, COUNTRIES, LANGUAGES } from '@/types/film'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref<FormInstance>()
const tableRef = ref()
const filmList = ref<Film[]>([])
const total = ref(0)
const viewMode = ref<'table' | 'card'>('table')
const selectedIds = ref<number[]>([])
const currentFilm = ref<Film | null>(null)

const queryParams = reactive({
  page: 1,
  size: 10,
  title: '',
  type: '',
  status: undefined as number | undefined,
  country: ''
})

const form = reactive<Film>({
  title: '',
  originalTitle: '',
  director: '',
  actors: '',
  type: '',
  duration: 90,
  releaseDate: '',
  country: '',
  language: '',
  posterUrl: '',
  coverUrl: '',
  trailerUrl: '',
  description: '',
  rating: 0,
  status: 1
})

const rules: FormRules = {
  title: [{ required: true, message: '请输入影片标题', trigger: 'blur' }],
  type: [{ required: true, message: '请选择影片类型', trigger: 'change' }],
  duration: [{ required: true, message: '请输入时长', trigger: 'blur' }],
  releaseDate: [{ required: true, message: '请选择上映日期', trigger: 'change' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const getStatusType = (status?: number) => {
  const types: Record<number, string> = {
    [FILM_STATUS.OFFLINE]: 'info',
    [FILM_STATUS.SHOWING]: 'success',
    [FILM_STATUS.COMING]: 'warning'
  }
  return types[status!] || 'info'
}

const getStatusClass = (status?: number) => {
  const classes: Record<number, string> = {
    [FILM_STATUS.OFFLINE]: 'offline',
    [FILM_STATUS.SHOWING]: 'showing',
    [FILM_STATUS.COMING]: 'coming'
  }
  return classes[status!] || 'offline'
}

const statsData = computed(() => {
  const totalFilms = total.value
  const showingFilms = filmList.value.filter((f: Film) => f.status === FILM_STATUS.SHOWING).length
  const comingFilms = filmList.value.filter((f: Film) => f.status === FILM_STATUS.COMING).length
  const offlineFilms = filmList.value.filter((f: Film) => f.status === FILM_STATUS.OFFLINE).length

  return [
    {
      label: '影片总数',
      value: totalFilms,
      icon: markRaw(FilmIcon),
      color: '#667eea'
    },
    {
      label: '上映中',
      value: showingFilms,
      icon: markRaw(CircleCheck),
      color: '#67c23a'
    },
    {
      label: '即将上映',
      value: comingFilms,
      icon: markRaw(Timer),
      color: '#e6a23c'
    },
    {
      label: '已下架',
      value: offlineFilms,
      icon: markRaw(CircleClose),
      color: '#909399'
    }
  ]
})

const getFilmList = async () => {
  loading.value = true
  try {
    const res = await filmApi.getFilmsList(queryParams)
    filmList.value = res.list || []
    total.value = res.total || 0
    selectedIds.value = []
  } catch (error: any) {
    ElMessage.error(error.message || '获取影片列表失败')
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.page = 1
  getFilmList()
}

const handleReset = () => {
  queryParams.title = ''
  queryParams.type = ''
  queryParams.status = undefined
  queryParams.country = ''
  queryParams.page = 1
  getFilmList()
}

const handleSelectionChange = (selection: Film[]) => {
  selectedIds.value = selection.map(item => item.id!)
}

const cancelSelection = () => {
  selectedIds.value = []
  if (tableRef.value) {
    tableRef.value.clearSelection()
  }
}

const handleAdd = () => {
  dialogTitle.value = '添加影片'
  dialogVisible.value = true
}

const handleView = (row: Film) => {
  currentFilm.value = row
  detailVisible.value = true
}

const handleEdit = (row: Film) => {
  dialogTitle.value = '编辑影片'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleCommand = (command: string, row: Film) => {
  if (command === 'status') {
    handleUpdateStatus(row)
  } else if (command === 'delete') {
    handleDelete(row)
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitLoading.value = true
    try {
      if (form.id) {
        await filmApi.updateFilm(form)
        ElMessage.success('更新成功')
      } else {
        await filmApi.addFilm(form)
        ElMessage.success('添加成功')
      }
      dialogVisible.value = false
      getFilmList()
    } catch (error: any) {
      ElMessage.error(error.message || '操作失败')
    } finally {
      submitLoading.value = false
    }
  })
}

const handleUpdateStatus = async (row: Film) => {
  const newStatus = row.status === 0 ? 1 : 0
  const statusText = newStatus === 1 ? '上架' : '下架'

  try {
    await ElMessageBox.confirm(`确定要${statusText}该影片吗?`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await filmApi.updateFilmStatus(row.id!, newStatus)
    ElMessage.success(`${statusText}成功`)
    getFilmList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

const handleDelete = async (row: Film) => {
  try {
    await ElMessageBox.confirm('确定要删除该影片吗？此操作不可恢复！', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await filmApi.deleteFilm(row.id!)
    ElMessage.success('删除成功')
    getFilmList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

const handleBatchStatus = async (status: number) => {
  const statusText = status === 1 ? '上架' : '下架'
  try {
    await ElMessageBox.confirm(`确定要批量${statusText} ${selectedIds.value.length} 部影片吗?`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await filmApi.batchUpdateStatus(selectedIds.value, status)
    ElMessage.success(`批量${statusText}成功`)
    getFilmList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

const handleBatchDelete = async () => {
  try {
    await ElMessageBox.confirm(`确定要删除选中的 ${selectedIds.value.length} 部影片吗？此操作不可恢复！`, '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await filmApi.batchDeleteFilms(selectedIds.value)
    ElMessage.success('批量删除成功')
    getFilmList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
  Object.assign(form, {
    title: '',
    originalTitle: '',
    director: '',
    actors: '',
    type: '',
    duration: 90,
    releaseDate: '',
    country: '',
    language: '',
    posterUrl: '',
    coverUrl: '',
    trailerUrl: '',
    description: '',
    rating: 0,
    status: 1
  })
}

const handleSizeChange = (size: number) => {
  queryParams.size = size
  getFilmList()
}

const handleCurrentChange = (page: number) => {
  queryParams.page = page
  getFilmList()
}

onMounted(() => {
  getFilmList()
})
</script>

<style scoped>
.film-management {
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
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  color: #fff;
  box-shadow: 0 10px 40px rgba(102, 126, 234, 0.25);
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
  gap: 12px;
}

.view-toggle {
  background: rgba(255, 255, 255, 0.15);
  border-radius: 8px;
  padding: 4px;
}

.view-toggle .el-button {
  background: transparent;
  border: none;
  color: rgba(255, 255, 255, 0.8);
}

.view-toggle .el-button--primary {
  background: rgba(255, 255, 255, 0.25);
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

.stat-bg {
  position: absolute;
  right: -10px;
  bottom: -10px;
  font-size: 80px;
  color: var(--stat-color);
  opacity: 0.08;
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

.search-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.search-title .el-icon {
  color: #667eea;
}

.search-form {
  display: flex;
  flex-wrap: nowrap;
  gap: 12px;
  align-items: flex-end;
}

.search-form :deep(.el-form-item) {
  margin-bottom: 0;
  margin-right: 0;
  flex-shrink: 0;
}

.search-form :deep(.el-input),
.search-form :deep(.el-select) {
  width: 200px;
}

.search-buttons {
  margin-left: auto;
  display: flex;
  gap: 8px;
}

.table-section {
  padding: 20px 24px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding: 12px 16px;
  background: linear-gradient(135deg, #f8f9fa 0%, #fff 100%);
  border-radius: 10px;
  border: 1px solid #ebeef5;
}

.toolbar-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.selected-count {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #667eea;
  font-weight: 500;
}

.selected-count.placeholder {
  color: #c0c4cc;
  font-weight: 400;
}

.toolbar-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.film-table {
  width: 100%;
}

.id-badge {
  display: inline-block;
  padding: 2px 8px;
  background: #f0f2f5;
  border-radius: 4px;
  font-size: 12px;
  color: #606266;
  font-weight: 500;
}

.poster-image {
  width: 60px;
  height: 80px;
  border-radius: 6px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.poster-placeholder {
  width: 60px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  border-radius: 6px;
  color: #c0c4cc;
  font-size: 24px;
}

.film-title-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
  line-height: 1.3;
  max-width: 100%;
}

.title-text {
  font-weight: 600;
  font-size: 14px;
  display: block;
  line-height: 1.4;
  color: #303133;
}

.original-title {
  font-size: 11px;
  color: #909399;
  display: block;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  font-weight: 400;
}

.type-tag {
  border-radius: 4px;
}

.duration-cell {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  color: #606266;
  font-size: 13px;
}

.duration-cell .el-icon {
  color: #909399;
}

.rating-cell {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
}

.rating-star {
  color: #f7ba2a;
  font-size: 14px;
}

.rating-value {
  font-weight: 600;
  font-size: 14px;
  color: #303133;
}

.status-cell {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.status-cell.showing {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.status-cell.coming {
  background: rgba(230, 162, 60, 0.1);
  color: #e6a23c;
}

.status-cell.offline {
  background: rgba(144, 147, 153, 0.1);
  color: #909399;
}

.status-indicator {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.status-cell.showing .status-indicator {
  background: #67c23a;
  box-shadow: 0 0 8px rgba(103, 194, 58, 0.5);
  animation: pulse 2s infinite;
}

.status-cell.coming .status-indicator {
  background: #e6a23c;
  animation: pulse 2s infinite;
}

.status-cell.offline .status-indicator {
  background: #909399;
}

@keyframes pulse {

  0%,
  100% {
    opacity: 1;
  }

  50% {
    opacity: 0.5;
  }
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

.status-dot.showing {
  background: #67c23a;
}

.status-dot.coming {
  background: #e6a23c;
}

.status-dot.offline {
  background: #909399;
}

.action-buttons {
  display: flex;
  gap: 8px;
  justify-content: center;
}

.action-btn {
  padding: 6px 12px;
  border-radius: 6px;
  font-size: 12px;
}

.action-btn.view {
  background: rgba(102, 126, 234, 0.1);
  border-color: transparent;
  color: #667eea;
}

.action-btn.view:hover {
  background: #667eea;
  color: #fff;
}

.action-btn.edit {
  background: rgba(230, 162, 60, 0.1);
  border-color: transparent;
  color: #e6a23c;
}

.action-btn.edit:hover {
  background: #e6a23c;
  color: #fff;
}

.action-btn.more {
  background: rgba(144, 147, 153, 0.1);
  border-color: transparent;
  color: #909399;
}

.action-btn.more:hover {
  background: #909399;
  color: #fff;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.card-view {
  min-height: 200px;
}

.film-cards {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
  width: 100%;
}

.film-card {
  position: relative;
  border: 1px solid var(--el-border-color);
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.3s;
  background: var(--el-bg-color);
}

.film-card:hover {
  box-shadow: 0 8px 25px rgba(0, 0, 0, 0.12);
  transform: translateY(-4px);
}

.card-checkbox {
  position: absolute;
  top: 8px;
  left: 8px;
  z-index: 10;
}

.card-poster {
  position: relative;
  width: 100%;
  height: 280px;
  cursor: pointer;
}

.poster-img {
  width: 100%;
  height: 100%;
}

.poster-placeholder-large {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  color: #c0c4cc;
  font-size: 48px;
}

.card-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  padding: 8px;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  background: linear-gradient(to bottom, rgba(0, 0, 0, 0.6), transparent);
}

.card-overlay .status-cell {
  font-size: 11px;
  padding: 4px 8px;
}

.card-rating {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #f7ba2a;
  font-size: 14px;
  font-weight: 600;
}

.card-info {
  padding: 12px;
}

.card-title {
  margin: 0 0 8px;
  font-size: 14px;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: #303133;
}

.card-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #909399;
  margin-bottom: 8px;
}

.card-meta .duration {
  display: flex;
  align-items: center;
  gap: 4px;
}

.card-actions {
  display: flex;
  justify-content: flex-end;
  gap: 4px;
}

.sr-only {
  position: absolute;
  width: 1px;
  height: 1px;
  padding: 0;
  margin: -1px;
  overflow: hidden;
  clip: rect(0, 0, 0, 0);
  border: 0;
}

.film-dialog :deep(.el-dialog__header) {
  padding: 20px 24px;
  border-bottom: 1px solid #f0f0f0;
  margin: 0;
}

.dialog-header {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.dialog-icon {
  font-size: 22px;
  color: #667eea;
}

.film-dialog :deep(.el-dialog__body) {
  padding: 24px;
}

.film-form :deep(.el-form-item__label) {
  font-weight: 500;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.film-detail-dialog .detail-content {
  display: flex;
  gap: 24px;
}

.film-detail-dialog .detail-left {
  width: 220px;
  flex-shrink: 0;
}

.film-detail-dialog .detail-poster-wrapper {
  margin-bottom: 16px;
}

.film-detail-dialog .detail-poster {
  width: 100%;
  height: 300px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.film-detail-dialog .detail-poster-placeholder {
  width: 100%;
  height: 300px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  border-radius: 12px;
  color: #c0c4cc;
  gap: 8px;
}

.film-detail-dialog .detail-poster-placeholder .el-icon {
  font-size: 48px;
}

.film-detail-dialog .detail-rating {
  text-align: center;
  padding: 16px;
  background: linear-gradient(135deg, #f8f9fa 0%, #fff 100%);
  border-radius: 12px;
  border: 1px solid #ebeef5;
}

.film-detail-dialog .rating-label {
  font-size: 12px;
  color: #909399;
  display: block;
  margin-bottom: 8px;
}

.film-detail-dialog .rating-value-large {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  margin-bottom: 8px;
}

.film-detail-dialog .rating-star-large {
  font-size: 28px;
  color: #f7ba2a;
}

.film-detail-dialog .rating-number {
  font-size: 32px;
  font-weight: 700;
  color: #303133;
}

.film-detail-dialog .rating-stars {
  --el-rate-icon-size: 14px;
}

.film-detail-dialog .detail-right {
  flex: 1;
  min-width: 0;
}

.film-detail-dialog .detail-info-section {
  margin-bottom: 20px;
}

.film-detail-dialog .section-title {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin: 0 0 12px 0;
  padding-bottom: 8px;
  border-bottom: 1px solid #ebeef5;
}

.film-detail-dialog .info-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.film-detail-dialog .info-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
}

.film-detail-dialog .info-item.full-width {
  grid-column: span 2;
}

.film-detail-dialog .info-label {
  font-size: 13px;
  color: #909399;
  flex-shrink: 0;
  min-width: 60px;
}

.film-detail-dialog .info-value {
  font-size: 13px;
  color: #303133;
  word-break: break-all;
}

.film-detail-dialog .detail-description {
  font-size: 13px;
  color: #606266;
  line-height: 1.8;
  margin: 0;
  text-align: justify;
}

.film-detail-dialog .detail-footer {
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

@media (max-width: 1200px) {
  .stats-section {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .page-header {
    flex-direction: column;
    text-align: center;
    gap: 16px;
  }

  .header-actions {
    width: 100%;
    justify-content: center;
  }

  .stats-section {
    grid-template-columns: 1fr;
  }

  .search-form {
    flex-direction: column;
  }

  .search-form :deep(.el-input),
  .search-form :deep(.el-select) {
    width: 100%;
  }

  .search-buttons {
    margin-left: 0;
    width: 100%;
  }

  .search-buttons :deep(.el-form-item__content) {
    justify-content: center;
  }

  .toolbar {
    flex-direction: column;
    gap: 12px;
  }

  .toolbar-right {
    flex-wrap: wrap;
    justify-content: center;
  }
}
</style>
