<template>
  <div class="profile-container">
    <div class="profile-background">
      <div class="bg-shape bg-shape-1"></div>
      <div class="bg-shape bg-shape-2"></div>
      <div class="bg-shape bg-shape-3"></div>
    </div>

    <div class="profile-content">
      <div class="profile-sidebar">
        <div class="user-card">
          <div class="user-card-bg"></div>
          <div class="user-avatar-wrapper">
            <div class="avatar-ring"></div>
            <el-avatar :size="100" :src="getAvatarUrl(userStore.user?.avatar)" class="user-avatar">
              <el-icon :size="40">
                <User />
              </el-icon>
            </el-avatar>
            <div class="avatar-status online"></div>
          </div>
          <div class="user-info">
            <h3 class="username">{{ userStore.user?.username }}</h3>
            <p class="nickname">
              <el-icon>
                <UserFilled />
              </el-icon>
              {{ userForm.nickname || '未设置昵称' }}
            </p>
          </div>
          <div class="user-stats">
            <div class="stat-item">
              <div class="stat-icon">
                <el-icon>
                  <Tickets />
                </el-icon>
              </div>
              <div class="stat-content">
                <span class="stat-value">{{ orderCount }}</span>
                <span class="stat-label">订单数</span>
              </div>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <div class="stat-icon">
                <el-icon>
                  <VideoCamera />
                </el-icon>
              </div>
              <div class="stat-content">
                <span class="stat-value">{{ watchedCount }}</span>
                <span class="stat-label">已观影</span>
              </div>
            </div>
          </div>
          <el-button type="primary" class="upload-btn" @click="handleUploadAvatar">
            <el-icon>
              <Camera />
            </el-icon>
            更换头像
          </el-button>
        </div>

        <div class="menu-card">
          <div class="menu-header">
            <el-icon>
              <Setting />
            </el-icon>
            <span>账户中心</span>
          </div>
          <el-menu :default-active="activeMenu" @select="handleMenuSelect" class="profile-menu">
            <el-menu-item index="profile" class="menu-item">
              <div class="menu-item-content">
                <div class="menu-icon">
                  <el-icon>
                    <User />
                  </el-icon>
                </div>
                <span class="menu-text">个人信息</span>
              </div>
              <el-icon class="menu-arrow">
                <ArrowRight />
              </el-icon>
            </el-menu-item>
            <el-menu-item index="orders" class="menu-item">
              <div class="menu-item-content">
                <div class="menu-icon">
                  <el-icon>
                    <Tickets />
                  </el-icon>
                </div>
                <span class="menu-text">我的订单</span>
              </div>
              <el-icon class="menu-arrow">
                <ArrowRight />
              </el-icon>
            </el-menu-item>
            <el-menu-item index="password" class="menu-item">
              <div class="menu-item-content">
                <div class="menu-icon">
                  <el-icon>
                    <Lock />
                  </el-icon>
                </div>
                <span class="menu-text">修改密码</span>
              </div>
              <el-icon class="menu-arrow">
                <ArrowRight />
              </el-icon>
            </el-menu-item>
            <el-menu-item index="addresses" class="menu-item">
              <div class="menu-item-content">
                <div class="menu-icon">
                  <el-icon>
                    <Location />
                  </el-icon>
                </div>
                <span class="menu-text">收货地址</span>
              </div>
              <el-icon class="menu-arrow">
                <ArrowRight />
              </el-icon>
            </el-menu-item>
          </el-menu>
        </div>
      </div>

      <div class="profile-main">
        <transition name="fade-slide" mode="out-in">
          <el-card class="content-card" v-if="activeMenu === 'profile'" key="profile">
            <template #header>
              <div class="card-header">
                <div class="header-title">
                  <div class="title-icon">
                    <el-icon>
                      <User />
                    </el-icon>
                  </div>
                  <h3>个人信息</h3>
                </div>
                <el-button type="primary" @click="handleEdit" v-if="!editing" class="edit-btn">
                  <el-icon>
                    <Edit />
                  </el-icon>
                  编辑资料
                </el-button>
              </div>
            </template>

            <el-form :model="userForm" :rules="userRules" ref="userFormRef" label-width="100px" class="user-form"
              :class="{ 'is-editing': editing }">
              <div class="form-section">
                <div class="section-title">基本信息</div>
                <el-row :gutter="24">
                  <el-col :span="12">
                    <el-form-item label="用户名">
                      <el-input :value="userStore.user?.username" disabled class="disabled-input">
                        <template #prefix>
                          <el-icon>
                            <User />
                          </el-icon>
                        </template>
                      </el-input>
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="昵称" prop="nickname">
                      <el-input v-model="userForm.nickname" :disabled="!editing" placeholder="请输入昵称" maxlength="20"
                        show-word-limit>
                        <template #prefix>
                          <el-icon>
                            <UserFilled />
                          </el-icon>
                        </template>
                      </el-input>
                    </el-form-item>
                  </el-col>
                </el-row>
                <el-row :gutter="24">
                  <el-col :span="12">
                    <el-form-item label="手机号" prop="phone">
                      <el-input v-model="userForm.phone" :disabled="!editing" placeholder="请输入手机号" maxlength="11">
                        <template #prefix>
                          <el-icon>
                            <Phone />
                          </el-icon>
                        </template>
                      </el-input>
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="邮箱" prop="email">
                      <el-input v-model="userForm.email" :disabled="!editing" placeholder="请输入邮箱">
                        <template #prefix>
                          <el-icon>
                            <Message />
                          </el-icon>
                        </template>
                      </el-input>
                    </el-form-item>
                  </el-col>
                </el-row>
              </div>

              <div class=" form-section">
                <div class="section-title">个人资料</div>
                <el-row :gutter="24">
                  <el-col :span="12">
                    <el-form-item label="性别" prop="gender">
                      <el-radio-group v-model="userForm.gender" :disabled="!editing" class="gender-radio">
                        <el-radio :value="0" border>保密</el-radio>
                        <el-radio :value="1" border>男</el-radio>
                        <el-radio :value="2" border>女</el-radio>
                      </el-radio-group>
                    </el-form-item>
                  </el-col>
                  <el-col :span="12">
                    <el-form-item label="生日" prop="birthDate">
                      <el-date-picker v-model="userForm.birthDate" :disabled="!editing" type="date" placeholder="请选择生日"
                        format="YYYY-MM-DD" value-format="YYYY-MM-DD" :disabled-date="disabledDate"
                        class="full-width" />
                    </el-form-item>
                  </el-col>
                </el-row>
              </div>

              <div class="form-section">
                <div class="section-title">账户信息</div>
                <el-row :gutter="24">
                  <el-col :span="12">
                    <el-form-item label="注册时间">
                      <el-input :value="formatDate(userStore.user?.createdTime)" disabled class="disabled-input">
                        <template #prefix>
                          <el-icon>
                            <Calendar />
                          </el-icon>
                        </template>
                      </el-input>
                    </el-form-item>
                  </el-col>
                </el-row>
              </div>

              <transition name="fade">
                <div v-if="editing" class="form-actions">
                  <el-button @click="handleCancel" class="cancel-btn">
                    <el-icon>
                      <Close />
                    </el-icon>
                    取消
                  </el-button>
                  <el-button type="primary" @click="handleSave" :loading="saving" class="save-btn">
                    <el-icon>
                      <Check />
                    </el-icon>
                    保存修改
                  </el-button>
                </div>
              </transition>
            </el-form>
          </el-card>

          <el-card class="content-card" v-else-if="activeMenu === 'orders'" key="orders">
            <template #header>
              <div class="card-header">
                <div class="header-title">
                  <div class="title-icon orders-icon">
                    <el-icon>
                      <Tickets />
                    </el-icon>
                  </div>
                  <h3>我的订单</h3>
                </div>
              </div>
            </template>

            <div class="order-summary">
              <div class="summary-card" @click="router.push('/orders')">
                <div class="summary-icon">
                  <el-icon>
                    <List />
                  </el-icon>
                </div>
                <div class="summary-content">
                  <span class="summary-label">查看全部订单</span>
                  <span class="summary-value">{{ orderCount }} 笔订单</span>
                </div>
                <el-icon class="summary-arrow">
                  <ArrowRight />
                </el-icon>
              </div>
            </div>

            <div class="recent-orders">
              <div class="orders-header">
                <span class="orders-title">最近订单</span>
              </div>
              <el-empty v-if="recentOrders.length === 0" description="暂无订单" :image-size="120">
                <template #image>
                  <div class="empty-icon">
                    <el-icon>
                      <Tickets />
                    </el-icon>
                  </div>
                </template>
              </el-empty>
              <transition-group name="list" tag="div" class="orders-list">
                <div v-for="order in recentOrders" :key="order.id" class="order-item"
                  @click="router.push(`/orders/${order.id}`)">
                  <div class="order-status-badge" :class="'status-' + order.status">
                    {{ getStatusText(order.status) }}
                  </div>
                  <div class="order-content">
                    <div class="order-header">
                      <h4 class="film-title">{{ order.filmTitle }}</h4>
                    </div>
                    <div class="order-details">
                      <div class="detail-item">
                        <el-icon>
                          <VideoCamera />
                        </el-icon>
                        <span>{{ order.cinemaName }} - {{ order.hallName }}</span>
                      </div>
                      <div class="detail-item">
                        <el-icon>
                          <Calendar />
                        </el-icon>
                        <span>{{ formatDateTime(order.startTime) }}</span>
                      </div>
                      <div class="detail-item">
                        <el-icon>
                          <Location />
                        </el-icon>
                        <span>{{ order.seats }}</span>
                      </div>
                    </div>
                  </div>
                  <div class="order-footer">
                    <div class="order-price">
                      <span class="price-symbol">¥</span>
                      <span class="price-value">{{ order.paymentAmount.toFixed(2) }}</span>
                    </div>
                    <span class="order-time">{{ formatTimeAgo(order.createdTime) }}</span>
                  </div>
                </div>
              </transition-group>
            </div>
          </el-card>

          <el-card class="content-card" v-else-if="activeMenu === 'password'" key="password">
            <template #header>
              <div class="card-header">
                <div class="header-title">
                  <div class="title-icon password-icon">
                    <el-icon>
                      <Lock />
                    </el-icon>
                  </div>
                  <h3>修改密码</h3>
                </div>
              </div>
            </template>

            <div class="password-tips">
              <el-icon>
                <InfoFilled />
              </el-icon>
              <span>为了您的账户安全，请定期修改密码</span>
            </div>

            <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="100px"
              class="password-form">
              <el-form-item label="旧密码" prop="oldPassword">
                <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入旧密码" show-password
                  clearable>
                  <template #prefix>
                    <el-icon>
                      <Lock />
                    </el-icon>
                  </template>
                </el-input>
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码（6-20位）" show-password
                  clearable maxlength="20">
                  <template #prefix>
                    <el-icon>
                      <Key />
                    </el-icon>
                  </template>
                </el-input>
              </el-form-item>
              <el-form-item label="确认密码" prop="confirmPassword">
                <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password
                  clearable maxlength="20">
                  <template #prefix>
                    <el-icon>
                      <Key />
                    </el-icon>
                  </template>
                </el-input>
              </el-form-item>
              <el-form-item>
                <el-button type="primary" @click="handleChangePassword" :loading="changingPassword"
                  class="change-password-btn">
                  <el-icon>
                    <Check />
                  </el-icon>
                  确认修改
                </el-button>
              </el-form-item>
            </el-form>
          </el-card>

          <el-card class="content-card" v-else-if="activeMenu === 'addresses'" key="addresses">
            <template #header>
              <div class="card-header">
                <div class="header-title">
                  <div class="title-icon address-icon">
                    <el-icon>
                      <Location />
                    </el-icon>
                  </div>
                  <h3>收货地址</h3>
                </div>
                <el-button type="primary" @click="handleAddAddress" class="add-address-btn">
                  <el-icon>
                    <Plus />
                  </el-icon>
                  添加地址
                </el-button>
              </div>
            </template>

            <div class="address-list">
              <el-empty description="暂无收货地址" v-if="addresses.length === 0" :image-size="120">
                <template #image>
                  <div class="empty-icon">
                    <el-icon>
                      <Location />
                    </el-icon>
                  </div>
                </template>
              </el-empty>
              <transition-group name="list" tag="div" class="addresses-grid">
                <div v-for="address in addresses" :key="address.id" class="address-item"
                  :class="{ 'is-default': address.isDefault }">
                  <div class="address-badge" v-if="address.isDefault">
                    <el-icon>
                      <Star />
                    </el-icon>
                    默认
                  </div>
                  <div class="address-content">
                    <div class="address-header">
                      <span class="contact-name">{{ address.contactName }}</span>
                      <span class="contact-phone">{{ address.contactPhone }}</span>
                    </div>
                    <p class="address-detail">
                      <el-icon>
                        <Location />
                      </el-icon>
                      {{ address.province }} {{ address.city }} {{ address.district }}
                      {{ address.detail }}
                    </p>
                  </div>
                  <div class="address-actions">
                    <el-button type="primary" size="small" @click.stop="handleEditAddress(address)" link>
                      <el-icon>
                        <Edit />
                      </el-icon>
                      编辑
                    </el-button>
                    <el-button type="danger" size="small" @click.stop="handleDeleteAddress(address.id)" link>
                      <el-icon>
                        <Delete />
                      </el-icon>
                      删除
                    </el-button>
                  </div>
                </div>
              </transition-group>
            </div>
          </el-card>
        </transition>
      </div>
    </div>

    <el-dialog v-model="addressDialogVisible" :title="addressDialogTitle" width="500px" class="address-dialog"
      :close-on-click-modal="false">
      <el-form :model="addressForm" :rules="addressRules" ref="addressFormRef" label-width="100px" class="address-form">
        <el-form-item label="联系人" prop="contactName">
          <el-input v-model="addressForm.contactName" placeholder="请输入联系人姓名">
            <template #prefix>
              <el-icon>
                <User />
              </el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="addressForm.contactPhone" placeholder="请输入联系电话" maxlength="11">
            <template #prefix>
              <el-icon>
                <Phone />
              </el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="所在地区" prop="province">
          <el-cascader v-model="addressForm.region" :options="regionOptions" placeholder="请选择省市区" clearable
            class=" full-width" />
        </el-form-item>
        <el-form-item label="详细地址" prop="detail">
          <el-input v-model="addressForm.detail" type="textarea" :rows="3" placeholder="请输入详细地址" />
        </el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="addressForm.isDefault" active-color="#409eff" />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="addressDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSaveAddress" :loading="savingAddress">
            保存
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  User,
  UserFilled,
  Lock,
  Location,
  Tickets,
  VideoCamera,
  Calendar,
  Camera,
  Setting,
  ArrowRight,
  Edit,
  Phone,
  Message,
  Close,
  Check,
  List,
  InfoFilled,
  Key,
  Plus,
  Delete,
  Star
} from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { userApi } from '@/api/user'
import { orderApi } from '@/api/order'
import type { Order } from '@/api/order'

