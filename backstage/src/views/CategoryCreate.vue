<template>
  <div class="category-create">
    <el-card shadow="hover">
      <div slot="header" class="card-header">
        <span><i class="el-icon-folder-add"></i> {{ isEdit ? '编辑分类' : '新建分类' }}</span>
        <el-button size="small" icon="el-icon-back" @click="$router.go(-1)">返回</el-button>
      </div>

      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px" style="max-width: 600px; margin: 20px auto;">
        <el-form-item label="分类名称" prop="categoryName">
          <el-input v-model="form.categoryName" placeholder="请输入分类名称" maxlength="30" show-word-limit></el-input>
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
import { getCategories, createCategory, updateCategory } from '@/api/category'

export default {
  name: 'CategoryCreate',
  data() {
    return {
      form: {
        categoryName: ''
      },
      rules: {
        categoryName: [
          { required: true, message: '请输入分类名称', trigger: 'blur' },
          { max: 30, message: '长度不超过 30 个字符', trigger: 'blur' }
        ]
      },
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
      this.loadCategoryData()
    }
  },
  methods: {
    async loadCategoryData() {
      try {
        const res = await getCategories()
        const cat = res.data.find(c => c.id === this.editId)
        if (cat) {
          this.form.categoryName = cat.categoryName
        }
      } catch (error) {
        console.error(error)
        this.$message.error('加载分类信息失败')
      }
    },
    handleSubmit() {
      this.$refs.formRef.validate(async (valid) => {
        if (!valid) return

        this.submitLoading = true
        try {
          if (this.isEdit) {
            await updateCategory({ id: this.editId, categoryName: this.form.categoryName })
            this.$message.success('修改成功')
          } else {
            await createCategory(this.form)
            this.$message.success('创建成功')
          }
          this.$router.push('/admin/categories')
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
.category-create {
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
