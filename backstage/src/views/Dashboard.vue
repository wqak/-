<template>
  <div class="dashboard-container">
    <!-- 加载遮罩 -->
    <div v-if="loading" class="loading-overlay">
      <i class="el-icon-loading"></i>
      <span>数据加载中...</span>
    </div>

    <template v-else>
      <div class="welcome-section">
        <h2 class="welcome-title">{{ greeting }}，{{ adminName }}</h2>
        <p class="welcome-subtitle">今天是 {{ currentDate }}，祝您工作愉快！</p>
      </div>

      <el-row :gutter="20" class="stats-cards">
        <el-col :xs="24" :sm="12" :md="6">
          <el-card shadow="hover" class="stat-card" @click.native="$router.push('/admin/notices')">
            <div class="stat-icon">
              <i class="el-icon-bell"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalNotices }}</div>
              <div class="stat-label">公告总数</div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card shadow="hover" class="stat-card" @click.native="$router.push('/admin/notices?status=1')">
            <div class="stat-icon">
              <i class="el-icon-check"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.publishedNotices }}</div>
              <div class="stat-label">已发布</div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card shadow="hover" class="stat-card" @click.native="$router.push('/admin/notices?status=0')">
            <div class="stat-icon">
              <i class="el-icon-time"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.pendingNotices }}</div>
              <div class="stat-label">草稿箱</div>
            </div>
          </el-card>
        </el-col>

        <el-col :xs="24" :sm="12" :md="6">
          <el-card shadow="hover" class="stat-card" @click.native="$router.push('/admin/users')">
            <div class="stat-icon">
              <i class="el-icon-user"></i>
            </div>
            <div class="stat-info">
              <div class="stat-value">{{ stats.totalUsers }}</div>
              <div class="stat-label">用户总数</div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" class="content-row">
        <el-col :xs="24" :md="16">
          <el-card class="recent-notices-card">
            <div slot="header" class="card-header">
              <span><i class="el-icon-document"></i> 最近公告</span>
              <el-button type="text" @click="$router.push('/admin/notices')">
                查看全部 <i class="el-icon-arrow-right"></i>
              </el-button>
            </div>
            <el-timeline v-if="recentNotices.length > 0">
              <el-timeline-item
                v-for="notice in recentNotices"
                :key="notice.id"
                :timestamp="formatDate(notice.createTime)"
                placement="top"
                :color="notice.status === 1 ? '#67c23a' : '#909399'"
              >
                <el-card shadow="hover" class="timeline-card" @click.native="viewNotice(notice.id)">
                  <div class="notice-header">
                    <h4>{{ notice.title }}</h4>
                    <el-tag :type="notice.status === 1 ? 'success' : 'info'" size="mini" effect="plain">
                      {{ notice.status === 1 ? '已发布' : '草稿' }}
                    </el-tag>
                  </div>
                  <p class="notice-content" v-if="notice.content">{{ notice.content | truncate }}</p>
                  <div class="notice-footer">
                    <span class="category"><i class="el-icon-collection"></i> {{ notice.categoryName }}</span>
                    <span class="views"><i class="el-icon-view"></i> {{ notice.viewCount || 0 }}</span>
                  </div>
                </el-card>
              </el-timeline-item>
            </el-timeline>
            <el-empty v-else description="暂无公告数据">
              <el-button type="primary" @click="$router.push('/admin/notices/create')">创建第一条公告</el-button>
            </el-empty>
          </el-card>
        </el-col>

        <el-col :xs="24" :md="8">
          <el-card class="quick-actions-card">
            <div slot="header">
              <span><i class="el-icon-s-operation"></i> 快捷操作</span>
            </div>
            <div class="quick-actions">
              <div class="quick-item" @click="$router.push('/admin/notices/create')">
                <i class="el-icon-plus"></i>
                <span>新建公告</span>
              </div>
              <div class="quick-item" @click="$router.push('/admin/categories')">
                <i class="el-icon-collection"></i>
                <span>管理分类</span>
              </div>
              <div class="quick-item" @click="$router.push('/admin/users')">
                <i class="el-icon-user"></i>
                <span>用户管理</span>
              </div>
              <div class="quick-item" @click="$router.push('/admin/comments')">
                <i class="el-icon-chat-dot-round"></i>
                <span>评论管理</span>
              </div>
            </div>
          </el-card>

          <el-card class="system-info-card" style="margin-top: 20px;">
            <div slot="header">
              <span><i class="el-icon-info"></i> 系统信息</span>
            </div>
            <div class="sys-list">
              <div class="sys-item">
                <span class="sys-label">系统版本</span>
                <span class="sys-value">v1.1.0</span>
              </div>
              <div class="sys-item">
                <span class="sys-label">当前时间</span>
                <span class="sys-value time-value">{{ currentTime }}</span>
              </div>
              <div class="sys-item">
                <span class="sys-label">运行状态</span>
                <span class="sys-value" style="color: #67c23a;">正常</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </template>
  </div>
