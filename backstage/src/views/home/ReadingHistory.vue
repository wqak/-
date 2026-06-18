<template>
  <div class="reading-history-page">
    <div class="container">
      <div class="page-header">
        <h2 class="page-title">
          <i class="el-icon-time"></i> 阅读历史
        </h2>
        <p class="page-subtitle">记录您浏览过的公告</p>
      </div>

      <div class="stats-bar" v-if="historyList.length > 0">
        <span class="stat-item">
          <i class="el-icon-document-copy"></i>
          共 <strong>{{ historyList.length }}</strong> 条记录
        </span>
        <el-button type="danger" size="small"  icon="el-icon-delete" @click="clearHistory">
          清空全部
        </el-button>
      </div>

      <div class="history-container" v-loading="loading">
        <el-empty v-if="historyList.length === 0" description="暂无阅读记录">
          <el-button type="primary" @click="$router.push('/home/list')">去浏览公告</el-button>
        </el-empty>

        <div v-else class="history-list">
          <div
            v-for="(item, index) in historyList"
            :key="index"
            class="history-card"
            @click="viewNotice(item.noticeId)"
          >
            <div class="history-content">
              <h4 class="notice-title">{{ item.title }}</h4>
              <div class="notice-meta">
                <el-tag size="mini" type="" v-if="item.categoryName">{{ item.categoryName }}</el-tag>
                <span class="meta-item">
                  <i class="el-icon-time"></i> {{ formatReadTime(item.readTime) }}
                </span>
                <span class="meta-item">
                  <i class="el-icon-view"></i> {{ item.viewCount || 0 }} 次浏览
                </span>
              </div>
            </div>
            <div class="history-actions">
              <el-button
                size="mini"
                type="text"
                icon="el-icon-close"
                @click.stop="removeHistory(index)"
              >移除</el-button>
            </div>
          </div>
        </div>

        <el-alert
          v-if="historyList.length > 0"
          title="温馨提示"
          type="info"
          :closable="false"
          show-icon
          style="margin-top: 20px; border-radius: 8px;"
        >
          <p>• 最多保留最近50条阅读记录</p>
          <p>• 点击记录可查看公告详情</p>
          <p>• 阅读历史仅保存在当前浏览器中</p>
        </el-alert>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  name: 'ReadingHistory',
  data() {
    return {
      historyList: [],
      loading: false
    }
  },
  created() {
    this.loadHistory()
  },
  methods: {
    loadHistory() {
      this.loading = true
      const currentUser = localStorage.getItem('currentUser')
      if (!currentUser) {
        this.historyList = []
        this.loading = false
        return
      }
      const history = JSON.parse(localStorage.getItem(`readingHistory_${currentUser}`) || '[]')
      this.historyList = history
      this.loading = false
    },
    viewNotice(noticeId) {
      this.$router.push(`/home/detail/${noticeId}`)
    },
    removeHistory(index) {
      this.$confirm('确定要删除这条阅读记录吗？', '提示', {
        confirmButtonText: '确定', cancelButtonText: '取消', type: 'warning'
      }).then(() => {
        this.historyList.splice(index, 1)
        this.saveHistory()
        this.$message.success('删除成功')
      }).catch(() => {})
    },
    clearHistory() {
      this.$confirm('确定要清空所有阅读历史吗？此操作不可恢复。', '警告', {
        confirmButtonText: '确定清空', cancelButtonText: '取消', type: 'error'
      }).then(() => {
        this.historyList = []
        this.saveHistory()
        this.$message.success('已清空所有阅读历史')
      }).catch(() => {})
    },
    saveHistory() {
      const currentUser = localStorage.getItem('currentUser')
      if (currentUser) {
        localStorage.setItem(`readingHistory_${currentUser}`, JSON.stringify(this.historyList))
      }
    },
    formatReadTime(timeStr) {
      const date = new Date(timeStr)
      const now = new Date()
      const diff = now - date
      if (diff < 60000) return '刚刚'
      if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
      if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
      if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`
      return date.toLocaleDateString('zh-CN')
    }
  }
}
</script>

<style scoped>
.reading-history-page {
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
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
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
.history-container {
  min-height: 300px;
}
.history-list {
  display: grid;
  gap: 15px;
}
.history-card {
  background: var(--at-bg-card);
  border-radius: 12px;
  padding: 20px 24px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-left: 4px solid var(--at-primary);
  border: 1px solid var(--at-bg-elevated);
}
.history-card:hover {
  transform: translateX(6px);
  box-shadow: var(--at-shadow-dropdown);
}
.history-content {
  flex: 1;
  min-width: 0;
}
.notice-title {
  margin: 0 0 10px 0;
  font-size: 16px;
  color: var(--at-text-primary);
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.notice-meta {
  display: flex;
  align-items: center;
  gap: 15px;
  font-size: 13px;
  color: var(--at-text-tertiary);
  flex-wrap: wrap;
}
.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}
.meta-item i {
  color: var(--at-primary);
}
.history-actions {
  flex-shrink: 0;
  margin-left: 15px;
}
@media (max-width: 768px) {
  .history-card {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  .history-actions {
    margin-left: 0;
    align-self: flex-end;
  }
}
</style>
