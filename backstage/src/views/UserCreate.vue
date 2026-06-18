<template>
  <div class="user-create">
    <el-card shadow="hover">
      <div slot="header" class="card-header">
        <span><i class="el-icon-user-solid"></i> {{ isEdit ? '编辑用户' : '新建用户' }}</span>
        <el-button size="small" icon="el-icon-back" @click="$router.go(-1)">返回</el-button>
      </div>

      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" style="max-width: 600px; margin: 20px auto;">
        <el-form-item label="账号" prop="stuNo">
          <el-input v-model="form.stuNo" placeholder="请输入账号" maxlength="30" :disabled="isEdit"></el-input>
        </el-form-item>

        <el-form-item label="姓名" prop="name">
          <el-input v-model="form.name" placeholder="请输入姓名" maxlength="50"></el-input>
        </el-form-item>

        <!-- 头像 -->
        <el-form-item label="头像">
          <div class="avatar-upload-wrapper">
            <el-avatar
              :size="72"
              :src="form.avatar"
              class="avatar-preview"
              @error="false"
            >
              {{ form.name ? form.name.charAt(0).toUpperCase() : '?' }}
            </el-avatar>
            <div class="avatar-actions">
              <el-upload
                action="#"
                :show-file-list="false"
                :before-upload="beforeAvatarUpload"
                :on-success="handleAvatarSuccess"
                :on-error="handleAvatarError"
                :http-request="uploadAvatarFile"
                accept="image/jpeg,image/png,image/gif,image/bmp"
              >
                <el-button size="small" type="primary" icon="el-icon-upload">上传头像</el-button>
              </el-upload>
              <el-button
                v-if="form.avatar"
                size="small"
                type="danger"
                icon="el-icon-delete"
                @click="form.avatar = ''"
                style="margin-left: 8px;"
              >
                移除
              </el-button>
            </div>
          </div>
        </el-form-item>

        <el-form-item :label="isEdit ? '新密码' : '密码'" prop="password">
          <el-input v-model="form.password" type="password" :placeholder="isEdit ? '留空则不修改密码' : '请输入密码'" show-password></el-input>
        </el-form-item>

        <el-form-item label="确认密码" prop="confirmPassword" v-if="!isEdit || form.password">
          <el-input v-model="form.confirmPassword" type="password" placeholder="请再次输入密码" show-password></el-input>
        </el-form-item>

        <el-form-item label="角色">
          <el-radio-group v-model="form.role">
            <el-radio :label="0">学生</el-radio>
            <el-radio :label="1">管理员</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="禁用"></el-switch>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
            <i class="el-icon-check"></i> {{ isEdit ? '保存' : '提交' }}
          </el-button>
          <el-button @click="$router.go(-1)">
            <i class="el-icon-close"></i> 取消
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { getUsers, addUser, updateUserInfo, uploadImage } from '@/api/user'

