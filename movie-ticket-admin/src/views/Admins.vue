<template>
  <div class="admin-management">
    <div class="page-header">
      <div class="header-content">
        <div class="header-title">
          <el-icon class="title-icon">
            <UserFilled />
          </el-icon>
          <h2>管理员管理</h2>
        </div>
        <p class="header-desc">管理系统管理员账户，分配角色权限并进行启用或禁用操作</p>
      </div>
      <div class="header-stats">
        <div class="stat-item">
          <span class="stat-value">{{ total }}</span>
          <span class="stat-label">管理员总数</span>
        </div>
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
          <el-form-item label="用户名">
            <el-input v-model="queryParams.username" placeholder="请输入用户名" clearable @keyup.enter="handleQuery">
              <template #prefix>
                <el-icon>
                  <User />
                </el-icon>
              </template>
            </el-input>
          </el-form-item>
          <el-form-item label="角色">
            <el-select v-model="queryParams.role" placeholder="请选择角色" clearable>
              <el-option label="全部" :value="undefined" />
              <el-option v-for="(text, value) in ROLE_TEXT" :key="value" :label="text" :value="value">
                <div class="role-option">
                  <span class="role-dot" :class="getRoleClass(value)"></span>
                  {{ text }}
                </div>
              </el-option>
            </el-select>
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
            <el-button type="success" @click="handleAdd">
              <el-icon>
                <Plus />
              </el-icon>
              添加管理员
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <div class="table-section">
        <el-table :data="adminList" border v-loading="loading" class="admin-table"
          :header-cell-style="{ background: '#fafafa', color: '#606266', fontWeight: '600', textAlign: 'center' }">
          <el-table-column prop="id" label="ID" width="70" align="center">
            <template #default="{ row }">
              <span class="id-badge">#{{ row.id }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="username" label="管理员信息" min-width="160">
            <template #default="{ row }">
              <div class="admin-cell">
                <div class="admin-avatar" :style="{ background: getAvatarColor(row.username) }">
                  <span class="avatar-text">{{ getAvatarText(row.username) }}</span>
                </div>
                <div class="admin-info">
                  <span class="admin-name">{{ row.username }}</span>
                  <span class="admin-real-name">{{ row.realName || '未设置姓名' }}</span>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="role" label="角色" width="130" align="center">
            <template #default="{ row }">
              <div class="role-cell" :class="getRoleClass(row.role)">
                <el-icon>
                  <component :is="getRoleIcon(row.role)" />
                </el-icon>
                <span>{{ getRoleText(row.role) }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="phone" label="手机号" width="130">
            <template #default="{ row }">
              <div class="phone-cell" v-if="row.phone">
                <el-icon>
                  <Phone />
                </el-icon>
                <span>{{ row.phone }}</span>
              </div>
              <span v-else class="no-data">-</span>
            </template>
          </el-table-column>
          <el-table-column prop="email" label="邮箱" width="200" show-overflow-tooltip>
            <template #default="{ row }">
              <div class="email-cell" v-if="row.email">
                <el-icon>
                  <Message />
                </el-icon>
                <span>{{ row.email }}</span>
              </div>
              <span v-else class="no-data">-</span>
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
          <el-table-column prop="lastLoginTime" label="最后登录" width="170" show-overflow-tooltip>
            <template #default="{ row }">
              <div v-if="row.lastLoginTime" class="time-cell">
                <el-icon>
                  <Clock />
                </el-icon>
                <span>{{ formatDateTime(row.lastLoginTime) }}</span>
              </div>
              <span v-else class="no-data">从未登录</span>
            </template>
          </el-table-column>
          <el-table-column prop="createdTime" label="创建时间" width="170" show-overflow-tooltip>
            <template #default="{ row }">
              <div class="time-cell">
                <el-icon>
                  <Calendar />
                </el-icon>
                <span>{{ formatDateTime(row.createdTime) }}</span>
              </div>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160" fixed="right" align="center">
            <template #default="{ row }">
              <el-button-group class="action-group">
                <el-tooltip content="编辑" placement="top">
                  <el-button type="primary" size="small" class="action-btn icon-only edit" @click="handleEdit(row)">
                    <el-icon>
                      <Edit />
                    </el-icon>
                  </el-button>
                </el-tooltip>
                <el-tooltip :content="row.status === 0 ? '启用' : '禁用'" placement="top">
                  <el-button :type="row.status === 0 ? 'success' : 'warning'" size="small"
                    class="action-btn icon-only" :class="row.status === 0 ? 'enable' : 'disable'"
                    @click="handleUpdateStatus(row)">
                    <el-icon>
                      <component :is="row.status === 0 ? 'CircleCheck' : 'CircleClose'" />
                    </el-icon>
                  </el-button>
                </el-tooltip>
                <el-tooltip content="删除" placement="top">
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

    <el-dialog v-model="dialogVisible" width="600px" destroy-on-close class="admin-form-dialog" @close="handleDialogClose">
      <template #header>
        <div class="dialog-header">
          <el-icon class="dialog-icon" :class="isEdit ? 'edit' : 'add'">
            <component :is="isEdit ? 'Edit' : 'Plus'" />
          </el-icon>
          <span>{{ dialogTitle }}</span>
        </div>
      </template>

      <div class="form-content">
        <el-form ref="formRef" :model="form" :rules="rules" label-position="top" class="admin-form">
          <div class="form-section">
            <h4 class="section-title">
              <el-icon>
                <User />
              </el-icon>
              账户信息
            </h4>
            <div class="form-grid">
              <el-form-item label="用户名" prop="username">
                <el-input v-model="form.username" placeholder="请输入用户名" :disabled="isEdit">
                  <template #prefix>
                    <el-icon>
                      <User />
                    </el-icon>
                  </template>
                </el-input>
              </el-form-item>
              <el-form-item label="密码" :prop="isEdit ? '' : 'password'">
                <el-input v-model="form.password" type="password" :placeholder="isEdit ? '留空则不修改密码' : '请输入密码'"
                  show-password>
                  <template #prefix>
                    <el-icon>
                      <Lock />
                    </el-icon>
                  </template>
                </el-input>
              </el-form-item>
            </div>
          </div>

          <div class="form-section">
            <h4 class="section-title">
              <el-icon>
                <UserFilled />
              </el-icon>
              个人信息
            </h4>
            <div class="form-grid">
              <el-form-item label="真实姓名" prop="realName">
                <el-input v-model="form.realName" placeholder="请输入真实姓名">
                  <template #prefix>
                    <el-icon>
                      <UserFilled />
                    </el-icon>
                  </template>
                </el-input>
              </el-form-item>
              <el-form-item label="手机号" prop="phone">
                <el-input v-model="form.phone" placeholder="请输入手机号">
                  <template #prefix>
                    <el-icon>
                      <Phone />
                    </el-icon>
                  </template>
                </el-input>
              </el-form-item>
              <el-form-item label="邮箱" prop="email">
                <el-input v-model="form.email" placeholder="请输入邮箱">
                  <template #prefix>
                    <el-icon>
                      <Message />
                    </el-icon>
                  </template>
                </el-input>
              </el-form-item>
            </div>
          </div>

          <div class="form-section">
            <h4 class="section-title">
              <el-icon>
                <Setting />
              </el-icon>
              权限设置
            </h4>
            <div class="form-grid">
              <el-form-item label="角色" prop="role">
                <el-select v-model="form.role" placeholder="请选择角色" style="width: 100%">
                  <el-option label="超级管理员" value="super_admin">
                    <div class="role-option">
                      <span class="role-dot super"></span>
                      超级管理员
                    </div>
                  </el-option>
                  <el-option label="管理员" value="admin">
                    <div class="role-option">
                      <span class="role-dot normal"></span>
                      管理员
                    </div>
                  </el-option>
                </el-select>
              </el-form-item>
              <el-form-item label="状态" prop="status">
                <el-radio-group v-model="form.status" class="status-radio-group">
                  <el-radio :value="1">
                    <div class="radio-content">
                      <el-icon class="radio-icon success">
                        <CircleCheck />
                      </el-icon>
                      <span>正常</span>
                    </div>
                  </el-radio>
                  <el-radio :value="0">
                    <div class="radio-content">
                      <el-icon class="radio-icon danger">
                        <CircleClose />
                      </el-icon>
                      <span>禁用</span>
                    </div>
                  </el-radio>
                </el-radio-group>
              </el-form-item>
            </div>
          </div>
        </el-form>
      </div>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
            <el-icon>
              <Check />
            </el-icon>
            确定
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, markRaw } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  UserFilled, User, Search, Refresh, Plus, Phone, Message, Clock, Calendar,
  Edit, Delete, CircleCheck, CircleClose, Lock, Setting, Check, Key, Avatar
} from '@element-plus/icons-vue'
import { adminApi, type Administrator } from '@/api/admin'