</template>

<script>
import { getAdminNotices } from '@/api/notice'
import { getUsers } from '@/api/user'
import { useAuthStore } from '@/stores/auth'

export default {
  name: 'Dashboard',
  data() {
    return {
      stats: {
        totalNotices: 0,
        publishedNotices: 0,
        pendingNotices: 0,
        totalUsers: 0
      },
      recentNotices: [],
      loading: false,
      currentTime: '',
      timer: null,
      adminName: '管理员'
    }
  },
  computed: {
    greeting() {
      const hour = new Date().getHours()
      if (hour < 6) return '夜深了'
      if (hour < 9) return '早上好'
      if (hour < 12) return '上午好'
      if (hour < 14) return '中午好'
      if (hour < 18) return '下午好'
      return '晚上好'
    },
    currentDate() {
      const date = new Date()
      const weekDays = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六']
      return `${date.getFullYear()}年${date.getMonth() + 1}月${date.getDate()}日 ${weekDays[date.getDay()]}`
    }
  },
  filters: {
    truncate(value) {
      if (value && value.length > 80) {
        return value.substring(0, 80) + '...'
      }
      return value
    }
  },
  created() {
    const authStore = useAuthStore()
    this.adminName = authStore.currentUserName || '管理员'
    this.fetchData()
    this.updateTime()
    this.timer = setInterval(this.updateTime, 1000)
  },
  beforeDestroy() {
    if (this.timer) clearInterval(this.timer)
  },
  methods: {
    async fetchData() {
      this.loading = true
      try {
        const [noticesRes, usersRes] = await Promise.all([
          getAdminNotices(),
          getUsers({ page: 1, pageSize: 1 })
        ])

        const notices = noticesRes.data || []
        this.stats.totalNotices = notices.length
        this.stats.publishedNotices = notices.filter(n => n.status === 1).length
        this.stats.pendingNotices = notices.filter(n => n.status === 0).length
        this.stats.totalUsers = usersRes.data ? usersRes.data.length : 0

        // 最近公告（取最新5条）
        this.recentNotices = [...notices]
          .sort((a, b) => new Date(b.createTime || 0) - new Date(a.createTime || 0))
          .slice(0, 2)
      } catch (error) {
        console.error('获取数据失败:', error)
        this.$message.error('数据加载失败，请稍后重试')
      } finally {
        this.loading = false
      }
    },
    viewNotice(id) {
      this.$router.push(`/home/detail/${id}`)
    },
    formatDate(dateStr) {
      if (!dateStr) return ''
      const date = new Date(dateStr)
      const y = date.getFullYear()
      const m = String(date.getMonth() + 1).padStart(2, '0')
      const d = String(date.getDate()).padStart(2, '0')
      const h = String(date.getHours()).padStart(2, '0')
      const min = String(date.getMinutes()).padStart(2, '0')
      return `${y}-${m}-${d} ${h}:${min}`
    },
    updateTime() {
      const now = new Date()
      this.currentTime = `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}:${String(now.getSeconds()).padStart(2, '0')}`
    }
  }
}
</script>

<style scoped>
.dashboard-container {
  padding: 24px;
  min-height: calc(100vh - 70px);
  position: relative;
}
.loading-overlay {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 0;
  color: var(--at-text-muted);
  gap: 15px;
  font-size: 15px;
}
.loading-overlay i {
  font-size: 36px;
  color: var(--at-violet);
}
.welcome-section {
  margin-bottom: 30px;
  text-align: center;
}
.welcome-title {
  margin: 0 0 10px 0;
  color: var(--at-text-primary);
  font-size: 28px;
  font-weight: 600;
}
.welcome-subtitle {
  margin: 0;
  color: var(--at-text-tertiary);
  font-size: 14px;
}
.stats-cards {
  margin-bottom: 24px;
}
.stat-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  padding: 24px;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  cursor: pointer;
  border-radius: 12px;
  margin-bottom: 20px;
  border: 1px solid var(--at-bg-elevated);
  background: var(--at-bg-card);
  box-shadow: var(--at-shadow);
}
.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.5) !important;
  border-color: rgba(0, 149, 137, 0.2);
  background: var(--at-primary-bg);
}
.stat-icon {
  width: 52px;
  height: 52px;
  border-radius: 12px;
  display: flex;
  justify-content: center;
  align-items: center;
  margin-bottom: 12px;
  flex-shrink: 0;
  background: var(--at-violet-bg);
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}
.stat-icon i {
  font-size: 24px;
  color: var(--at-violet);
  transition: color 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}
