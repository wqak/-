<template>
  <div class="notifications-page">
    <div class="container">
      <!-- 页面标题 -->
      <div class="page-header">
        <h2 class="page-title">
          <i class="el-icon-bell"></i> 消息通知
        </h2>
        <p class="page-subtitle">查看系统消息和通知</p>
      </div>

      <!-- 操作栏 -->
      <div class="action-bar">
        <el-button
          type="primary"
          size="small"
          icon="el-icon-check"
          :disabled="unreadCount === 0"
          @click="handleMarkAllRead"
        >
          全部标记为已读
        </el-button>
        <el-button
          type="danger"
          size="small"
          icon="el-icon-delete"
          :disabled="notifications.length === 0"
          @click="handleClearAll"
        >
          清空所有消息
        </el-button>
        <el-button
          size="small"
          icon="el-icon-refresh"
          @click="loadNotifications"
        >
          刷新
        </el-button>
      </div>

      <!-- 统计信息 -->
      <div class="stats-bar" v-if="notifications.length > 0">
        <span class="stat-item">
          <i class="el-icon-message"></i>
          共 <strong>{{ notifications.totalCount }}</strong> 条消息
        </span>
        <span class="stat-item unread-count" v-if="unreadCount > 0">
          <i class="el-icon-bell"></i>
          未读 <strong>{{ unreadCount }}</strong> 条
        </span>
      </div>

      <!-- 消息列表 -->
      <div class="notifications-container" v-loading="loading">
        <div
          v-for="notification in pagedNotifications"
          :key="notification.id"
          class="notification-card"
          :class="{ 'unread': !notification.isRead, 'clickable': notification.relatedId }"
          @click="handleNotificationClick(notification)"
        >
          <div class="notification-icon">
            <i :class="getNotificationIcon(notification.type)"></i>
          </div>
          <div class="notification-content">
            <div class="notification-header">
              <h3 class="notification-title">
                {{ notification.title }}
                <el-tag v-if="!notification.isRead" type="danger" size="mini" effect="dark">未读</el-tag>
              </h3>
              <span class="notification-time">{{ formatTime(notification.createTime) }}</span>
            </div>
            <p class="notification-message">{{ notification.content }}</p>
            <div class="notification-footer" v-if="notification.relatedId">
              <el-button
                type="text"
                size="small"
                @click.stop="goToNotice(notification.relatedId)"
              >
                查看详情 <i class="el-icon-arrow-right"></i>
              </el-button>
            </div>
          </div>
          <div class="notification-actions">
            <el-button
              v-if="!notification.isRead"
              type="text"
              size="small"
              @click.stop="handleMarkRead(notification)"
            >
              标记已读
            </el-button>
            <el-button
              type="text"
              size="small"
              icon="el-icon-delete"
              @click.stop="handleDelete(notification)"
            >
              删除
            </el-button>
          </div>
        </div>

        <!-- 分页 -->
        <el-pagination
          v-if="pagination.total > pagination.pageSize"
          @current-change="handleCurrentChange"
          :current-page="pagination.page"
          :page-size="pagination.pageSize"
          layout="prev, pager, next, total"
          :total="pagination.total"
          style="margin-top: 20px; text-align: center;"
        ></el-pagination>

        <!-- 空状态 -->
        <el-empty
          v-if="notifications.length === 0 && !loading"
          description="暂无消息通知"
        >
          <p style="color: #909399; margin-top: 10px;">当有系统消息时会在这里显示</p>
        </el-empty>
      </div>
    </div>
  </div>
</template>

<script>
import { getNotifications, markAsRead, markAllRead, deleteNotification, clearNotifications } from '@/api/notification'

