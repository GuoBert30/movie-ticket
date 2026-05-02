<template>
  <div class="change-password">
    <el-card class="password-card">
      <template #header>
        <div class="card-header">
          <h3>修改密码</h3>
          <el-button @click="router.push('/profile')">返回个人中心</el-button>
        </div>
      </template>

      <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="120px"
        class="password-form">
        <el-form-item label="旧密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入旧密码" show-password clearable
            maxlength="20" />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码（6-20位）" show-password
            clearable maxlength="20" />
          <div class="password-strength">
            <span class="strength-label">密码强度：</span>
            <span :class="['strength-value', strengthClass]">{{ strengthText }}</span>
          </div>
        </el-form-item>
        <el-form-item label="确认新密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password
            clearable maxlength="20" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleChangePassword" :loading="changingPassword" size="large">
            确认修改
          </el-button>
          <el-button @click="handleReset" size="large">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card class="tips-card">
      <h3 class="tips-title">
        <el-icon>
          <InfoFilled />
        </el-icon>
        密码安全提示
      </h3>
      <ul class="tips-list">
        <li>建议使用包含大小写字母、数字和特殊字符的复杂密码</li>
        <li>密码长度建议在8位以上</li>
        <li>不要使用生日、手机号等容易被猜到的密码</li>
        <li>定期更换密码，保护账户安全</li>
        <li>不要在多个网站使用相同的密码</li>
      </ul>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { InfoFilled } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { userApi } from '@/api/user'

const router = useRouter()
const userStore = useUserStore()

const changingPassword = ref(false)
const passwordFormRef = ref()

const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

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

const passwordStrength = computed(() => {
  const password = passwordForm.value.newPassword
  if (!password) return 0

  let strength = 0
  if (password.length >= 8) strength++
  if (/[a-z]/.test(password)) strength++
  if (/[A-Z]/.test(password)) strength++
  if (/[0-9]/.test(password)) strength++
  if (/[^a-zA-Z0-9]/.test(password)) strength++

  return strength
})

const strengthText = computed(() => {
  const strength = passwordStrength.value
  if (strength <= 1) return '弱'
  if (strength <= 3) return '中'
  return '强'
})

const strengthClass = computed(() => {
  const strength = passwordStrength.value
  if (strength <= 1) return 'strength-weak'
  if (strength <= 3) return 'strength-medium'
  return 'strength-strong'
})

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

const handleReset = () => {
  passwordFormRef.value.resetFields()
}
</script>

<style scoped lang="scss">
@import '@/styles/variables.scss';

.change-password {
  max-width: 800px;
  margin: 40px auto;
  padding: 20px;

  .password-card {
    margin-bottom: 24px;

    .card-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      h3 {
        margin: 0;
        font-size: 20px;
        font-weight: bold;
      }
    }

    .password-form {
      max-width: 500px;
      margin: 0 auto;

      .password-strength {
        margin-top: 8px;
        display: flex;
        align-items: center;
        gap: 8px;

        .strength-label {
          font-size: 13px;
          color: $text-secondary;
        }

        .strength-value {
          font-size: 14px;
          font-weight: bold;

          &.strength-weak {
            color: $danger-color;
          }

          &.strength-medium {
            color: $warning-color;
          }

          &.strength-strong {
            color: $success-color;
          }
        }
      }
    }
  }

  .tips-card {
    .tips-title {
      font-size: 18px;
      font-weight: bold;
      color: $text-primary;
      margin: 0 0 20px 0;
      display: flex;
      align-items: center;
      gap: 8px;
    }

    .tips-list {
      list-style: none;
      padding: 0;
      margin: 0;

      li {
        padding: 12px 0;
        font-size: 15px;
        color: $text-regular;
        line-height: 1.6;
        position: relative;
        padding-left: 24px;

        &::before {
          content: '•';
          position: absolute;
          left: 8px;
          color: $primary-color;
          font-weight: bold;
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .change-password {
    padding: 16px;
    margin: 20px auto;

    .password-card {
      .card-header {
        flex-direction: column;
        align-items: flex-start;
        gap: 12px;
      }

      .password-form {
        max-width: 100%;
      }
    }
  }
}
</style>