.stat-card:hover .stat-icon {
  background: var(--at-primary-bg);
}
.stat-card:hover .stat-icon i {
  color: var(--at-primary);
}
.stat-info {
  flex: 1;
  width: 100%;
}
.stat-value {
  font-size: 30px;
  font-weight: 700;
  color: var(--at-text-primary);
  line-height: 1.2;
  transition: color 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}
.stat-label {
  font-size: 13px;
  color: var(--at-text-tertiary);
  margin-top: 6px;
  font-weight: 500;
  transition: color 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}
.stat-card:hover .stat-value {
  color: var(--at-primary);
}
.stat-card:hover .stat-label {
  color: var(--at-primary);
}
.content-row {
  margin-top: 24px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 16px;
  border-bottom: 1px solid var(--at-bg-elevated);
  margin-bottom: 16px;
}
.card-header span i {
  margin-right: 6px;
  color: var(--at-violet);
}
.card-header span {
  font-weight: 600;
  color: var(--at-text-primary);
  font-size: 16px;
}
.recent-notices-card,
.quick-actions-card,
.system-info-card {
  border-radius: 10px;
  transition: all 0.3s;
}
.recent-notices-card {
  height: 647px;
  overflow-y: auto;
}
.recent-notices-card::-webkit-scrollbar {
  width: 4px;
}
.recent-notices-card::-webkit-scrollbar-thumb {
  background: var(--at-bg-hover);
  border-radius: 2px;
}
.recent-notices-card:hover,
.quick-actions-card:hover,
.system-info-card:hover {
  box-shadow: var(--at-shadow-dropdown);
}
.timeline-card {
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 8px;
  border: 1px solid var(--at-bg-elevated);
  background: var(--at-bg-card);
  padding: 16px;
  margin-bottom: 12px;
}
.timeline-card:hover {
  box-shadow: var(--at-shadow-dropdown);
  transform: translateX(5px);
  border-color: var(--at-border-subtle);
}
.notice-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}
.notice-header h4 {
  margin: 0;
  color: var(--at-text-primary);
  font-size: 16px;
  font-weight: 600;
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.notice-content {
  margin: 0 0 12px 0;
  color: var(--at-text-tertiary);
  font-size: 14px;
  line-height: 1.8;
}
.notice-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 10px;
  border-top: 1px solid var(--at-bg-elevated);
}
.category, .views {
  color: var(--at-text-tertiary);
  font-size: 13px;
}
.category i, .views i {
  margin-right: 4px;
  color: var(--at-violet);
}
.quick-actions {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}
.quick-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 18px 12px;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  background: var(--at-bg-card);
  color: var(--at-text-tertiary);
  border: 1px solid var(--at-bg-elevated);
}
.quick-item:hover {
  transform: translateY(-3px);
  box-shadow: var(--at-shadow-dropdown);
  background: var(--at-primary-bg);
  color: var(--at-primary);
  border-color: rgba(0, 149, 137, 0.2);
}
.quick-item i {
  font-size: 26px;
  margin-bottom: 8px;
}
.quick-item span {
  font-size: 13px;
  font-weight: 500;
}
.sys-list {
  display: flex;
  flex-direction: column;
}
.sys-item {
  display: flex;
  align-items: center;
  padding: 14px 0;
  border-bottom: 1px solid var(--at-bg-elevated);
  transition: all 0.3s;
}
.sys-item:last-child {
  border-bottom: none;
}
.sys-label {
  font-size: 14px;
  color: var(--at-text-tertiary);
  width: 80px;
  flex-shrink: 0;
}
.sys-value {
  font-size: 14px;
  font-weight: 500;
  color: var(--at-text-primary);
}
.time-value {
  font-family: 'Consolas', 'Courier New', monospace;
  color: var(--at-violet);
}
@media (max-width: 768px) {
  .welcome-section {
    padding: 16px 0;
  }
  .dashboard-container {
    padding: 0;
  }
  .content-row {
    margin-top: 16px;
  }
}
</style>
