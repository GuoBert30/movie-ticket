<template>
  <div class="banner-management">
    <div class="page-header">
      <div class="header-content">
        <div class="header-title">
          <el-icon class="title-icon">
            <Picture />
          </el-icon>
          <h2>轮播图管理</h2>
        </div>
        <p class="header-desc">管理首页轮播图，支持添加、编辑、排序和状态管理</p>
      </div>
      <div class="header-actions">
        <el-button type="primary" class="add-btn" @click="handleAdd">
          <el-icon>
            <Plus />
          </el-icon>
          添加轮播图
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
      </div>
    </div>

    <el-card class="main-card">
      <div class="table-section">
        <el-table :data="bannerList" border v-loading="loading" row-key="id" class="banner-table"
          :header-cell-style="{ background: '#fafafa', color: '#606266', fontWeight: '600' }">
          <el-table-column prop="id" label="ID" width="80" align="center">
            <template #default="{ row }">
              <span class="id-badge">#{{ row.id }}</span>
            </template>
          </el-table-column>
          <el-table-column label="预览图" width="200" align="center">
            <template #default="{ row }">
              <el-image v-if="row.imageUrl" :src="row.imageUrl" fit="cover" class="banner-image" lazy
                :preview-src-list="[row.imageUrl]" :preview-teleported="true" append-to-body>
                <template #error>
                  <div class="image-placeholder">
                    <el-icon>
                      <Picture />
                    </el-icon>
                  </div>
                </template>
              </el-image>
              <div v-else class="image-placeholder">
                <el-icon>
                  <Picture />
                </el-icon>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="title" label="标题" min-width="150" show-overflow-tooltip />
          <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
          <el-table-column prop="sort" label="排序" width="140" align="center">
            <template #default="{ row, $index }">
              <div class="sort-cell">
                <div class="sort-info">
                  <span class="sort-position">第 {{ $index + 1 }} 位</span>
                  <span class="sort-total">/ 共 {{ bannerList.length }} 位</span>
                </div>
                <div class="sort-buttons">
                  <el-tooltip content="上移" placement="top">
                    <el-button size="small" circle :disabled="$index === 0" @click="handleSortChange(row, -1)"
                      class="sort-btn up">
                      <el-icon>
                        <ArrowUp />
                      </el-icon>
                    </el-button>
                  </el-tooltip>
                  <el-tooltip content="下移" placement="top">
                    <el-button size="small" circle :disabled="$index === bannerList.length - 1"
                      @click="handleSortChange(row, 1)" class="sort-btn down">
                      <el-icon>
                        <ArrowDown />
                      </el-icon>
                    </el-button>
                  </el-tooltip>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100" align="center">
            <template #default="{ row }">
              <el-switch v-model="row.status" :active-value="1" :inactive-value="0" @change="handleStatusChange(row)" />
            </template>
          </el-table-column>
          <el-table-column prop="createdTime" label="创建时间" width="180" align="center">
            <template #default="{ row }">
              {{ formatTime(row.createdTime) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="150" fixed="right" align="center">
            <template #default="{ row }">
              <div class="action-buttons">
                <el-tooltip content="编辑" placement="top">
                  <el-button type="warning" size="small" class="action-btn edit" @click="handleEdit(row)">
                    <el-icon>
                      <Edit />
                    </el-icon>
                  </el-button>
                </el-tooltip>
                <el-tooltip content="删除" placement="top">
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
      </div>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px" @close="handleDialogClose" destroy-on-close
      class="banner-dialog">
      <template #header>
        <div class="dialog-header">
          <el-icon class="dialog-icon">
            <Picture />
          </el-icon>
          <span>{{ dialogTitle }}</span>
        </div>
      </template>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="100px" class="banner-form">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入轮播图标题" maxlength="50" show-word-limit>
            <template #prefix>
              <el-icon>
                <EditPen />
              </el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="2" placeholder="请输入描述" maxlength="200"
            show-word-limit />
        </el-form-item>
        <el-form-item label="图片URL" prop="imageUrl">
          <el-input v-model="form.imageUrl" placeholder="请输入图片URL地址">
            <template #prefix>
              <el-icon>
                <Link />
              </el-icon>
            </template>
          </el-input>
          <div class="image-tip">建议尺寸: 1200x400px，支持 jpg/png/webp 格式</div>
        </el-form-item>
        <el-form-item label="图片预览" v-if="form.imageUrl">
          <el-image :src="form.imageUrl" fit="cover" class="preview-image">
            <template #error>
              <div class="preview-error">
                <el-icon>
                  <Picture />
                </el-icon>
                <span>图片加载失败</span>
              </div>
            </template>
          </el-image>
        </el-form-item>
        <el-form-item label="关联影片" prop="filmId">
          <el-select v-model="form.filmId" placeholder="选择关联影片（可选）" filterable clearable style="width: 100%">
            <el-option v-for="film in filmList" :key="film.id" :label="film.title" :value="film.id">
              <div class="film-option">
                <span>{{ film.title }}</span>
                <el-tag size="small" effect="plain">{{ film.type }}</el-tag>
              </div>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="跳转链接" prop="linkUrl">
          <el-input v-model="form.linkUrl" placeholder="点击跳转的链接（可选）">
            <template #prefix>
              <el-icon>
                <Link />
              </el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="排序值" prop="sort">
              <el-input-number v-model="form.sort" :min="0" :max="999" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-radio-group v-model="form.status">
                <el-radio :value="1">启用</el-radio>
                <el-radio :value="0">禁用</el-radio>
              </el-radio-group>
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
  Plus, Picture, Edit, Delete, ArrowUp, ArrowDown, EditPen, Link, Check,
  CircleCheck, CircleClose
} from '@element-plus/icons-vue'
import { bannerApi } from '@/api/banner'
import { filmApi } from '@/api/film'
import type { Banner, BANNER_STATUS } from '@/types/banner'
import { BANNER_STATUS_TEXT } from '@/types/banner'
import type { Film } from '@/types/film'

const loading = ref(false)
const submitLoading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref<FormInstance>()
const bannerList = ref<Banner[]>([])
const filmList = ref<Film[]>([])

const form = reactive<Banner>({
  title: '',
  description: '',
  imageUrl: '',
  linkUrl: '',
  filmId: undefined,
  sort: 0,
  status: 1
})

const rules: FormRules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  imageUrl: [{ required: true, message: '请输入图片URL', trigger: 'blur' }]
}

