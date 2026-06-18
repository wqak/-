<template>
  <div class="notice-list-page">
    <div class="container">
      <!-- 页面标题 -->
      <div class="page-header">
        <h2 class="page-title">
          <i class="el-icon-document"></i> 公告列表
        </h2>
        <p class="page-subtitle">浏览校园最新资讯，了解最新动态</p>
      </div>

      <!-- 搜索和筛选 -->
      <el-card class="search-card" shadow="hover">
        <div class="search-bar">
          <el-input
            v-model="searchQuery"
            placeholder="搜索公告标题或内容..."
            prefix-icon="el-icon-search"
            clearable
            @clear="handleSearch"
            @keyup.enter.native="handleSearch"
          >
          </el-input>
          <el-select
            v-model="categoryFilter"
            placeholder="全部分类"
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
          <el-button icon="el-icon-refresh" @click="resetFilters">
            重置
          </el-button>
        </div>
      </el-card>

      <!-- 统计信息 -->
      <div class="stats-bar" v-if="filteredNotices.length > 0">
        <span class="stat-item">
          <i class="el-icon-document-checked"></i>
          共找到 <strong>{{ pagination.total }}</strong> 条公告
        </span>
        <span class="stat-item" v-if="categoryFilter">
          <i class="el-icon-folder-opened"></i>
          分类：{{ getCategoryName(categoryFilter) }}
        </span>
        <span class="stat-item" v-if="searchQuery">
          <i class="el-icon-search"></i>
          关键词：{{ searchQuery }}
        </span>
      </div>

      <!-- 公告列表 -->
      <div class="notices-container" v-loading="loading">
        <div 
          v-for="(notice, index) in filteredNotices" 
          :key="notice.id"
          class="notice-card"
          @click="viewDetail(notice.id)"
        >
          <div class="notice-number">{{ (pagination.page - 1) * pagination.pageSize + index + 1 }}</div>
          <div class="notice-content-wrapper">
            <div class="notice-header">
              <h3 class="notice-title">
                <el-tag v-if="notice.isTop" type="danger" size="mini" effect="dark">置顶</el-tag>
                {{ notice.title }}
              </h3>
              <el-tag :type="getStatusType(notice.status)" size="small">
                {{ getStatusText(notice.status) }}
              </el-tag>
            </div>
            <p class="notice-summary">{{ notice.content | truncate(150) }}</p>
            <div class="notice-footer">
              <div class="notice-meta">
                <span class="category-badge">
                  <i class="el-icon-folder"></i>
                  {{ notice.categoryName }}
                </span>
                <span class="meta-item">
                  <i class="el-icon-time"></i>
                  {{ formatDate(notice.createTime) }}
                </span>
                <span class="meta-item">
                  <i class="el-icon-view"></i>
                  {{ notice.viewCount || 0 }} 阅读
                </span>
              </div>
              <el-button type="primary" size="small" plain>
                查看详情 <i class="el-icon-arrow-right"></i>
              </el-button>
            </div>
          </div>
        </div>

        <!-- 空状态 -->
        <el-empty 
          v-if="filteredNotices.length === 0 && !loading"
          description="暂无相关公告"
        >
          <el-button type="primary" @click="resetFilters">清除筛选条件</el-button>
        </el-empty>
      </div>

      <!-- 分页 -->
      <div class="pagination-container" v-if="pagination.total > 0">
        <el-pagination
          @current-change="handlePageChange"
          :current-page="pagination.page"
          :page-size="pagination.pageSize"
          :total="pagination.total"
          layout="total, prev, pager, next, jumper"
          background
        ></el-pagination>
      </div>
    </div>
  </div>
</template>

<script>
import { getCategories } from '@/api/category'
import { getNotices } from '@/api/notice'

export default {
  name: 'NoticeList',
  data() {
    return {
      searchQuery: '',
      categoryFilter: '',
      categories: [],
      allNotices: [],
      filteredNotices: [],
      loading: false,
      pagination: {
        page: 1,
        pageSize: 10,
        total: 0
      }
    }
  },
  filters: {
    truncate(value, length = 150) {
      if (value && value.length > length) {
        return value.substring(0, length) + '...'
      }
      return value
    }
  },
  created() {
    this.fetchData()
    // 获取URL中的分类参数
    if (this.$route.query.categoryId) {
      this.categoryFilter = parseInt(this.$route.query.categoryId)
    }
    // 获取URL中的置顶参数
    if (this.$route.query.top === 'true') {
      this.searchQuery = ''
    }
  },
  methods: {
    async fetchData() {
      this.loading = true
      try {
        const [categoriesRes, noticesRes] = await Promise.all([
          getCategories(),
          getNotices({ page: 1, pageSize: 200 })
        ])
        
        this.categories = categoriesRes.data
        this.allNotices = noticesRes.data.filter(n => n.status === 1)
        this.handleSearch()
      } catch (error) {
        console.error(error)
        this.$message.error('加载数据失败')
      } finally {
        this.loading = false
      }
    },
    handleSearch() {
      let filtered = [...this.allNotices]
      
      // 处理置顶公告筛选
      if (this.$route.query.top === 'true') {
        filtered = filtered.filter(n => n.isTop === true || n.isTop === 1)
      }
      
      // 按标题搜索
      if (this.searchQuery) {
        const query = this.searchQuery.toLowerCase()
        filtered = filtered.filter(n => 
          n.title.toLowerCase().includes(query) ||
          (n.content && n.content.toLowerCase().includes(query))
        )
      }
      
      // 按分类筛选
      if (this.categoryFilter) {
        filtered = filtered.filter(n => n.categoryId === this.categoryFilter)
      }
      
      // 更新总数
      this.pagination.total = filtered.length
      
      // 分页处理
      const start = (this.pagination.page - 1) * this.pagination.pageSize
      const end = start + this.pagination.pageSize
      this.filteredNotices = filtered.slice(start, end)
    },
    handlePageChange(page) {
      this.pagination.page = page
      window.scrollTo({ top: 0, behavior: 'smooth' })
      this.handleSearch()
    },
    resetFilters() {
      this.searchQuery = ''
      this.categoryFilter = ''
      this.pagination.page = 1
      this.handleSearch()
    },
    getCategoryName(categoryId) {
      const category = this.categories.find(c => c.id === categoryId)
      return category ? category.categoryName : '未知分类'
    },
    getStatusType(status) {
      return status === 1 ? 'success' : 'info'
    },
    getStatusText(status) {
      const statusMap = {
        0: '草稿',
        1: '已发布',
        2: '下架'
      }
      return statusMap[status] || '未知'
    },
    formatDate(dateStr) {
      if (!dateStr) return '--'
      const date = new Date(dateStr)
      const year = date.getFullYear()
      const month = String(date.getMonth() + 1).padStart(2, '0')
      const day = String(date.getDate()).padStart(2, '0')
      return `${year}-${month}-${day}`
    },
    viewDetail(id) {
      this.$router.push(`/home/detail/${id}`)
    }
  }
}
</script>