export default {
  name: 'Notifications',
  data() {
    return {
      notifications: [],
      loading: false,
      totalCount: 0,
      pagination: {
        page: 1,
        pageSize: 10,
        total: 0
      }
    }
  },
  computed: {
    unreadCount() {
      return this.notifications.filter(n => !n.isRead).length
    },
    pagedNotifications() {
      const start = (this.pagination.page - 1) * this.pagination.pageSize
      const end = start + this.pagination.pageSize
      return this.notifications.slice(start, end)
    }
  },
  created() {
    this.loadNotifications()
  },
  methods: {
    async loadNotifications() {
      this.loading = true
      try {
        const res = await getNotifications()
        this.notifications = res.data || []
        this.totalCount = this.notifications.length
        this.pagination.total = this.notifications.length
        this.pagination.page = 1
      } catch (error) {
        console.error(error)
        this.$message.error('加载通知失败')
      } finally {
        this.loading = false
      }
    },
    formatTime(time) {
      if (!time) return ''
      const date = new Date(time)
      const now = new Date()
      const diff = now - date
      const minutes = Math.floor(diff / 60000)
      const hours = Math.floor(diff / 3600000)
      const days = Math.floor(diff / 86400000)
      if (minutes < 1) return '刚刚'
      if (minutes < 60) return `${minutes}分钟前`
      if (hours < 24) return `${hours}小时前`
      if (days < 7) return `${days}天前`
      const y = date.getFullYear()
      const m = String(date.getMonth() + 1).padStart(2, '0')
      const d = String(date.getDate()).padStart(2, '0')
      const h = String(date.getHours()).padStart(2, '0')
      const mi = String(date.getMinutes()).padStart(2, '0')
      return `${y}-${m}-${d} ${h}:${mi}`
    },
    getNotificationIcon(type) {
      const icons = {
        system: 'el-icon-setting',
        notice: 'el-icon-bell',
        comment: 'el-icon-chat-dot-round',
        remind: 'el-icon-warning'
      }
      return icons[type] || 'el-icon-message'
    },
    async handleMarkRead(notification) {
      try {
        await markAsRead(notification.id)
        notification.isRead = 1
      } catch (error) {
        this.$message.error('操作失败')
      }
    },
    async handleMarkAllRead() {
      try {
        await markAllRead()
        this.notifications.forEach(n => { n.isRead = 1 })
        this.$message.success('已全部标记为已读')
      } catch (error) {
        this.$message.error('操作失败')
      }
    },
    async handleDelete(notification) {
      try {
        await this.$confirm('确定要删除这条消息吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteNotification(notification.id)
        const index = this.notifications.findIndex(n => n.id === notification.id)
        if (index > -1) {
          this.notifications.splice(index, 1)
          this.totalCount = this.notifications.length
          this.pagination.total = this.notifications.length
        }
        this.$message.success('已删除')
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('删除失败')
        }
      }
    },
    async handleClearAll() {
      try {
        await this.$confirm('确定要清空所有消息吗？此操作不可恢复！', '警告', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await clearNotifications()
        this.notifications = []
        this.totalCount = 0
        this.pagination.total = 0
        this.$message.success('已清空所有消息')
      } catch (error) {
        if (error !== 'cancel') {
          this.$message.error('操作失败')
        }
      }
    },
    handleNotificationClick(notification) {
      if (notification.relatedId) {
        if (!notification.isRead) {
          this.handleMarkRead(notification)
        }
        this.$router.push(`/home/detail/${notification.relatedId}`)
      }
    },
    goToNotice(noticeId) {
      if (noticeId) {
        this.$router.push(`/home/detail/${noticeId}`)
      }
    },
    handleCurrentChange(val) {
      this.pagination.page = val
    }
  }
}
</script>

<style scoped>
.notifications-page {
  padding: 40px 20px;
  min-height: calc(100vh - 70px);
  background: var(--at-bg-primary);
}
.container {
  max-width: 900px;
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
.action-bar {
  background: var(--at-bg-secondary);
  padding: 15px 20px;
  border-radius: 8px;
  margin-bottom: 20px;
  display: flex;
  gap: 10px;
  border: 1px solid var(--at-bg-elevated);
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
.unread-count strong {
  color: var(--at-primary);
}
.unread-count i {
  color: var(--at-primary);
}
.notifications-container {
  display: grid;
  gap: 15px;
  min-height: 400px;
}
.notification-card {
  background: var(--at-bg-card);
  border-radius: 12px;
  padding: 20px;
  transition: all 0.3s;
  display: flex;
  gap: 15px;
  border-left: 4px solid transparent;
  border: 1px solid var(--at-bg-elevated);
}
.notification-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--at-shadow-dropdown);
}
.notification-card.clickable {
  cursor: pointer;
}
.notification-card.unread {
  border-left-color: var(--at-primary);
  background: var(--at-bg-card);
}
.notification-icon {
  width: 50px;
  height: 50px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  font-size: 24px;
}
.notification-card.unread .notification-icon {
  background: rgba(0, 149, 137, 0.2);
  color: var(--at-primary);
}
.notification-card:not(.unread) .notification-icon {
  background: var(--at-bg-elevated);
  color: var(--at-text-muted);
}
.notification-content {
  flex: 1;
}
.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
  gap: 10px;
}
.notification-title {
  font-size: 16px;
  color: var(--at-text-primary);
  margin: 0;
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 8px;
}
.notification-time {
  color: var(--at-text-tertiary);
  font-size: 13px;
  flex-shrink: 0;
  white-space: nowrap;
}
.notification-message {
  color: var(--at-text-tertiary);
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 10px;
}
.notification-footer {
  margin-top: 10px;
}
.notification-actions {
  display: flex;
  flex-direction: column;
  gap: 5px;
  flex-shrink: 0;
}
@media (max-width: 768px) {
  .notification-card {
    flex-direction: column;
  }
  .notification-actions {
    flex-direction: row;
    justify-content: flex-end;
  }
  .stats-bar {
    flex-direction: column;
    gap: 10px;
  }
}
</style>