const router = useRouter()
const userStore = useUserStore()

const activeMenu = ref('profile')
const editing = ref(false)
const saving = ref(false)
const changingPassword = ref(false)
const userFormRef = ref()
const passwordFormRef = ref()
const addressFormRef = ref()

const userForm = ref({
  nickname: '',
  phone: '',
  email: '',
  gender: 0,
  birthDate: ''
})

const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const addressDialogVisible = ref(false)
const addressDialogTitle = ref('添加地址')
const savingAddress = ref(false)

const addressForm = ref({
  id: 0,
  contactName: '',
  contactPhone: '',
  region: [] as string[],
  province: '',
  city: '',
  district: '',
  detail: '',
  isDefault: false
})

const addresses = ref<any[]>([])
const recentOrders = ref<Order[]>([])
const orderCount = ref(0)
const watchedCount = ref(0)

const userRules = {
  nickname: [{ max: 20, message: '昵称不能超过20个字符', trigger: 'blur' }],
  phone: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }],
  email: [{ type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }]
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度应为6-20位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入新密码', trigger: 'blur' },
    {
      validator: (rule: any, value: any, callback: any) => {
        if (value !== passwordForm.value.newPassword) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

const addressRules = {
  contactName: [{ required: true, message: '请输入联系人姓名', trigger: 'blur' }],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ],
  detail: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

const regionOptions = [
  {
    value: '北京市',
    label: '北京市',
    children: [
      {
        value: '东城区',
        label: '东城区'
      },
      {
        value: '西城区',
        label: '西城区'
      },
      {
        value: '朝阳区',
        label: '朝阳区'
      },
      {
        value: '海淀区',
        label: '海淀区'
      }
    ]
  },
  {
    value: '上海市',
    label: '上海市',
    children: [
      {
        value: '黄浦区',
        label: '黄浦区'
      },
      {
        value: '徐汇区',
        label: '徐汇区'
      },
      {
        value: '长宁区',
        label: '长宁区'
      },
      {
        value: '浦东新区',
        label: '浦东新区'
      }
    ]
  }
]

const fetchUserInfo = async () => {
  try {
    const userInfo = await userApi.getMe()
    userStore.setUser(userInfo)
    userForm.value = {
      nickname: userInfo.nickname || '',
      phone: userInfo.phone || '',
      email: userInfo.email || '',
      gender: userInfo.gender || 0,
      birthDate: userInfo.birthDate || ''
    }
  } catch (error) {
    console.error('获取用户信息失败:', error)
  }
}

const fetchRecentOrders = async () => {
  try {
    const res = await orderApi.getList({ page: 1, size: 5 })
    recentOrders.value = res.list || []
    orderCount.value = res.total || 0
    watchedCount.value = res.list?.filter((o: Order) => o.status === 1).length || 0
  } catch (error) {
    console.error('获取订单列表失败:', error)
  }
}

const handleMenuSelect = (index: string) => {
  activeMenu.value = index
}

const handleEdit = () => {
  editing.value = true
}

const handleCancel = () => {
  editing.value = false
  fetchUserInfo()
}

const handleSave = async () => {
  try {
    await userFormRef.value.validate()
    saving.value = true

    await userApi.updateMe({
      nickname: userForm.value.nickname,
      phone: userForm.value.phone,
      email: userForm.value.email,
      gender: userForm.value.gender,
      birthDate: userForm.value.birthDate
    })

    ElMessage.success('个人信息更新成功')
    editing.value = false
    fetchUserInfo()
  } catch (error) {
    console.error('更新个人信息失败:', error)
    ElMessage.error('更新个人信息失败')
  } finally {
    saving.value = false
  }
}

const handleUploadAvatar = () => {
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = 'image/jpeg,image/jpg,image/png,image/gif,image/webp'
  input.onchange = async (e: Event) => {
    const target = e.target as HTMLInputElement
    const file = target.files?.[0]
    if (!file) return

    if (file.size > 5 * 1024 * 1024) {
      ElMessage.error('图片大小不能超过5MB')
      return
    }

    const allowedTypes = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif', 'image/webp']
    if (!allowedTypes.includes(file.type)) {
      ElMessage.error('只支持jpg、png、gif、webp格式的图片')
      return
    }

    try {
      ElMessage.info('正在上传头像...')
      const result = await userApi.uploadAvatar(file)

      userStore.updateAvatar(result.url)
      ElMessage.success('头像上传成功')
    } catch (error) {
      console.error('上传头像失败:', error)
      ElMessage.error('上传头像失败')
    }
  }
  input.click()
}

const handleChangePassword = async () => {
  try {
    await passwordFormRef.value.validate()
    changingPassword.value = true

    await userApi.changePassword({
      oldPassword: passwordForm.value.oldPassword,
      newPassword: passwordForm.value.newPassword
    })

    ElMessage.success('密码修改成功，请重新登录')
    passwordFormRef.value.resetFields()
    userStore.logout()
    router.push('/login')
  } catch (error) {
    console.error('修改密码失败:', error)
    ElMessage.error('修改密码失败')
  } finally {
    changingPassword.value = false
  }
}

const handleAddAddress = () => {
  addressDialogTitle.value = '添加地址'
  addressForm.value = {
    id: 0,
    contactName: '',
    contactPhone: '',
    region: [],
    province: '',
    city: '',
    district: '',
    detail: '',
    isDefault: false
  }
  addressDialogVisible.value = true
}

const handleEditAddress = (address: any) => {
  addressDialogTitle.value = '编辑地址'
  addressForm.value = {
    ...address,
    region: [address.province, address.city, address.district]
  }
  addressDialogVisible.value = true
}

const handleSaveAddress = async () => {
  try {
    await addressFormRef.value.validate()
    savingAddress.value = true

    const [province, city, district] = addressForm.value.region

    if (addressForm.value.id === 0) {
      addresses.value.push({
        id: Date.now(),
        ...addressForm.value,
        province,
        city,
        district
      })
      ElMessage.success('地址添加成功')
    } else {
      const index = addresses.value.findIndex(a => a.id === addressForm.value.id)
      if (index !== -1) {
        addresses.value[index] = {
          ...addressForm.value,
          province,
          city,
          district
        }
        ElMessage.success('地址更新成功')
      }
    }

    addressDialogVisible.value = false
  } catch (error) {
    console.error('保存地址失败:', error)
    ElMessage.error('保存地址失败')
  } finally {
    savingAddress.value = false
  }
}

const handleDeleteAddress = (id: number) => {
  const index = addresses.value.findIndex(a => a.id === id)
  if (index !== -1) {
    addresses.value.splice(index, 1)
    ElMessage.success('地址删除成功')
  }
}

const disabledDate = (time: Date) => {
  return time.getTime() > Date.now()
}

const formatDate = (dateStr?: string) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

const formatDateTime = (dateStr?: string) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

const formatTimeAgo = (dateStr?: string) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  if (days > 0) return `${days}天前`
  const hours = Math.floor(diff / (1000 * 60 * 60))
  if (hours > 0) return `${hours}小时前`
  const minutes = Math.floor(diff / (1000 * 60))
  if (minutes > 0) return `${minutes}分钟前`
  return '刚刚'
}

const getStatusText = (status: number) => {
  const statusMap: Record<number, string> = {
    0: '待支付',
    1: '已支付',
    2: '已取票',
    3: '已退款',
    4: '已完成'
  }
  return statusMap[status] || '未知'
}

const getStatusType = (status: number) => {
  const typeMap: Record<number, any> = {
    0: 'warning',
    1: 'success',
    2: 'info',
    3: 'danger',
    4: 'success'
  }
  return typeMap[status] || 'info'
}

const getAvatarUrl = (avatar?: string) => {
  if (!avatar) return ''
  if (avatar.startsWith('http://') || avatar.startsWith('https://')) {
    return avatar
  }
  return avatar
}

onMounted(() => {
  fetchUserInfo()
  fetchRecentOrders()
})
</script>

<style scoped lang="scss">
@import '@/styles/variables.scss';

$gradient-primary: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
$gradient-secondary: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
$gradient-success: linear-gradient(135deg, #11998e 0%, #38ef7d 100%);
$gradient-warning: linear-gradient(135deg, #f2994a 0%, #f2c94c 100%);
$gradient-danger: linear-gradient(135deg, #eb3349 0%, #f45c43 100%);
$shadow-soft: 0 4px 20px rgba(0, 0, 0, 0.08);
$shadow-hover: 0 8px 30px rgba(0, 0, 0, 0.12);
$shadow-card: 0 2px 12px rgba(0, 0, 0, 0.06);
$radius-lg: 16px;
$radius-md: 12px;
$radius-sm: 8px;

.profile-container {
  min-height: 100vh;
  background: linear-gradient(180deg, #f8faff 0%, #f0f4ff 100%);
  position: relative;
  overflow: hidden;
}

.profile-background {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  z-index: 0;

  .bg-shape {
    position: absolute;
    border-radius: 50%;
    filter: blur(80px);
    opacity: 0.4;
  }

  .bg-shape-1 {
    width: 400px;
    height: 400px;
    background: rgba(102, 126, 234, 0.3);
    top: -100px;
    right: -100px;
    animation: float 20s ease-in-out infinite;
  }

  .bg-shape-2 {
    width: 300px;
    height: 300px;
    background: rgba(118, 75, 162, 0.2);
    bottom: -50px;
    left: -50px;
    animation: float 15s ease-in-out infinite reverse;
  }

  .bg-shape-3 {
    width: 200px;
    height: 200px;
    background: rgba(240, 147, 251, 0.2);
    top: 50%;
    left: 30%;
    animation: float 18s ease-in-out infinite;
  }
}

@keyframes float {

  0%,
  100% {
    transform: translate(0, 0) rotate(0deg);
  }

  33% {
    transform: translate(30px, -30px) rotate(120deg);
  }

  66% {
    transform: translate(-20px, 20px) rotate(240deg);
  }
}

.profile-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 32px 24px;
  display: flex;
  gap: 24px;
  position: relative;
  z-index: 1;
}

.profile-sidebar {
  width: 320px;
  flex-shrink: 0;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.user-card {
  background: #fff;
  border-radius: $radius-lg;
  padding: 32px 24px;
  text-align: center;
  box-shadow: $shadow-card;
  position: relative;
  overflow: hidden;

  .user-card-bg {
    position: absolute;
    top: 0;
    left: 0;
    right: 0;
    height: 100px;
    background: linear-gradient(135deg, #E8EEF7 0%, #D8CBE8 100%);
    opacity: 0.9;
  }

  .user-avatar-wrapper {
    position: relative;
    display: inline-block;
    margin-top: 20px;
    margin-bottom: 20px;

    .avatar-ring {
      position: absolute;
      top: -6px;
      left: -6px;
      right: -6px;
      bottom: -6px;
      border-radius: 50%;
      background: $gradient-primary;
      animation: pulse-ring 2s ease-out infinite;
    }

    .user-avatar {
      position: relative;
      border: 4px solid #fff;
      box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
      background: #fff;

      :deep(.el-icon) {
        color: $primary-color;
      }
    }

    .avatar-status {
      position: absolute;
      bottom: 4px;
      right: 4px;
      width: 20px;
      height: 20px;
      border-radius: 50%;
      border: 3px solid #fff;
      box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);

      &.online {
        background: $success-color;
      }
    }
  }

  .user-info {
    position: relative;

    .username {
      font-size: 22px;
      font-weight: 700;
      color: $text-primary;
      margin: 0 0 8px 0;
      letter-spacing: 0.5px;
    }

    .nickname {
      display: inline-flex;
      align-items: center;
      gap: 6px;
      font-size: 14px;
      color: $text-secondary;
      margin: 0;
      padding: 6px 12px;
      background: rgba(64, 158, 255, 0.08);
      border-radius: 20px;

      .el-icon {
        font-size: 14px;
        color: $primary-color;
      }
    }
  }

  .user-stats {
    display: flex;
    align-items: center;
    justify-content: center;
    margin-top: 24px;
    padding: 20px 0;
    border-top: 1px solid rgba(0, 0, 0, 0.06);

    .stat-item {
      display: flex;
      align-items: center;
      gap: 12px;

      .stat-icon {
        width: 44px;
        height: 44px;
        border-radius: $radius-sm;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 20px;

        &:first-child {
          background: rgba(102, 126, 234, 0.1);
          color: #667eea;
        }
      }

      .stat-content {
        display: flex;
        flex-direction: column;
        align-items: flex-start;

        .stat-value {
          font-size: 24px;
          font-weight: 700;
          color: $text-primary;
          line-height: 1.2;
        }

        .stat-label {
          font-size: 12px;
          color: $text-secondary;
        }
      }
    }

    .stat-divider {
      width: 1px;
      height: 40px;
      background: rgba(0, 0, 0, 0.08);
      margin: 0 24px;
    }
  }

  .upload-btn {
    margin-top: 20px;
    border-radius: 20px;
    padding: 10px 24px;
    font-size: 14px;
    font-weight: 500;
    background: $gradient-primary;
    border: none;
    box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
    transition: all 0.3s ease;

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 6px 16px rgba(102, 126, 234, 0.4);
    }

    .el-icon {
      margin-right: 6px;
    }
  }
}

@keyframes pulse-ring {
  0% {
    transform: scale(1);
    opacity: 0.8;
  }

  50% {
    transform: scale(1.05);
    opacity: 0.4;
  }

  100% {
    transform: scale(1);
    opacity: 0.8;
  }
}

.menu-card {
  background: #fff;
  border-radius: $radius-lg;
  box-shadow: $shadow-card;
  overflow: hidden;

  .menu-header {
    display: flex;
    align-items: center;
    gap: 10px;
    padding: 20px 24px;
    font-size: 15px;
    font-weight: 600;
    color: $text-primary;
    border-bottom: 1px solid rgba(0, 0, 0, 0.06);

    .el-icon {
      font-size: 18px;
      color: $primary-color;
    }
  }

  .profile-menu {
    border: none;
    padding: 8px;

    .menu-item {
      height: auto;
      line-height: normal;
      padding: 14px 16px !important;
      margin-bottom: 4px;
      border-radius: $radius-sm;
      display: flex;
      align-items: center;
      justify-content: space-between;
      transition: all 0.2s ease;

      &:last-child {
        margin-bottom: 0;
      }

      .menu-item-content {
        display: flex;
        align-items: center;
        gap: 14px;

        .menu-icon {
          width: 36px;
          height: 36px;
          border-radius: $radius-sm;
          display: flex;
          align-items: center;
          justify-content: center;
          font-size: 16px;
          background: rgba(64, 158, 255, 0.08);
          color: $primary-color;
          transition: all 0.2s ease;
        }

        .menu-text {
          font-size: 14px;
          font-weight: 500;
          color: $text-primary;
        }
      }

      .menu-arrow {
        font-size: 14px;
        color: $text-placeholder;
        opacity: 0;
        transform: translateX(-8px);
        transition: all 0.2s ease;
      }

      &:hover {
        background: rgba(64, 158, 255, 0.06);

        .menu-icon {
          background: $primary-color;
          color: #fff;
        }

        .menu-arrow {
          opacity: 1;
          transform: translateX(0);
        }
      }

      &.is-active {
        background: rgba(64, 158, 255, 0.1);

        .menu-icon {
          background: $gradient-primary;
          color: #fff;
        }

        .menu-text {
          color: $primary-color;
          font-weight: 600;
        }

        .menu-arrow {
          opacity: 1;
          transform: translateX(0);
          color: $primary-color;
        }
      }
    }
  }
}

.profile-main {
  flex: 1;
  min-width: 0;
}

.content-card {
  min-height: 600px;
  border-radius: $radius-lg;
  border: none;
  box-shadow: $shadow-card;
  overflow: hidden;

  :deep(.el-card__header) {
    padding: 24px 32px;
    border-bottom: 1px solid rgba(0, 0, 0, 0.06);
    background: #fff;
  }

  :deep(.el-card__body) {
    padding: 32px;
  }

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    .header-title {
      display: flex;
      align-items: center;
      gap: 14px;

      .title-icon {
        width: 44px;
        height: 44px;
        border-radius: $radius-sm;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 20px;
        background: rgba(102, 126, 234, 0.1);
        color: #667eea;

        &.orders-icon {
          background: rgba(17, 153, 142, 0.1);
          color: #11998e;
        }

        &.password-icon {
          background: rgba(235, 51, 73, 0.1);
          color: #eb3349;
        }

        &.address-icon {
          background: rgba(240, 147, 251, 0.1);
          color: #f093fb;
        }
      }

      h3 {
        margin: 0;
        font-size: 20px;
        font-weight: 600;
        color: $text-primary;
      }
    }

    .edit-btn,
    .add-address-btn {
      border-radius: 20px;
      padding: 10px 20px;
      font-size: 14px;
      font-weight: 500;
      border: none;
      box-shadow: 0 4px 12px rgba(102, 126, 234, 0.25);
      transition: all 0.3s ease;

      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 6px 16px rgba(102, 126, 234, 0.35);
      }

      .el-icon {
        margin-right: 6px;
      }
    }
  }
}

.user-form {
  &.is-editing {
    :deep(.el-input__wrapper) {
      background: #fff;
      box-shadow: 0 0 0 1px $primary-color inset;
    }
  }

  .form-section {
    margin-bottom: 32px;

    &:last-child {
      margin-bottom: 0;
    }

    .section-title {
      font-size: 15px;
      font-weight: 600;
      color: $text-primary;
      margin-bottom: 20px;
      padding-left: 12px;
      border-left: 3px solid $primary-color;
    }
  }

  :deep(.el-form-item) {
    margin-bottom: 24px;

    .el-form-item__label {
      font-weight: 500;
      color: $text-regular;
    }
  }

  :deep(.el-input__wrapper) {
    border-radius: $radius-sm;
    box-shadow: 0 0 0 1px rgba(0, 0, 0, 0.1) inset;
    transition: all 0.2s ease;

    &:hover {
      box-shadow: 0 0 0 1px rgba(0, 0, 0, 0.15) inset;
    }

    &.is-focus {
      box-shadow: 0 0 0 1px $primary-color inset;
    }
  }

  :deep(.disabled-input) {
    .el-input__wrapper {
      background: rgba(0, 0, 0, 0.02);
    }
  }

  .gender-radio {
    :deep(.el-radio) {
      margin-right: 16px;

      .el-radio__input.is-checked+.el-radio__label {
        color: $primary-color;
      }
    }
  }

  .full-width {
    width: 100%;
  }

  .form-actions {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
    padding-top: 24px;
    margin-top: 24px;
    border-top: 1px solid rgba(0, 0, 0, 0.06);

    .cancel-btn,
    .save-btn {
      border-radius: 20px;
      padding: 10px 24px;
      font-size: 14px;
      font-weight: 500;
      transition: all 0.3s ease;

      .el-icon {
        margin-right: 6px;
      }
    }

    .cancel-btn {
      border-color: rgba(0, 0, 0, 0.12);

      &:hover {
        border-color: $text-secondary;
        color: $text-primary;
      }
    }

    .save-btn {
      background: $gradient-primary;
      border: none;
      box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);

      &:hover {
        transform: translateY(-2px);
        box-shadow: 0 6px 16px rgba(102, 126, 234, 0.4);
      }
    }
  }
}

.password-tips {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 18px;
  background: rgba(230, 162, 60, 0.08);
  border-radius: $radius-sm;
  margin-bottom: 28px;
  font-size: 14px;
  color: #b88230;

  .el-icon {
    font-size: 18px;
  }
}

.password-form {
  max-width: 500px;

  :deep(.el-form-item) {
    margin-bottom: 24px;
  }

  .change-password-btn {
    border-radius: 20px;
    padding: 12px 32px;
    font-size: 14px;
    font-weight: 500;
    background: $gradient-danger;
    border: none;
    box-shadow: 0 4px 12px rgba(235, 51, 73, 0.3);
    transition: all 0.3s ease;

    &:hover {
      transform: translateY(-2px);
      box-shadow: 0 6px 16px rgba(235, 51, 73, 0.4);
    }

    .el-icon {
      margin-right: 6px;
    }
  }
}

.order-summary {
  margin-bottom: 28px;

  .summary-card {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 20px 24px;
    background: linear-gradient(135deg, rgba(102, 126, 234, 0.08) 0%, rgba(118, 75, 162, 0.08) 100%);
    border-radius: $radius-md;
    cursor: pointer;
    transition: all 0.3s ease;

    &:hover {
      background: linear-gradient(135deg, rgba(102, 126, 234, 0.12) 0%, rgba(118, 75, 162, 0.12) 100%);
      transform: translateY(-2px);
    }

    .summary-icon {
      width: 48px;
      height: 48px;
      border-radius: $radius-sm;
      background: $gradient-primary;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 22px;
      color: #fff;
    }

    .summary-content {
      flex: 1;
      display: flex;
      flex-direction: column;
      gap: 4px;

      .summary-label {
        font-size: 15px;
        font-weight: 600;
        color: $text-primary;
      }

      .summary-value {
        font-size: 13px;
        color: $text-secondary;
      }
    }

    .summary-arrow {
      font-size: 18px;
      color: $primary-color;
    }
  }
}

.recent-orders {
  .orders-header {
    margin-bottom: 20px;

    .orders-title {
      font-size: 15px;
      font-weight: 600;
      color: $text-primary;
    }
  }

  .empty-icon {
    width: 80px;
    height: 80px;
    border-radius: 50%;
    background: rgba(0, 0, 0, 0.04);
    display: flex;
    align-items: center;
    justify-content: center;
    margin: 0 auto 16px;

    .el-icon {
      font-size: 36px;
      color: $text-placeholder;
    }
  }

  .orders-list {
    display: flex;
    flex-direction: column;
    gap: 16px;
  }

  .order-item {
    position: relative;
    background: #fff;
    border: 1px solid rgba(0, 0, 0, 0.06);
    border-radius: $radius-md;
    padding: 20px;
    cursor: pointer;
    transition: all 0.3s ease;
    overflow: hidden;

    &:hover {
      border-color: rgba(102, 126, 234, 0.3);
      box-shadow: $shadow-hover;
      transform: translateY(-2px);
    }

    .order-status-badge {
      position: absolute;
      top: 16px;
      right: 16px;
      padding: 6px 14px;
      border-radius: 20px;
      font-size: 12px;
      font-weight: 600;

      &.status-0 {
        background: rgba(230, 162, 60, 0.12);
        color: #b88230;
      }

      &.status-1 {
        background: rgba(103, 194, 58, 0.12);
        color: #5daf34;
      }

      &.status-2 {
        background: rgba(144, 147, 153, 0.12);
        color: #909399;
      }

      &.status-3 {
        background: rgba(245, 108, 108, 0.12);
        color: #dd6161;
      }

      &.status-4 {
        background: rgba(103, 194, 58, 0.12);
        color: #5daf34;
      }
    }

    .order-content {
      .order-header {
        margin-bottom: 16px;
        padding-right: 80px;

        .film-title {
          margin: 0;
          font-size: 17px;
          font-weight: 600;
          color: $text-primary;
        }
      }

      .order-details {
        display: flex;
        flex-wrap: wrap;
        gap: 16px;

        .detail-item {
          display: flex;
          align-items: center;
          gap: 8px;
          font-size: 13px;
          color: $text-secondary;

          .el-icon {
            font-size: 15px;
            color: $primary-color;
          }
        }
      }
    }

    .order-footer {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-top: 16px;
      padding-top: 16px;
      border-top: 1px solid rgba(0, 0, 0, 0.06);

      .order-price {
        display: flex;
        align-items: baseline;

        .price-symbol {
          font-size: 14px;
          font-weight: 600;
          color: #f56c6c;
        }

        .price-value {
          font-size: 24px;
          font-weight: 700;
          color: #f56c6c;
        }
      }

      .order-time {
        font-size: 12px;
        color: $text-placeholder;
      }
    }
  }
}

.address-list {
  .addresses-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
    gap: 16px;
  }

  .address-item {
    position: relative;
    background: #fff;
    border: 1px solid rgba(0, 0, 0, 0.06);
    border-radius: $radius-md;
    padding: 20px;
    transition: all 0.3s ease;

    &:hover {
      border-color: rgba(102, 126, 234, 0.3);
      box-shadow: $shadow-soft;
    }

    &.is-default {
      border-color: rgba(103, 194, 58, 0.4);
      background: linear-gradient(135deg, rgba(103, 194, 58, 0.02) 0%, rgba(103, 194, 58, 0.05) 100%);
    }

    .address-badge {
      position: absolute;
      top: 12px;
      right: 12px;
      display: flex;
      align-items: center;
      gap: 4px;
      padding: 4px 10px;
      background: $gradient-success;
      border-radius: 12px;
      font-size: 11px;
      font-weight: 600;
      color: #fff;

      .el-icon {
        font-size: 12px;
      }
    }

    .address-content {
      .address-header {
        display: flex;
        align-items: center;
        gap: 12px;
        margin-bottom: 12px;

        .contact-name {
          font-size: 16px;
          font-weight: 600;
          color: $text-primary;
        }

        .contact-phone {
          font-size: 14px;
          color: $text-secondary;
        }
      }

      .address-detail {
        display: flex;
        align-items: flex-start;
        gap: 8px;
        font-size: 14px;
        color: $text-regular;
        line-height: 1.6;
        margin: 0;

        .el-icon {
          margin-top: 3px;
          font-size: 15px;
          color: $primary-color;
          flex-shrink: 0;
        }
      }
    }

    .address-actions {
      display: flex;
      gap: 16px;
      margin-top: 16px;
      padding-top: 16px;
      border-top: 1px solid rgba(0, 0, 0, 0.06);

      .el-button {
        padding: 0;
        font-size: 13px;

        .el-icon {
          margin-right: 4px;
        }
      }
    }
  }
}