<style scoped>
.notice-list-page {
  padding: 40px 20px;
  min-height: calc(100vh - 70px);
  background: var(--at-bg-primary);
}

.container {
  max-width: 1200px;
  margin: 0 auto;
}

/* Page Header */
.page-header {
  text-align: center;
  margin-bottom: 30px;
  position: relative;
  padding-bottom: 20px;
}

.page-header::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 60px;
  height: 3px;
  background: var(--at-gradient-primary);
  border-radius: 2px;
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

/* Search Card */
.search-card {
  margin-bottom: 20px;
  border-radius: 12px;
  position: relative;
  overflow: hidden;
}

.search-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 4px;
  height: 100%;
  background: var(--at-gradient-primary);
}

.search-bar {
  display: flex;
  gap: 15px;
  align-items: center;
}

.search-bar .el-input {
  flex: 1;
}

.search-bar .el-select {
  width: 180px;
}

/* Stats Bar */
.stats-bar {
  background: var(--at-bg-secondary);
  padding: 15px 20px;
  border-radius: 12px;
  margin-bottom: 20px;
  display: flex;
  gap: 20px;
  flex-wrap: wrap;
  border: 1px solid var(--at-bg-elevated);
}

.stat-item {
  color: var(--at-text-tertiary);
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 6px;
}

.stat-item strong {
  color: var(--at-primary);
  font-size: 16px;
}

.stat-item i {
  color: var(--at-primary);
}

/* Notices Container */
.notices-container {
  display: grid;
  gap: 20px;
  min-height: 400px;
}

.notice-card {
  background: var(--at-bg-card);
  border-radius: 12px;
  padding: 25px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  gap: 20px;
  border-left: 4px solid transparent;
  position: relative;
  overflow: hidden;
  border: 1px solid var(--at-bg-elevated);
}

.notice-card::after {
  content: '';
  position: absolute;
  top: 0;
  right: 0;
  width: 100px;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(0, 149, 137, 0.02));
  pointer-events: none;
}

.notice-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--at-shadow-dropdown);
  border-left-color: var(--at-primary);
}

.notice-number {
  width: 40px;
  height: 40px;
  background: var(--at-gradient-primary);
  color: var(--at-on-primary);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 16px;
  flex-shrink: 0;
  box-shadow: 0 2px 8px rgba(0, 149, 137, 0.3);
}

.notice-content-wrapper {
  flex: 1;
}

.notice-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
  gap: 10px;
}

.notice-title {
  font-size: 20px;
  color: var(--at-text-primary);
  margin: 0;
  font-weight: 600;
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8px;
}

.notice-summary {
  color: var(--at-text-tertiary);
  font-size: 15px;
  line-height: 1.8;
  margin-bottom: 15px;
}

.notice-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.notice-meta {
  display: flex;
  gap: 20px;
  color: var(--at-text-tertiary);
  font-size: 13px;
  flex-wrap: wrap;
}

.category-badge {
  background: var(--at-bg-elevated);
  padding: 4px 12px;
  border-radius: 12px;
  border: 1px solid var(--at-border-subtle);
  color: var(--at-text-tertiary);
}

.category-badge i {
  margin-right: 4px;
  color: var(--at-primary);
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.meta-item i {
  color: var(--at-primary);
}

/* Pagination */
.pagination-container {
  margin-top: 40px;
  text-align: center;
}

/* El-empty style */
.notices-container .el-empty {
  padding: 60px 0;
}

/* Responsive */
@media (max-width: 768px) {
  .search-bar {
    flex-direction: column;
  }

  .search-bar .el-input,
  .search-bar .el-select {
    width: 100%;
  }

  .notice-card {
    flex-direction: column;
  }

  .notice-number {
    align-self: flex-start;
  }

  .notice-footer {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }

  .stats-bar {
    flex-direction: column;
    gap: 10px;
  }
}
</style>
