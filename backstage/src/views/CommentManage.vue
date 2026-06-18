<template>
  <div class="comment-manage-container">
    <el-card class="comment-card">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchQuery"
          placeholder="搜索评论内容或账号"
          style="width: 300px; margin-right: 10px;"
          clearable
          @clear="handleSearch"
        >
          <i slot="prefix" class="el-icon-search"></i>
        </el-input>
        <el-button type="primary" icon="el-icon-search" @click="handleSearch">
          搜索
        </el-button>
        <el-button icon="el-icon-refresh" @click="handleRefresh">
          刷新
        </el-button>
      </div>

      <!-- 表格 -->
      <div class="table-wrapper">
      <el-table
        :data="filteredComments"
        v-loading="loading"
        stripe
        style="width: 100%; margin-top: 20px;"
        :header-cell-style="{background:'#f5f7fa', color:'#606266'}"
        :default-sort="{ prop: 'createTime', order: 'ascending' }"
        @sort-change="handleSortChange"
      >
        <el-table-column prop="id" label="ID" width="80" align="center" sortable="custom" class-name="hide-sm"></el-table-column>
        <el-table-column prop="noticeId" label="公告ID" width="80" align="center" sortable="custom" class-name="hide-sm"></el-table-column>
        <el-table-column prop="userStuNo" label="账号" width="120" align="center" sortable="custom" class-name="hide-xs"></el-table-column>
        <el-table-column prop="userName" label="姓名" width="100" align="center" sortable="custom" class-name="hide-xs"></el-table-column>
        <el-table-column prop="content" label="评论内容" min-width="250" show-overflow-tooltip></el-table-column>
        <el-table-column prop="createTime" label="评论时间" width="180" align="center" sortable="custom" class-name="hide-sm"></el-table-column>
        <el-table-column prop="isDelete" label="状态" width="100" align="center" sortable="custom">
          <template slot-scope="scope">
            <el-tag :type="scope.row.isDelete ? 'info' : 'success'" effect="dark">
              {{ scope.row.isDelete ? '已删除' : '正常' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right" align="center">
          <template slot-scope="scope">
            <el-button
              v-if="!scope.row.isDelete"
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
        :page-sizes="[10, 20, 50]"
        :page-size="pagination.pageSize"
        layout="total, sizes, prev, pager, next, jumper"
        :total="pagination.total"
        style="margin-top: 20px; text-align: right;"
      ></el-pagination>
    </el-card>
  </div>
</template>

<script>
import { getAllComments, deleteComment } from '@/api/comment'

export default {
  name: 'CommentManage',
  data() {
    return {
      searchQuery: '',
      loading: false,
      allComments: [],
      filteredComments: [],
      sortProp: 'createTime',
      sortOrder: 'ascending',
      pagination: {
        page: 1,
        pageSize: 10,
        total: 0
      }
    }
  },
  created() {
    this.fetchData()
  },
  methods: {
    async fetchData() {
      this.loading = true
      try {
        const res = await getAllComments()
        this.allComments = res.data || []
        this.handleSearch()
      } catch (error) {
        console.error(error)
        this.$message.error('数据加载失败')
      } finally {
        this.loading = false
      }
    },
    handleSearch() {
      // 先排序全量数据
      let sorted = [...this.allComments]
      if (this.sortProp && this.sortOrder) {
        sorted.sort((a, b) => {
          let valA = a[this.sortProp]
          let valB = b[this.sortProp]
          if (typeof valA === 'string') valA = valA.toLowerCase()
          if (typeof valB === 'string') valB = valB.toLowerCase()
          if (valA < valB) return this.sortOrder === 'ascending' ? -1 : 1
          if (valA > valB) return this.sortOrder === 'ascending' ? 1 : -1
          return 0
        })
      }

      let filtered = sorted
      // 按内容或账号搜索
      if (this.searchQuery) {
        filtered = filtered.filter(c =>
          c.content.toLowerCase().includes(this.searchQuery.toLowerCase()) ||
          (c.userStuNo && c.userStuNo.includes(this.searchQuery))
        )
      }

      this.pagination.total = filtered.length

      // 分页处理
      const start = (this.pagination.page - 1) * this.pagination.pageSize
      const end = start + this.pagination.pageSize
      this.filteredComments = filtered.slice(start, end)
    },
    handleRefresh() {
      this.searchQuery = ''
      this.pagination.page = 1
      this.fetchData()
      this.$message.success('刷新成功')
    },
    async handleDelete(row) {
      try {
        await this.$confirm('确定要删除这条评论吗？（逻辑删除，数据仍会保留）', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        await deleteComment(row.id)
        this.$message.success('评论已删除')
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
      this.handleSearch()
    },
    handleSizeChange(val) {
      this.pagination.pageSize = val
      this.pagination.page = 1
      this.handleSearch()
    },
    handleCurrentChange(val) {
      this.pagination.page = val
      this.handleSearch()
    }
  }
}
</script>

<style scoped>
.comment-manage-container {
  padding: 20px;
}
.comment-card {
  border-radius: 8px;
  transition: all 0.3s ease;
}
.comment-card:hover {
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
  .search-bar .el-input {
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
</style>
