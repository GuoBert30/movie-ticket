<template>
  <div class="cinema-management">
    <div class="page-header">
      <div class="header-content">
        <div class="header-title">
          <el-icon class="title-icon"><OfficeBuilding /></el-icon>
          <h2>影院管理</h2>
        </div>
        <p class="header-desc">管理所有影院信息，包括影院基本信息、营业状态和影厅配置</p>
      </div>
      <el-button type="primary" class="add-btn" @click="handleAdd">
        <el-icon><Plus /></el-icon>
        添加影院
      </el-button>
    </div>

    <div class="stats-section">
      <div class="stat-card" v-for="(stat, index) in statsData" :key="index" :style="{ '--stat-color': stat.color }">
        <div class="stat-icon-wrapper">
          <el-icon class="stat-icon"><component :is="stat.icon" /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ stat.value }}</div>
          <div class="stat-label">{{ stat.label }}</div>
        </div>
        <div class="stat-bg">
          <el-icon><component :is="stat.icon" /></el-icon>
        </div>
      </div>
    </div>

    <el-card class="main-card">
      <div class="search-section">
        <div class="search-title">
          <el-icon><Search /></el-icon>
          <span>筛选条件</span>
        </div>
        <el-form :inline="true" :model="queryParams" class="search-form">
          <el-form-item label="影院名称">
            <el-input v-model="queryParams.name" placeholder="请输入影院名称" clearable>
              <template #prefix>
                <el-icon><OfficeBuilding /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="城市">
            <el-input v-model="queryParams.city" placeholder="请输入城市" clearable>
              <template #prefix>
                <el-icon><Location /></el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="区域">
            <el-input v-model="queryParams.district" placeholder="请输入区域" clearable />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
              <el-option label="全部" :value="undefined" />
              <el-option label="营业中" :value="1">
                <div class="status-option">
                  <span class="status-dot open"></span>
                  营业中
                </div>
              </el-option>
              <el-option label="已关闭" :value="0">
                <div class="status-option">
                  <span class="status-dot closed"></span>
                  已关闭
                </div>
              </el-option>
            </el-select>
          </el-form-item>
          <el-form-item class="search-buttons">
            <el-button type="primary" @click="handleQuery">
              <el-icon><Search /></el-icon>
              查询
            </el-button>
            <el-button @click="handleReset">
              <el-icon><Refresh /></el-icon>
              重置
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="table-section">
        <el-table 
          :data="cinemaList" 
          v-loading="loading"
          class="cinema-table"
          :header-cell-style="{ background: '#fafafa', color: '#606266', fontWeight: '600' }"
        >
          <el-table-column prop="id" label="ID" width="80" align="center">
            <template #default="{ row }">
              <span class="id-badge">#{{ row.id }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="name" label="影院名称" min-width="180">
            <template #default="{ row }">
              <div class="cinema-name-cell">
                <div class="cinema-avatar">
                  <el-icon><OfficeBuilding /></el-icon>
                </div>
                <div class="cinema-info">
                  <div class="cinema-name">{{ row.name }}</div>
                  <div class="cinema-address">
                    <el-icon><Location /></el-icon>
                    {{ row.address }}
                  </div>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="phone" label="联系电话" width="140">
            <template #default="{ row }">
              <div class="phone-cell">
                <el-icon><Phone /></el-icon>
                {{ row.phone || '-' }}
              </div>
            </template>
          </el-table-column>
          <el-table-column label="所在地区" width="150">
            <template #default="{ row }">
              <div class="location-cell">
                <el-tag size="small" effect="plain">{{ row.city }}</el-tag>
                <el-tag size="small" type="info" effect="plain">{{ row.district }}</el-tag>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="hallCount" label="影厅数量" width="120" align="center">
            <template #default="{ row }">
              <div class="hall-count-cell">
                <span class="hall-count">{{ row.hallCount || 0 }}</span>
                <span class="hall-unit">个影厅</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="营业状态" width="120" align="center">
            <template #default="{ row }">
              <div class="status-cell" :class="row.status === 1 ? 'open' : 'closed'">
                <span class="status-indicator"></span>
                <span class="status-text">{{ row.status === 1 ? '营业中' : '已关闭' }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="220" fixed="right" align="center">
            <template #default="{ row }">
              <div class="action-buttons">
                <el-tooltip content="编辑影院信息" placement="top">
                  <el-button type="primary" size="small" class="action-btn edit" @click="handleEdit(row)">
                    <el-icon><Edit /></el-icon>
                    编辑
                  </el-button>
                </el-tooltip>
                <el-tooltip :content="row.status === 0 ? '开启营业' : '关闭影院'" placement="top">
                  <el-button 
                    :type="row.status === 0 ? 'success' : 'warning'" 
                    size="small" 
                    class="action-btn"
                    @click="handleUpdateStatus(row)"
                  >
                    <el-icon><component :is="row.status === 0 ? 'CircleCheck' : 'CircleClose'" /></el-icon>
                    {{ row.status === 0 ? '开业' : '关闭' }}
                  </el-button>
                </el-tooltip>
                <el-tooltip content="删除影院" placement="top">
                  <el-button type="danger" size="small" class="action-btn delete" @click="handleDelete(row)">
                    <el-icon><Delete /></el-icon>
                  </el-button>
                </el-tooltip>
              </div>
            </template>
          </el-table-column>
        </el-table>

        <div class="pagination-container">
          <el-pagination
            v-model:current-page="queryParams.page"
            v-model:page-size="queryParams.size"
            :page-sizes="[10, 20, 50, 100]"
            :total="total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </div>
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="650px"
      class="cinema-dialog"
      @close="handleDialogClose"
    >
      <template #header>
        <div class="dialog-header">
          <el-icon class="dialog-icon"><OfficeBuilding /></el-icon>
          <span>{{ dialogTitle }}</span>
        </div>
      </template>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" class="cinema-form">
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="影院名称" prop="name">
              <el-input v-model="form.name" placeholder="请输入影院名称">
                <template #prefix>
                  <el-icon><OfficeBuilding /></el-icon>
                </template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="详细地址" prop="address">
              <el-input v-model="form.address" placeholder="请输入详细地址">
                <template #prefix>
                  <el-icon><Location /></el-icon>
                </template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系电话" prop="phone">
              <el-input v-model="form.phone" placeholder="请输入联系电话">
                <template #prefix>
                  <el-icon><Phone /></el-icon>
                </template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="营业状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
                <el-option label="营业中" :value="1">
                  <div class="status-option">
                    <span class="status-dot open"></span>
                    营业中
                  </div>
                </el-option>
                <el-option label="已关闭" :value="0">
                  <div class="status-option">
                    <span class="status-dot closed"></span>
                    已关闭
                  </div>
                </el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所在城市" prop="city">
              <el-input v-model="form.city" placeholder="请输入城市" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="所在区域" prop="district">
              <el-input v-model="form.district" placeholder="请输入区域" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="经度" prop="longitude">
              <el-input-number v-model="form.longitude" :precision="7" :step="0.0000001" style="width: 100%" placeholder="请输入经度" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="纬度" prop="latitude">
              <el-input-number v-model="form.latitude" :precision="7" :step="0.0000001" style="width: 100%" placeholder="请输入纬度" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="设施信息" prop="facilities">
              <el-input v-model="form.facilities" type="textarea" :rows="3" placeholder="请输入设施信息，如：IMAX厅、杜比音效、休息区等" />
            </el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="影院描述" prop="description">
              <el-input v-model="form.description" type="textarea" :rows="3" placeholder="请输入影院描述信息" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
            <el-icon><Check /></el-icon>
            确定保存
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
  OfficeBuilding, Plus, Search, Refresh, Location, Phone, 
  Edit, Delete, Check, CircleCheck, CircleClose, VideoCamera, Timer
} from '@element-plus/icons-vue'
import { cinemaApi } from '@/api/cinema'
import type { Cinema } from '@/api/cinema'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref<FormInstance>()
const cinemaList = ref<Cinema[]>([])
const total = ref(0)