const STATUS_TEXT: Record<number, string> = {
  0: '禁用',
  1: '正常'
}

const ROLE_TEXT: Record<string, string> = {
  'super_admin': '超级管理员',
  'admin': '管理员'
}

const loading = ref(false)
const submitLoading = ref(false)
const adminList = ref<Administrator[]>([])
const total = ref(0)
const dialogVisible = ref(false)
const formRef = ref<FormInstance>()
const isEdit = ref(false)

const queryParams = reactive({
  page: 1,
  size: 10,
  username: '',
  role: undefined as string | undefined,
  status: undefined as number | undefined
})

const form = reactive<Administrator>({
  id: undefined,
  username: '',
  password: '',
  realName: '',
  phone: '',
  email: '',
  role: 'admin',
  status: 1
})

const statsData = computed(() => {
  const superAdmin = adminList.value.filter((a: Administrator) => a.role === 'super_admin').length
  const normalAdmin = adminList.value.filter((a: Administrator) => a.role === 'admin').length
  const disabled = adminList.value.filter((a: Administrator) => a.status === 0).length

  return [
    {
      label: '超级管理员',
      value: superAdmin,
      icon: markRaw(Key),
      color: '#f56c6c'
    },
    {
      label: '普通管理员',
      value: normalAdmin,
      icon: markRaw(Avatar),
      color: '#409eff'
    },
    {
      label: '已禁用',
      value: disabled,
      icon: markRaw(CircleClose),
      color: '#e6a23c'
    },
    {
      label: '管理员总数',
      value: total.value,
      icon: markRaw(UserFilled),
      color: '#67c23a'
    }
  ]
})

