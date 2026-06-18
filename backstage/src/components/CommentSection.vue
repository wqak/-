<template>
  <div class="comment-container">
    <!-- 发表评论（一级） -->
    <div class="comment-form-wrapper">
      <div class="comment-form-header">
        <i class="el-icon-edit"></i>
        <span>发表评论</span>
      </div>
      <div v-if="isLoggedIn">
        <el-input
          v-model="commentContent"
          type="textarea"
          :rows="3"
          placeholder="分享你的想法...（最多500字）"
          maxlength="500"
          show-word-limit
          class="comment-textarea"
          name="comment"
        ></el-input>
        <div class="form-actions">
          <span class="form-tip"><i class="el-icon-info"></i> 请遵守社区规范，文明发言</span>
          <div class="form-buttons">
            <el-button @click="cancelComment">取消</el-button>
            <el-button type="primary" @click="handleSubmitComment" :loading="submitLoading">
              发表评论
            </el-button>
          </div>
        </div>
      </div>
      <div v-else class="login-tip">
        <i class="el-icon-warning-outline"></i>
        <span>登录后才能发表评论</span>
        <el-button type="primary" size="small" @click="$router.push('/login')">立即登录</el-button>
        <el-button size="small" @click="$router.push('/register')">免费注册</el-button>
      </div>
    </div>

    <!-- 评论列表 -->
    <div class="comments-section">
      <div class="comments-header">
        <h4><i class="el-icon-chat-dot-round"></i> 全部评论</h4>
        <span class="comments-count">{{ comments.length }} 条评论</span>
      </div>

      <div v-if="loading" class="loading-tip">
        <i class="el-icon-loading"></i> 加载中...
      </div>

      <div v-else-if="comments.length === 0" class="empty-tip">
        <el-empty description="暂无评论，来发表第一条评论吧"></el-empty>
      </div>

      <div v-else class="comment-tree">
        <CommentNode
          v-for="comment in comments"
          :key="comment.id"
          :comment="comment"
          :depth="0"
          :reply-to="replyTo"
          :reply-loading="replyLoading"
          :is-logged-in="isLoggedIn"
          :user-id="userId"
          :is-admin="isAdmin"
          @reply="handleReply"
          @delete="handleDelete"
          @cancel-reply="cancelReply"
          @submit-reply="handleSubmitReply"
        />
      </div>
    </div>
  </div>
</div>
</template>

<script>
import { getComments, createComment, deleteComment } from '@/api/comment'
import { useAuthStore } from '@/stores/auth'
import CommentNode from '@/components/CommentNode.vue'