.address-dialog {
  :deep(.el-dialog) {
    border-radius: $radius-lg;
    overflow: hidden;
  }

  :deep(.el-dialog__header) {
    padding: 20px 24px;
    border-bottom: 1px solid rgba(0, 0, 0, 0.06);
    margin: 0;
  }

  :deep(.el-dialog__body) {
    padding: 24px;
  }

  :deep(.el-dialog__footer) {
    padding: 16px 24px;
    border-top: 1px solid rgba(0, 0, 0, 0.06);
  }

  .address-form {
    .full-width {
      width: 100%;
    }
  }

  .dialog-footer {
    display: flex;
    justify-content: flex-end;
    gap: 12px;
  }
}

.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all 0.3s ease;
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateX(20px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateX(-20px);
}

.fade-enter-active,
.fade-leave-active {
  transition: all 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

.list-enter-active,
.list-leave-active {
  transition: all 0.3s ease;
}

.list-enter-from,
.list-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}

@media (max-width: 1400px) {
  .profile-content {
    flex-direction: column;
  }

  .profile-sidebar {
    width: 100%;
    flex-direction: row;
    gap: 20px;

    .user-card {
      flex: 1;
      margin-bottom: 0;
    }

    .menu-card {
      flex: 1;
    }
  }
}