const dialogTitle = computed(() => isEdit.value ? '编辑管理员' : '添加管理员')

const rules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为6-20个字符', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  phone: [
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  role: [
    { required: true, message: '请选择角色', trigger: 'change' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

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
    1: 'normal'
  }
  return classes[status] || 'disabled'
}

const getRoleText = (role: string) => {
  return ROLE_TEXT[role] || role
}

const getRoleClass = (role: string) => {
  const classes: Record<string, string> = {
    'super_admin': 'super',
    'admin': 'normal'
  }
  return classes[role] || 'normal'
}

const getRoleIcon = (role: string) => {
  const icons: Record<string, any> = {
    'super_admin': Key,
    'admin': Avatar
  }
  return icons[role] || User
}

const getAvatarText = (username: string) => {
  if (!username) return '?'
  return username.charAt(0).toUpperCase()
}

const getAvatarColor = (username: string) => {
  const colors = [
    'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
    'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
    'linear-gradient(135deg, #fa709a 0%, #fee140 100%)',
    'linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%)',
    'linear-gradient(135deg, #ff9a9e 0%, #fecfef 100%)',
    'linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%)',
  ]
  if (!username) return colors[0]
  let hash = 0
  for (let i = 0; i < username.length; i++) {
    hash = username.charCodeAt(i) + ((hash << 5) - hash)
  }
  return colors[Math.abs(hash) % colors.length]
}

const getAdminList = async () => {
  loading.value = true
  try {
    const res = await adminApi.getAdminList(queryParams)
    adminList.value = res.list || []
    total.value = res.total || 0
  } catch (error: any) {
    ElMessage.error(error.message || '获取管理员列表失败')
  } finally {
    loading.value = false
  }
}

const handleQuery = () => {
  queryParams.page = 1
  getAdminList()
}

const handleReset = () => {
  queryParams.username = ''
  queryParams.role = undefined
  queryParams.status = undefined
  queryParams.page = 1
  getAdminList()
}

const resetForm = () => {
  form.id = undefined
  form.username = ''
  form.password = ''
  form.realName = ''
  form.phone = ''
  form.email = ''
  form.role = 'admin'
  form.status = 1
}

const handleAdd = () => {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
}

const handleEdit = (row: Administrator) => {
  isEdit.value = true
  form.id = row.id
  form.username = row.username
  form.password = ''
  form.realName = row.realName || ''
  form.phone = row.phone || ''
  form.email = row.email || ''
  form.role = row.role || 'admin'
  form.status = row.status ?? 1
  dialogVisible.value = true
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
  resetForm()
}

const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitLoading.value = true
    try {
      if (isEdit.value) {
        const updateData: Administrator = {
          id: form.id,
          username: form.username,
          realName: form.realName,
          phone: form.phone,
          email: form.email,
          role: form.role,
          status: form.status
        }
        if (form.password) {
          updateData.password = form.password
        }
        await adminApi.updateAdmin(updateData)
        ElMessage.success('更新成功')
      } else {
        await adminApi.addAdmin(form)
        ElMessage.success('添加成功')
      }
      dialogVisible.value = false
      getAdminList()
    } catch (error: any) {
      ElMessage.error(error.message || '操作失败')
    } finally {
      submitLoading.value = false
    }
  })
}

