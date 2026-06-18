<template>
  <div class="notice-detail-page">
    <div class="container">
      <!-- 面包屑导航 -->
      <el-breadcrumb separator="/" class="breadcrumb">
        <el-breadcrumb-item :to="{ path: '/home/index' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item :to="{ path: '/home/list' }">公告列表</el-breadcrumb-item>
        <el-breadcrumb-item>{{ notice.title }}</el-breadcrumb-item>
      </el-breadcrumb>

      <!-- 返回按钮 -->
      <el-button class="back-btn" type="primary" plain icon="el-icon-arrow-left" @click="goBack">
        返回列表
      </el-button>

      <!-- 公告详情 -->
      <div class="article-content" v-loading="loading">
        <header class="article-header">
          <h1 class="article-title">{{ notice.title }}</h1>
          <div class="article-meta">
            <span class="meta-item">
              <i class="el-icon-folder"></i>
              {{ notice.categoryName }}
            </span>
            <span class="meta-item">
              <i class="el-icon-time"></i>
              {{ formatDate(notice.createTime) }}
            </span>
            <span class="meta-item">
              <i class="el-icon-view"></i>
              {{ notice.viewCount || 0 }} 次阅读
            </span>
            <span class="meta-item">
              <i class="el-icon-star-on"></i>
              {{ favoriteCount }} 收藏
            </span>
            <el-tag v-if="notice.isTop" type="danger" size="small" effect="dark">置顶</el-tag>
            <el-tag :type="getStatusType(notice.status)" size="small">
              {{ getStatusText(notice.status) }}
            </el-tag>
          </div>
        </header>

        <div class="article-body">
          <div class="article-text">{{ notice.content }}</div>
        </div>

        <footer class="article-footer">
          <div class="share-section">
            <span class="share-label">分享到：</span>
            <el-button-group>
              <el-button size="small" icon="el-icon-share" @click="shareTo('wechat')">微信</el-button>
              <el-button size="small" icon="el-icon-chat-dot-round" @click="shareTo('qq')">QQ</el-button>
              <el-button size="small" :icon="isFavorited ? 'el-icon-star-on' : 'el-icon-star-off'" :type="isFavorited ? 'warning' : 'default'" @click="toggleFavorite">
                {{ isFavorited ? '已收藏' : '收藏' }}
              </el-button>
            </el-button-group>
          </div>
        </footer>
      </div>

      <!-- 评论区 -->
      <CommentSection v-if="notice.id" :notice-id="notice.id" />

      <!-- 相关推荐 -->
      <div class="related-section" v-if="relatedNotices.length > 0">
        <h3 class="section-title">
          <i class="el-icon-link"></i> 相关公告
        </h3>
        <div class="related-list">
          <div 
            v-for="item in relatedNotices" 
            :key="item.id"
            class="related-item"
            @click="viewRelated(item.id)"
          >
            <div class="related-rank">
              <i class="el-icon-document"></i>
            </div>
            <div class="related-info">
              <div class="related-title">{{ item.title }}</div>
              <div class="related-meta">
                <span><i class="el-icon-time"></i> {{ formatShortDate(item.createTime) }}</span>
                <span><i class="el-icon-view"></i> {{ item.viewCount || 0 }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { getNoticeById, getNotices } from '@/api/notice'
import { addFavorite, removeFavorite, checkFavorite, getFavoriteCount } from '@/api/favorite'
import CommentSection from '@/components/CommentSection.vue'
import { useAuthStore } from '@/stores/auth'

export default {
  name: 'NoticeDetail',
  components: {
    CommentSection
  },
  data() {
    return {
      notice: {},
      relatedNotices: [],
      loading: false,
      isFavorited: false,
      favoriteCount: 0
    }
  },
  computed: {
    hasToken() {
      return useAuthStore().isLoggedIn
    }
  },
  watch: {
    '$route.params.id': {
      handler: 'fetchData',
      immediate: false
    }
  },
  created() {
    this.fetchData()
  },
  methods: {
    async fetchData() {
      const id = this.$route.params.id
      if (!id) {
        this.$message.error('公告不存在')
        this.goBack()
        return
      }

      // 重置数据，防止显示上一个公告的残留内容
      this.notice = {}
      this.relatedNotices = []
      this.isFavorited = false
      this.favoriteCount = 0

      this.loading = true
      try {
        // 获取公告详情
        const detailRes = await getNoticeById(id)
        this.notice = detailRes.data

        // 记录阅读历史
        this.recordReadingHistory(this.notice)

        // 检查收藏状态（已登录用户）
        if (this.hasToken) {
          try {
            const [favRes, cntRes] = await Promise.all([
              checkFavorite(id),
              getFavoriteCount(id)
            ])
            this.isFavorited = favRes.data && favRes.data.favorited === true
            this.favoriteCount = cntRes.data && cntRes.data.count || 0
          } catch (e) {
            // 收藏状态不影响主流程
          }
        } else {
          // 未登录也能获取收藏数
          try {
            const cntRes = await getFavoriteCount(id)
            this.favoriteCount = cntRes.data && cntRes.data.count || 0
          } catch (e) { /* ignore */ }
        }

        // 获取同分类的相关公告
        const relatedRes = await getNotices({ 
          categoryId: this.notice.categoryId,
          page: 1,
          pageSize: 5
        })
        this.relatedNotices = relatedRes.data
          .filter(n => n.id !== this.notice.id && n.status === 1)
          .slice(0, 5)
      } catch (error) {
        console.error(error)
        this.$message.error('加载公告失败')
      } finally {
        this.loading = false
      }
    },
    getStatusType(status) {
      return status === 1 ? 'success' : 'info'
    },
    getStatusText(status) {
      const statusMap = {
        0: '草稿',
        1: '已发布',
        2: '下架'
      }
      return statusMap[status] || '未知'
    },
    formatDate(dateStr) {
      if (!dateStr) return '--'
      const date = new Date(dateStr)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      const hour = String(date.getHours()).padStart(2, '0')
      const minute = String(date.getMinutes()).padStart(2, '0')
      return `${year}-${month}-${day} ${hour}:${minute}`
    },
    formatShortDate(dateStr) {
      if (!dateStr) return '--'
      const date = new Date(dateStr)
      return `${date.getMonth() + 1}-${date.getDate()}`
    },
    goBack() {
      this.$router.back()
    },
    viewRelated(id) {
      window.scrollTo({ top: 0, behavior: 'smooth' })
      this.$router.push(`/home/detail/${id}`)
    },
    shareTo(platform) {
      if (platform === 'wechat') {
        this.$message.info('请使用微信扫描二维码分享')
      } else if (platform === 'qq') {
        this.$message.info('请使用QQ扫码分享')
      }
    },
    async toggleFavorite() {
      if (!this.hasToken) {
        this.$message.warning('请先登录后再收藏')
        return
      }
      const id = this.$route.params.id
      try {
        if (this.isFavorited) {
          await removeFavorite(id)
          this.isFavorited = false
          this.favoriteCount = Math.max(0, this.favoriteCount - 1)
          this.$message.success('取消收藏成功')
        } else {
          await addFavorite(id)
          this.isFavorited = true
          this.favoriteCount += 1
          this.$message.success('收藏成功')
        }
      } catch (error) {
        console.error(error)
        this.$message.error(this.isFavorited ? '取消收藏失败' : '收藏失败')
      }
    },
    
    // 记录阅读历史
    recordReadingHistory(noticeData) {
      const currentUser = localStorage.getItem('currentUser')
      if (!currentUser) return
      
      let history = JSON.parse(localStorage.getItem(`readingHistory_${currentUser}`) || '[]')
      
      // 查找是否已存在该公告
      const existingIndex = history.findIndex(h => h.noticeId === noticeData.id)
      
      if (existingIndex !== -1) {
        // 更新现有记录的阅读时间
        history[existingIndex].readTime = new Date().toISOString()
        history[existingIndex].viewCount = (history[existingIndex].viewCount || 0) + 1
        // 移到最前面
        const item = history.splice(existingIndex, 1)[0]
        history.unshift(item)
      } else {
        // 添加新记录
        const newRecord = {
          noticeId: noticeData.id,
          title: noticeData.title,
          categoryId: noticeData.categoryId,
          categoryName: noticeData.categoryName,
          readTime: new Date().toISOString(),
          viewCount: 1
        }
        history.unshift(newRecord)
        
        // 限制最多50条记录
        if (history.length > 50) {
          history = history.slice(0, 50)
        }
      }
      
      localStorage.setItem(`readingHistory_${currentUser}`, JSON.stringify(history))
    }
  }
}

</script>

<style scoped>
.notice-detail-page {
  padding: 40px 20px;
  min-height: calc(100vh - 70px);
  background: var(--at-bg-primary);
}
.container {
  max-width: 900px;
  margin: 0 auto;
}
.breadcrumb {
  margin-bottom: 20px;
}
.breadcrumb .el-breadcrumb__inner {
  font-weight: 500;
}
.back-btn {
  margin-bottom: 20px;
  border-radius: 8px;
}
.article-content {
  background: var(--at-bg-card);
  border-radius: 12px;
  margin-bottom: 30px;
  overflow: hidden;
  position: relative;
  border: 1px solid var(--at-bg-elevated);
}
.article-content::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 4px;
  background: var(--at-gradient-primary);
  z-index: 1;
}
.article-header {
  padding: 40px 40px 30px;
  border-bottom: 1px solid var(--at-bg-elevated);
  background: var(--at-bg-card);
}
.article-title {
  font-size: 32px;
  color: var(--at-text-primary);
  margin-bottom: 20px;
  line-height: 1.4;
  font-weight: 600;
}
.article-meta {
  display: flex;
  gap: 20px;
  color: var(--at-text-tertiary);
  font-size: 14px;
  flex-wrap: wrap;
  align-items: center;
}
.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
}
.meta-item i {
  font-size: 16px;
  color: var(--at-primary);
}
.article-body {
  padding: 40px;
}
.article-text {
  font-size: 16px;
  line-height: 2;
  color: var(--at-text-body);
  white-space: pre-wrap;
  word-break: break-word;
}
.article-footer {
  padding: 30px 40px;
  border-top: 1px solid var(--at-bg-elevated);
  background: var(--at-bg-card);
}
.share-section {
  display: flex;
  align-items: center;
  gap: 15px;
}
.share-label {
  color: var(--at-text-tertiary);
  font-size: 14px;
  font-weight: 500;
}
.related-section {
  margin-top: 30px;
}
.section-title {
  font-size: 22px;
  color: var(--at-text-primary);
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid var(--at-bg-elevated);
  display: flex;
  align-items: center;
  gap: 10px;
}
.section-title i {
  color: var(--at-primary);
}
.related-list {
  display: grid;
  gap: 15px;
}
.related-item {
  background: var(--at-bg-card);
  border-radius: 10px;
  padding: 20px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  gap: 15px;
  border-left: 3px solid transparent;
  border: 1px solid var(--at-bg-elevated);
}
.related-item:hover {
  box-shadow: var(--at-shadow-dropdown);
  transform: translateX(5px);
  border-left-color: var(--at-primary);
}
.related-rank {
  width: 40px;
  height: 40px;
  background: var(--at-gradient-primary);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0, 149, 137, 0.3);
}
.related-rank i {
  color: var(--at-on-primary);
  font-size: 18px;
}
.related-info {
  flex: 1;
}
.related-title {
  font-size: 16px;
  color: var(--at-text-primary);
  margin-bottom: 8px;
  font-weight: 500;
  line-height: 1.4;
}
.related-meta {
  display: flex;
  gap: 15px;
  color: var(--at-text-tertiary);
  font-size: 13px;
}
.related-meta i {
  margin-right: 4px;
  color: var(--at-primary);
}
@media (max-width: 768px) {
  .article-header {
    padding: 30px 20px 20px;
  }
  .article-title {
    font-size: 24px;
  }
  .article-body {
    padding: 30px 20px;
  }
  .article-footer {
    padding: 20px;
  }
  .share-section {
    flex-direction: column;
    align-items: flex-start;
  }
  .related-item {
    flex-direction: column;
  }
}
</style>
