<template>
  <div class="skeleton" :class="{ 'is-loading': loading }">
    <slot></slot>
    <div v-if="loading" class="skeleton-content">
      <template v-if="type === 'film-card'">
        <div class="skeleton-film-card">
          <div class="skeleton-poster"></div>
          <div class="skeleton-info">
            <div class="skeleton-title"></div>
            <div class="skeleton-meta"></div>
          </div>
        </div>
      </template>
      <template v-else-if="type === 'film-list'">
        <div class="skeleton-film-list">
          <div v-for="i in count" :key="i" class="skeleton-film-card">
            <div class="skeleton-poster"></div>
            <div class="skeleton-info">
              <div class="skeleton-title"></div>
              <div class="skeleton-meta"></div>
            </div>
          </div>
        </div>
      </template>
      <template v-else-if="type === 'order-item'">
        <div class="skeleton-order-item">
          <div class="skeleton-order-header">
            <div class="skeleton-title"></div>
            <div class="skeleton-tag"></div>
          </div>
          <div class="skeleton-order-body">
            <div class="skeleton-row"></div>
            <div class="skeleton-row"></div>
            <div class="skeleton-row short"></div>
          </div>
        </div>
      </template>
      <template v-else-if="type === 'text'">
        <div class="skeleton-text" :style="{ width: width }"></div>
      </template>
      <template v-else-if="type === 'avatar'">
        <div class="skeleton-avatar" :style="{ width: size, height: size }"></div>
      </template>
      <template v-else-if="type === 'banner'">
        <div class="skeleton-banner"></div>
      </template>
      <template v-else>
        <div class="skeleton-default">
          <div class="skeleton-row"></div>
          <div class="skeleton-row"></div>
          <div class="skeleton-row short"></div>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup lang="ts">
interface Props {
  loading?: boolean
  type?: 'film-card' | 'film-list' | 'order-item' | 'text' | 'avatar' | 'banner' | 'default'
  count?: number
  width?: string
  size?: string
}

withDefaults(defineProps<Props>(), {
  loading: true,
  type: 'default',
  count: 8,
  width: '100%',
  size: '40px'
})
</script>

<style scoped lang="scss">
.skeleton {
  position: relative;

  &.is-loading {
    .skeleton-content {
      display: block;
    }
  }

  .skeleton-content {
    display: none;
  }
}

@keyframes skeleton-loading {
  0% {
    background-position: -200px 0;
  }
  100% {
    background-position: calc(200px + 100%) 0;
  }
}

%skeleton-base {
  background: linear-gradient(90deg, #f0f0f0 25%, #e0e0e0 50%, #f0f0f0 75%);
  background-size: 200px 100%;
  animation: skeleton-loading 1.5s ease-in-out infinite;
  border-radius: 4px;
}

.skeleton-film-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
}

.skeleton-film-card {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);

  .skeleton-poster {
    @extend %skeleton-base;
    width: 100%;
    padding-top: 150%;
  }

  .skeleton-info {
    padding: 16px;

    .skeleton-title {
      @extend %skeleton-base;
      height: 20px;
      margin-bottom: 12px;
      width: 80%;
    }

    .skeleton-meta {
      @extend %skeleton-base;
      height: 14px;
      width: 60%;
    }
  }
}

.skeleton-order-item {
  background: #fff;
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 16px;

  .skeleton-order-header {
    display: flex;
    justify-content: space-between;
    margin-bottom: 16px;

    .skeleton-title {
      @extend %skeleton-base;
      height: 24px;
      width: 200px;
    }

    .skeleton-tag {
      @extend %skeleton-base;
      height: 24px;
      width: 60px;
      border-radius: 12px;
    }
  }

  .skeleton-order-body {
    .skeleton-row {
      @extend %skeleton-base;
      height: 16px;
      margin-bottom: 12px;
      width: 100%;

      &.short {
        width: 60%;
      }
    }
  }
}

.skeleton-text {
  @extend %skeleton-base;
  height: 16px;
}

.skeleton-avatar {
  @extend %skeleton-base;
  border-radius: 50%;
}

.skeleton-banner {
  @extend %skeleton-base;
  width: 100%;
  height: 400px;
  border-radius: 8px;
}

.skeleton-default {
  .skeleton-row {
    @extend %skeleton-base;
    height: 16px;
    margin-bottom: 12px;
    width: 100%;

    &.short {
      width: 60%;
    }
  }
}
</style>
