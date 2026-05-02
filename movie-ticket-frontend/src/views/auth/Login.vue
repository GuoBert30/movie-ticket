<template>
  <div class="login-page">
    <el-card class="login-card">
      <div class="login-header">
        <el-icon class="login-icon"><VideoCamera /></el-icon>
        <h2 class="login-title">电影票务系统</h2>
        <p class="login-subtitle">欢迎回来，请登录您的账号</p>
      </div>
      <el-form :model="loginForm" :rules="rules" ref="formRef" label-width="0">
        <el-form-item prop="username">
          <el-input
            v-model="loginForm.username"
            placeholder="请输入用户名/手机号/邮箱"
            :prefix-icon="User"
            size="large"
            clearable
          />
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="loginForm.password"
            :type="passwordVisible ? 'text' : 'password'"
            placeholder="请输入密码"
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
        <el-form-item>
          <div class="login-options">
            <el-checkbox v-model="loginForm.rememberMe">记住我</el-checkbox>
            <el-link type="primary" @click="handleForgotPassword">忘记密码？</el-link>
          </div>
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            @click="handleLogin"
            :loading="loading"
            size="large"
            style="width: 100%"
          >
            登录
          </el-button>
        </el-form-item>
        <el-form-item>
          <div class="login-footer">
            <span>还没有账号？</span>
            <el-link type="primary" @click="handleRegister">立即注册</el-link>
            <el-divider direction="vertical" style="height: 20px; margin: 0 10px" />
            <el-link type="info" @click="handleAdminLogin">管理员登录</el-link>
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
import { User, Lock, View, Hide, VideoCamera } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { authApi } from '@/api'

const router = useRouter()
const userStore = useUserStore()
const formRef = ref()
const loading = ref(false)
const passwordVisible = ref(false)

const loginForm = reactive({
  username: '',
  password: '',
  rememberMe: false
})

const rules = {
  username: [
    { required: true, message: '请输入用户名/手机号/邮箱', trigger: 'blur' },
    { min: 3, message: '用户名长度不能少于3位', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  try {
    await formRef.value.validate()
    loading.value = true
    const res = await authApi.login({
      username: loginForm.username,
      password: loginForm.password
    })

    userStore.setToken(res.token)
    userStore.setUser({
      id: res.id,
      username: res.username,
      nickname: res.nickname
    })

    if (loginForm.rememberMe) {
      localStorage.setItem('rememberMe', 'true')
    } else {
      localStorage.removeItem('rememberMe')
    }

    ElMessage.success('登录成功')
    router.push('/')
  } catch (error) {
    console.error('登录失败:', error)
  } finally {
    loading.value = false
  }
}

const handleForgotPassword = () => {
  router.push('/forgot-password')
}

const handleRegister = () => {
  router.push('/register')
}

const handleAdminLogin = () => {
  window.location.href = 'http://localhost:3001'
}
</script>

<style scoped lang="scss">
@use '@/styles/variables.scss' as *;

.login-page {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: #f5f7fa;
  padding: 20px;

  .login-card {
    width: 100%;
    max-width: 420px;
    border-radius: 12px;
    border: none;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);

    .login-header {
      text-align: center;
      margin-bottom: 30px;

      .login-icon {
        font-size: 48px;
        color: $primary-color;
        margin-bottom: 16px;
      }

      .login-title {
        font-size: 24px;
        font-weight: 600;
        color: $text-primary;
        margin: 0 0 8px 0;
      }

      .login-subtitle {
        font-size: 14px;
        color: $text-secondary;
        margin: 0;
      }
    }

    .login-options {
      display: flex;
      justify-content: space-between;
      align-items: center;
      width: 100%;
    }

    .password-toggle {
      cursor: pointer;
      color: $text-secondary;
      transition: color 0.3s;

      &:hover {
        color: $primary-color;
      }
    }

    .login-footer {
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
  .login-page {
    padding: 16px;

    .login-card {
      max-width: 100%;
    }
  }
}
</style>
