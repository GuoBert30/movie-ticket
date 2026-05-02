<template>
  <Transition name="fade">
    <div
      v-show="visible"
      class="back-to-top"
      @click="handleClick"
      :style="{ bottom: bottom, right: right }"
    >
      <el-tooltip content="回到顶部" placement="left">
        <div class="back-to-top-btn">
          <el-icon :size="20">
            <Top />
          </el-icon>
        </div>
      </el-tooltip>
    </div>
  </Transition>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { Top } from '@element-plus/icons-vue'

interface Props {
  visibilityHeight?: number
  bottom?: string
  right?: string
}

const props = withDefaults(defineProps<Props>(), {
  visibilityHeight: 300,
  bottom: '80px',
  right: '30px'
})

const emit = defineEmits<{
  (e: 'click', event: MouseEvent): void
}>()

const visible = ref(false)

const handleScroll = () => {
  const scrollTop =
    window.pageYOffset || document.documentElement.scrollTop || document.body.scrollTop
  visible.value = scrollTop >= props.visibilityHeight
}

const handleClick = (event: MouseEvent) => {
  window.scrollTo({
    top: 0,
    behavior: 'smooth'
  })
  emit('click', event)
}

onMounted(() => {
  window.addEventListener('scroll', handleScroll, { passive: true })
})

onUnmounted(() => {
  window.removeEventListener('scroll', handleScroll)
})
</script>

<style scoped lang="scss">
.back-to-top {
  position: fixed;
  z-index: 1000;
  cursor: pointer;

  .back-to-top-btn {
    width: 44px;
    height: 44px;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
    transition: all 0.3s ease;

    &:hover {
      transform: translateY(-4px);
      box-shadow: 0 6px 16px rgba(102, 126, 234, 0.5);
    }

    &:active {
      transform: translateY(-2px);
    }
  }
}

.fade-enter-active,
.fade-leave-active {
  transition:
    opacity 0.3s ease,
    transform 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(20px);
}
</style>
