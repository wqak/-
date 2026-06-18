<template>
  <div class="comment-node">
    <div class="comment-row" :style="{ marginLeft: depth * 28 + 'px' }" :class="{ 'deleted': comment.isDelete }">
      <!-- Avatar -->
      <div class="comment-avatar">
        <el-avatar
          :size="depth === 0 ? 40 : 32"
          :src="comment.avatar"
          class="user-avatar"
        >
          {{ comment.userName ? comment.userName.charAt(0).toUpperCase() : '?' }}
        </el-avatar>
      </div>

      <!-- Comment body -->
      <div class="comment-body">
        <div class="comment-header">
          <div class="user-info">
            <span class="user-name">{{ comment.userName }}</span>
            <span class="user-no">@{{ comment.userStuNo }}</span>
            <span v-if="comment.replyToUserName" class="reply-to-tag">
              <i class="el-icon-back"></i> {{ comment.replyToUserName }}
            </span>
          </div>
          <div class="comment-meta">
            <span class="time">{{ formatRelativeTime(comment.createTime) }}</span>
            <el-button
              v-if="isLoggedIn && !comment.isDelete"
              size="mini"
              type="primary"
              icon="el-icon-chat-dot-round"
              circle
              @click.stop="$emit('reply', comment)"
            ></el-button>
            <el-button
              v-if="(String(comment.userId) === userId || isAdmin) && !comment.isDelete"
              size="mini"
              type="danger"
              icon="el-icon-delete"
              circle
              @click.stop="$emit('delete', comment)"
            ></el-button>
          </div>
        </div>
        <div class="comment-content">
          <span>{{ comment.content }}</span>
        </div>
        <div v-if="comment.isDelete" class="deleted-tip">
          该评论已被管理员删除
        </div>

        <!-- Reply form -->
        <div v-if="showReplyForm" class="reply-form-wrapper">
          <div class="reply-form-header">
            <i class="el-icon-chat-dot-round"></i>
            <span>回复 <strong>@{{ comment.userName }}</strong></span>
          </div>
          <el-input
            v-model="localReplyContent"
            type="textarea"
            :rows="2"
            placeholder="输入回复内容...（最多500字）"
            maxlength="500"
            show-word-limit
            class="reply-textarea"
            ref="replyInput"
          ></el-input>
          <div class="reply-form-actions">
            <el-button size="small" @click="$emit('cancel-reply')">取消</el-button>
            <el-button size="small" type="primary" @click="handleSubmitReply" :loading="replyLoading">
              回复
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- Children -->
    <div v-if="comment.replies && comment.replies.length" class="children-container">
      <CommentNode
        v-for="(reply, index) in comment.replies"
        :key="reply.id"
        :comment="reply"
        :depth="depth + 1"
        :reply-to="replyTo"
        :reply-loading="replyLoading"
        :is-logged-in="isLoggedIn"
        :user-id="userId"
        :is-admin="isAdmin"
        @reply="$emit('reply', $event)"
        @delete="$emit('delete', $event)"
        @cancel-reply="$emit('cancel-reply')"
        @submit-reply="$emit('submit-reply', $event)"
      />
    </div>
  </div>
</template>

<script>
export default {
  name: 'CommentNode',
  props: {
    comment: {
      type: Object,
      required: true
    },
    depth: {
      type: Number,
      default: 0
    },
    replyTo: {
      type: Object,
      default: null
    },
    replyLoading: {
      type: Boolean,
      default: false
    },
    isLoggedIn: {
      type: Boolean,
      default: false
    },
    userId: {
      type: String,
      default: ''
    },
    isAdmin: {
      type: Boolean,
      default: false
    }
  },
  data() {
    return {
      localReplyContent: ''
    }
  },
  computed: {
    showReplyForm() {
      return this.replyTo && this.replyTo.id === this.comment.id
    }
  },
  watch: {
    replyTo: {
      handler(newVal) {
        if (newVal && newVal.id === this.comment.id) {
          this.localReplyContent = ''
          this.$nextTick(() => {
            const input = this.$refs.replyInput
            if (input && input.focus) {
              input.focus()
            }
          })
        }
      },
      immediate: false
    }
  },
  methods: {
    handleSubmitReply() {
      if (!this.localReplyContent.trim()) {
        this.$message.warning('请输入回复内容')
        return
      }
      if (this.localReplyContent.trim().length < 1) {
        this.$message.warning('回复内容长度1-500个字符')
        return
      }
      this.$emit('submit-reply', {
        parentId: this.comment.id,
        content: this.localReplyContent.trim()
      })
    },
    formatRelativeTime(dateStr) {
      if (!dateStr) return ''
      const now = new Date()
      const date = new Date(dateStr)
      const diff = Math.floor((now - date) / 1000)

      if (diff < 60) return '刚刚'
      if (diff < 3600) return Math.floor(diff / 60) + '分钟前'
      if (diff < 86400) return Math.floor(diff / 3600) + '小时前'
      if (diff < 2592000) return Math.floor(diff / 86400) + '天前'
      if (diff < 31536000) return Math.floor(diff / 2592000) + '个月前'

      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    }
  }
}
</script>

<style scoped>
.comment-node {
  width: 100%;
}

.comment-row {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px 0;
  transition: background-color 0.2s;
}

.comment-row:hover {
  background: var(--at-bg-elevated);
}

.comment-row.deleted {
  opacity: 0.5;
}

.comment-avatar {
  flex-shrink: 0;
}

.user-avatar {
  border: 2px solid var(--at-border-subtle);
  background: var(--at-primary);
  color: var(--at-on-primary);
  font-weight: 600;
}

.comment-body {
  flex: 1;
  min-width: 0;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
}

.user-name {
  font-weight: 600;
  color: var(--at-text-primary);
  font-size: 14px;
}

.user-no {
  font-size: 12px;
  color: var(--at-text-tertiary);
}

.reply-to-tag {
  font-size: 12px;
  color: var(--at-primary);
  background: var(--at-primary-bg);
  padding: 1px 8px;
  border-radius: 4px;
  display: inline-flex;
  align-items: center;
  gap: 2px;
}

.comment-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-shrink: 0;
}

.comment-meta .time {
  font-size: 12px;
  color: var(--at-text-tertiary);
  white-space: nowrap;
}

.comment-content {
  color: var(--at-text-body);
  line-height: 1.7;
  font-size: 15px;
  word-break: break-word;
}

.deleted-tip {
  color: var(--at-text-tertiary);
  font-size: 13px;
  font-style: italic;
  margin-top: 6px;
  padding: 6px 10px;
  background: var(--at-bg-card);
  border-radius: 6px;
}

.reply-form-wrapper {
  margin-top: 12px;
  padding: 16px;
  background: var(--at-bg-card);
  border-radius: 10px;
  border-left: 3px solid var(--at-primary);
}

.reply-form-header {
  font-size: 14px;
  color: var(--at-text-tertiary);
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.reply-form-header i {
  color: var(--at-primary);
}

.reply-textarea {
  background: var(--at-bg-elevated);
  border-radius: 6px;
}

.reply-form-actions {
  margin-top: 10px;
  display: flex;
  gap: 8px;
  justify-content: flex-end;
}

.children-container {
  position: relative;
}
</style>