const handleUpdateStatus = async (row: Administrator) => {
  const newStatus = row.status === 0 ? 1 : 0
  const statusText = newStatus === 1 ? '启用' : '禁用'

  try {
    await ElMessageBox.confirm(`确定要${statusText}该管理员吗?`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await adminApi.updateAdminStatus(row.id!, newStatus)
    ElMessage.success(`${statusText}成功`)
    getAdminList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '操作失败')
    }
  }
}

const handleDelete = async (row: Administrator) => {
  try {
    await ElMessageBox.confirm('确定要删除该管理员吗? 此操作不可恢复!', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await adminApi.deleteAdmin(row.id!)
    ElMessage.success('删除成功')
    getAdminList()
  } catch (error: any) {
    if (error !== 'cancel') {
      ElMessage.error(error.message || '删除失败')
    }
  }
}

const handleSizeChange = (size: number) => {
  queryParams.size = size
  getAdminList()
}

const handleCurrentChange = (page: number) => {
  queryParams.page = page
  getAdminList()
}

onMounted(() => {
  getAdminList()
})
</script>

<style scoped>
.admin-management {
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
  background: linear-gradient(135deg, #f56c6c 0%, #e6a23c 100%);
  border-radius: 16px;
  color: #fff;
  box-shadow: 0 10px 40px rgba(245, 108, 108, 0.25);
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

.header-stats {
  display: flex;
  gap: 24px;
}

.stat-item {
  text-align: center;
  padding: 12px 24px;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 12px;
  backdrop-filter: blur(10px);
}

.stat-item .stat-value {
  display: block;
  font-size: 28px;
  font-weight: 700;
}

.stat-item .stat-label {
  font-size: 12px;
  opacity: 0.9;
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
  color: #f56c6c;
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

.admin-table {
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

.admin-cell {
  display: flex;
  align-items: center;
  gap: 12px;
}

.admin-avatar {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.15);
}

.avatar-text {
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  text-transform: uppercase;
}

.admin-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.admin-name {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.admin-real-name {
  font-size: 12px;
  color: #909399;
}

.role-cell {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.role-cell.super {
  background: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.role-cell.normal {
  background: rgba(64, 158, 255, 0.1);
  color: #409eff;
}

.phone-cell,
.email-cell {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #606266;
}

.phone-cell .el-icon,
.email-cell .el-icon {
  color: #909399;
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
  font-size: 12px;
  font-weight: 500;
}

.status-cell.normal {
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

.status-cell.normal .status-indicator {
  background: #67c23a;
  box-shadow: 0 0 8px rgba(103, 194, 58, 0.5);
}

.status-cell.disabled .status-indicator {
  background: #f56c6c;
}

.status-option,
.role-option {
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

.status-dot.disabled {
  background: #f56c6c;
}

.role-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.role-dot.super {
  background: #f56c6c;
}

.role-dot.normal {
  background: #409eff;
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

.admin-form-dialog :deep(.el-dialog__header) {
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
  color: #f56c6c;
}

.dialog-icon.edit {
  color: #667eea;
}

.dialog-icon.add {
  color: #67c23a;
}

.admin-form-dialog :deep(.el-dialog__body) {
  padding: 0;
}

.form-content {
  padding: 24px;
  max-height: 60vh;
  overflow-y: auto;
}

.admin-form {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.form-section {
  background: #fafafa;
  border-radius: 12px;
  padding: 16px;
  border: 1px solid #ebeef5;
}

.form-section .section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 0 0 16px 0;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.form-section .section-title .el-icon {
  color: #f56c6c;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
}

.form-grid :deep(.el-form-item) {
  margin-bottom: 0;
}

.form-grid :deep(.el-form-item:last-child:nth-child(odd)) {
  grid-column: span 2;
}

.status-radio-group {
  display: flex;
  gap: 24px;
}

.status-radio-group :deep(.el-radio) {
  height: auto;
}

.radio-content {
  display: flex;
  align-items: center;
  gap: 6px;
}

.radio-icon {
  font-size: 16px;
}

.radio-icon.success {
  color: #67c23a;
}

.radio-icon.danger {
  color: #f56c6c;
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

  .header-stats {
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

  .form-grid {
    grid-template-columns: 1fr;
  }

  .form-grid :deep(.el-form-item:last-child:nth-child(odd)) {
    grid-column: span 1;
  }
}
</style>
