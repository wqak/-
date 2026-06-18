<template>
  <div class="notice-container">
    <el-card class="notice-card">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchQuery"
          placeholder="请输入公告标题"
          style="width: 300px; margin-right: 10px;"
          clearable
          @clear="handleSearch"
        >
          <i slot="prefix" class="el-icon-search"></i>
        </el-input>
        <el-select
          v-model="categoryFilter"
          placeholder="选择分类"
          style="width: 150px; margin-right: 10px;"
          clearable
          @change="handleSearch"
        >
          <el-option
            v-for="cat in categories"
            :key="cat.id"
            :label="cat.categoryName"
            :value="cat.id"
          ></el-option>
        </el-select>
        <el-button type="primary" icon="el-icon-search" @click="handleSearch">
          搜索
        </el-button>
        <el-button type="success" icon="el-icon-plus" @click="$router.push('/admin/notices/create')">
          新建公告
        </el-button>
        <el-button icon="el-icon-refresh" @click="handleRefresh">
          刷新
        </el-button>
      </div>

      <!-- 表格 -->
      <div class="table-wrapper">
      <el-table
        :data="filteredData"
        v-loading="loading"
        stripe
        style="width: 100%; margin-top: 20px;"
        :header-cell-style="{background:'#f5f7fa', color:'#606266'}"
        :default-sort="{ prop: 'createTime', order: 'ascending' }"
        @sort-change="handleSortChange"
      >
        <el-table-column prop="id" label="ID" width="80" align="center" sortable="custom" class-name="hide-sm"></el-table-column>
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip>
          <template slot-scope="scope">
            <span style="font-weight: 600;">{{ scope.row.title }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="分类" width="120" align="center" sortable="custom" class-name="hide-xs"></el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center" sortable="custom">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" effect="dark">
              {{ scope.row.status === 1 ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180" align="center" sortable="custom" class-name="hide-sm"></el-table-column>
        <el-table-column label="操作" width="300" fixed="right" align="center">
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
              :type="scope.row.status === 1 ? 'info' : 'success'"
              :icon="scope.row.status === 1 ? 'el-icon-download' : 'el-icon-upload2'"
              @click="handleToggleStatus(scope.row)"
            >
              {{ scope.row.status === 1 ? '下架' : '发布' }}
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

      <!-- 分页 -->
      <el-pagination
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        :current-page="pagination.page"
        :page-sizes="[10, 20, 50, 100]"
        :page-size="pagination.pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="pagination.total"
        style="margin-top: 20px; text-align: right;"
      ></el-pagination>
    </el-card>
  </div>
</template>

<script>
import { getNotices, getAdminNotices, deleteNotice, updateNoticeStatus } from '@/api/notice'
import { getCategories } from '@/api/category'

export default {
  name: 'NoticeManage',
  data() {
    return {
      searchQuery: '',
      categoryFilter: '',
      loading: false,
      tableData: [],
      categories: [],
      sortProp: 'createTime',
      sortOrder: 'ascending',
      pagination: {
        page: 1,
        pageSize: 10,
        total: 0
      }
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
    },
    filteredData() {
      const start = (this.pagination.page - 1) * this.pagination.pageSize
      const end = start + this.pagination.pageSize
      return this.sortedData.slice(start, end)
    }
  },
  created() {
    this.fetchData()
    this.fetchCategories()
  },
  methods: {
    async fetchData() {
      this.loading = true
      try {
        const res = await getAdminNotices()
        let data = res.data || []
        // 搜索过滤
        if (this.searchQuery) {
          data = data.filter(n => n.title.toLowerCase().includes(this.searchQuery.toLowerCase()))
        }
        if (this.categoryFilter) {
          data = data.filter(n => n.categoryId === this.categoryFilter)
        }
        this.tableData = data
        this.pagination.total = data.length
      } catch (error) {
        console.error(error)
        this.$message.error('数据加载失败')
      } finally {
        this.loading = false
      }
    },
    async fetchCategories() {
      try {
        const res = await getCategories()
        this.categories = res.data
      } catch (error) {
        console.error(error)
      }
    },
    handleSearch() {
      this.pagination.page = 1
      this.fetchData()
    },
    handleRefresh() {
      this.searchQuery = ''
      this.categoryFilter = ''
      this.pagination.page = 1
      this.fetchData()
      this.$message.success('刷新成功')
    },
    handleEdit(row) {
      this.$router.push(`/admin/notices/create?id=${row.id}`)
    },
    async handleToggleStatus(row) {
      const newStatus = row.status === 1 ? 0 : 1
      try {
        await updateNoticeStatus(row.id, newStatus)
        row.status = newStatus
        this.$message.success(newStatus === 1 ? '公告已发布' : '公告已下架')
      } catch (error) {
        this.$message.error('操作失败')
      }
    },
    async handleDelete(row) {
      try {
        await this.$confirm('确定要删除这条公告吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteNotice(row.id)
        this.$message.success('删除成功')
        this.fetchData()
      } catch (error) {
        if (error !== 'cancel') {
          console.error(error)
          this.$message.error('删除失败')
        }
      }
    },
    handleSortChange({ prop, order }) {
      this.sortProp = prop || 'createTime'
      this.sortOrder = order || 'ascending'
      this.pagination.page = 1
    },
    handleSizeChange(val) {
      this.pagination.pageSize = val
      this.pagination.page = 1
    },
    handleCurrentChange(val) {
      this.pagination.page = val
    }
  }
}
</script>

<style scoped>
.notice-container {
  padding: 20px;
}
.notice-card {
  border-radius: 8px;
  transition: all 0.3s ease;
}
.notice-card:hover {
  box-shadow: var(--at-shadow-dropdown);
}
.search-bar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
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
  .search-bar .el-input,
  .search-bar .el-select {
    width: 100% !important;
    margin-right: 0 !important;
  }
  .search-bar .el-button {
    flex: 1;
  }
}
@media (max-width: 576px) {
  .hide-xs {
    display: none !important;
  }
}
.notice-detail h2 {
  color: var(--at-text-primary);
  margin-bottom: 20px;
  font-size: 24px;
  font-weight: 600;
}
.notice-meta {
  display: flex;
  gap: 20px;
  color: var(--at-text-tertiary);
  font-size: 14px;
  margin-bottom: 30px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--at-bg-elevated);
  align-items: center;
}
.notice-meta i {
  margin-right: 4px;
  color: var(--at-violet);
}
.notice-content {
  line-height: 1.8;
  color: var(--at-text-tertiary);
  font-size: 16px;
  white-space: pre-wrap;
}
</style>
