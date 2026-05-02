<template>
  <div class="refund-apply" v-loading="pageLoading">
    <div class="page-header">
      <div class="header-container">
        <el-icon class="header-icon" @click="handleCancel">
          <Back />
        </el-icon>
        <div class="header-content">
          <h2 class="page-title">申请退票</h2>
          <p class="page-desc">请确认订单信息并填写退票原因</p>
        </div>
      </div>
    </div>

    <div class="refund-content" v-if="order">
      <div class="main-layout">
        <div class="left-section">
          <el-card class="order-summary-card">
            <template #header>
              <div class="card-header">
                <el-icon>
                  <Tickets />
                </el-icon>
                <span>订单信息</span>
              </div>
            </template>
            <div class="order-summary">
              <div class="film-info">
                <img
                  :src="order.posterUrl || '/placeholder.jpg'"
                  :alt="order.filmTitle"
                  class="film-poster"
                />
                <div class="film-details">
                  <h3 class="film-title">{{ order.filmTitle }}</h3>
                  <div class="film-meta">
                    <el-tag type="info" size="small" v-if="order.filmType">{{
                      order.filmType
                    }}</el-tag>
                    <el-tag size="small" v-if="order.filmDuration"
                      >{{ order.filmDuration }}分钟</el-tag
                    >
                  </div>
                </div>
              </div>
              <el-divider />
              <div class="order-details">
                <div class="detail-row">
                  <span class="label">订单号</span>
                  <span class="value">{{ order.orderNo }}</span>
                </div>
                <div class="detail-row">
                  <span class="label">影院</span>
                  <span class="value">{{ order.cinemaName }}</span>
                </div>
                <div class="detail-row">
                  <span class="label">影厅</span>
                  <span class="value">{{ order.hallName }}</span>
                </div>
                <div class="detail-row">
                  <span class="label">场次</span>
                  <span class="value highlight">{{ formatDateTime(order.startTime) }}</span>
                </div>
                <div class="detail-row">
                  <span class="label">座位</span>
                  <span class="value">{{ order.seats }}</span>
                </div>
                <div class="detail-row">
                  <span class="label">数量</span>
                  <span class="value">{{ order.seatCount }}张</span>
                </div>
              </div>
            </div>
          </el-card>

          <el-card class="refund-rules-card">
            <template #header>
              <div class="card-header">
                <el-icon>
                  <Warning />
                </el-icon>
                <span>退票规则</span>
              </div>
            </template>
            <div class="rules-content">
              <div class="rule-item" :class="{ warning: isCloseToScreening }">
                <el-icon>
                  <Clock />
                </el-icon>
                <div class="rule-text">
                  <span class="rule-title">开场时间限制</span>
                  <span class="rule-desc">
                    {{
                      isCloseToScreening
                        ? '距离开场时间较近，请尽快处理'
                        : '距离开场时间充足，可正常退票'
                    }}
                  </span>
                </div>
              </div>
              <div class="rule-item">
                <el-icon>
                  <Money />
                </el-icon>
                <div class="rule-text">
                  <span class="rule-title">退款金额</span>
                  <span class="rule-desc">退款金额将原路返回至您的支付账户</span>
                </div>
              </div>
              <div class="rule-item">
                <el-icon>
                  <Timer />
                </el-icon>
                <div class="rule-text">
                  <span class="rule-title">处理时间</span>
                  <span class="rule-desc">退票申请提交后，将在1-3个工作日内处理</span>
                </div>
              </div>
            </div>
          </el-card>
        </div>

        <div class="right-section">
          <el-card class="refund-form-card">
            <template #header>
              <div class="card-header">
                <el-icon>
                  <Edit />
                </el-icon>
                <span>退票申请</span>
              </div>
            </template>
            <el-form
              ref="refundFormRef"
              :model="refundForm"
              :rules="refundRules"
              label-position="top"
              class="refund-form"
            >
              <el-form-item label="退款金额" prop="refundAmount">
                <div class="refund-amount-display">
                  <span class="currency">¥</span>
                  <span class="amount">{{ refundForm.refundAmount.toFixed(2) }}</span>
                </div>
                <p class="amount-tip">实际退款金额以审核结果为准</p>
              </el-form-item>

              <el-form-item label="退票原因" prop="reason">
                <div class="reason-options">
                  <div
                    v-for="option in reasonOptions"
                    :key="option.value"
                    class="reason-option"
                    :class="{ active: selectedReason === option.value }"
                    @click="handleSelectReason(option.value)"
                  >
                    <el-icon v-if="selectedReason === option.value">
                      <Check />
                    </el-icon>
                    <span>{{ option.label }}</span>
                  </div>
                </div>
                <el-input
                  v-if="selectedReason === 'other'"
                  v-model="refundForm.reason"
                  type="textarea"
                  :rows="4"
                  placeholder="请详细描述您的退票原因（至少10个字）"
                  maxlength="200"
                  show-word-limit
                  class="custom-reason-input"
                />
              </el-form-item>

              <el-form-item label="联系方式" prop="contactPhone">
                <el-input
                  v-model="refundForm.contactPhone"
                  placeholder="请输入手机号码，方便我们与您联系"
                  maxlength="11"
                  size="large"
                >
                  <template #prefix>
                    <el-icon>
                      <Phone />
                    </el-icon>
                  </template>
                </el-input>
              </el-form-item>

              <el-form-item label="备注说明（选填）" prop="remark">
                <el-input
                  v-model="refundForm.remark"
                  type="textarea"
                  :rows="3"
                  placeholder="如有其他需要说明的情况，请在此填写"
                  maxlength="500"
                  show-word-limit
                />
              </el-form-item>
            </el-form>
          </el-card>

          <el-card class="refund-summary-card">
            <div class="summary-content">
              <div class="summary-row">
                <span class="label">订单金额</span>
                <span class="value">¥{{ order.paymentAmount.toFixed(2) }}</span>
              </div>
              <div class="summary-row">
                <span class="label">退款金额</span>
                <span class="value refund">¥{{ refundForm.refundAmount.toFixed(2) }}</span>
              </div>
              <div class="summary-row total">
                <span class="label">预计到账</span>
                <span class="value">¥{{ refundForm.refundAmount.toFixed(2) }}</span>
              </div>
            </div>
          </el-card>

          <div class="action-buttons">
            <el-button size="large" @click="handleCancel">取消</el-button>
            <el-button
              type="primary"
              size="large"
              @click="handleSubmit"
              :loading="submitting"
              :disabled="!canSubmit"
            >
              提交退票申请
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <el-empty v-else-if="!pageLoading" description="订单信息不存在" />

    <el-dialog
      v-model="confirmDialogVisible"
      title="确认退票"
      width="450px"
      :close-on-click-modal="false"
    >
      <div class="confirm-content">
        <el-icon class="confirm-icon">
          <WarningFilled />
        </el-icon>
        <p class="confirm-title">确认提交退票申请？</p>
        <div class="confirm-details">
          <p>订单号：{{ order?.orderNo }}</p>
          <p>
            退款金额：<span class="highlight">¥{{ refundForm.refundAmount.toFixed(2) }}</span>
          </p>
        </div>
        <p class="confirm-tip">提交后无法撤销，请确认信息无误</p>
      </div>
      <template #footer>
        <el-button @click="confirmDialogVisible = false">再想想</el-button>
        <el-button type="primary" @click="confirmSubmit" :loading="submitting">
          确认提交
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="successDialogVisible"
      title="提交成功"
      width="450px"
      :close-on-click-modal="false"
      :show-close="false"
    >
      <div class="success-content">
        <el-icon class="success-icon">
          <CircleCheckFilled />
        </el-icon>
        <p class="success-title">退票申请已提交</p>
        <p class="success-desc">我们将在1-3个工作日内处理您的申请</p>
        <p class="success-tip">退款金额将原路返回至您的支付账户</p>
      </div>
      <template #footer>
        <el-button type="primary" @click="handleSuccess">查看订单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  Back,
  Tickets,
  Warning,
  Clock,
  Money,
  Timer,
  Edit,
  Check,
  Phone,
  WarningFilled,
  CircleCheckFilled
} from '@element-plus/icons-vue'
import { orderApi } from '@/api/order'
import { refundApi } from '@/api/refund'
import type { Order } from '@/api/order'

