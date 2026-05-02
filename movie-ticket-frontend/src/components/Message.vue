<template>
  <Transition name="message-fade">
    <div
      class="message-container"
      :class="[`message-${type}`, { 'is-closable': closable }]"
      v-if="visible"
    >
      <el-icon class="message-icon">
        <component :is="iconComponent" />
      </el-icon>
      <div class="message-content">
        <p class="message-title" v-if="title">{{ title }}</p>
        <p class="message-text">{{ message }}</p>
      </div>
      <el-icon class="message-close" v-if="closable" @click="handleClose">
        <Close />
      </el-icon>
    </div>
  </Transition>
</template>

<script setup lang="ts">
import { computed, ref, onMounted } from 'vue'
import {
  SuccessFilled,
  WarningFilled,
  CircleCloseFilled,
  InfoFilled,
  Close
} from '@element-plus/icons-vue'

interface Props {
  type?: 'success' | 'warning' | 'error' | 'info'
  message: string
  title?: string
  duration?: number
  closable?: boolean
  onClose?: () => void
}

const props = withDefaults(defineProps<Props>(), {
  type: 'info',
  duration: 3000,
  closable: false
})

const visible = ref(true)

const iconComponent = computed(() => {
  const iconMap = {
    success: SuccessFilled,
    warning: WarningFilled,
    error: CircleCloseFilled,
    info: InfoFilled
  }
  return iconMap[props.type]
})

const handleClose = () => {
  visible.value = false
  props.onClose?.()
}

onMounted(() => {
  if (props.duration > 0) {
    setTimeout(() => {
      handleClose()
    }, props.duration)
  }
})
</script>

<style scoped lang="scss">
@import '@/styles/variables.scss';

.message-container {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 16px 20px;
  border-radius: 4px;
  background: #fff;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
  max-width: 400px;
  position: relative;

  &.message-success {
    background: #f0f9ff;
    border-left: 4px solid $success-color;

    .message-icon {
      color: $success-color;
    }
  }

  &.message-warning {
    background: #fdf6ec;
    border-left: 4px solid $warning-color;

    .message-icon {
      color: $warning-color;
    }
  }

  &.message-error {
    background: #fef0f0;
    border-left: 4px solid $danger-color;

    .message-icon {
      color: $danger-color;
    }
  }

  &.message-info {
    background: #f4f4f5;
    border-left: 4px solid $info-color;

    .message-icon {
      color: $info-color;
    }
  }

  &.is-closable {
    padding-right: 40px;
  }

  .message-icon {
    font-size: 24px;
    flex-shrink: 0;
  }

  .message-content {
    flex: 1;

    .message-title {
      font-size: 16px;
      font-weight: bold;
      margin: 0 0 4px 0;
      color: $text-primary;
    }

    .message-text {
      font-size: 14px;
      margin: 0;
      color: $text-regular;
      line-height: 1.5;
    }
  }

  .message-close {
    position: absolute;
    top: 12px;
    right: 12px;
    font-size: 16px;
    cursor: pointer;
    color: $text-secondary;
    transition: color 0.3s;

    &:hover {
      color: $text-primary;
    }
  }
}

.message-fade-enter-active,
.message-fade-leave-active {
  transition: all 0.3s;
}

.message-fade-enter-from,
.message-fade-leave-to {
  opacity: 0;
  transform: translateY(-20px);
}
</style>