export default {
  name: 'CommentSection',
  components: {
    CommentNode
  },
  props: {
    noticeId: {
      type: Number,
      required: true
    }
  },
  data() {
    return {
      commentContent: '',
      comments: [],
      submitLoading: false,
      loading: false,
      replyTo: null,
      replyLoading: false
    }
  },
  computed: {
    authStore() {
      return useAuthStore()
    },
    isLoggedIn() {
      return useAuthStore().isLoggedIn
    },
    isAdmin() {
      return useAuthStore().isAdmin
    },
    userId() {
      return useAuthStore().userId
    },
    currentUser() {
      return useAuthStore().currentUser
    },
    userRole() {
      return useAuthStore().userRole
    },
    currentUserName() {
      return useAuthStore().currentUserName
    }
  },
  created() {
    this.fetchComments()
  },
  watch: {
    noticeId: {
      handler() {
        // 切换公告时重置并重新加载评论
        this.comments = []
        this.fetchComments()
      }
    }
  },
  methods: {
    async fetchComments() {
      this.loading = true
      try {
        const res = await getComments(this.noticeId)
        const rawComments = res.data || []
        const rootComments = []
        const map = {}
        rawComments.forEach(c => {
          map[c.id] = c
          c.replies = []
        })
        rawComments.forEach(c => {
          if (c.parentId && map[c.parentId]) {
            map[c.parentId].replies.push(c)
          } else {
            rootComments.push(c)
          }
        })
        this.comments = rootComments
      } catch (error) {
        console.error(error)
      } finally {
        this.loading = false
      }
    },
    handleReply(comment) {
      this.replyTo = comment
    },
    cancelReply() {
      this.replyTo = null
    },
    async handleSubmitReply(payload) {
      if (!this.isLoggedIn) {
        this.$message.warning('请先登录后再发表回复')
        this.$router.push('/login')
        return
      }
      if (!payload || !payload.content) {
        this.$message.warning('请输入回复内容')
        return
      }
      if (payload.content.trim().length < 2) {
        this.$message.warning('回复内容至少2个字符')
        return
      }

      this.replyLoading = true
      try {
        await createComment({
          noticeId: this.noticeId,
          content: payload.content,
          parentId: payload.parentId
        })
        this.$message.success('回复成功！')
        this.replyTo = null
        this.fetchComments()
      } catch (error) {
        console.error(error)
        this.$message.error('回复失败，请重试')
      } finally {
        this.replyLoading = false
      }
    },
    async handleSubmitComment() {
      if (!this.isLoggedIn) {
        this.$message.warning('请先登录后再发表评论')
        this.$router.push('/login')
        return
      }

      if (!this.commentContent.trim()) {
        this.$message.warning('请输入评论内容')
        return
      }

      if (this.commentContent.trim().length < 1) {
        this.$message.warning('评论内容长度1-500个字符')
        return
      }

      this.submitLoading = true
      try {
        await createComment({
          noticeId: this.noticeId,
          content: this.commentContent
        })
        this.$message.success('评论发表成功！')
        this.commentContent = ''
        this.fetchComments()
      } catch (error) {
        console.error(error)
        this.$message.error('评论发表失败，请重试')
      } finally {
        this.submitLoading = false
      }
    },

    cancelComment() {
      this.commentContent = ''
    },

    async handleDelete(comment) {
      try {
        await this.$confirm('确定要删除这条评论吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteComment(comment.id)
        this.$message.success('评论已删除')
        this.fetchComments()
      } catch (error) {
        if (error !== 'cancel') {
          console.error(error)
        }
      }
    }
  }
}
</script>

<style scoped>
.comment-container {
  padding: 30px 40px;
}

/* Comment form */
.comment-form-wrapper {
  background: var(--at-bg-card);
  padding: 24px;
  border-radius: 12px;
  position: relative;
  border-left: 4px solid var(--at-primary);
  margin-bottom: 30px;
}

.comment-form-header {
  font-size: 18px;
  font-weight: 600;
  color: var(--at-text-primary);
  margin-bottom: 16px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.comment-form-header i {
  color: var(--at-primary);
}

.comment-textarea {
  background: var(--at-bg-elevated);
  border-radius: 8px;
}

.form-actions {
  margin-top: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.form-tip {
  font-size: 12px;
  color: var(--at-text-tertiary);
  display: flex;
  align-items: center;
  gap: 4px;
}

.form-buttons {
  display: flex;
  gap: 10px;
}

.login-tip {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  background: var(--at-primary-bg);
  border-radius: 8px;
  color: var(--at-primary);
  font-size: 14px;
  flex-wrap: wrap;
  border: 1px solid rgba(0, 149, 137, 0.15);
}

.login-tip i {
  font-size: 20px;
}

/* Comments section */
.comments-section {
  margin-top: 10px;
}

.comments-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid var(--at-bg-elevated);
}

.comments-header h4 {
  margin: 0;
  color: var(--at-text-primary);
  font-size: 18px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.comments-header h4 i {
  color: var(--at-primary);
}

.comments-count {
  color: var(--at-text-tertiary);
  font-size: 14px;
}

.loading-tip {
  text-align: center;
  padding: 40px 0;
  color: var(--at-text-tertiary);
  font-size: 14px;
}

.empty-tip {
  padding: 20px 0;
}

.comment-tree {
  margin-top: 8px;
}
</style>
