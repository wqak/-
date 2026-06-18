<template>
  <div class="profile-container">
    <!-- 快捷导航 -->
    <el-card class="quick-nav-card" shadow="hover">
      <div class="quick-nav-grid">
        <div class="nav-item" @click="$router.push('/user/favorites')">
          <i class="el-icon-star-off"></i>
          <span>我的收藏</span>
        </div>
        <div class="nav-item" @click="$router.push('/user/comments')">
          <i class="el-icon-chat-dot-round"></i>
          <span>我的评论</span>
        </div>
        <div class="nav-item" @click="$router.push('/user/notifications')">
          <i class="el-icon-bell"></i>
          <span>消息通知</span>
          <el-badge v-if="unreadCount > 0" :value="unreadCount" class="badge"></el-badge>
        </div>
        <div class="nav-item" @click="$router.push('/user/history')">
          <i class="el-icon-time"></i>
          <span>阅读历史</span>
        </div>
        <div class="nav-item" @click="$router.push('/user/subscriptions')">
          <i class="el-icon-bell"></i>
          <span>公告订阅</span>
        </div>
        <div class="nav-item" @click="$router.push('/user/feedback')">
          <i class="el-icon-edit-outline"></i>
          <span>意见反馈</span>
        </div>
        <div class="nav-item" @click="$router.push('/user/help')">
          <i class="el-icon-info"></i>
          <span>帮助中心</span>
        </div>
      </div>
    </el-card>

    <el-card class="profile-card">
      <div slot="header" class="card-header">
        <span><i class="el-icon-user-solid"></i> 个人中心</span>
      </div>

      <!-- 用户信息 -->
      <div class="user-info-section" v-loading="loading">
        <div class="avatar-section">
          <div class="avatar-wrapper">
            <el-avatar :size="120" :src="userInfo.avatar || defaultAvatar" fit="cover">
              <i class="el-icon-user"></i>
            </el-avatar>
            <div class="avatar-overlay" @click="showAvatarDialog = true">
              <i class="el-icon-camera"></i>
              <span>更换头像</span>
            </div>
          </div>
          <div class="user-basic-info">
            <h2 class="user-name">{{ userInfo.name }}</h2>
            <p class="user-role">
              <el-tag :type="getRoleType(userInfo.role)" size="medium" effect="dark">
                <i :class="getRoleIcon(userInfo.role)"></i>
                {{ getRoleText(userInfo.role) }}
              </el-tag>
            </p>
          </div>
        </div>

        <el-descriptions :column="2" border class="user-descriptions">
          <el-descriptions-item label="账号">
            <i class="el-icon-postcard"></i> {{ userInfo.stuNo }}
          </el-descriptions-item>
          <el-descriptions-item label="姓名">
            <template v-if="editingName">
              <el-input
                v-model="editNameForm.name"
                size="small"
                style="width: 180px"
                maxlength="20"
                @keyup.enter.native="confirmEditName"
              />
              <el-button type="primary" size="mini" @click="confirmEditName" style="margin-left: 8px">保存</el-button>
              <el-button size="mini" @click="cancelEditName">取消</el-button>
            </template>
            <template v-else>
              <i class="el-icon-user"></i> {{ userInfo.name }}
              <el-button type="text" size="small" @click="startEditName" style="margin-left: 8px">
                <i class="el-icon-edit"></i>
              </el-button>
            </template>
          </el-descriptions-item>
          <el-descriptions-item label="角色">
            <el-tag :type="getRoleType(userInfo.role)" size="medium" effect="dark">
              <i :class="getRoleIcon(userInfo.role)"></i>
              {{ getRoleText(userInfo.role) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="注册时间">
            <i class="el-icon-time"></i> {{ userInfo.createTime }}
          </el-descriptions-item>
          <el-descriptions-item label="账号状态">
            <el-tag :type="userInfo.status === 1 ? 'success' : 'danger'" effect="dark">
              {{ userInfo.status === 1 ? '正常' : '已禁用' }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="权限说明" :span="2">
            <i class="el-icon-info"></i> {{ getPermissionDesc(userInfo.role) }}
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <!-- 邀请码升级 -->
      <el-divider></el-divider>
      <div v-if="userInfo.role === 0" class="upgrade-section">
        <h3><i class="el-icon-key"></i> 管理员权限升级</h3>
        <el-alert title="升级说明" type="warning" :closable="false" show-icon style="margin-bottom: 20px;">
          <p style="margin: 0; line-height: 1.8;">
            输入专属邀请码即可升级为管理员，获得后台全部管理权限。
          </p>
        </el-alert>
        <el-form :model="upgradeForm" :rules="upgradeRules" ref="upgradeForm" label-width="100px">
          <el-form-item label="邀请码" prop="inviteCode">
            <el-input
              v-model="upgradeForm.inviteCode"
              placeholder="请输入管理员邀请码"
              show-password
              maxlength="20"
              id="inviteCode"
              name="inviteCode"
            >
              <template slot="prepend">ADMIN</template>
            </el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="danger" @click="handleUpgrade" :loading="upgradeLoading">
              <i class="el-icon-circle-up"></i> 升级为管理员
            </el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 管理员提示 -->
      <el-divider v-if="userInfo.role === 1"></el-divider>
      <div v-if="userInfo.role === 1" class="admin-info">
        <el-alert title="管理员身份" type="success" :closable="false" show-icon>
          <p style="margin: 0; line-height: 1.8;">
            您已是系统管理员，拥有后台全部管理权限。
          </p>
        </el-alert>
      </div>

      <!-- 密码修改 -->
      <el-divider></el-divider>
      <div class="password-section">
        <h3><i class="el-icon-lock"></i> 修改密码</h3>
        <el-form :model="passwordForm" :rules="passwordRules" ref="passwordForm" label-width="100px">
          <el-form-item label="原密码" prop="oldPassword">
            <el-input
              v-model="passwordForm.oldPassword"
              type="password"
              placeholder="请输入原密码"
              show-password
              prefix-icon="el-icon-key"
              id="oldPassword"
              name="oldPassword"
            ></el-input>
          </el-form-item>
          <el-form-item label="新密码" prop="newPassword">
            <el-input
              v-model="passwordForm.newPassword"
              type="password"
              placeholder="请输入新密码（至少6位）"
              show-password
              prefix-icon="el-icon-lock"
              id="newPassword"
              name="newPassword"
            ></el-input>
          </el-form-item>
          <el-form-item label="确认新密码" prop="confirmPassword">
            <el-input
              v-model="passwordForm.confirmPassword"
              type="password"
              placeholder="请再次输入新密码"
              show-password
              prefix-icon="el-icon-check"
              id="confirmPassword"
              name="confirmPassword"
            ></el-input>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleChangePassword" :loading="passwordLoading">
              <i class="el-icon-edit"></i> 修改密码
            </el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>

    <!-- 头像上传对话框 -->
    <el-dialog title="更换头像" :visible.sync="showAvatarDialog" width="500px" :close-on-click-modal="false">
      <div class="avatar-upload-section">
        <div class="preview-area">
          <el-avatar :size="150" :src="tempAvatar || userInfo.avatar || defaultAvatar" fit="cover">
            <i class="el-icon-user"></i>
          </el-avatar>
        </div>
        <div class="upload-actions">
          <el-upload
            class="avatar-uploader"
            action="#"
            :auto-upload="false"
            :show-file-list="false"
            :on-change="handleAvatarChange"
            accept="image/*"
          >
            <el-button size="large" icon="el-icon-upload">选择图片</el-button>
          </el-upload>
          <el-button v-if="tempAvatar" size="large" type="primary" icon="el-icon-check" @click="confirmAvatar">
            确认上传
          </el-button>
          <el-button v-if="tempAvatar" size="large" icon="el-icon-delete" @click="cancelAvatar">
            取消
          </el-button>
        </div>
        <el-alert title="头像要求" type="info" :closable="false" style="margin-top: 20px;">
          <ul style="margin: 0; padding-left: 20px; line-height: 1.8;">
            <li>支持 JPG、PNG、GIF 格式</li>
            <li>文件大小不超过 2MB</li>
          </ul>
        </el-alert>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { getUserInfo, updatePassword, upgradeToAdmin, uploadAvatar, updateUserName } from '@/api/user'
import { getUnreadCount } from '@/api/notification'
import { useAuthStore } from '@/stores/auth'

export default {
  name: 'Profile',
  data() {
    const validatePass = (rule, value, callback) => {
      if (value === '') {
        callback(new Error('请再次输入密码'))
      } else if (value !== this.passwordForm.newPassword) {
        callback(new Error('两次输入密码不一致!'))
      } else {
        callback()
      }
    }

    const validateNewPassword = (rule, value, callback) => {
      if (value === '') {
        callback(new Error('请输入新密码'))
      } else if (value.length < 6) {
        callback(new Error('密码长度不能少于6位'))
      } else if (value === this.passwordForm.oldPassword) {
        callback(new Error('新密码不能与原密码相同'))
      } else {
        callback()
      }
    }

    return {
      loading: false,
      userInfo: {
        stuNo: '',
        name: '',
        role: 0,
        status: 1,
        createTime: '',
        avatar: ''
      },
      defaultAvatar: '',
      tempAvatar: '',
      tempFile: null,
      showAvatarDialog: false,
      upgradeForm: { inviteCode: '' },
      upgradeRules: {
        inviteCode: [{ required: true, message: '请输入邀请码', trigger: 'blur' }]
      },
      upgradeLoading: false,
      passwordForm: {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      },
      passwordRules: {
        oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
        newPassword: [
          { required: true, message: '请输入新密码', trigger: 'blur' },
          { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
        ],
        confirmPassword: [{ required: true, validator: validatePass, trigger: 'blur' }]
      },
      passwordLoading: false,
      notificationUnread: 0,
      editingName: false,
      editNameForm: { name: '' }
    }
  },
  computed: {
    unreadCount() {
      return this.notificationUnread
    }
  },
  created() {
    this.generateDefaultAvatar()
    this.loadUserInfo()
    this.loadUnreadCount()
  },
  methods: {
    generateDefaultAvatar() {
      const canvas = document.createElement('canvas')
      const ctx = canvas.getContext('2d')
      canvas.width = 200
      canvas.height = 200
      const gradient = ctx.createLinearGradient(0, 0, 200, 200)
      gradient.addColorStop(0, '#667eea')
      gradient.addColorStop(1, '#764ba2')
      ctx.fillStyle = gradient
      ctx.fillRect(0, 0, 200, 200)
      ctx.fillStyle = 'white'
      ctx.font = 'bold 80px Arial'
      ctx.textAlign = 'center'
      ctx.textBaseline = 'middle'
      ctx.fillText('U', 100, 100)
      this.defaultAvatar = canvas.toDataURL('image/png')
    },
    async loadUserInfo() {
      this.loading = true
      try {
        const res = await getUserInfo()
        const user = res.data
        if (user) {
          this.userInfo = {
            stuNo: user.stuNo,
            name: user.name,
            role: user.role,
            status: user.status,
            createTime: user.createTime,
            avatar: user.avatar || ''
          }
        }
      } catch (error) {
        console.error(error)
      } finally {
        this.loading = false
      }
    },
    async loadUnreadCount() {
      try {
        const res = await getUnreadCount()
        this.notificationUnread = res.data?.count || 0
      } catch (e) {
        this.notificationUnread = 0
      }
    },
    getRoleText(role) {
      const roleMap = { 0: '普通学生', 1: '管理员' }
      return roleMap[role] !== undefined ? roleMap[role] : '未知'
    },
    getRoleType(role) {
      return role === 1 ? 'danger' : 'success'
    },
    getRoleIcon(role) {
      return role === 1 ? 'el-icon-s-custom' : 'el-icon-user'
    },
    getPermissionDesc(role) {
      const permissions = {
        1: '拥有后台全部管理权限：公告管理、分类管理、用户管理、评论管理',
        0: '前台浏览权限：查看公告、筛选分类、检索资讯、查看详情、发表评论'
      }
      return permissions[role] || '未知权限'
    },
    handleAvatarChange(file) {
      this.tempFile = file.raw
      const reader = new FileReader()
      reader.onload = (e) => { this.tempAvatar = e.target.result }
      reader.readAsDataURL(file.raw)
    },
    async confirmAvatar() {
      if (!this.tempAvatar || !this.tempFile) {
        this.$message.warning('请先选择图片')
        return
      }
      if (this.tempFile.size > 2 * 1024 * 1024) {
        this.$message.error('图片大小不能超过2MB')
        return
      }
      try {
        const formData = new FormData()
        formData.append('file', this.tempFile)
        const res = await uploadAvatar(formData)
        if (res.code === 200) {
          const avatarUrl = res.data
          this.userInfo.avatar = avatarUrl
          useAuthStore().updateUserInfo({ avatar: avatarUrl })
          this.$message.success('头像更新成功')
          this.showAvatarDialog = false
          this.tempAvatar = ''
          this.tempFile = null
        } else {
          this.$message.error(res.message || '上传失败')
        }
      } catch (error) {
        console.error(error)
        this.$message.error('头像上传失败')
      }
    },
    cancelAvatar() { this.tempAvatar = '' },
    async handleUpgrade() {
      this.$refs.upgradeForm.validate(async (valid) => {
        if (!valid) return
        this.upgradeLoading = true
        try {
          const res = await upgradeToAdmin(this.upgradeForm.inviteCode)
          this.$message.success('恭喜！您已成功升级为管理员')
          // 更新 Pinia store 和 localStorage
          const authStore = useAuthStore()
          if (res.data && res.data.token) {
            authStore.token = res.data.token
            localStorage.setItem('token', res.data.token)
          }
          authStore.userRole = 'admin'
          localStorage.setItem('userRole', 'admin')
          this.upgradeForm.inviteCode = ''
          this.loadUserInfo()
          this.$router.push('/admin/dashboard')
        } catch (error) {
          this.$message.error('邀请码错误')
        } finally {
          this.upgradeLoading = false
        }
      })
    },
    async handleChangePassword() {
      this.$refs.passwordForm.validate(async (valid) => {
        if (!valid) return

        // 双重检查：确保新旧密码不相同
        if (this.passwordForm.oldPassword === this.passwordForm.newPassword) {
          this.$message.error('新密码不能与原密码相同')
          return
        }

        this.passwordLoading = true
        try {
          await updatePassword({
            oldPassword: this.passwordForm.oldPassword,
            newPassword: this.passwordForm.newPassword
          })
          this.$message.success('密码修改成功，即将退出重新登录')
          this.passwordForm = { oldPassword: '', newPassword: '', confirmPassword: '' }
          // 清除登录状态，强制重新登录
          useAuthStore().logout()
          setTimeout(() => {
            this.$router.push('/login')
          }, 1500)
        } catch (error) {
          this.$message.error(error.message || '原密码错误')
        } finally {
          this.passwordLoading = false
        }
      })
    },
    startEditName() {
      this.editNameForm.name = this.userInfo.name
      this.editingName = true
    },
    async confirmEditName() {
      const name = this.editNameForm.name?.trim()
      if (!name || name.length > 20) {
        this.$message.warning('姓名长度1-20位')
        return
      }
      try {
        await updateUserName({ name })
        this.userInfo.name = name
        useAuthStore().updateUserInfo({ name })
        this.$message.success('姓名更新成功')
        this.editingName = false
      } catch (error) {
        this.$message.error(error.message || '姓名更新失败')
      }
    },
    cancelEditName() {
      this.editingName = false
    }
  }
}
</script>

<style scoped>
.profile-container {
  padding: 20px;
  max-width: 900px;
  margin: 0 auto;
}

.quick-nav-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

.quick-nav-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 15px;
}

.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px;
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  background: var(--at-bg-card);
  color: var(--at-text-tertiary);
  position: relative;
  border: 1px solid var(--at-bg-elevated);
}

.nav-item:hover {
  transform: translateY(-5px);
  box-shadow: var(--at-shadow-dropdown);
  background: var(--at-primary-bg);
  color: var(--at-primary);
  border-color: rgba(0, 149, 137, 0.2);
}

.nav-item i {
  font-size: 32px;
  margin-bottom: 10px;
}

.nav-item span {
  font-size: 14px;
  font-weight: 500;
}

.badge {
  position: absolute;
  top: 10px;
  right: 10px;
}

.profile-card {
  border-radius: 12px;
}

.card-header {
  font-size: 18px;
  font-weight: 600;
  color: var(--at-text-primary);
}

.card-header i {
  margin-right: 8px;
  color: var(--at-violet);
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 30px;
  padding: 30px;
  background: var(--at-bg-card);
  border-radius: 12px;
  margin-bottom: 30px;
  border: 1px solid var(--at-bg-elevated);
}

.avatar-wrapper {
  position: relative;
  cursor: pointer;
}

.avatar-wrapper .el-avatar {
  border: 4px solid var(--at-bg-elevated);
  box-shadow: var(--at-shadow);
}

.avatar-overlay {
  position: absolute;
  top: 0;
  left: 0;
  width: 120px;
  height: 120px;
  background: rgba(156, 165, 255, 0.85);
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: all 0.3s;
  color: #000;
}

.avatar-wrapper:hover .avatar-overlay {
  opacity: 1;
}

.avatar-overlay i {
  font-size: 28px;
  margin-bottom: 5px;
}

.avatar-overlay span {
  font-size: 12px;
}

.user-basic-info {
  flex: 1;
}

.user-name {
  font-size: 28px;
  color: var(--at-text-primary);
  margin: 0 0 10px 0;
  font-weight: 600;
}

.user-role {
  margin: 0;
}

.user-info-section {
  margin-top: 20px;
}

.user-descriptions ::v-deep .el-descriptions__body {
  border-radius: 8px;
}

.upgrade-section h3,
.password-section h3 {
  margin-bottom: 20px;
  color: var(--at-text-primary);
  font-size: 18px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.upgrade-section h3 i,
.password-section h3 i {
  color: var(--at-violet);
}

.upgrade-section,
.password-section {
  padding: 20px 0;
}

.admin-info {
  padding: 20px 0;
}

/* Dialog styles */
.avatar-upload-section {
  text-align: center;
}

.preview-area {
  margin-bottom: 20px;
}

.upload-actions {
  display: flex;
  gap: 10px;
  justify-content: center;
}

@media (max-width: 768px) {
  .profile-container {
    padding: 0;
  }
  .avatar-section {
    flex-direction: column;
    text-align: center;
    padding: 20px;
    gap: 16px;
  }
  .user-name {
    font-size: 24px;
  }
  .avatar-wrapper .el-avatar {
    width: 80px !important;
    height: 80px !important;
  }
  .avatar-overlay {
    width: 80px !important;
    height: 80px !important;
  }
  .user-descriptions ::v-deep .el-descriptions__body .el-descriptions__table .el-descriptions-item__cell {
    padding: 8px 12px;
  }
  .quick-nav-grid {
    grid-template-columns: repeat(3, 1fr);
    gap: 8px;
  }
  .nav-item {
    padding: 12px 6px;
  }
  .nav-item span {
    font-size: 11px;
  }
}
@media (max-width: 576px) {
  .quick-nav-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .password-section ::v-deep .el-form-item {
    flex-wrap: wrap;
  }
  .password-section ::v-deep .el-form-item__label {
    width: auto !important;
    padding-bottom: 4px;
  }
  .password-section ::v-deep .el-form-item__content {
    margin-left: 0 !important;
    width: 100%;
  }
  .upgrade-section ::v-deep .el-form-item__label {
    width: auto !important;
    padding-bottom: 4px;
  }
  .upgrade-section ::v-deep .el-form-item__content {
    margin-left: 0 !important;
    width: 100%;
  }
}
</style>
