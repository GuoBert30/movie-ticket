<template>
  <div class="register-page">
    <el-card class="register-card">
      <div class="register-header">
        <el-icon class="register-icon"><VideoCamera /></el-icon>
        <h2 class="register-title">注册账号</h2>
        <p class="register-subtitle">创建您的账号，开始购票之旅</p>
      </div>
      <el-form :model="registerForm" :rules="rules" ref="formRef" label-width="0">
        <el-form-item prop="username">
          <el-input
            v-model="registerForm.username"
            placeholder="请输入用户名"
            :prefix-icon="User"
            size="large"
            clearable
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="registerForm.password"
            :type="passwordVisible ? 'text' : 'password'"
            placeholder="请输入密码（6-20位）"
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
        <el-form-item prop="confirmPassword">
          <el-input
            v-model="registerForm.confirmPassword"
            :type="confirmPasswordVisible ? 'text' : 'password'"
            placeholder="请再次输入密码"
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
        <el-form-item prop="phone">
          <el-input
            v-model="registerForm.phone"
            placeholder="请输入手机号（选填）"
            :prefix-icon="Phone"
            size="large"
            clearable
          />
        </el-form-item>
        <el-form-item prop="email">
          <el-input
            v-model="registerForm.email"
            placeholder="请输入邮箱（选填）"
            :prefix-icon="Message"
            size="large"
            clearable
          />
        </el-form-item>
        <el-form-item prop="nickname">
          <el-input
            v-model="registerForm.nickname"
            placeholder="请输入昵称（选填）"
            :prefix-icon="Avatar"
            size="large"
            clearable
          />
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="registerForm.agreeTerms">
            我已阅读并同意
            <el-link type="primary" @click="handleShowTerms">《用户协议》</el-link>
            和
            <el-link type="primary" @click="handleShowPrivacy">《隐私政策》</el-link>
          </el-checkbox>
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            @click="handleRegister"
            :loading="loading"
            size="large"
            style="width: 100%"
          >
            注册
          </el-button>
        </el-form-item>
        <el-form-item>
          <div class="register-footer">
            <span>已有账号？</span>
            <el-link type="primary" @click="handleLogin">立即登录</el-link>
          </div>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import {
  User,
  Lock,
  View,
  Hide,
  Phone,
  Message,
  Avatar,
  VideoCamera
} from '@element-plus/icons-vue'
import { authApi } from '@/api'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const passwordVisible = ref(false)
const confirmPasswordVisible = ref(false)

const registerForm = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  phone: '',
  email: '',
  nickname: '',
  agreeTerms: false
})

const validatePassword = (rule: any, value: any, callback: any) => {
  if (!value) {
    callback(new Error('请输入密码'))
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
    callback(new Error('请再次输入密码'))
  } else if (value !== registerForm.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const validatePhone = (rule: any, value: any, callback: any) => {
  if (value && !/^1[3-9]\d{9}$/.test(value)) {
    callback(new Error('请输入正确的手机号'))
  } else {
    callback()
  }
}

const validateEmail = (rule: any, value: any, callback: any) => {
  if (value && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(value)) {
    callback(new Error('请输入正确的邮箱地址'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度为3-20位', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '用户名只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  password: [{ required: true, validator: validatePassword, trigger: 'blur' }],
  confirmPassword: [{ required: true, validator: validateConfirmPassword, trigger: 'blur' }],
  phone: [{ validator: validatePhone, trigger: 'blur' }],
  email: [{ validator: validateEmail, trigger: 'blur' }],
  nickname: [{ max: 20, message: '昵称长度不能超过20位', trigger: 'blur' }]
}

const handleRegister = async () => {
  try {
    await formRef.value.validate()

    if (!registerForm.agreeTerms) {
      ElMessage.warning('请先阅读并同意用户协议和隐私政策')
      return
    }

    loading.value = true
    await authApi.register({
      username: registerForm.username,
      password: registerForm.password,
      phone: registerForm.phone || undefined,
      email: registerForm.email || undefined,
      nickname: registerForm.nickname || undefined
    })

    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch (error) {
    console.error('注册失败:', error)
  } finally {
    loading.value = false
  }
}

const handleLogin = () => {
  router.push('/login')
}

const handleShowTerms = () => {
  ElMessage.info('用户协议页面')
}

const handleShowPrivacy = () => {
  ElMessage.info('隐私政策页面')
}
</script>

<style scoped lang="scss">
@import '@/styles/variables.scss';

.register-page {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: #f5f7fa;
  padding: 20px;

  .register-card {
    width: 100%;
    max-width: 480px;
    border-radius: 12px;
    border: none;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);

    .register-header {
      text-align: center;
      margin-bottom: 30px;

      .register-icon {
        font-size: 48px;
        color: $primary-color;
        margin-bottom: 16px;
      }

      .register-title {
        font-size: 24px;
        font-weight: 600;
        color: $text-primary;
        margin: 0 0 8px 0;
      }

      .register-subtitle {
        font-size: 14px;
        color: $text-secondary;
        margin: 0;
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

    .register-footer {
      display: flex;
      justify-content: center;
      align-items: center;
      gap: 8px;
      font-size: 14px;
      color: $text-regular;
    }
  }
}

@media (max-width: 768px) {
  .register-page {
    padding: 16px;

    .register-card {
      max-width: 100%;
    }
  }
}
</style>
