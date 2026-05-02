<template>
  <div class="loading-container" :class="{ fullscreen: fullscreen }" v-if="visible">
    <div class="loading-content">
      <div class="loading-spinner">
        <div class="spinner-circle"></div>
        <div class="spinner-circle"></div>
        <div class="spinner-circle"></div>
        <div class="spinner-circle"></div>
        <div class="spinner-circle"></div>
        <div class="spinner-circle"></div>
        <div class="spinner-circle"></div>
        <div class="spinner-circle"></div>
        <div class="spinner-circle"></div>
      </div>
      <p v-if="text" class="loading-text">{{ text }}</p>
    </div>
  </div>
</template>

<script setup lang="ts">
interface Props {
  visible?: boolean
  text?: string
  fullscreen?: boolean
}

withDefaults(defineProps<Props>(), {
  visible: true,
  text: '',
  fullscreen: false
})
</script>

<style scoped lang="scss">
@import '@/styles/variables.scss';

.loading-container {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px 0;

  &.fullscreen {
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(255, 255, 255, 0.9);
    z-index: 9999;
  }

  .loading-content {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 16px;
  }

  .loading-spinner {
    width: 50px;
    height: 50px;
    position: relative;
    animation: rotate 2s linear infinite;

    .spinner-circle {
      width: 100%;
      height: 100%;
      position: absolute;
      left: 0;
      top: 0;

      &:before {
        content: '';
        display: block;
        margin: 0 auto;
        width: 15%;
        height: 15%;
        background-color: $primary-color;
        border-radius: 100%;
        animation: bounce 1.2s infinite ease-in-out both;
      }

      &:nth-child(1) {
        transform: rotate(0deg);
      }
      &:nth-child(2) {
        transform: rotate(30deg);
      }
      &:nth-child(3) {
        transform: rotate(60deg);
      }
      &:nth-child(4) {
        transform: rotate(90deg);
      }
      &:nth-child(5) {
        transform: rotate(120deg);
      }
      &:nth-child(6) {
        transform: rotate(150deg);
      }
      &:nth-child(7) {
        transform: rotate(180deg);
      }
      &:nth-child(8) {
        transform: rotate(210deg);
      }
      &:nth-child(9) {
        transform: rotate(240deg);
      }
      &:nth-child(10) {
        transform: rotate(270deg);
      }
      &:nth-child(11) {
        transform: rotate(300deg);
      }
      &:nth-child(12) {
        transform: rotate(330deg);
      }

      &:nth-child(2):before {
        animation-delay: -1.1s;
      }
      &:nth-child(3):before {
        animation-delay: -1s;
      }
      &:nth-child(4):before {
        animation-delay: -0.9s;
      }
      &:nth-child(5):before {
        animation-delay: -0.8s;
      }
      &:nth-child(6):before {
        animation-delay: -0.7s;
      }
      &:nth-child(7):before {
        animation-delay: -0.6s;
      }
      &:nth-child(8):before {
        animation-delay: -0.5s;
      }
      &:nth-child(9):before {
        animation-delay: -0.4s;
      }
      &:nth-child(10):before {
        animation-delay: -0.3s;
      }
      &:nth-child(11):before {
        animation-delay: -0.2s;
      }
      &:nth-child(12):before {
        animation-delay: -0.1s;
      }
    }
  }

  .loading-text {
    margin: 0;
    font-size: 14px;
    color: $text-regular;
  }
}

@keyframes rotate {
  100% {
    transform: rotate(360deg);
  }
}

@keyframes bounce {
  0%,
  100% {
    transform: scale(0);
  }
  50% {
    transform: scale(1);
  }
}
</style>
