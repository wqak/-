<template>
  <div class="notice-create">
    <el-card shadow="hover">
      <div slot="header" class="card-header">
        <span><i class="el-icon-document-add"></i> {{ isEdit ? '编辑公告' : '新建公告' }}</span>
        <el-button size="small" icon="el-icon-back" @click="$router.go(-1)">返回</el-button>
      </div>

      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" style="max-width: 800px; margin: 20px auto;">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入公告标题" maxlength="100" show-word-limit></el-input>
        </el-form-item>

        <el-form-item label="分类" prop="categoryId">
          <el-select v-model="form.categoryId" placeholder="请选择分类" style="width: 100%;">
            <el-option
              v-for="item in categories"
              :key="item.id"
              :label="item.categoryName"
              :value="item.id">
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="15"
            placeholder="请输入公告内容"
            maxlength="5000"
            show-word-limit>
          </el-input>
        </el-form-item>

        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="0">草稿</el-radio>
            <el-radio :label="1">发布</el-radio>
          </el-radio-group>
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
import { createNotice, updateNotice, getNoticeById } from '@/api/notice'
import { getCategories } from '@/api/category'

export default {
  name: 'NoticeCreate',
  data() {
    return {
      form: {
        title: '',
        categoryId: '',
        content: '',
        status: 0
      },
      rules: {
        title: [
          { required: true, message: '请输入公告标题', trigger: 'blur' },
          { max: 100, message: '公告标题不超过100个字符', trigger: 'blur' }
        ],
        categoryId: [
          { required: true, message: '请选择分类', trigger: 'change' }
        ],
        content: [
          { required: true, message: '请输入公告内容', trigger: 'blur' },
          { min: 10, message: '内容至少需要 10 个字符', trigger: 'blur' }
        ]
      },
      categories: [],
      submitLoading: false,
      isEdit: false,
      editId: null
    }
  },
  created() {
    const id = this.$route.query.id
    if (id) {
      this.isEdit = true
      this.editId = parseInt(id)
    }
    this.fetchCategories()
    if (this.isEdit) {
      this.loadNoticeData()
    }
  },
  methods: {
    async fetchCategories() {
      try {
        const res = await getCategories()
        this.categories = res.data
      } catch (error) {
        console.error(error)
        this.$message.error('分类数据加载失败')
      }
    },
    async loadNoticeData() {
      try {
        const res = await getNoticeById(this.editId)
        const notice = res.data
        if (notice) {
          this.form.title = notice.title
          this.form.categoryId = notice.categoryId
          this.form.content = notice.content
          this.form.status = notice.status
        }
      } catch (error) {
        console.error(error)
        this.$message.error('加载公告信息失败')
      }
    },
    handleSubmit() {
      this.$refs.formRef.validate(async (valid) => {
        if (!valid) return

        this.submitLoading = true
        try {
          if (this.isEdit) {
            await updateNotice({ id: this.editId, ...this.form })
            this.$message.success('修改成功')
          } else {
            await createNotice(this.form)
            this.$message.success('创建成功')
          }
          this.$router.push('/admin/notices')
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
.notice-create {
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
</style>