const statsData = computed(() => {
  const total = bannerList.value.length
  const enabled = bannerList.value.filter(b => b.status === 1).length
  const disabled = bannerList.value.filter(b => b.status === 0).length

  return [
    {
      label: '轮播图总数',
      value: total,
      icon: markRaw(Picture),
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
      color: '#909399'
    }
  ]
})

const isLastItem = (row: Banner) => {
  const maxSort = Math.max(...bannerList.value.map(b => b.sort || 0))
  return row.sort === maxSort
}

const getBannerList = async () => {
  loading.value = true
  try {
    bannerList.value = await bannerApi.getAllBanners()
  } catch (error: any) {
    ElMessage.error(error.message || '获取轮播图列表失败')
  } finally {
    loading.value = false
  }
}

const getFilmList = async () => {
  try {
    const res = await filmApi.getFilmsList({ size: 1000 })
    filmList.value = res.list || []
  } catch (error) {
    console.error('获取影片列表失败:', error)
  }
}

const formatTime = (time?: string) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

const handleAdd = () => {
  dialogTitle.value = '添加轮播图'
  dialogVisible.value = true
}

const handleEdit = (row: Banner) => {
  dialogTitle.value = '编辑轮播图'
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleDelete = async (row: Banner) => {
  try {
    await ElMessageBox.confirm('确定要删除该轮播图吗？', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await bannerApi.deleteBanner(row.id!)
    ElMessage.success('删除成功')
    getBannerList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

const handleStatusChange = async (row: Banner) => {
  try {
    await bannerApi.updateBannerStatus(row.id!, row.status!)
    ElMessage.success('状态更新成功')
  } catch (error: any) {
    row.status = row.status === 1 ? 0 : 1
    ElMessage.error(error.message || '状态更新失败')
  }
}

const handleSortChange = async (row: Banner, direction: number) => {
  const currentIndex = bannerList.value.findIndex(b => b.id === row.id)
  const targetIndex = currentIndex + direction

  if (targetIndex < 0 || targetIndex >= bannerList.value.length) return

  const targetRow = bannerList.value[targetIndex]
  const tempSort = row.sort

  try {
    await Promise.all([
      bannerApi.updateBannerSort(row.id!, targetRow.sort!),
      bannerApi.updateBannerSort(targetRow.id!, tempSort!)
    ])
    ElMessage.success('排序更新成功')
    getBannerList()
  } catch (error: any) {
    ElMessage.error(error.message || '排序更新失败')
  }
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitLoading.value = true
    try {
      if (form.id) {
        await bannerApi.updateBanner(form)
        ElMessage.success('更新成功')
      } else {
        await bannerApi.addBanner(form)
        ElMessage.success('添加成功')
      }
      dialogVisible.value = false
      getBannerList()
    } catch (error: any) {
      ElMessage.error(error.message || '操作失败')
    } finally {
      submitLoading.value = false
    }
  })
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
  Object.assign(form, {
    title: '',
    description: '',
    imageUrl: '',
    linkUrl: '',
    filmId: undefined,
    sort: 0,
    status: 1
  })
}

onMounted(() => {
  getBannerList()
  getFilmList()
})
</script>

<style scoped>
.banner-management {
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
  grid-template-columns: repeat(3, 1fr);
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

.main-card {
  border-radius: 16px;
  border: none;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

.table-section {
  padding: 20px;
}

.banner-table {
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

.banner-image {
  width: 160px;
  height: 60px;
  border-radius: 6px;
  overflow: hidden;
  cursor: pointer;
  transition: transform 0.2s;
}

.banner-image:hover {
  transform: scale(1.05);
}

.image-placeholder {
  width: 160px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
  border-radius: 6px;
  color: #c0c4cc;
  font-size: 24px;
}

:deep(.el-image-viewer__wrapper) {
  z-index: 9999 !important;
}

:deep(.el-image-viewer__modal) {
  z-index: 9999 !important;
}

:deep(.el-image-viewer__actions) {
  z-index: 10000 !important;
}

.sort-cell {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.sort-info {
  display: flex;
  align-items: baseline;
  gap: 2px;
  font-size: 14px;
}

.sort-position {
  font-weight: 600;
  color: #409eff;
}

.sort-total {
  font-size: 12px;
  color: #909399;
}

.sort-buttons {
  display: flex;
  gap: 6px;
}

.sort-btn {
  width: 28px;
  height: 28px;
  padding: 0;
  border-radius: 50%;
  transition: all 0.3s;
  border: 1px solid #dcdfe6;
}

.sort-btn.up:hover:not(:disabled) {
  transform: translateY(-2px);
  background: #409eff;
  border-color: #409eff;
  color: #fff;
}

.sort-btn.down:hover:not(:disabled) {
  transform: translateY(2px);
  background: #409eff;
  border-color: #409eff;
  color: #fff;
}

.sort-btn:disabled {
  opacity: 0.3;
  cursor: not-allowed;
  background: #f5f7fa;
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
  background: rgba(230, 162, 60, 0.1);
  border-color: transparent;
  color: #e6a23c;
}

.action-btn.edit:hover {
  background: #e6a23c;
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

.banner-dialog :deep(.el-dialog__header) {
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

.banner-dialog :deep(.el-dialog__body) {
  padding: 24px;
}

.banner-form :deep(.el-form-item__label) {
  font-weight: 500;
}

.image-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.preview-image {
  width: 100%;
  max-height: 150px;
  border-radius: 8px;
  overflow: hidden;
}

.preview-error {
  width: 100%;
  height: 100px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #c0c4cc;
  gap: 8px;
}

.preview-error .el-icon {
  font-size: 32px;
}

.film-option {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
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
}
</style>
