<template>
  <div class="my-comments-page">
    <div class="container">
      <div class="page-header">
        <h2 class="page-title">
          <i class="el-icon-chat-dot-round"></i> 我的评论
        </h2>
        <p class="page-subtitle">查看您发表的所有评论</p>
      </div>

      <div class="stats-bar" v-if="comments.length > 0">
        <span class="stat-item">
          <i class="el-icon-chat-dot-round"></i>
          共发表 <strong>{{ comments.length }}</strong> 条评论
        </span>
      </div>

      <div class="comments-container" v-loading="loading">
        <div
          v-for="comment in comments"
          :key="comment.id"
          class="comment-card"
          :class="{ 'deleted': comment.isDelete }"
        >
          <div class="comment-header">
            <div class="notice-info">
              <h3 class="notice-title" @click="viewNotice(comment.noticeId)">
                <i class="el-icon-document"></i> {{ comment.noticeTitle || '未知公告' }}
              </h3>
              <span class="notice-category" v-if="comment.categoryName">
                <i class="el-icon-folder"></i> {{ comment.categoryName }}
              </span>
            </div>
            <div class="comment-time">
              <i class="el-icon-time"></i> {{ formatDate(comment.createTime) }}
            </div>
          </div>

          <div class="comment-content">
            {{ comment.content }}
          </div>

          <div class="comment-footer">
            <div class="comment-status">
              <el-tag :type="comment.isDelete ? 'danger' : 'success'" size="small" effect="plain">
                {{ comment.isDelete ? '已删除' : '正常' }}
              </el-tag>
            </div>
            <div class="comment-actions">
              <el-button
                type="primary" size="small" plain icon="el-icon-view"
                @click="viewNotice(comment.noticeId)"
              >查看公告</el-button>
              <el-button
                v-if="!comment.isDelete"
                type="danger" size="small"  icon="el-icon-delete"
                @click="deleteComment(comment)"
              >删除评论</el-button>
            </div>
          </div>
        </div>

        <el-empty v-if="comments.length === 0 && !loading" description="暂无评论内容">
          <el-button type="primary" @click="$router.push('/home/list')">去发表评论</el-button>
        </el-empty>
      </div>
    </div>
  </div>
</template>

<script>
import { getMyCommentsWithNotice, deleteComment } from '@/api/comment'

export default {
  name: 'MyComments',
  data() {
    return {
      comments: [],
      loading: false
    }
  },
  created() {
    this.loadComments()
  },
  methods: {
    async loadComments() {
      this.loading = true
      try {
        const res = await getMyCommentsWithNotice()
        this.comments = res.data || []
      } catch (error) {
        console.error(error)
        this.$message.error('加载评论列表失败')
      } finally {
        this.loading = false
      }
    },
    viewNotice(id) {
      this.$router.push(`/home/detail/${id}`)
    },
    async deleteComment(comment) {
      try {
        await this.$confirm('确定要删除这条评论吗？', '提示', {
          confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
        })
        await deleteComment(comment.id)
        this.$message.success('评论已删除')
        this.loadComments()
      } catch (error) {
        if (error !== 'cancel') {
          console.error(error)
          this.$message.error('删除评论失败')
        }
      }
    },
    formatDate(dateStr) {
      if (!dateStr) return '--'
      const date = new Date(dateStr)
      const now = new Date()
      const diff = now - date
      if (diff < 60000) return '刚刚'
      if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
      if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
      if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`
      const y = date.getFullYear()
      const m = String(date.getMonth() + 1).padStart(2, '0')
      const d = String(date.getDate()).padStart(2, '0')
      return `${y}-${m}-${d}`
    }
  }
}
</script>

<style scoped>
.my-comments-page {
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
  font-size: 30px;
}
.page-subtitle {
  color: var(--at-text-tertiary);
  font-size: 15px;
}
.stats-bar {
  background: var(--at-bg-secondary);
  padding: 15px 20px;
  border-radius: 10px;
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
.comments-container {
  display: grid;
  gap: 20px;
  min-height: 400px;
}
.comment-card {
  background: var(--at-bg-card);
  border-radius: 12px;
  padding: 25px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border-left: 4px solid var(--at-primary);
  position: relative;
  overflow: hidden;
  border: 1px solid var(--at-bg-elevated);
}
.comment-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: linear-gradient(90deg, var(--at-primary), var(--at-primary-hover), var(--at-primary));
  opacity: 0;
  transition: opacity 0.3s;
}
.comment-card:hover::before {
  opacity: 1;
}
.comment-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--at-shadow-dropdown);
}
.comment-card.deleted {
  border-left-color: var(--at-border-subtle);
  opacity: 0.75;
}
.comment-card.deleted:hover {
  transform: none;
  box-shadow: none;
}
.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 15px;
  padding-bottom: 15px;
  border-bottom: 1px solid var(--at-bg-elevated);
}
.notice-info {
  flex: 1;
}
.notice-title {
  font-size: 18px;
  color: var(--at-text-primary);
  margin: 0 0 8px 0;
  cursor: pointer;
  transition: color 0.3s;
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
}
.notice-title:hover {
  color: var(--at-primary);
}
.notice-title i {
  color: var(--at-primary);
}
.notice-category {
  color: var(--at-text-tertiary);
  font-size: 13px;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 3px 10px;
  background: var(--at-bg-elevated);
  border-radius: 10px;
}
.comment-time {
  color: var(--at-text-tertiary);
  font-size: 13px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 4px;
}
.comment-content {
  color: var(--at-text-body);
  font-size: 15px;
  line-height: 1.8;
  margin-bottom: 15px;
  padding: 16px 18px;
  background: var(--at-bg-card);
  border-radius: 10px;
  border: 1px solid var(--at-bg-elevated);
}
.comment-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.comment-actions {
  display: flex;
  gap: 10px;
}
@media (max-width: 768px) {
  .comment-header, .comment-footer {
    flex-direction: column;
    gap: 10px;
  }
}
</style>
