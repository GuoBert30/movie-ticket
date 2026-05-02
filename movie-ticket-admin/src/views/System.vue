<template>
  <div class="system-config-management">
    <div class="page-header">
      <div class="header-content">
        <div class="header-title">
          <el-icon class="title-icon">
            <Setting />
          </el-icon>
          <h2>系统配置</h2>
        </div>
        <p class="header-desc">管理系统全局配置参数，控制系统运行行为和功能开关</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" class="add-btn" @click="handleAdd">
          <el-icon>
            <Plus />
          </el-icon>
          添加配置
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
          <el-form-item label="配置键">
            <el-input v-model="queryParams.key" placeholder="请输入配置键" clearable @keyup.enter="handleQuery">
              <template #prefix>
                <el-icon>
                  <Key />
                </el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="queryParams.status" placeholder="请选择状态" clearable>
              <el-option label="全部" :value="undefined" />
              <el-option v-for="(text, value) in STATUS_TEXT" :key="value" :label="text" :value="Number(value)">
                <div class="status-option">
                  <span class="status-dot" :class="getStatusClass(Number(value))"></span>
                  {{ text }}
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
        <el-table :data="configList" border v-loading="loading" class="config-table"
          :header-cell-style="{ background: '#fafafa', color: '#606266', fontWeight: '600', textAlign: 'center' }">
          <el-table-column prop="id" label="ID" width="70" align="center">
            <template #default="{ row }">
              <span class="id-badge">#{{ row.id }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="key" label="配置键" min-width="180">
            <template #default="{ row }">
              <div class="key-cell">
                <el-icon class="key-icon">
                  <Key />
                </el-icon>
                <span class="key-text">{{ row.key }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="value" label="配置值" min-width="200" show-overflow-tooltip>
            <template #default="{ row }">
              <div class="value-cell">
                <el-icon>
                  <Document />
                </el-icon>
                <span>{{ row.value }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="description" label="描述" min-width="180" show-overflow-tooltip>
            <template #default="{ row }">
              <span class="desc-text">{{ row.description || '-' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="type" label="类型" width="120" align="center">
            <template #default="{ row }">
              <el-tag size="small" effect="plain" class="type-tag">{{ row.type || '默认' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100" align="center">
            <template #default="{ row }">
              <div class="status-cell" :class="getStatusClass(row.status)">
                <span class="status-indicator"></span>
                <span class="status-text">{{ getStatusText(row.status) }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="updatedTime" label="更新时间" width="170" show-overflow-tooltip>
            <template #default="{ row }">
              <div v-if="row.updatedTime" class="time-cell">
                <el-icon>
                  <Clock />
                </el-icon>
                <span>{{ formatDateTime(row.updatedTime) }}</span>
              </div>
              <span v-else class="no-data">-</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="180" fixed="right" align="center">
            <template #default="{ row }">
              <el-button-group class="action-group">
                <el-tooltip content="编辑配置" placement="top">
                  <el-button type="primary" size="small" class="action-btn icon-only edit" @click="handleEdit(row)">
                    <el-icon>
                      <Edit />
                    </el-icon>
                  </el-button>
                </el-tooltip>
                <el-tooltip :content="row.status === 0 ? '启用配置' : '禁用配置'" placement="top">
                  <el-button :type="row.status === 0 ? 'success' : 'warning'" size="small"
                    class="action-btn icon-only" :class="row.status === 0 ? 'enable' : 'disable'"
                    @click="handleUpdateStatus(row)">
                    <el-icon>
                      <component :is="row.status === 0 ? 'CircleCheck' : 'CircleClose'" />
                    </el-icon>
                  </el-button>
                </el-tooltip>
                <el-tooltip content="删除配置" placement="top">
                  <el-button type="danger" size="small" class="action-btn icon-only delete" @click="handleDelete(row)">
                    <el-icon>
                      <Delete />
                    </el-icon>
                  </el-button>
                </el-tooltip>
              </el-button-group>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" @close="handleDialogClose" destroy-on-close
      class="config-dialog">
      <template #header>
        <div class="dialog-header">
          <el-icon class="dialog-icon">
            <Setting />
          </el-icon>
          <span>{{ dialogTitle }}</span>
        </div>
      </template>

      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" class="config-form">
        <el-form-item label="配置键" prop="key">
          <el-input v-model="form.key" placeholder="请输入配置键" :disabled="!!form.id" maxlength="100" show-word-limit>
            <template #prefix>
              <el-icon>
                <Key />
              </el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="配置值" prop="value">
          <el-input v-model="form.value" type="textarea" :rows="4" placeholder="请输入配置值" maxlength="500"
            show-word-limit />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="请输入描述信息" maxlength="200"
            show-word-limit />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="类型" prop="type">
              <el-select v-model="form.type" placeholder="请选择配置类型" style="width: 100%">
                <el-option label="字符串" value="string" />
                <el-option label="数字" value="number" />
                <el-option label="布尔值" value="boolean" />
                <el-option label="JSON" value="json" />
                <el-option label="其他" value="other" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
                <el-option v-for="(text, value) in STATUS_TEXT" :key="value" :label="text" :value="Number(value)" />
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
import { ref, reactive, onMounted, computed, markRaw } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  Setting, Plus, Search, Refresh, Key, Document, Clock, Edit, Delete,
  CircleCheck, CircleClose, Check
} from '@element-plus/icons-vue'
import { systemConfigApi } from '@/api/system'
import type { SystemConfig } from '@/api/system'

const STATUS_TEXT: Record<number, string> = {
  0: '禁用',
  1: '启用'
}

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref<FormInstance>()
const configList = ref<SystemConfig[]>([])
const total = ref(0)

const queryParams = reactive({
  page: 1,
  size: 10,
  key: '',
  status: undefined as number | undefined
})

const form = reactive<SystemConfig>({
  key: '',
  value: '',
  description: '',
  type: 'string',
  status: 1
})

const rules: FormRules = {
  key: [{ required: true, message: '请输入配置键', trigger: 'blur' }],
  value: [{ required: true, message: '请输入配置值', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const statsData = computed(() => {
  const enabled = configList.value.filter((c: SystemConfig) => c.status === 1).length
  const disabled = configList.value.filter((c: SystemConfig) => c.status === 0).length
  const stringType = configList.value.filter((c: SystemConfig) => c.type === 'string').length
  const jsonType = configList.value.filter((c: SystemConfig) => c.type === 'json').length

  return [
    {
      label: '配置总数',
      value: total.value,
      icon: markRaw(Setting),
      color: '#667eea'
    },
    {
      label: '已启用',
      value: enabled,
      icon: markRaw(CircleCheck),
      color: '#67c23a'
    },
    {
      label: '已禁用',
      value: disabled,
      icon: markRaw(CircleClose),
      color: '#f56c6c'
    },
    {
      label: '字符串类型',
      value: stringType,
      icon: markRaw(Document),
      color: '#409eff'
    }
  ]
})

const formatDateTime = (dateTime: string | undefined) => {
  if (!dateTime) return ''
  return dateTime.replace('T', ' ').substring(0, 19)
}

const getStatusText = (status: number) => {
  return STATUS_TEXT[status] || '未知'
}

const getStatusClass = (status: number) => {
  const classes: Record<number, string> = {
    0: 'disabled',
    1: 'enabled'
  }
  return classes[status] || 'disabled'
}

const getConfigList = async () => {
  loading.value = true
  try {
    const res = await systemConfigApi.getConfigList(queryParams)
    configList.value = res.list || []
    total.value = res.total || 0
  } catch (error: any) {
    ElMessage.error(error.message || '获取配置列表失败')
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.page = 1
  getConfigList()
}

const handleReset = () => {
  queryParams.key = ''
  queryParams.status = undefined
  queryParams.page = 1
  getConfigList()
}

const handleAdd = () => {
  dialogTitle.value = '添加配置'
  dialogVisible.value = true
}

const handleEdit = (row: SystemConfig) => {
  dialogTitle.value = '编辑配置'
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
        await systemConfigApi.updateConfig(form)
        ElMessage.success('更新成功')
      } else {
        await systemConfigApi.addConfig(form)
        ElMessage.success('添加成功')
      }
      dialogVisible.value = false
      getConfigList()
    } catch (error: any) {
      ElMessage.error(error.message || '操作失败')
    } finally {
      submitLoading.value = false
    }
  })
}

const handleUpdateStatus = async (row: SystemConfig) => {
  const newStatus = row.status === 0 ? 1 : 0
  const statusText = newStatus === 1 ? '启用' : '禁用'

  try {
    await ElMessageBox.confirm(`确定要${statusText}该配置吗?`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await systemConfigApi.updateConfigStatus(row.id!, newStatus)
    ElMessage.success(`${statusText}成功`)
    getConfigList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

const handleDelete = async (row: SystemConfig) => {
  try {
    await ElMessageBox.confirm('确定要删除该配置吗? 此操作不可恢复!', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await systemConfigApi.deleteConfig(row.id!)
    ElMessage.success('删除成功')
    getConfigList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
  Object.assign(form, {
    key: '',
    value: '',
    description: '',
    type: 'string',
    status: 1
  })
}

const handleSizeChange = (size: number) => {
  queryParams.size = size
  getConfigList()
}

const handleCurrentChange = (page: number) => {
  queryParams.page = page
  getConfigList()
}

onMounted(() => {
  getConfigList()
})
</script>

<style scoped>
.system-config-management {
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

.config-table {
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

.key-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.key-icon {
  color: #667eea;
  font-size: 14px;
}

.key-text {
  font-weight: 600;
  color: #303133;
  font-family: 'Courier New', monospace;
}

.value-cell {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #606266;
  font-size: 13px;
}

.value-cell .el-icon {
  color: #909399;
  flex-shrink: 0;
}

.desc-text {
  color: #606266;
  font-size: 13px;
}

.type-tag {
  border-radius: 4px;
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
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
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

.status-dot.enabled {
  background: #67c23a;
}

.status-dot.disabled {
  background: #f56c6c;
}

.time-cell {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #606266;
  font-size: 13px;
}

.time-cell .el-icon {
  color: #909399;
}

.no-data {
  color: #c0c4cc;
}

.action-group {
  display: flex;
  justify-content: center;
  gap: 0;
}

.action-group :deep(.el-button) {
  margin: 0 !important;
  border-radius: 0;
}

.action-group :deep(.el-button:first-child) {
  border-radius: 6px 0 0 6px;
}

.action-group :deep(.el-button:last-child) {
  border-radius: 0 6px 6px 0;
}

.action-group :deep(.el-button:only-child) {
  border-radius: 6px;
}

.action-btn.icon-only {
  padding: 5px 10px;
  font-size: 14px;
  border: none;
  transition: all 0.2s ease;
}

.action-btn.icon-only.edit {
  background: rgba(102, 126, 234, 0.1);
  color: #667eea;
}

.action-btn.icon-only.edit:hover {
  background: #667eea;
  color: #fff;
}

.action-btn.icon-only.enable {
  background: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.action-btn.icon-only.enable:hover {
  background: #67c23a;
  color: #fff;
}

.action-btn.icon-only.disable {
  background: rgba(230, 162, 60, 0.1);
  color: #e6a23c;
}

.action-btn.icon-only.disable:hover {
  background: #e6a23c;
  color: #fff;
}

.action-btn.icon-only.delete {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.action-btn.icon-only.delete:hover {
  background: #f56c6c;
  color: #fff;
}

.pagination-container {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

.config-dialog :deep(.el-dialog__header) {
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

.config-dialog :deep(.el-dialog__body) {
  padding: 24px;
}

.config-form :deep(.el-form-item__label) {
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
}
</style>