const queryParams = reactive({
  page: 1,
  size: 10,
  name: '',
  city: '',
  district: '',
  status: undefined as number | undefined
})

const form = reactive<Cinema>({
  name: '',
  address: '',
  phone: '',
  city: '',
  district: '',
  longitude: undefined,
  latitude: undefined,
  facilities: '',
  description: '',
  status: 1
})

const rules: FormRules = {
  name: [{ required: true, message: '请输入影院名称', trigger: 'blur' }],
  address: [{ required: true, message: '请输入地址', trigger: 'blur' }],
  city: [{ required: true, message: '请输入城市', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const statsData = computed(() => {
  const totalCinemas = total.value
  const openCinemas = cinemaList.value.filter(c => c.status === 1).length
  const closedCinemas = cinemaList.value.filter(c => c.status === 0).length
  const totalHalls = cinemaList.value.reduce((sum, c) => sum + (c.hallCount || 0), 0)
  
  return [
    { 
      label: '影院总数', 
      value: totalCinemas, 
      icon: markRaw(OfficeBuilding),
      color: '#667eea'
    },
    { 
      label: '营业中', 
      value: openCinemas, 
      icon: markRaw(CircleCheck),
      color: '#67c23a'
    },
    { 
      label: '已关闭', 
      value: closedCinemas, 
      icon: markRaw(CircleClose),
      color: '#f56c6c'
    },
    { 
      label: '影厅总数', 
      value: totalHalls, 
      icon: markRaw(VideoCamera),
      color: '#e6a23c'
    }
  ]
})

const getCinemaList = async () => {
  loading.value = true
  try {
    const res = await cinemaApi.getCinemasList(queryParams)
    cinemaList.value = res.list || []
    total.value = res.total || 0
  } catch (error: any) {
    ElMessage.error(error.message || '获取影院列表失败')
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.page = 1
  getCinemaList()
}

const handleReset = () => {
  queryParams.name = ''
  queryParams.city = ''
  queryParams.district = ''
  queryParams.status = undefined
  queryParams.page = 1
  getCinemaList()
}

const handleAdd = () => {
  dialogTitle.value = '添加影院'
  dialogVisible.value = true
}

const handleEdit = (row: Cinema) => {
  dialogTitle.value = '编辑影院'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    submitLoading.value = true
    try {
      if (form.id) {
        await cinemaApi.updateCinema(form)
        ElMessage.success('更新成功')
      } else {
        await cinemaApi.addCinema(form)
        ElMessage.success('添加成功')
      }
      dialogVisible.value = false
      getCinemaList()
    } catch (error: any) {
      ElMessage.error(error.message || '操作失败')
    } finally {
      submitLoading.value = false
    }
  })
}

const handleUpdateStatus = async (row: Cinema) => {
  const newStatus = row.status === 0 ? 1 : 0
  const statusText = newStatus === 1 ? '开业' : '关闭'
  
  try {
    await ElMessageBox.confirm(`确定要${statusText}该影院吗?`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await cinemaApi.updateCinemaStatus(row.id!, newStatus)
    ElMessage.success(`${statusText}成功`)
    getCinemaList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

const handleDelete = async (row: Cinema) => {
  try {
    await ElMessageBox.confirm('确定要删除该影院吗？删除后无法恢复。', '删除确认', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning',
      confirmButtonClass: 'el-button--danger'
    })
    
    await cinemaApi.deleteCinema(row.id!)
    ElMessage.success('删除成功')
    getCinemaList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
  Object.assign(form, {
    name: '',
    address: '',
    phone: '',
    city: '',
    district: '',
    longitude: undefined,
    latitude: undefined,
    facilities: '',
    description: '',
    status: 1
  })
}

const handleSizeChange = (size: number) => {
  queryParams.size = size
  getCinemaList()
}

const handleCurrentChange = (page: number) => {
  queryParams.page = page
  getCinemaList()
}

onMounted(() => {
  getCinemaList()
})
</script>

<style scoped>
.cinema-management {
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

.cinema-table {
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

.cinema-name-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.cinema-avatar {
  width: 44px;
  height: 44px;
  border-radius: 10px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 20px;
  flex-shrink: 0;
}

.cinema-info {
  flex: 1;
  min-width: 0;
}

.cinema-name {
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.cinema-address {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.cinema-address .el-icon {
  font-size: 14px;
  flex-shrink: 0;
}

.phone-cell {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #606266;
}

.phone-cell .el-icon {
  color: #909399;
}

.location-cell {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.hall-count-cell {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
}

.hall-count {
  font-size: 20px;
  font-weight: 700;
  color: #667eea;
}

.hall-unit {
  font-size: 12px;
  color: #909399;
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

.status-cell.open {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.status-cell.closed {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.status-indicator {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.status-cell.open .status-indicator {
  background: #67c23a;
  box-shadow: 0 0 8px rgba(103, 194, 58, 0.5);
  animation: pulse 2s infinite;
}

.status-cell.closed .status-indicator {
  background: #f56c6c;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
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
  background: rgba(102, 126, 234, 0.1);
  border-color: transparent;
  color: #667eea;
}

.action-btn.edit:hover {
  background: #667eea;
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

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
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

.status-dot.open {
  background: #67c23a;
}

.status-dot.closed {
  background: #f56c6c;
}

.cinema-dialog :deep(.el-dialog__header) {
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

.cinema-dialog :deep(.el-dialog__body) {
  padding: 24px;
}

.cinema-form :deep(.el-form-item__label) {
  font-weight: 500;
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
