<template>
  <div class="forgot-password-page">
    <el-card class="forgot-password-card">
      <div class="forgot-password-header">
        <el-icon class="forgot-password-icon"><VideoCamera /></el-icon>
        <h2 class="forgot-password-title">忘记密码</h2>
        <p class="forgot-password-subtitle">请输入您的注册邮箱，我们将发送重置密码链接到您的邮箱</p>
      </div>
      <el-form :model="forgotPasswordForm" :rules="rules" ref="formRef" label-width="0">
        <el-form-item prop="email">
          <el-input
            v-model="forgotPasswordForm.email"
            placeholder="请输入注册邮箱"
            :prefix-icon="Message"
            size="large"
            clearable
          />
        </el-form-item>
        <el-form-item prop="verifyCode" v-if="step === 2">
          <div class="verify-code-input">
            <el-input
              v-model="forgotPasswordForm.verifyCode"
              placeholder="请输入验证码"
              :prefix-icon="Key"
              size="large"
              clearable
              maxlength="6"
            />
            <el-button
              type="primary"
              :disabled="countdown > 0"
              @click="handleSendCode"
              :loading="sendingCode"
            >
              {{ countdown > 0 ? `${countdown}秒后重试` : '发送验证码' }}
            </el-button>
          </div>
        </el-form-item>
        <el-form-item prop="newPassword" v-if="step === 3">
          <el-input
            v-model="forgotPasswordForm.newPassword"
            :type="passwordVisible ? 'text' : 'password'"
            placeholder="请输入新密码（6-20位）"
            :prefix-icon="Lock"
            size="large"
            clearable
          >
            <template #suffix>
              <el-icon class="password-toggle" @click="passwordVisible = !passwordVisible">
                <View v-if="!passwordVisible" />
                <Hide v-else />
              </el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item prop="confirmPassword" v-if="step === 3">
          <el-input
            v-model="forgotPasswordForm.confirmPassword"
            :type="confirmPasswordVisible ? 'text' : 'password'"
            placeholder="请再次输入新密码"
            :prefix-icon="Lock"
            size="large"
            clearable
          >
            <template #suffix>
              <el-icon
                class="password-toggle"
                @click="confirmPasswordVisible = !confirmPasswordVisible"
              >
                <View v-if="!confirmPasswordVisible" />
                <Hide v-else />
              </el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            @click="handleSubmit"
            :loading="loading"
            size="large"
            style="width: 100%"
          >
            {{ step === 1 ? '下一步' : step === 2 ? '验证' : '重置密码' }}
          </el-button>
        </el-form-item>
        <el-form-item>
          <div class="forgot-password-footer">
            <el-link type="primary" @click="handleBackLogin">返回登录</el-link>
          </div>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Message, Key, Lock, View, Hide, VideoCamera } from '@element-plus/icons-vue'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const sendingCode = ref(false)
const passwordVisible = ref(false)
const confirmPasswordVisible = ref(false)
const step = ref(1)
const countdown = ref(0)
let countdownTimer: any = null

const forgotPasswordForm = reactive({
  email: '',
  verifyCode: '',
  newPassword: '',
  confirmPassword: ''
})

const validatePassword = (rule: any, value: any, callback: any) => {
  if (!value) {
    callback(new Error('请输入新密码'))
  } else if (value.length < 6) {
    callback(new Error('密码长度不能少于6位'))
  } else if (value.length > 20) {
    callback(new Error('密码长度不能超过20位'))
  } else if (!/[A-Z]/.test(value)) {
    callback(new Error('密码必须包含至少一个大写字母'))
  } else if (!/[a-z]/.test(value)) {
    callback(new Error('密码必须包含至少一个小写字母'))
  } else if (!/[0-9]/.test(value)) {
    callback(new Error('密码必须包含至少一个数字'))
  } else {
    callback()
  }
}

const validateConfirmPassword = (rule: any, value: any, callback: any) => {
  if (!value) {
    callback(new Error('请再次输入新密码'))
  } else if (value !== forgotPasswordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  email: [
    { required: true, message: '请输入注册邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱地址', trigger: 'blur' }
  ],
  verifyCode: [
    { required: true, message: '请输入验证码', trigger: 'blur' },
    { len: 6, message: '验证码为6位数字', trigger: 'blur' }
  ],
  newPassword: [{ required: true, validator: validatePassword, trigger: 'blur' }],
  confirmPassword: [{ required: true, validator: validateConfirmPassword, trigger: 'blur' }]
}

const handleSendCode = async () => {
  try {
    sendingCode.value = true
    await formRef.value.validateField('email')

    ElMessage.success('验证码已发送到您的邮箱，请注意查收')

    countdown.value = 60
    countdownTimer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(countdownTimer)
      }
    }, 1000)
  } catch (error) {
    console.error('发送验证码失败:', error)
  } finally {
    sendingCode.value = false
  }
}

const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    loading.value = true

    if (step.value === 1) {
      ElMessage.success('验证码已发送到您的邮箱')
      step.value = 2
    } else if (step.value === 2) {
      ElMessage.success('验证成功')
      step.value = 3
    } else if (step.value === 3) {
      ElMessage.success('密码重置成功，请使用新密码登录')
      setTimeout(() => {
        router.push('/login')
      }, 1500)
    }
  } catch (error) {
    console.error('操作失败:', error)
  } finally {
    loading.value = false
  }
}

const handleBackLogin = () => {
  router.push('/login')
}

onUnmounted(() => {
  if (countdownTimer) {
    clearInterval(countdownTimer)
  }
})
</script>

<style scoped lang="scss">
@import '@/styles/variables.scss';

.forgot-password-page {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;

  .forgot-password-card {
    width: 100%;
    max-width: 480px;
    box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);

    .forgot-password-header {
      text-align: center;
      margin-bottom: 30px;

      .forgot-password-icon {
        font-size: 48px;
        color: $primary-color;
        margin-bottom: 16px;
      }

      .forgot-password-title {
        font-size: 28px;
        font-weight: bold;
        color: $text-primary;
        margin: 0 0 8px 0;
      }

      .forgot-password-subtitle {
        font-size: 14px;
        color: $text-secondary;
        margin: 0;
        line-height: 1.5;
      }
    }

    .verify-code-input {
      display: flex;
      gap: 12px;
      width: 100%;

      .el-input {
        flex: 1;
      }

      .el-button {
        white-space: nowrap;
        min-width: 120px;
      }
    }

    .password-toggle {
      cursor: pointer;
      color: $text-secondary;
      transition: color 0.3s;

      &:hover {
        color: $primary-color;
      }
    }

    .forgot-password-footer {
      display: flex;
      justify-content: center;
      align-items: center;
      font-size: 14px;
      color: $text-regular;
    }
  }
}

@media (max-width: 768px) {
  .forgot-password-page {
    padding: 16px;

    .forgot-password-card {
      max-width: 100%;

      .verify-code-input {
        flex-direction: column;

        .el-button {
          width: 100%;
        }
      }
    }
  }
}
</style>
