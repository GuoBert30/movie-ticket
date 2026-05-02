<template>
  <div class="pagination-container">
    <div class="pagination-info">
      共 <span class="total">{{ total }}</span> 条数据，第
      <span class="current">{{ current }}</span> / <span class="pages">{{ totalPages }}</span> 页
    </div>
    <div class="pagination-controls">
      <el-button :disabled="current === 1" @click="handlePageChange(1)" circle :icon="DArrowLeft" />
      <el-button
        :disabled="current === 1"
        @click="handlePageChange(current - 1)"
        circle
        :icon="ArrowLeft"
      />
      <div class="page-numbers">
        <el-button
          v-for="page in visiblePages"
          :key="page"
          :type="page === current ? 'primary' : 'default'"
          circle
          @click="handlePageChange(page)"
        >
          {{ page }}
        </el-button>
      </div>
      <el-button
        :disabled="current === totalPages"
        @click="handlePageChange(current + 1)"
        circle
        :icon="ArrowRight"
      />
      <el-button
        :disabled="current === totalPages"
        @click="handlePageChange(totalPages)"
        circle
        :icon="DArrowRight"
      />
    </div>
    <div class="pagination-size" v-if="showSizeChanger">
      <span>每页</span>
      <el-select
        :model-value="pageSize"
        @update:model-value="handleSizeChange"
        style="width: 100px"
      >
        <el-option v-for="size in pageSizeOptions" :key="size" :label="size" :value="size" />
      </el-select>
      <span>条</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { DArrowLeft, ArrowLeft, ArrowRight, DArrowRight } from '@element-plus/icons-vue'

interface Props {
  current: number
  pageSize: number
  total: number
  pageSizeOptions?: number[]
  showSizeChanger?: boolean
  maxVisiblePages?: number
}

interface Emits {
  (e: 'update:current', value: number): void
  (e: 'update:pageSize', value: number): void
  (e: 'change', page: number, pageSize: number): void
}

const props = withDefaults(defineProps<Props>(), {
  pageSizeOptions: [10, 20, 50, 100],
  showSizeChanger: true,
  maxVisiblePages: 7
})

const emit = defineEmits<Emits>()

const totalPages = computed(() => Math.ceil(props.total / props.pageSize))

const visiblePages = computed(() => {
  const pages: number[] = []
  const half = Math.floor(props.maxVisiblePages / 2)

  let start = props.current - half
  let end = props.current + half

  if (start < 1) {
    start = 1
    end = Math.min(props.maxVisiblePages, totalPages.value)
  } else if (end > totalPages.value) {
    end = totalPages.value
    start = Math.max(1, end - props.maxVisiblePages + 1)
  }

  for (let i = start; i <= end; i++) {
    pages.push(i)
  }

  return pages
})

const handlePageChange = (page: number) => {
  if (page < 1 || page > totalPages.value || page === props.current) return
  emit('update:current', page)
  emit('change', page, props.pageSize)
}

const handleSizeChange = (size: number) => {
  emit('update:pageSize', size)
  emit('change', 1, size)
}
</script>

<style scoped lang="scss">
@import '@/styles/variables.scss';

.pagination-container {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  padding: 20px 0;
  flex-wrap: wrap;

  .pagination-info {
    font-size: 14px;
    color: $text-regular;

    .total,
    .current,
    .pages {
      color: $primary-color;
      font-weight: bold;
      margin: 0 4px;
    }
  }

  .pagination-controls {
    display: flex;
    align-items: center;
    gap: 8px;

    .page-numbers {
      display: flex;
      gap: 8px;
    }
  }

  .pagination-size {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 14px;
    color: $text-regular;
  }
}

@media (max-width: 768px) {
  .pagination-container {
    flex-direction: column;
    gap: 12px;

    .pagination-controls {
      flex-wrap: wrap;
      justify-content: center;
    }
  }
}
</style>
