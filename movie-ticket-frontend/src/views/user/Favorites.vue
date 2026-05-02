<template>
  <div class="favorites">
    <el-card>
      <template #header>
        <div class="card-header">
          <h3>我的收藏</h3>
          <span class="count">共 {{ favorites.length }} 部影片</span>
        </div>
      </template>

      <div class="favorites-grid" v-if="favorites.length > 0">
        <div v-for="film in favorites" :key="film.id" class="film-card" @click="handleFilmClick(film)">
          <div class="film-poster">
            <img :src="film.posterUrl || '/placeholder.jpg'" :alt="film.title" />
            <div class="film-rating" v-if="film.rating">
              <el-icon>
                <Star />
              </el-icon>
              <span>{{ film.rating.toFixed(1) }}</span>
            </div>
            <div class="film-actions">
              <el-button type="danger" :icon="Delete" circle size="small" @click.stop="handleRemove(film)" />
            </div>
          </div>
          <div class="film-info">
            <h4 class="film-title">{{ film.title }}</h4>
            <p class="film-meta">
              <span v-if="film.type">{{ film.type }}</span>
              <span v-if="film.duration">{{ film.duration }}分钟</span>
            </p>
            <p class="film-added">
              <el-icon>
                <Clock />
              </el-icon>
              {{ formatDate(film.addedAt) }} 收藏
            </p>
          </div>
        </div>
      </div>

      <el-empty v-else description="暂无收藏影片">
        <el-button type="primary" @click="router.push('/films')"> 去收藏影片</el-button>
      </el-empty>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Star, Delete, Clock } from '@element-plus/icons-vue'
import { useFavoriteStore } from '@/store/favorite'

const router = useRouter()
const favoriteStore = useFavoriteStore()

const favorites = computed(() => favoriteStore.favorites)

const handleFilmClick = (film: any) => {
  router.push(`/films/${film.id}`)
}

const handleRemove = async (film: any) => {
  try {
    await ElMessageBox.confirm(`确定要取消收藏《${film.title}》吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    favoriteStore.removeFavorite(film.id)
    ElMessage.success('已取消收藏')
  } catch (e) {
    // 用户取消
  }
}

const formatDate = (timestamp: number) => {
  const date = new Date(timestamp)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

onMounted(() => {
  favoriteStore.loadFromStorage()
})
</script>

<style scoped lang="scss">
@import '@/styles/variables.scss';

.favorites {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;

    h3 {
      margin: 0;
      font-size: 18px;
      font-weight: bold;
    }

    .count {
      font-size: 14px;
      color: $text-secondary;
    }
  }

  .favorites-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
    gap: 20px;

    .film-card {
      background: #fff;
      border-radius: 8px;
      overflow: hidden;
      cursor: pointer;
      transition: all 0.3s;
      box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);

      &:hover {
        transform: translateY(-4px);
        box-shadow: 0 8px 16px rgba(0, 0, 0, 0.15);

        .film-actions {
          opacity: 1;
        }
      }

      .film-poster {
        position: relative;
        width: 100%;
        padding-top: 140%;
        overflow: hidden;

        img {
          position: absolute;
          top: 0;
          left: 0;
          width: 100%;
          height: 100%;
          object-fit: cover;
        }

        .film-rating {
          position: absolute;
          top: 8px;
          right: 8px;
          background: rgba(255, 193, 7, 0.95);
          color: #fff;
          padding: 4px 8px;
          border-radius: 12px;
          display: flex;
          align-items: center;
          gap: 2px;
          font-size: 12px;
          font-weight: bold;
        }

        .film-actions {
          position: absolute;
          top: 8px;
          left: 8px;
          opacity: 0;
          transition: opacity 0.3s;
        }
      }

      .film-info {
        padding: 12px;

        .film-title {
          font-size: 14px;
          font-weight: 500;
          color: $text-primary;
          margin: 0 0 8px 0;
          overflow: hidden;
          text-overflow: ellipsis;
          white-space: nowrap;
        }

        .film-meta {
          display: flex;
          gap: 8px;
          font-size: 12px;
          color: $text-secondary;
          margin: 0 0 6px 0;
        }

        .film-added {
          display: flex;
          align-items: center;
          gap: 4px;
          font-size: 12px;
          color: $text-placeholder;
          margin: 0;
        }
      }
    }
  }
}

@media (max-width: 768px) {
  .favorites {
    .favorites-grid {
      grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
      gap: 12px;

      .film-card {
        .film-info {
          padding: 10px;

          .film-title {
            font-size: 13px;
          }
        }
      }
    }
  }
}
</style>
