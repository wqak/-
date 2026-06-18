<template>
  <div class="user-container">
    <el-card class="user-card">
      <!-- 搜索与操作栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchQuery"
          placeholder="搜索账号或姓名"
          style="width: 300px; margin-right: 10px;"
          clearable
          @clear="handleSearch"
        >
          <i slot="prefix" class="el-icon-search"></i>
        </el-input>
        <el-button type="primary" icon="el-icon-search" @click="handleSearch">
          搜索
        </el-button>
        <el-button type="success" icon="el-icon-plus" @click="$router.push('/admin/users/create')">
          新建用户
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
        @sort-change="handleSortChange"
      >
        <el-table-column prop="id" label="ID" width="80" align="center" sortable="custom" class-name="hide-sm"></el-table-column>
        <el-table-column prop="stuNo" label="账号" min-width="120" align="center" sortable="custom"></el-table-column>
        <el-table-column label="头像" width="80" align="center" class-name="hide-xs">
          <template slot-scope="scope">
            <el-avatar
              :size="36"
              :src="scope.row.avatar"
              @error="true"
            >
              {{ scope.row.name ? scope.row.name.charAt(0).toUpperCase() : '?' }}
            </el-avatar>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="姓名" min-width="100" align="center" sortable="custom"></el-table-column>
        <el-table-column prop="role" label="角色" width="100" align="center" sortable="custom">
          <template slot-scope="scope">
            <el-tag :type="scope.row.role === 1 ? 'danger' : 'success'" effect="dark">
              {{ scope.row.role === 1 ? '管理员' : '学生' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100" align="center" class-name="hide-xs">
          <template slot-scope="scope">
            <el-switch
              v-model="scope.row.status"
              :active-value="1"
              :inactive-value="0"
              active-color="#67C23A"
              inactive-color="#DCDFE6"
              @change="handleStatusChange(scope.row)"
            >
            </el-switch>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="注册时间" width="180" align="center" sortable="custom" class-name="hide-sm"></el-table-column>
        <el-table-column label="操作" width="180" fixed="right" align="center">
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
              v-if="scope.row.id !== currentUserId"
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
import { getUsers, updateUser, deleteUser } from '@/api/user'

export default {
  name: 'UserManage',
  data() {
    return {
      searchQuery: '',
      loading: false,
      tableData: [],
      currentUserId: null,
      sortProp: null,
      sortOrder: null,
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
    this.currentUserId = this.getCurrentUserId()
    this.fetchData()
  },
  methods: {
    getCurrentUserId() {
      try {
        const token = localStorage.getItem('token')
        if (!token) return null
        const payload = JSON.parse(atob(token.split('.')[1]))
        return payload.userId || null
      } catch (e) {
        return null
      }
    },
    async fetchData() {
      this.loading = true
      try {
        const res = await getUsers()
        let data = res.data || []
        // 前端搜索过滤
        if (this.searchQuery) {
          const q = this.searchQuery.toLowerCase()
          data = data.filter(u =>
            u.stuNo.toLowerCase().includes(q) ||
            u.name.toLowerCase().includes(q)
          )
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
    handleSearch() {
      this.pagination.page = 1
      this.fetchData()
    },
    handleRefresh() {
      this.searchQuery = ''
      this.pagination.page = 1
      this.fetchData()
      this.$message.success('刷新成功')
    },
    handleEdit(row) {
      this.$router.push(`/admin/users/create?id=${row.id}`)
    },
    async handleStatusChange(row) {
      const originalStatus = row.status
      try {
        await updateUser({ id: row.id, status: row.status })
        this.$message.success('状态更新成功')
      } catch (error) {
        row.status = originalStatus === 1 ? 0 : 1
        this.$message.error('状态更新失败')
      }
    },
    handleSortChange({ prop, order }) {
      this.sortProp = prop
      this.sortOrder = order
      this.pagination.page = 1
    },
    async handleDelete(row) {
      if (row.id === this.currentUserId) {
        return this.$message.warning('不能删除自己的账号')
      }
      try {
        await this.$confirm(`确定要删除用户"${row.name}(${row.stuNo})"吗？此操作不可恢复！`, '警告', {
          confirmButtonText: '确定删除',
          cancelButtonText: '取消',
          type: 'error'
        })
        await deleteUser(row.id)
        this.$message.success('删除成功')
        this.fetchData()
      } catch (error) {
        if (error !== 'cancel') {
          console.error(error)
          this.$message.error('删除失败')
        }
      }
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
.user-container {
  padding: 20px;
}
.user-card {
  border-radius: 8px;
  transition: all 0.3s ease;
}
.user-card:hover {
  box-shadow: var(--at-shadow-dropdown);
}
.search-bar {
  display: flex;
  gap: 10px;
  align-items: center;
  flex-wrap: wrap;
}
.search-bar .el-input {
  width: 300px;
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
