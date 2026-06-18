<template>
  <div class="feedback-page">
    <div class="container">
      <!-- 页面标题 -->
      <div class="page-header">
        <h2 class="page-title">
          <i class="el-icon-edit-outline"></i> 意见反馈
        </h2>
        <p class="page-subtitle">您的建议是我们进步的动力</p>
      </div>

      <!-- 反馈表单 -->
      <el-card class="feedback-card">
        <div slot="header" class="card-header">
          <span><i class="el-icon-s-promotion"></i> 提交反馈</span>
        </div>

        <el-form 
          :model="feedbackForm" 
          :rules="feedbackRules" 
          ref="feedbackForm"
          label-width="100px"
        >
          <el-form-item label="反馈类型" prop="type">
            <el-select v-model="feedbackForm.type" placeholder="请选择反馈类型" style="width: 100%;">
              <el-option label="功能建议" value="suggestion"></el-option>
              <el-option label="问题报告" value="bug"></el-option>
              <el-option label="内容错误" value="content"></el-option>
              <el-option label="其他" value="other"></el-option>
            </el-select>
          </el-form-item>

          <el-form-item label="反馈标题" prop="title">
            <el-input 
              v-model="feedbackForm.title" 
              placeholder="请简要描述您的问题或建议"
              maxlength="50"
              show-word-limit
            ></el-input>
          </el-form-item>

          <el-form-item label="详细描述" prop="description">
            <el-input
              v-model="feedbackForm.description"
              type="textarea"
              :rows="6"
              placeholder="请详细描述您遇到的问题或建议，越详细越好..."
              maxlength="1000"
              show-word-limit
            ></el-input>
          </el-form-item>

          <el-form-item label="联系方式">
            <el-input 
              v-model="feedbackForm.contact" 
              placeholder="选填，方便我们联系您（邮箱或手机号）"
              maxlength="50"
            ></el-input>
          </el-form-item>

          <el-form-item label="相关截图">
            <el-upload
              class="upload-demo"
              action="#"
              :auto-upload="false"
              :on-change="handleFileChange"
              :file-list="fileList"
              :limit="3"
              list-type="picture-card"
              accept="image/*"
            >
              <i class="el-icon-plus"></i>
              <div slot="tip" class="el-upload__tip">
                最多上传3张图片，支持JPG/PNG格式，单张不超过2MB
              </div>
            </el-upload>
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="submitFeedback" :loading="submitLoading">
              <i class="el-icon-s-promotion"></i> 提交反馈
            </el-button>
            <el-button @click="resetForm">
              <i class="el-icon-refresh"></i> 重置
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <!-- 我的反馈历史 -->
      <el-card class="history-card" v-if="feedbackHistory.length > 0">
        <div slot="header" class="card-header">
          <span><i class="el-icon-time"></i> 我的反馈历史</span>
          <el-tag size="small" type="info">{{ feedbackHistory.length }} 条</el-tag>
        </div>

        <div class="feedback-list">
          <div 
            v-for="item in feedbackHistory" 
            :key="item.id"
            class="feedback-item"
          >
            <div class="feedback-header">
              <div class="feedback-info">
                <h4 class="feedback-title">{{ item.title }}</h4>
                <el-tag :type="getTypeTag(item.type)" size="small">
                  {{ getTypeText(item.type) }}
                </el-tag>
                <el-tag :type="getStatusTag(item.status)" size="small">
                  {{ getStatusText(item.status) }}
                </el-tag>
              </div>
              <span class="feedback-time">{{ item.time }}</span>
            </div>
            <p class="feedback-description">{{ item.description }}</p>
            <div class="feedback-footer" v-if="item.reply">
              <div class="reply-section">
                <strong>管理员回复：</strong>
                <p>{{ item.reply }}</p>
              </div>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 常见问题 -->
      <el-card class="faq-card">
        <div slot="header" class="card-header">
          <span><i class="el-icon-question"></i> 常见问题</span>
        </div>

        <el-collapse>
          <el-collapse-item title="如何修改密码？">
            <p>您可以点击顶部导航栏的用户头像，选择"个人中心"，然后在个人中心页面中找到"修改密码"功能。</p>
          </el-collapse-item>
          <el-collapse-item title="如何收藏公告？">
            <p>在公告详情页面的底部，点击"收藏"按钮即可将公告加入收藏夹。您可以在个人中心的"我的收藏"中查看。</p>
          </el-collapse-item>
          <el-collapse-item title="为什么无法发表评论？">
            <p>发表评论需要先登录账号。如果您还没有账号，可以点击"注册"按钮进行免费注册。</p>
          </el-collapse-item>
          <el-collapse-item title="如何成为管理员？">
            <p>学生用户可以通过个人中心页面的"管理员权限升级"功能，输入邀请码升级为管理员。默认邀请码为：ADMIN2024</p>
          </el-collapse-item>
          <el-collapse-item title="忘记密码怎么办？">
            <p>目前系统暂不支持密码找回功能。如忘记密码，请联系系统管理员重置密码。</p>
          </el-collapse-item>
        </el-collapse>
      </el-card>
    </div>
  </div>
</template>

