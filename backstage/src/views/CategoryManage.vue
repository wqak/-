<template>
  <div class="category-container">
    <el-card class="category-card">
      <div class="header-actions">
        <el-button type="primary" icon="el-icon-plus" @click="$router.push('/admin/categories/create')">
          新建分类
        </el-button>
        <el-button icon="el-icon-refresh" @click="handleRefresh">
          刷新
        </el-button>
      </div>

      <div class="table-wrapper">
      <el-table
        :data="sortedData"
        v-loading="loading"
        stripe
        style="width: 100%; margin-top: 20px;"
        :header-cell-style="{background:'#f5f7fa', color:'#606266'}"
        :default-sort="{ prop: 'id', order: 'ascending' }"
        @sort-change="handleSortChange"
      >
        <el-table-column prop="id" label="ID" width="80" align="center" sortable="custom" class-name="hide-sm"></el-table-column>
        <el-table-column prop="categoryName" label="分类名称" min-width="200" align="center" sortable="custom">
          <template slot-scope="scope">
            <span style="font-weight: 600;">{{ scope.row.categoryName }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" align="center" sortable="custom" class-name="hide-sm"></el-table-column>
        <el-table-column label="操作" width="250" fixed="right" align="center">
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="primary"
              icon="el-icon-edit"
              @click="handleEdit(scope.row)"
            >
              编辑
            </el-button>
            <el-button
              size="mini"
              type="danger"
              icon="el-icon-delete"
              @click="handleDelete(scope.row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      </div>
    </el-card>

    <!-- 编辑分类对话框 -->
    <el-dialog
      title="编辑分类"
      :visible.sync="editDialogVisible"
      width="400px"
      :close-on-click-modal="false"
    >
      <el-form :model="editForm" ref="editForm" label-width="100px">
        <el-form-item label="分类名称" prop="categoryName"
          :rules="[{ required: true, message: '请输入分类名称', trigger: 'blur' }]">
          <el-input v-model="editForm.categoryName" placeholder="请输入分类名称" maxlength="30"></el-input>
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="editDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmEdit" :loading="editLoading">确定</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
import { getCategories, deleteCategory, updateCategory } from '@/api/category'

export default {
  name: 'CategoryManage',
  data() {
    return {
      loading: false,
      tableData: [],
      sortProp: 'id',
      sortOrder: 'ascending',
      editDialogVisible: false,
      editForm: {
        id: null,
        categoryName: ''
      },
      editLoading: false
    }
  },
  computed: {
    sortedData() {
      const data = [...this.tableData]
      if (this.sortProp && this.sortOrder) {
        data.sort((a, b) => {
          let valA = a[this.sortProp]
          let valB = b[this.sortProp]
          if (typeof valA === 'string') valA = valA.toLowerCase()
          if (typeof valB === 'string') valB = valB.toLowerCase()
          if (valA < valB) return this.sortOrder === 'ascending' ? -1 : 1
          if (valA > valB) return this.sortOrder === 'ascending' ? 1 : -1
          return 0
        })
      }
      return data
    }
  },
  created() {
    this.fetchData()
  },
  methods: {
    async fetchData() {
      this.loading = true
      try {
        const res = await getCategories()
        this.tableData = res.data
      } catch (error) {
        console.error(error)
        this.$message.error('数据加载失败')
      } finally {
        this.loading = false
      }
    },
    handleSortChange({ prop, order }) {
      this.sortProp = prop || 'id'
      this.sortOrder = order || 'ascending'
    },
    handleRefresh() {
      this.fetchData()
      this.$message.success('刷新成功')
    },
    handleEdit(row) {
      this.editForm = {
        id: row.id,
        categoryName: row.categoryName
      }
      this.editDialogVisible = true
    },
    async confirmEdit() {
      this.$refs.editForm.validate(async (valid) => {
        if (!valid) return
        this.editLoading = true
        try {
          await updateCategory(this.editForm)
          this.$message.success('修改成功')
          this.editDialogVisible = false
          this.fetchData()
        } catch (error) {
          this.$message.error('修改失败')
        } finally {
          this.editLoading = false
        }
      })
    },
    async handleDelete(row) {
      try {
        await this.$confirm('确定要删除这个分类吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteCategory(row.id)
        this.$message.success('删除成功')
        this.fetchData()
      } catch (error) {
        if (error !== 'cancel') {
          console.error(error)
          this.$message.error('删除失败')
        }
      }
    }
  }
}
</script>

<style scoped>
.category-container {
  padding: 20px;
}
.category-card {
  border-radius: 8px;
  transition: all 0.3s ease;
}
.category-card:hover {
  box-shadow: var(--at-shadow-dropdown);
}
.header-actions {
  margin-bottom: 20px;
  display: flex;
  gap: 10px;
}
.table-wrapper {
  overflow-x: auto;
  -webkit-overflow-scrolling: touch;
}
@media (max-width: 768px) {
  .hide-sm {
    display: none !important;
  }
}
@media (max-width: 576px) {
  .hide-xs {
    display: none !important;
  }
}
</style>
