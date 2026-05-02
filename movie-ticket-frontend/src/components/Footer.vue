<template>
  <footer class="app-footer">
    <div class="footer-bottom">
      <div class="copyright">
        <span class="copyright-text">&copy; 2025 电影票务系统</span>
        <span class="divider">|</span>
        <span class="license">渝 ICP 备 12345678 号</span>
      </div>
      <p class="disclaimer">一个专业且强大的购票系统</p>
    </div>
  </footer>
</template>

<style scoped lang="scss">
.app-footer {
  background: linear-gradient(135deg, #1a252f 0%, #2c3e50 100%);
  padding: 24px 0;
  margin-top: auto;
  border-top: 1px solid rgba(255, 255, 255, 0.08);

  .footer-bottom {
    max-width: 1200px;
    margin: 0 auto;
    padding: 0 24px;
    text-align: center;

    .copyright {
      display: flex;
      justify-content: center;
      align-items: center;
      gap: 12px;
      margin-bottom: 8px;
      font-size: 13px;
      color: #bdc3c7;

      .copyright-text {
        font-weight: 500;
        color: #ecf0f1;
      }

      .divider {
        color: rgba(255, 255, 255, 0.2);
        font-weight: 300;
      }

      .license {
        color: #95a5a6;
        transition: color 0.3s ease;

        &:hover {
          color: #3498db;
        }
      }
    }

    .disclaimer {
      margin: 0;
      font-size: 12px;
      color: rgba(255, 255, 255, 0.5);
      font-weight: 300;
      letter-spacing: 0.3px;
    }
  }
}
</style>