const router = useRouter()
const route = useRoute()

const pageLoading = ref(false)
const submitting = ref(false)
const confirmDialogVisible = ref(false)
const successDialogVisible = ref(false)

const order = ref<Order | null>(null)
const refundFormRef = ref()

const selectedReason = ref('')
const refundForm = ref({
  refundAmount: 0,
  reason: '',
  contactPhone: '',
  remark: ''
})

const reasonOptions = [
  { value: 'schedule_conflict', label: '行程冲突' },
  { value: 'change_mind', label: '临时有事' },
  { value: 'wrong_movie', label: '选错影片' },
  { value: 'wrong_time', label: '选错场次' },
  { value: 'wrong_seat', label: '选错座位' },
  { value: 'other', label: '其他原因' }
]

const reasonMap: Record<string, string> = {
  schedule_conflict: '行程冲突',
  change_mind: '临时有事',
  wrong_movie: '选错影片',
  wrong_time: '选错场次',
  wrong_seat: '选错座位',
  other: ''
}

const refundRules = {
  reason: [
    { required: true, message: '请选择或输入退票原因', trigger: 'change' },
    {
      validator: (_rule: any, value: string, callback: any) => {
        if (selectedReason.value === 'other' && (!value || value.length < 10)) {
          callback(new Error('退票原因至少需要10个字'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  contactPhone: [
    { required: true, message: '请输入联系方式', trigger: 'blur' },
    {
      pattern: /^1[3-9]\d{9}$/,
      message: '请输入正确的手机号码',
      trigger: 'blur'
    }
  ]
}

const isCloseToScreening = computed(() => {
  if (!order.value?.startTime) return false
  const screeningTime = new Date(order.value.startTime).getTime()
  const now = Date.now()
  const hoursDiff = (screeningTime - now) / (1000 * 60 * 60)
  return hoursDiff > 0 && hoursDiff < 24
})

const canSubmit = computed(() => {
  if (!selectedReason.value) return false
  if (selectedReason.value === 'other' && refundForm.value.reason.length < 10) return false
  if (!refundForm.value.contactPhone || !/^1[3-9]\d{9}$/.test(refundForm.value.contactPhone))
    return false
  return true
})

const fetchOrderDetail = async () => {
  const orderId = Number(route.query.orderId)
  if (!orderId) {
    ElMessage.error('缺少订单信息')
    router.push('/orders')
    return
  }

  pageLoading.value = true
  try {
    const orderDetail = await orderApi.getDetail(orderId)
    if (orderDetail.status === 5) {
      ElMessage.warning('该订单已在退款中，请耐心等待处理')
      router.push('/orders')
      return
    }
    if (orderDetail.status === 3) {
      ElMessage.warning('该订单已退款')
      router.push('/orders')
      return
    }
    if (orderDetail.status !== 1) {
      ElMessage.warning('该订单状态不支持退票')
      router.push('/orders')
      return
    }
    if (orderDetail.refundable !== 1) {
      ElMessage.warning('该订单不支持退票')
      router.push('/orders')
      return
    }
    order.value = orderDetail
    refundForm.value.refundAmount = orderDetail.paymentAmount
  } catch (error) {
    console.error('获取订单详情失败:', error)
    ElMessage.error('获取订单信息失败')
    router.push('/orders')
  } finally {
    pageLoading.value = false
  }
}

const handleSelectReason = (value: string) => {
  selectedReason.value = value
  if (value !== 'other') {
    refundForm.value.reason = reasonMap[value]
  } else {
    refundForm.value.reason = ''
  }
}

const handleSubmit = async () => {
  try {
    await refundFormRef.value.validate()
    confirmDialogVisible.value = true
  } catch (error) {
    console.error('表单验证失败:', error)
  }
}

const confirmSubmit = async () => {
  if (!order.value) return

  submitting.value = true
  try {
    await refundApi.create({
      orderId: order.value.id,
      userId: order.value.userId,
      reason: refundForm.value.reason,
      refundAmount: refundForm.value.refundAmount
    })
    confirmDialogVisible.value = false
    successDialogVisible.value = true
  } catch (error) {
    console.error('提交退票申请失败', error)
    ElMessage.error('提交退票申请失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

const handleSuccess = () => {
  successDialogVisible.value = false
  router.push('/orders')
}

const handleCancel = () => {
  router.back()
}

const formatDateTime = (dateStr?: string) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  const weekDay = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'][date.getDay()]
  return `${year}-${month}-${day} ${weekDay} ${hours}:${minutes}`
}

onMounted(() => {
  fetchOrderDetail()
})
</script>

<style scoped lang="scss">
@import '@/styles/variables.scss';

.refund-apply {
  min-height: 100vh;
  background: $background-base;
  display: flex;
  flex-direction: column;

  .page-header {
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    padding: 24px 32px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);

    .header-container {
      max-width: 1400px;
      margin: 0 auto;
      display: flex;
      align-items: center;
      gap: 20px;
    }

    .header-icon {
      font-size: 36px;
      color: #fff;
      cursor: pointer;
      transition: all 0.3s;
      padding: 8px;
      border-radius: 50%;
      background: rgba(255, 255, 255, 0.2);

      &:hover {
        transform: translateX(-4px);
        background: rgba(255, 255, 255, 0.3);
      }
    }

    .header-content {
      flex: 1;

      .page-title {
        font-size: 28px;
        font-weight: bold;
        color: #fff;
        margin: 0 0 6px 0;
      }

      .page-desc {
        font-size: 15px;
        color: rgba(255, 255, 255, 0.85);
        margin: 0;
      }
    }
  }

  .refund-content {
    flex: 1;
    padding: 24px 32px;
    overflow-y: auto;

    .main-layout {
      max-width: 1400px;
      margin: 0 auto;
      display: grid;
      grid-template-columns: 1fr 1fr;
      gap: 24px;
      align-items: start;

      @media (max-width: 1400px) {
        grid-template-columns: 1fr;
      }
    }

    .left-section,
    .right-section {
      display: flex;
      flex-direction: column;
      gap: 24px;
    }

    .card-header {
      display: flex;
      align-items: center;
      gap: 10px;
      font-size: 17px;
      font-weight: bold;
      color: $text-primary;

      .el-icon {
        font-size: 20px;
        color: $primary-color;
      }
    }
  }

  .order-summary-card {
    .order-summary {
      .film-info {
        display: flex;
        gap: 20px;
        align-items: flex-start;

        .film-poster {
          width: 100px;
          height: 140px;
          object-fit: cover;
          border-radius: 12px;
          box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
        }

        .film-details {
          flex: 1;

          .film-title {
            font-size: 20px;
            font-weight: bold;
            color: $text-primary;
            margin: 0 0 12px 0;
          }

          .film-meta {
            display: flex;
            gap: 10px;
            flex-wrap: wrap;
          }
        }
      }

      .order-details {
        .detail-row {
          display: flex;
          justify-content: space-between;
          align-items: center;
          padding: 14px 0;
          border-bottom: 1px dashed $border-lighter;

          &:last-child {
            border-bottom: none;
          }

          .label {
            color: $text-secondary;
            font-size: 15px;
          }

          .value {
            color: $text-primary;
            font-size: 15px;
            font-weight: 500;

            &.highlight {
              color: $primary-color;
              font-weight: bold;
            }
          }
        }
      }
    }
  }

  .refund-rules-card {
    .rules-content {
      display: flex;
      flex-direction: column;
      gap: 16px;

      .rule-item {
        display: flex;
        align-items: flex-start;
        gap: 14px;
        padding: 18px;
        background: $background-base;
        border-radius: 12px;
        transition: all 0.3s;
        border: 1px solid transparent;

        &:hover {
          border-color: $primary-color;
          box-shadow: 0 2px 8px rgba(64, 158, 255, 0.1);
        }

        &.warning {
          background: #fef0f0;
          border-color: $danger-color;

          .el-icon {
            color: $danger-color;
          }

          .rule-title {
            color: $danger-color;
          }
        }

        .el-icon {
          font-size: 28px;
          color: $primary-color;
          flex-shrink: 0;
        }

        .rule-text {
          flex: 1;
          display: flex;
          flex-direction: column;
          gap: 6px;

          .rule-title {
            font-size: 15px;
            font-weight: bold;
            color: $text-primary;
          }

          .rule-desc {
            font-size: 14px;
            color: $text-secondary;
            line-height: 1.5;
          }
        }
      }
    }
  }

  .refund-form-card {
    .refund-form {
      .refund-amount-display {
        display: flex;
        align-items: baseline;
        padding: 24px;
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        border-radius: 12px;
        color: #fff;
        box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);

        .currency {
          font-size: 24px;
          margin-right: 6px;
        }

        .amount {
          font-size: 42px;
          font-weight: bold;
        }
      }

      .amount-tip {
        font-size: 13px;
        color: $text-secondary;
        margin: 10px 0 0 0;
      }

      .reason-options {
        display: grid;
        grid-template-columns: repeat(3, 1fr);
        gap: 14px;
        margin-bottom: 16px;

        .reason-option {
          display: flex;
          align-items: center;
          justify-content: center;
          gap: 8px;
          padding: 14px 18px;
          border: 2px solid $border-light;
          border-radius: 10px;
          cursor: pointer;
          transition: all 0.3s;
          font-size: 15px;
          color: $text-regular;
          background: #fff;

          &:hover {
            border-color: $primary-color;
            color: $primary-color;
            transform: translateY(-2px);
            box-shadow: 0 4px 8px rgba(64, 158, 255, 0.15);
          }

          &.active {
            border-color: $primary-color;
            background: rgba(64, 158, 255, 0.1);
            color: $primary-color;
            font-weight: 600;
            transform: translateY(-2px);
            box-shadow: 0 4px 8px rgba(64, 158, 255, 0.15);
          }

          .el-icon {
            font-size: 18px;
          }
        }
      }

      .custom-reason-input {
        margin-top: 14px;
      }
    }
  }

  .refund-summary-card {
    background: linear-gradient(to right, #fafafa, #f5f5f5);
    border: 2px solid $primary-color;

    .summary-content {
      .summary-row {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 14px 0;
        border-bottom: 1px solid $border-lighter;

        &:last-child {
          border-bottom: none;
        }

        .label {
          color: $text-secondary;
          font-size: 15px;
        }

        .value {
          font-size: 17px;
          font-weight: 500;
          color: $text-primary;

          &.refund {
            color: $success-color;
            font-weight: bold;
          }
        }

        &.total {
          padding-top: 18px;
          margin-top: 8px;
          border-top: 2px solid $border-lighter;

          .label {
            font-weight: bold;
            color: $text-primary;
            font-size: 16px;
          }

          .value {
            font-size: 28px;
            font-weight: bold;
            color: $danger-color;
          }
        }
      }
    }
  }

  .action-buttons {
    display: flex;
    justify-content: center;
    gap: 20px;
    padding: 24px 0;

    .el-button {
      min-width: 180px;
      height: 48px;
      font-size: 16px;
      border-radius: 10px;
      font-weight: 500;

      &.el-button--primary {
        background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
        border: none;
        box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);

        &:hover {
          transform: translateY(-2px);
          box-shadow: 0 6px 16px rgba(102, 126, 234, 0.5);
        }

        &:disabled {
          opacity: 0.6;
          transform: none;
        }
      }
    }
  }

  .confirm-content {
    text-align: center;
    padding: 24px 0;

    .confirm-icon {
      font-size: 56px;
      color: $warning-color;
      margin-bottom: 20px;
    }

    .confirm-title {
      font-size: 20px;
      font-weight: bold;
      color: $text-primary;
      margin: 0 0 20px 0;
    }

    .confirm-details {
      background: $background-base;
      padding: 20px;
      border-radius: 12px;
      margin-bottom: 20px;

      p {
        margin: 0;
        font-size: 15px;
        color: $text-secondary;
        line-height: 2.2;

        .highlight {
          color: $danger-color;
          font-weight: bold;
          font-size: 18px;
        }
      }
    }

    .confirm-tip {
      font-size: 14px;
      color: $text-secondary;
      margin: 0;
    }
  }

  .success-content {
    text-align: center;
    padding: 24px 0;

    .success-icon {
      font-size: 72px;
      color: $success-color;
      margin-bottom: 20px;
    }

    .success-title {
      font-size: 22px;
      font-weight: bold;
      color: $text-primary;
      margin: 0 0 14px 0;
    }

    .success-desc {
      font-size: 16px;
      color: $text-regular;
      margin: 0 0 10px 0;
    }

    .success-tip {
      font-size: 14px;
      color: $text-secondary;
      margin: 0;
    }
  }
}

@media (max-width: 1400px) {
  .refund-apply {
    .page-header {
      padding: 20px 24px;

      .header-container {
        .header-icon {
          font-size: 30px;
        }

        .header-content {
          .page-title {
            font-size: 24px;
          }
        }
      }
    }

    .refund-content {
      padding: 20px 24px;
    }
  }
}

@media (max-width: 768px) {
  .refund-apply {
    .page-header {
      padding: 16px 20px;

      .header-container {
        .header-icon {
          font-size: 26px;
          padding: 6px;
        }

        .header-content {
          .page-title {
            font-size: 20px;
          }

          .page-desc {
            font-size: 13px;
          }
        }
      }
    }

    .refund-content {
      padding: 16px 20px;

      .order-summary-card {
        .order-summary {
          .film-info {
            flex-direction: column;
            align-items: center;
            text-align: center;

            .film-poster {
              width: 120px;
              height: 168px;
            }

            .film-details {
              .film-title {
                font-size: 18px;
              }

              .film-meta {
                justify-content: center;
              }
            }
          }
        }
      }

      .refund-form-card {
        .refund-form {
          .reason-options {
            grid-template-columns: repeat(2, 1fr);
            gap: 10px;

            .reason-option {
              padding: 12px 14px;
              font-size: 14px;
            }
          }

          .refund-amount-display {
            padding: 20px;

            .currency {
              font-size: 20px;
            }

            .amount {
              font-size: 32px;
            }
          }
        }
      }

      .refund-summary-card {
        .summary-content {
          .summary-row {
            &.total {
              .value {
                font-size: 24px;
              }
            }
          }
        }
      }
    }

    .action-buttons {
      flex-direction: column;
      gap: 12px;

      .el-button {
        width: 100%;
        min-width: auto;
      }
    }
  }
}

@media (max-width: 480px) {
  .refund-apply {
    .page-header {
      padding: 12px 16px;

      .header-container {
        gap: 12px;

        .header-icon {
          font-size: 22px;
        }

        .header-content {
          .page-title {
            font-size: 18px;
          }

          .page-desc {
            font-size: 12px;
          }
        }
      }
    }

    .refund-content {
      padding: 12px 16px;

      .refund-form-card {
        .refund-form {
          .reason-options {
            grid-template-columns: 1fr;
          }
        }
      }
    }
  }
}
</style>