export default {
  name: 'UserCreate',
  data() {
    const validatePassword = (rule, value, callback) => {
      if (this.isEdit && !value) {
        return callback()
      }
      if (value === '') {
        callback(new Error('请输入密码'))
      } else if (value.length < 6) {
        callback(new Error('密码长度不能少于6位'))
      } else {
        callback()
      }
    }

    const validatePass = (rule, value, callback) => {
      if (this.isEdit && !this.form.password) {
        return callback()
      }
      if (value === '') {
        callback(new Error('请再次输入密码'))
      } else if (value !== this.form.password) {
        callback(new Error('两次输入密码不一致!'))
      } else {
        callback()
      }
    }

    return {
      form: {
        stuNo: '',
        name: '',
        avatar: '',
        password: '',
        confirmPassword: '',
        role: 0,
        status: 1
      },
      rules: {
        stuNo: [
          { required: true, message: '请输入账号', trigger: 'blur' },
          { min: 6, max: 30, message: '长度在 6 到 30 个字符', trigger: 'blur' }
        ],
        name: [
          { required: true, message: '请输入姓名', trigger: 'blur' },
          { min: 2, max: 50, message: '长度在 2 到 50 个字符', trigger: 'blur' }
        ],
        password: [
          { validator: validatePassword, trigger: 'blur' }
        ],
        confirmPassword: [
          { validator: validatePass, trigger: 'blur' }
        ]
      },
      submitLoading: false,
      isEdit: false,
      editId: null,
      avatarUploading: false
    }
  },
  created() {
    const id = this.$route.query.id
    if (id) {
      this.isEdit = true
      this.editId = parseInt(id)
      this.loadUserData()
    }
  },
  methods: {
    async loadUserData() {
      try {
        const res = await getUsers({ page: 1, pageSize: 999 })
        const user = res.data.find(u => u.id === this.editId)
        if (user) {
          this.form.stuNo = user.stuNo
          this.form.name = user.name
          this.form.role = user.role
          this.form.status = user.status
          this.form.avatar = user.avatar || ''
        }
      } catch (error) {
        console.error(error)
        this.$message.error('加载用户信息失败')
      }
    },
    beforeAvatarUpload(file) {
      const allowedTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/bmp']
      if (!allowedTypes.includes(file.type)) {
        this.$message.error('仅支持 JPG、PNG、GIF、BMP 格式的图片')
        return false
      }
      const isLt2M = file.size / 1024 / 1024 < 2
      if (!isLt2M) {
        this.$message.error('图片大小不能超过 2MB')
        return false
      }
      return true
    },
    async uploadAvatarFile(options) {
      this.avatarUploading = true
      try {
        const formData = new FormData()
        formData.append('file', options.file)
        
        // 使用纯上传接口，不会自动更新任何用户的头像
        const res = await uploadImage(formData)
        
        if (res.code === 200) {
          // 只是将URL设置到表单中，等待用户点击"保存"按钮时统一提交
          this.form.avatar = res.data
          this.$message.success('头像上传成功，请点击"保存"按钮提交')
        } else {
          this.$message.error(res.message || '上传失败')
        }
      } catch (error) {
        console.error(error)
        this.$message.error('头像上传失败')
      } finally {
        this.avatarUploading = false
      }
    },
    handleAvatarSuccess() {},
    handleAvatarError() {},
    handleSubmit() {
      this.$refs.formRef.validate(async (valid) => {
        if (!valid) return

        this.submitLoading = true
        try {
          if (this.isEdit) {
            const data = {
              id: this.editId,
              name: this.form.name,
              role: this.form.role,
              status: this.form.status,
              avatar: this.form.avatar || null
            }
            if (this.form.password) {
              data.password = this.form.password
            }
            await updateUserInfo(data)
            this.$message.success('修改成功')
          } else {
            if (!this.form.password) {
              this.$message.warning('请输入密码')
              return
            }
            if (this.form.password !== this.form.confirmPassword) {
              this.$message.warning('两次输入密码不一致')
              return
            }
            await addUser({
              stuNo: this.form.stuNo,
              name: this.form.name,
              password: this.form.password,
              role: this.form.role,
              status: this.form.status,
              avatar: this.form.avatar || null
            })
            this.$message.success('创建成功')
          }
          this.$router.push('/admin/users')
        } catch (error) {
          console.error(error)
          this.$message.error(this.isEdit ? '修改失败' : '创建失败')
        } finally {
          this.submitLoading = false
        }
      })
    }
  }
}
</script>

<style scoped>
.user-create {
  padding: 20px;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.card-header span {
  font-size: 18px;
  font-weight: bold;
  color: var(--at-text-primary);
}
.card-header span i {
  color: var(--at-violet);
  margin-right: 6px;
}
.avatar-upload-wrapper {
  display: flex;
  align-items: center;
  gap: 16px;
}
.avatar-preview {
  border: 2px solid var(--at-border-subtle);
  background: var(--at-bg-elevated);
  flex-shrink: 0;
}
.avatar-actions {
  display: flex;
  align-items: center;
}
</style>