@media (max-width: 992px) {
  .profile-content {
    padding: 24px 16px;
  }

  .profile-sidebar {
    flex-direction: column;

    .user-card,
    .menu-card {
      flex: none;
      width: 100%;
    }
  }
}

@media (max-width: 768px) {
  .profile-container {
    .profile-background {
      .bg-shape {
        opacity: 0.2;
      }
    }
  }

  .profile-content {
    padding: 16px 12px;
    gap: 16px;
  }

  .user-card {
    padding: 24px 16px;

    .user-stats {
      flex-direction: column;
      gap: 16px;

      .stat-divider {
        width: 60%;
        height: 1px;
        margin: 0;
      }
    }
  }

  .content-card {
    min-height: auto;

    :deep(.el-card__header) {
      padding: 16px 20px;
    }

    :deep(.el-card__body) {
      padding: 20px;
    }

    .card-header {
      flex-direction: column;
      align-items: flex-start;
      gap: 12px;

      .edit-btn,
      .add-address-btn {
        width: 100%;
        justify-content: center;
      }
    }
  }

  .user-form {
    .form-section {
      .el-col {
        margin-bottom: 0;
      }
    }
  }

  .order-summary {
    .summary-card {
      padding: 16px;
    }
  }

  .recent-orders {
    .order-item {
      padding: 16px;

      .order-status-badge {
        position: static;
        display: inline-block;
        margin-bottom: 12px;
      }

      .order-content {
        .order-header {
          padding-right: 0;
        }

        .order-details {
          flex-direction: column;
          gap: 10px;
        }
      }

      .order-footer {
        flex-direction: column;
        align-items: flex-start;
        gap: 8px;
      }
    }
  }

  .address-list {
    .addresses-grid {
      grid-template-columns: 1fr;
    }

    .address-item {
      .address-badge {
        position: static;
        display: inline-flex;
        margin-bottom: 12px;
      }
    }
  }
}

@media (max-width: 480px) {
  .user-card {
    .user-avatar-wrapper {
      .user-avatar {
        --el-avatar-size: 80px;
      }
    }

    .user-info {
      .username {
        font-size: 20px;
      }
    }

    .user-stats {
      .stat-item {
        .stat-icon {
          width: 36px;
          height: 36px;
        }

        .stat-content {
          .stat-value {
            font-size: 20px;
          }
        }
      }
    }
  }

  .menu-card {
    .profile-menu {
      .menu-item {
        .menu-item-content {
          .menu-icon {
            width: 32px;
            height: 32px;
          }
        }
      }
    }
  }

  .content-card {
    .card-header {
      .header-title {
        .title-icon {
          width: 36px;
          height: 36px;
          font-size: 18px;
        }

        h3 {
          font-size: 18px;
        }
      }
    }
  }
}
</style>
