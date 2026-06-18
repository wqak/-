<template>
  <div class="favorites-page">
    <div class="container">
      <div class="page-header">
        <h2 class="page-title">
          <i class="el-icon-star-on"></i> 我的收藏
        </h2>
        <p class="page-subtitle">查看和管理您收藏的公告</p>
      </div>

      <div class="stats-bar" v-if="favoriteNotices.length > 0">
        <span class="stat-item">
          <i class="el-icon-star-on"></i>
          共收藏 <strong>{{ favoriteNotices.length }}</strong> 条公告
        </span>
      </div>

      <div class="favorites-container" v-loading="loading">
        <div v-for="item in favoriteNotices" :key="item.noticeId" class="notice-card">
          <div class="notice-content-wrapper">
            <div class="notice-header">
              <h3 class="notice-title" @click="viewDetail(item.noticeId)">
                <el-tag v-if="item.isTop" type="danger" size="mini" effect="dark">置顶</el-tag>
                {{ item.noticeTitle }}
              </h3>
              <el-button type="danger" size="small"  icon="el-icon-delete" @click="removeFavorite(item.noticeId)">
                取消收藏
              </el-button>
            </div>
            <p class="notice-summary" @click="viewDetail(item.noticeId)">
              {{ truncateContent(item.noticeContent) }}
            </p>
            <div class="notice-footer">
              <div class="notice-meta">
                <span class="category-badge">
                  <i class="el-icon-folder"></i>
                  {{ item.categoryName }}
                </span>
                <span class="meta-item">
                  <i class="el-icon-time"></i>
                  {{ formatDate(item.noticeCreateTime) }}
                </span>
                <span class="meta-item">
                  <i class="el-icon-view"></i>
                  {{ item.viewCount || 0 }} 阅读
                </span>
                <span class="meta-item favorited-time">
                  <i class="el-icon-star-on"></i>
                  收藏于 {{ formatDate(item.createTime) }}
                </span>
              </div>
              <el-button type="primary" size="small" plain @click="viewDetail(item.noticeId)">
                查看详情 <i class="el-icon-arrow-right"></i>
              </el-button>
            </div>
          </div>
        </div>

        <el-empty v-if="favoriteNotices.length === 0 && !loading" description="暂无收藏内容">
          <el-button type="primary" @click="$router.push('/home/list')">去浏览公告</el-button>
        </el-empty>
      </div>
    </div>
  </div>
</template>

<script>
import { getMyFavoritesWithNotice, removeFavorite } from '@/api/favorite'

export default {
  name: 'Favorites',
  data() {
    return {
      favoriteNotices: [],
      loading: false
    }
  },
  created() {
    this.loadFavorites()
  },
  methods: {
    truncateContent(value) {
      if (value && value.length > 150) {
        return value.substring(0, 150) + '...'
      }
      return value
    },
    async loadFavorites() {
      this.loading = true
      try {
        const res = await getMyFavoritesWithNotice()
        this.favoriteNotices = (res.data || []).filter(item => item.noticeTitle != null)
      } catch (error) {
        console.error(error)
        this.$message.error('加载收藏列表失败')
      } finally {
        this.loading = false
      }
    },
    viewDetail(id) {
      this.$router.push(`/home/detail/${id}`)
    },
    async removeFavorite(noticeId) {
      try {
        await this.$confirm('确定要取消收藏吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await removeFavorite(noticeId)
        this.$message.success('已取消收藏')
        this.loadFavorites()
      } catch (error) {
        if (error !== 'cancel') {
          console.error(error)
          this.$message.error('取消收藏失败')
        }
      }
    },
    formatDate(dateStr) {
      if (!dateStr) return '--'
      const date = new Date(dateStr)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    }
  }
}
</script>

<style scoped>
.favorites-page {
  padding: 40px 20px;
  min-height: calc(100vh - 70px);
  background: var(--at-bg-primary);
}
.container {
  max-width: 1200px;
  margin: 0 auto;
}
.page-header {
  text-align: center;
  margin-bottom: 30px;
}
.page-title {
  font-size: 32px;
  color: var(--at-text-primary);
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
}
.page-title i {
  color: var(--at-primary);
}
.page-subtitle {
  color: var(--at-text-tertiary);
  font-size: 15px;
}
.stats-bar {
  background: var(--at-bg-secondary);
  padding: 15px 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
  border: 1px solid var(--at-bg-elevated);
}
.stat-item {
  color: var(--at-text-tertiary);
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 6px;
}
.stat-item strong {
  color: var(--at-primary);
  font-size: 16px;
}
.stat-item i {
  color: var(--at-primary);
}
.favorites-container {
  display: grid;
  gap: 20px;
  min-height: 400px;
}
.notice-card {
  background: var(--at-bg-card);
  border-radius: 12px;
  padding: 25px;
  transition: all 0.3s;
  border-left: 4px solid var(--at-primary);
  border: 1px solid var(--at-bg-elevated);
}
.notice-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--at-shadow-dropdown);
}
.notice-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
  gap: 10px;
}
.notice-title {
  font-size: 20px;
  color: var(--at-text-primary);
  margin: 0;
  font-weight: 600;
  flex: 1;
  cursor: pointer;
  transition: color 0.3s;
}
.notice-title:hover {
  color: var(--at-primary);
}
.notice-summary {
  color: var(--at-text-tertiary);
  font-size: 15px;
  line-height: 1.8;
  margin-bottom: 15px;
  cursor: pointer;
}
.notice-summary:hover {
  color: var(--at-primary);
}
.notice-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.notice-meta {
  display: flex;
  gap: 20px;
  color: var(--at-text-tertiary);
  font-size: 13px;
  flex-wrap: wrap;
}
.category-badge {
  background: var(--at-bg-elevated);
  padding: 4px 12px;
  border-radius: 12px;
  border: 1px solid var(--at-border-subtle);
  color: var(--at-text-tertiary);
}
.category-badge i {
  margin-right: 4px;
  color: var(--at-primary);
}
.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}
.meta-item i {
  color: var(--at-text-tertiary);
}
.favorited-time i {
  color: var(--at-primary);
}
@media (max-width: 768px) {
  .notice-footer {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  .stats-bar {
    flex-direction: column;
    gap: 10px;
  }
}
</style>
