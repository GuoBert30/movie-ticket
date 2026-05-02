<template>
  <div class="hall-management">
    <div class="page-header">
      <div class="header-content">
        <div class="header-title">
          <el-icon class="title-icon">
            <VideoCamera />
          </el-icon>
          <h2>影厅管理</h2>
        </div>
        <p class="header-desc">管理影院影厅信息，包括影厅类型、座位布局和设施配置</p>
      </div>
      <el-button type="primary" class="add-btn" @click="handleAdd">
        <el-icon>
          <Plus />
        </el-icon>
        添加影厅
      </el-button>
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
          <el-form-item label="所属影院">
            <el-select v-model="queryParams.cinemaId" placeholder="请选择影院" clearable filterable>
              <el-option v-for="cinema in cinemaList" :key="cinema.id" :label="cinema.name" :value="cinema.id" />
            </el-select>
          </el-form-item>
          <el-form-item label="影厅名称">
            <el-input v-model="queryParams.name" placeholder="请输入影厅名称" clearable>
              <template #prefix>
                <el-icon>
                  <VideoCamera />
                </el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
              <el-option label="全部" :value="undefined" />
              <el-option label="启用" :value="1">
                <div class="status-option">
                  <span class="status-dot enabled"></span>
                  启用
                </div>
              </el-option>
              <el-option label="停用" :value="0">
                <div class="status-option">
                  <span class="status-dot disabled"></span>
                  停用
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

      <div class="table-section">
        <el-table :data="hallList" v-loading="loading" class="hall-table"
          :header-cell-style="{ background: '#fafafa', color: '#606266', fontWeight: '600' }">
          <el-table-column prop="id" label="ID" width="70" align="center">
            <template #default="{ row }">
              <span class="id-badge">#{{ row.id }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="cinemaId" label="所属影院" min-width="160">
            <template #default="{ row }">
              <div class="cinema-cell">
                <el-icon class="cinema-icon">
                  <OfficeBuilding />
                </el-icon>
                <span>{{ getCinemaName(row.cinemaId) }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="name" label="影厅名称" min-width="140">
            <template #default="{ row }">
              <div class="hall-name-cell">
                <div class="hall-type-icon" :style="{ background: getHallTypeColor(row.type) }">
                  <el-icon>
                    <component :is="getHallTypeIcon(row.type)" />
                  </el-icon>
                </div>
                <div class="hall-name-info">
                  <div class="hall-name">{{ row.name }}</div>
                  <div class="hall-type">{{ row.type || '普通厅' }}</div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="type" label="影厅类型" width="110" align="center">
            <template #default="{ row }">
              <el-tag :style="{
                background: getHallTypeColor(row.type) + '15',
                color: getHallTypeColor(row.type),
                borderColor: getHallTypeColor(row.type) + '30'
              }" effect="plain">
                {{ row.type || '普通厅' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="rowCount" label="行数" width="80" align="center">
            <template #default="{ row }">
              <div class="seat-number-cell">
                <el-icon class="seat-icon">
                  <Grid />
                </el-icon>
                <span class="seat-number">{{ row.rowCount || 0 }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="colCount" label="列数" width="80" align="center">
            <template #default="{ row }">
              <div class="seat-number-cell">
                <el-icon class="seat-icon">
                  <Grid />
                </el-icon>
                <span class="seat-number">{{ row.colCount || 0 }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="totalSeats" label="总座位数" width="95" align="center">
            <template #default="{ row }">
              <div class="total-seats-cell">
                <el-icon class="total-icon">
                  <User />
                </el-icon>
                <span class="total-number">{{ row.totalSeats || 0 }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="facilities" label="设施配置" min-width="240">
            <template #default="{ row }">
              <div class="facilities-cell">
                <template v-if="row.facilities">
                  <el-tag v-for="(facility, idx) in parseFacilities(row.facilities)" :key="idx" size="small" type="info"
                    effect="plain" class="facility-tag">
                    {{ facility }}
                  </el-tag>
                </template>
                <span v-else class="no-data">-</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="90" align="center">
            <template #default="{ row }">
              <div class="status-cell" :class="row.status === 1 ? 'enabled' : 'disabled'">
                <span class="status-indicator"></span>
                <span class="status-text">{{ row.status === 1 ? '启用' : '停用' }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="280" fixed="right" align="center">
            <template #default="{ row }">
              <div class="action-buttons">
                <el-tooltip content="编辑影厅" placement="top">
                  <el-button type="primary" size="small" class="action-btn edit" @click="handleEdit(row)">
                    <el-icon>
                      <Edit />
                    </el-icon>
                    编辑
                  </el-button>
                </el-tooltip>
                <el-tooltip content="生成座位" placement="top">
                  <el-button type="success" size="small" class="action-btn generate" @click="handleGenerateSeats(row)">
                    <el-icon>
                      <Grid />
                    </el-icon>
                    座位
                  </el-button>
                </el-tooltip>
                <el-tooltip :content="row.status === 0 ? '启用影厅' : '停用影厅'" placement="top">
                  <el-button :type="row.status === 0 ? 'success' : 'warning'" size="small" class="action-btn"
                    @click="handleUpdateStatus(row)">
                    <el-icon>
                      <component :is="row.status === 0 ? 'CircleCheck' : 'CircleClose'" />
                    </el-icon>
                    {{ row.status === 0 ? '启用' : '停用' }}
                  </el-button>
                </el-tooltip>
                <el-tooltip content="删除影厅" placement="top">
                  <el-button type="danger" size="small" class="action-btn delete" @click="handleDelete(row)">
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
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="650px" class="hall-dialog"
      @close="handleDialogClose">
      <template #header>
        <div class="dialog-header">
          <el-icon class="dialog-icon">
            <VideoCamera />
          </el-icon>
          <span>{{ dialogTitle }}</span>
        </div>
      </template>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" class="hall-form">
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="所属影院" prop="cinemaId">
              <el-select v-model="form.cinemaId" placeholder="请选择影院" filterable style="width: 100%">
                <el-option v-for="cinema in cinemaList" :key="cinema.id" :label="cinema.name" :value="cinema.id" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="影厅名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入影厅名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="影厅类型" prop="type">
              <el-select v-model="form.type" placeholder="请选择影厅类型" style="width: 100%">
                <el-option label="普通厅" value="普通厅">
                  <div class="hall-type-option">
                    <span class="type-dot" style="background: #409eff"></span>
                    普通厅
                  </div>
                </el-option>
                <el-option label="IMAX厅" value="IMAX厅">
                  <div class="hall-type-option">
                    <span class="type-dot" style="background: #e6a23c"></span>
                    IMAX厅
                  </div>
                </el-option>
                <el-option label="3D厅" value="3D厅">
                  <div class="hall-type-option">
                    <span class="type-dot" style="background: #67c23a"></span>
                    3D厅
                  </div>
                </el-option>
                <el-option label="VIP厅" value="VIP厅">
                  <div class="hall-type-option">
                    <span class="type-dot" style="background: #f56c6c"></span>
                    VIP厅
                  </div>
                </el-option>
                <el-option label="情侣厅" value="情侣厅">
                  <div class="hall-type-option">
                    <span class="type-dot" style="background: #ff69b4"></span>
                    情侣厅
                  </div>
                </el-option>
                <el-option label="杜比全景声厅" value="杜比全景声厅">
                  <div class="hall-type-option">
                    <span class="type-dot" style="background: #9b59b6"></span>
                    杜比全景声厅
                  </div>
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <div class="seat-config-section">
              <div class="section-title">
                <el-icon>
                  <Grid />
                </el-icon>
                座位布局配置
              </div>
              <el-row :gutter="20">
                <el-col :span="8">
                  <el-form-item label="座位行数" prop="rowCount" class="seat-number-item">
                    <el-input-number v-model="form.rowCount" :min="1" :max="50" :step="1" />
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item label="座位列数" prop="colCount" class="seat-number-item">
                    <el-input-number v-model="form.colCount" :min="1" :max="50" :step="1" />
                  </el-form-item>
                </el-col>
                <el-col :span="8">
                  <el-form-item label="总座位数" prop="totalSeats">
                    <el-input :value="form.totalSeats" disabled class="total-seats-input">
                      <template #prefix>
                        <el-icon>
                          <User />
                        </el-icon>
                      </template>
                    </el-input>
                  </el-form-item>
                </el-col>
              </el-row>
              <div class="seat-preview">
                <div class="preview-header">
                  <div class="preview-label">座位预览</div>
                  <div class="preview-info">
                    <span class="preview-count">{{ form.rowCount || 0 }}行 × {{ form.colCount || 0 }}列 = {{
                      form.totalSeats
                      || 0 }}座</span>
                  </div>
                </div>
                <div class="preview-container" :style="{ '--scale': calculateScale }">
                  <div class="preview-grid">
                    <div class="screen">银幕</div>
                    <div class="seats-area">
                      <div v-for="r in (form.rowCount || 0)" :key="r" class="seat-row-preview">
                        <div v-for="c in (form.colCount || 0)" :key="c" class="seat-dot"></div>
                      </div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </el-col>
          <el-col :span="24">
            <el-form-item label="设施信息" prop="facilities">
              <el-input v-model="form.facilities" type="textarea" :rows="3"
                placeholder="请输入设施信息，多个设施用逗号分隔，如：杜比音效, 4K放映, 情侣座" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="启用" :value="1">
                  <div class="status-option">
                    <span class="status-dot enabled"></span>
                    启用
                  </div>
                </el-option>
                <el-option label="停用" :value="0">
                  <div class="status-option">
                    <span class="status-dot disabled"></span>
                    停用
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
import { ref, reactive, onMounted, watch, computed, markRaw } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  VideoCamera, Plus, Search, Refresh, OfficeBuilding, User,
  Edit, Delete, Check, CircleCheck, CircleClose, Grid, Monitor,
  Film, Star, Present, Headset
} from '@element-plus/icons-vue'
import { hallApi } from '@/api/hall'
import { cinemaApi } from '@/api/cinema'
import type { Hall } from '@/api/hall'
import type { Cinema } from '@/api/cinema'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref<FormInstance>()
const hallList = ref<Hall[]>([])
const cinemaList = ref<Cinema[]>([])
const total = ref(0)
const originalRowCount = ref<number | null>(null)
const originalColCount = ref<number | null>(null)

const queryParams = reactive({
  page: 1,
  size: 10,
  cinemaId: undefined as number | undefined,
  name: '',
  status: undefined as number | undefined
})

const form = reactive<Partial<Hall>>({
  cinemaId: undefined,
  name: '',
  type: '普通厅',
  rowCount: 10,
  colCount: 12,
  totalSeats: 120,
  facilities: '',
  status: 1
})

const rules: FormRules = {
  cinemaId: [{ required: true, message: '请选择影院', trigger: 'change' }],
  name: [{ required: true, message: '请输入影厅名称', trigger: 'blur' }],
  rowCount: [{ required: true, message: '请输入座位行数', trigger: 'blur' }],
  colCount: [{ required: true, message: '请输入座位列数', trigger: 'blur' }],
  totalSeats: [{ required: true, message: '请输入总座位数', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

watch([() => form.rowCount, () => form.colCount], ([rowCount, colCount]) => {
  const rows = rowCount || 0
  const cols = colCount || 0
  form.totalSeats = rows * cols
}, { immediate: true })

const statsData = computed(() => {
  const totalHalls = total.value
  const enabledHalls = hallList.value.filter(h => h.status === 1).length
  const disabledHalls = hallList.value.filter(h => h.status === 0).length
  const totalSeats = hallList.value.reduce((sum, h) => sum + (h.totalSeats || 0), 0)

  return [
    {
      label: '影厅总数',
      value: totalHalls,
      icon: markRaw(VideoCamera),
      color: '#667eea'
    },
    {
      label: '启用中',
      value: enabledHalls,
      icon: markRaw(CircleCheck),
      color: '#67c23a'
    },
    {
      label: '已停用',
      value: disabledHalls,
      icon: markRaw(CircleClose),
      color: '#f56c6c'
    },
    {
      label: '总座位数',
      value: totalSeats.toLocaleString(),
      icon: markRaw(User),
      color: '#e6a23c'
    }
  ]
})

const calculateScale = computed(() => {
  const rows = form.rowCount || 0
  const cols = form.colCount || 0
  if (rows === 0 || cols === 0) return 1

  const maxRows = 20
  const maxCols = 30
  const scaleByRows = maxRows / rows
  const scaleByCols = maxCols / cols
  return Math.min(scaleByRows, scaleByCols, 1)
})

const hallTypeConfig: Record<string, { color: string; icon: any }> = {
  '普通厅': { color: '#409eff', icon: markRaw(Monitor) },
  'IMAX厅': { color: '#e6a23c', icon: markRaw(Film) },
  '3D厅': { color: '#67c23a', icon: markRaw(VideoCamera) },
  'VIP厅': { color: '#f56c6c', icon: markRaw(Star) },
  '情侣厅': { color: '#ff69b4', icon: markRaw(Present) },
  '杜比全景声厅': { color: '#9b59b6', icon: markRaw(Headset) }
}

const getHallTypeColor = (type: string) => {
  return hallTypeConfig[type]?.color || '#409eff'
}

const getHallTypeIcon = (type: string) => {
  return hallTypeConfig[type]?.icon || Monitor
}

const parseFacilities = (facilities: string) => {
  if (!facilities) return []
  return facilities.split(/[,，、]/).map(f => f.trim()).filter(f => f).slice(0, 3)
}

const getHallList = async () => {
  loading.value = true
  try {
    const res = await hallApi.getHallsList(queryParams)
    hallList.value = res.list || []
    total.value = res.total || 0
  } catch (error: any) {
    ElMessage.error(error.message || '获取影厅列表失败')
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

const getCinemaName = (cinemaId: number) => {
  const cinema = cinemaList.value.find(c => c.id === cinemaId)
  return cinema?.name || '未知'
}

const handleQuery = () => {
  queryParams.page = 1
  getHallList()
}

const handleReset = () => {
  queryParams.cinemaId = undefined
  queryParams.name = ''
  queryParams.status = undefined
  queryParams.page = 1
  getHallList()
}

const handleAdd = () => {
  dialogTitle.value = '添加影厅'
  // 确保总座位数正确计算
  if (form.rowCount && form.colCount) {
    form.totalSeats = form.rowCount * form.colCount
  }
  dialogVisible.value = true
}

const handleEdit = (row: Hall) => {
  dialogTitle.value = '编辑影厅'
  Object.assign(form, row)
  originalRowCount.value = row.rowCount
  originalColCount.value = row.colCount
  if (row.rowCount && row.colCount) {
    form.totalSeats = row.rowCount * row.colCount
  }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitLoading.value = true
    try {
      if (form.id) {
        const rowCountChanged = originalRowCount.value !== form.rowCount
        const colCountChanged = originalColCount.value !== form.colCount
        const layoutChanged = rowCountChanged || colCountChanged

        await hallApi.updateHall(form)
        ElMessage.success('更新成功')

        if (layoutChanged) {
          try {
            const hasBooked = await hallApi.checkSeatsStatus(form.id)
            if (hasBooked) {
              ElMessage.warning('影厅座位布局已变更，但存在已售座位，无法自动更新座位数据')
            } else {
              await ElMessageBox.confirm(
                '座位布局已变更，是否重新生成座位数据？',
                '座位更新提示',
                {
                  confirmButtonText: '重新生成',
                  cancelButtonText: '暂不更新',
                  type: 'info'
                }
              )
              try {
                await hallApi.regenerateSeats(form.id)
                ElMessage.success('座位数据已更新')
              } catch (error: any) {
                ElMessage.error(error.message || '座位更新失败')
              }
            }
          } catch (error: any) {
            if (error !== 'cancel') {
              console.error('检查座位状态失败:', error)
            }
          }
        }
      } else {
        await hallApi.addHall(form)
        ElMessage.success('添加成功')
      }
      dialogVisible.value = false
      getHallList()
    } catch (error: any) {
      ElMessage.error(error.message || '操作失败')
    } finally {
      submitLoading.value = false
    }
  })
}

const handleUpdateStatus = async (row: Hall) => {
  const newStatus = row.status === 0 ? 1 : 0
  const statusText = newStatus === 1 ? '启用' : '停用'

  try {
    await ElMessageBox.confirm(`确定要${statusText}该影厅吗?`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await hallApi.updateHallStatus(row.id!, newStatus)
    ElMessage.success(`${statusText}成功`)
    getHallList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

const handleDelete = async (row: Hall) => {
  try {
    await ElMessageBox.confirm('确定要删除该影厅吗？删除后无法恢复。', '删除确认', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await hallApi.deleteHall(row.id!)
    ElMessage.success('删除成功')
    getHallList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

const handleGenerateSeats = async (row: Hall) => {
  try {
    const hasBooked = await hallApi.checkSeatsStatus(row.id!)

    if (hasBooked) {
      ElMessage.warning('该影厅已有已售座位，无法重新生成座位')
      return
    }

    await ElMessageBox.confirm(
      `确定要为影厅"${row.name}"重新生成座位吗？\n座位布局：${row.rowCount || 0}行 × ${row.colCount || 0}列 = ${(row.rowCount || 0) * (row.colCount || 0)}个座位`,
      '生成座位',
      {
        confirmButtonText: '确定生成',
        cancelButtonText: '取消',
        type: 'info'
      }
    )

    await hallApi.regenerateSeats(row.id!)
    ElMessage.success('座位生成成功')
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '座位生成失败')
    }
  }
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
  originalRowCount.value = null
  originalColCount.value = null
  Object.assign(form, {
    cinemaId: undefined,
    name: '',
    type: '普通厅',
    rowCount: 10,
    colCount: 12,
    totalSeats: 120,
    facilities: '',
    status: 1
  })
}

const handleSizeChange = (size: number) => {
  queryParams.size = size
  getHallList()
}

const handleCurrentChange = (page: number) => {
  queryParams.page = page
  getHallList()
}

onMounted(() => {
  getCinemaList()
  getHallList()
})
</script>

<style scoped>
.hall-management {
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
  background: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
  border-radius: 16px;
  color: #fff;
  box-shadow: 0 10px 40px rgba(17, 153, 142, 0.25);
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
  color: #11998e;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.search-form :deep(.el-form-item) {
  margin-bottom: 0;
  margin-right: 0;
}

.search-form :deep(.el-input),
.search-form :deep(.el-select) {
  width: 180px;
}

.search-buttons {
  margin-left: auto;
}

.table-section {
  padding: 20px 24px;
}

.hall-table {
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

.cinema-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.cinema-icon {
  color: #909399;
}

.hall-name-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.hall-type-icon {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  flex-shrink: 0;
}

.hall-name-info {
  flex: 1;
  min-width: 0;
}

.hall-name {
  font-weight: 600;
  color: #303133;
  margin-bottom: 2px;
}

.hall-type {
  font-size: 12px;
  color: #909399;
}

.seat-number-cell {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}

.seat-icon {
  color: #11998e;
  font-size: 16px;
}

.seat-number {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.total-seats-cell {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 6px 12px;
  background: linear-gradient(135deg, rgba(252, 74, 26, 0.05) 0%, rgba(247, 183, 51, 0.05) 100%);
  border-radius: 8px;
}

.total-icon {
  color: #fc4a1a;
  font-size: 18px;
}

.total-number {
  font-size: 18px;
  font-weight: 700;
  color: #fc4a1a;
}

.facilities-cell {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.facility-tag {
  margin: 0;
}

.no-data {
  color: #c0c4cc;
}

.status-cell {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
}

.status-cell.enabled {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.status-cell.disabled {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.status-indicator {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.status-cell.enabled .status-indicator {
  background: #67c23a;
  box-shadow: 0 0 8px rgba(103, 194, 58, 0.5);
  animation: pulse 2s infinite;
}

.status-cell.disabled .status-indicator {
  background: #f56c6c;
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

.action-buttons {
  display: flex;
  gap: 8px;
  justify-content: center;
}

.action-btn {
  padding: 6px 12px;
  border-radius: 6px;
}

.action-btn.edit {
  background: rgba(17, 153, 142, 0.1);
  border-color: transparent;
  color: #11998e;
}

.action-btn.edit:hover {
  background: #11998e;
  color: #fff;
}

.action-btn.delete {
  background: rgba(245, 108, 108, 0.1);
  border-color: transparent;
  color: #f56c6c;
}

.action-btn.delete:hover {
  background: #f56c6c;
  color: #fff;
}

.action-btn.generate {
  background: rgba(103, 194, 58, 0.1);
  border-color: transparent;
  color: #67c23a;
}

.action-btn.generate:hover {
  background: #67c23a;
  color: #fff;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.status-option,
.hall-type-option {
  display: flex;
  align-items: center;
  gap: 8px;
}

.status-dot,
.type-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.status-dot.enabled {
  background: #67c23a;
}

.status-dot.disabled {
  background: #f56c6c;
}

.hall-dialog :deep(.el-dialog__header) {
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
  color: #11998e;
}

.hall-dialog :deep(.el-dialog__body) {
  padding: 24px;
}

.hall-form :deep(.el-form-item__label) {
  font-weight: 500;
}

.seat-config-section {
  background: #f8f9fa;
  border-radius: 12px;
  padding: 16px;
  margin-bottom: 16px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.section-title .el-icon {
  color: #11998e;
}

.seat-preview {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px dashed #e0e0e0;
}

.preview-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.preview-label {
  font-size: 12px;
  color: #909399;
}

.preview-info {
  display: flex;
  align-items: center;
  gap: 8px;
}

.preview-count {
  font-size: 12px;
  color: #11998e;
  font-weight: 600;
}

.preview-container {
  width: 100%;
  overflow: hidden;
  display: flex;
  justify-content: center;
}

.preview-grid {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  transform: scale(var(--scale, 1));
  transform-origin: top center;
  transition: transform 0.3s ease;
}

.screen {
  width: 60%;
  min-width: 100px;
  height: 4px;
  background: linear-gradient(90deg, transparent, #11998e, transparent);
  border-radius: 2px;
  margin-bottom: 4px;
}

.seats-area {
  display: flex;
  flex-direction: column;
  gap: 2px;
  padding: 8px;
  background: #fff;
  border-radius: 8px;
  border: 1px solid #e0e0e0;
  max-width: 100%;
}

.seat-row-preview {
  display: flex;
  gap: 2px;
  justify-content: center;
}

.seat-dot {
  width: 6px;
  height: 6px;
  background: #11998e;
  border-radius: 2px;
  opacity: 0.6;
  transition: all 0.2s;
}

.seat-dot:hover {
  opacity: 1;
  background: #fc4a1a;
  transform: scale(1.2);
}

.seat-number-item {
  width: 100%;
}

.seat-number-item :deep(.el-form-item__content) {
  width: 100%;
}

.seat-number-item :deep(.el-input-number) {
  width: 100%;
}

.seat-number-item :deep(.el-input-number__decrease),
.seat-number-item :deep(.el-input-number__increase) {
  width: 24px;
  height: 28px;
  line-height: 28px;
  font-size: 13px;
  background-color: #f5f7fa;
  border: 1px solid #dcdfe6;
  color: #606266;
  cursor: pointer;
  transition: all 0.2s;
}

.seat-number-item :deep(.el-input-number__decrease):hover,
.seat-number-item :deep(.el-input-number__increase):hover {
  color: #11998e;
  background-color: #e8f5e9;
  border-color: #11998e;
}

.seat-number-item :deep(.el-input__wrapper) {
  height: 28px;
  padding: 0 2px;
  box-shadow: none !important;
  border: 1px solid #dcdfe6;
  border-radius: 0;
}

.seat-number-item :deep(.el-input__inner) {
  text-align: center;
  font-size: 13px;
  font-weight: 600;
  height: 28px;
  line-height: 28px;
  padding: 0;
}

.total-seats-input {
  width: 100%;
}

.total-seats-input :deep(.el-input__wrapper) {
  background: linear-gradient(135deg, rgba(252, 74, 26, 0.05) 0%, rgba(247, 183, 51, 0.05) 100%);
  border-color: #f56c6c;
  cursor: not-allowed;
  padding: 0 8px;
}

.total-seats-input :deep(.el-input__inner) {
  font-size: 14px;
  font-weight: 700;
  color: #f56c6c;
  text-align: center;
  cursor: not-allowed;
}

.total-seats-input :deep(.el-input__prefix) {
  left: 4px;
}

.total-seats-input :deep(.el-input__prefix .el-icon) {
  color: #f56c6c;
  font-size: 16px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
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
}
</style>