<script>
export default {
  name: 'Feedback',
  data() {
    return {
      feedbackForm: {
        type: '',
        title: '',
        description: '',
        contact: ''
      },
      feedbackRules: {
        type: [
          { required: true, message: '请选择反馈类型', trigger: 'change' }
        ],
        title: [
          { required: true, message: '请输入反馈标题', trigger: 'blur' },
          { min: 5, max: 50, message: '标题长度在5-50个字符之间', trigger: 'blur' }
        ],
        description: [
          { required: true, message: '请输入详细描述', trigger: 'blur' },
          { min: 10, max: 1000, message: '描述长度在10-1000个字符之间', trigger: 'blur' }
        ]
      },
      fileList: [],
      submitLoading: false,
      feedbackHistory: [],
      currentUser: ''
    }
  },
  created() {
    this.currentUser = localStorage.getItem('currentUser') || ''
    this.loadFeedbackHistory()
  },
  methods: {
    handleFileChange(file, fileList) {
      // 验证文件大小
      const isLt2M = file.size / 1024 / 1024 < 2
      if (!isLt2M) {
        this.$message.error('图片大小不能超过2MB!')
        fileList.pop()
        return
      }
      this.fileList = fileList
    },
    submitFeedback() {
      this.$refs.feedbackForm.validate(async (valid) => {
        if (valid) {
          this.submitLoading = true
          
          try {
            // 模拟提交反馈
            await new Promise(resolve => setTimeout(resolve, 1000))
            
            const feedback = {
              id: Date.now(),
              ...this.feedbackForm,
              time: new Date().toLocaleString('zh-CN', { hour12: false }).replace(/\//g, '-'),
              status: 0, // 0: 待处理, 1: 已处理, 2: 已关闭
              reply: null
            }
            
            // 保存到localStorage
            const history = JSON.parse(localStorage.getItem(`feedback_${this.currentUser}`) || '[]')
            history.unshift(feedback)
            localStorage.setItem(`feedback_${this.currentUser}`, JSON.stringify(history))
            
            this.$message.success('反馈提交成功！我们会尽快处理您的反馈。')
            this.resetForm()
            this.loadFeedbackHistory()
          } catch (error) {
            console.error(error)
            this.$message.error('提交失败，请重试')
          } finally {
            this.submitLoading = false
          }
        }
      })
    },
    resetForm() {
      this.$refs.feedbackForm.resetFields()
      this.fileList = []
    },
    loadFeedbackHistory() {
      const history = JSON.parse(localStorage.getItem(`feedback_${this.currentUser}`) || '[]')
      this.feedbackHistory = history
    },
    getTypeTag(type) {
      const tags = {
        suggestion: 'success',
        bug: 'danger',
        content: 'warning',
        other: 'info'
      }
      return tags[type] || 'info'
    },
    getTypeText(type) {
      const texts = {
        suggestion: '功能建议',
        bug: '问题报告',
        content: '内容错误',
        other: '其他'
      }
      return texts[type] || '其他'
    },
    getStatusTag(status) {
      const tags = {
        0: 'warning',
        1: 'success',
        2: 'info'
      }
      return tags[status] || 'info'
    },
    getStatusText(status) {
      const texts = {
        0: '待处理',
        1: '已处理',
        2: '已关闭'
      }
      return texts[status] || '未知'
    }
  }
}
</script>

<style scoped>
.feedback-page {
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
.feedback-card,
.history-card,
.faq-card {
  margin-bottom: 30px;
  border-radius: 12px;
}
.card-header {
  font-size: 18px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: space-between;
  color: var(--at-text-primary);
}
.card-header span {
  display: flex;
  align-items: center;
  gap: 8px;
}
.card-header span i {
  color: var(--at-primary);
}
.upload-demo {
  width: 100%;
}
.el-upload__tip {
  color: var(--at-text-tertiary);
  font-size: 12px;
  margin-top: 10px;
}
.feedback-list {
  display: grid;
  gap: 15px;
}
.feedback-item {
  padding: 20px;
  background: var(--at-bg-card);
  border-radius: 8px;
  transition: all 0.3s;
  border: 1px solid var(--at-bg-elevated);
}
.feedback-item:hover {
  background: var(--at-bg-card);
}
.feedback-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}
.feedback-info {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}
.feedback-title {
  font-size: 16px;
  color: var(--at-text-primary);
  margin: 0;
  font-weight: 600;
}
.feedback-time {
  color: var(--at-text-tertiary);
  font-size: 13px;
}
.feedback-description {
  color: var(--at-text-tertiary);
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 12px;
}
.feedback-footer {
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px solid var(--at-bg-elevated);
}
.reply-section {
  background: var(--at-bg-card);
  padding: 15px;
  border-radius: 6px;
  border-left: 3px solid var(--at-primary);
}
.reply-section strong {
  color: var(--at-primary);
  display: block;
  margin-bottom: 8px;
}
.reply-section p {
  margin: 0;
  color: var(--at-text-tertiary);
  line-height: 1.6;
}
::v-deep .el-collapse-item__header {
  font-weight: 500;
  color: #303133;
}
::v-deep .el-collapse-item__content {
  padding: 15px 20px;
  color: #606266;
  line-height: 1.8;
}
@media (max-width: 768px) {
  .feedback-header {
    flex-direction: column;
    gap: 10px;
  }
  .feedback-info {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
