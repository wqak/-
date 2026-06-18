<template>
  <div class="home-index">
    <!-- Banner 轮播 -->
    <section class="banner-section">
      <el-carousel
        ref="carousel"
        height="420px"
        :autoplay="true"
        indicator-position="none"
        @mouseenter.native="onCarouselMouseEnter"
        @mouseleave.native="onCarouselMouseLeave">
        <el-carousel-item v-for="(item, index) in banners" :key="index">
          <div
            class="banner-slide"
            :style="{ backgroundImage: `url(${item.backgroundImage})`, backgroundSize: 'cover', backgroundPosition: 'center' }"
          >
            <div class="banner-content">
              <h2 class="banner-title">{{ item.title }}</h2>
              <p class="banner-subtitle">{{ item.subtitle }}</p>
              <el-button type="primary" size="large" class="banner-btn" @click="$router.push('/home/list')">
                {{ item.buttonText }} <i class="el-icon-arrow-right"></i>
              </el-button>
            </div>
          </div>
        </el-carousel-item>
      </el-carousel>
      <!-- 底部波浪 -->
      <div class="wave-divider">
        <svg viewBox="0 0 1440 60" preserveAspectRatio="none">
          <path d="M0,30 C360,60 1080,0 1440,30 L1440,60 L0,60 Z" fill="#f5f7fa"></path>
        </svg>
      </div>
    </section>

    <!-- 快捷功能区 -->
    <section class="quick-actions container" ref="quickActions">
      <div class="action-grid">
        <div class="action-item" @click="$router.push('/home/list')">
          <i class="el-icon-document"></i>
          <span>全部公告</span>
        </div>
        <div class="action-item" @click="$router.push('/register')" v-if="!isLoggedIn">
          <i class="el-icon-user-solid"></i>
          <span>免费注册</span>
        </div>
        <div class="action-item" @click="$router.push('/admin/dashboard')" v-if="userRole === 'admin'">
          <i class="el-icon-s-tools"></i>
          <span>后台管理</span>
        </div>
        <div class="action-item" @click="$router.push('/user/favorites')" v-if="isLoggedIn">
          <i class="el-icon-star-on"></i>
          <span>我的收藏</span>
        </div>
      </div>
    </section>

    <!-- 分类快捷入口 -->
    <section class="category-section container section-animate" ref="categorySection">
      <div class="section-header">
        <h3 class="section-title">
          <i class="el-icon-folder-opened"></i> 公告分类
        </h3>
        <el-button type="text" class="section-more" @click="$router.push('/home/list')">
          查看全部 <i class="el-icon-arrow-right"></i>
        </el-button>
      </div>

      <div class="category-grid">
        <div
          v-for="(category, idx) in categories"
          :key="category.id"
          class="category-card"
          :style="{ animationDelay: idx * 0.08 + 's' }"
          @click="filterByCategory(category.id)"
        >
          <div class="category-icon-wrapper">
            <i :class="getCategoryIcon(category.id)"></i>
          </div>
          <h4>{{ category.categoryName }}</h4>
          <p>查看该分类下的所有公告</p>
          <div class="category-count">{{ getCategoryCount(category.id) }} 条</div>
        </div>
      </div>
    </section>

    <!-- 最新公告 + 热门排行 -->
    <section class="content-section container section-animate" ref="contentSection">
      <div class="content-grid">
        <!-- 左侧：最新公告 -->
        <div class="latest-notices">
          <div class="section-header">
            <h3 class="section-title">
              <i class="el-icon-bell"></i> 最新公告
            </h3>
            <el-button type="text" class="section-more" @click="$router.push('/home/list')">
              更多 <i class="el-icon-arrow-right"></i>
            </el-button>
          </div>

          <div class="notice-list">
            <!-- 加载骨架屏 -->
            <template v-if="loading">
              <div v-for="i in 4" :key="'skeleton-' + i" class="notice-item notice-skeleton">
                <div class="notice-left">
                  <div class="skeleton-block skeleton-date"></div>
                </div>
                <div class="notice-right">
                  <div class="skeleton-block skeleton-title"></div>
                  <div class="skeleton-block skeleton-text"></div>
                  <div class="skeleton-block skeleton-meta"></div>
                </div>
              </div>
            </template>
            <!-- 空状态 -->
            <template v-else-if="!latestNotices.length">
              <div class="empty-state">
                <i class="el-icon-document"></i>
                <p>暂无最新公告</p>
                <span>请稍后再来看看</span>
              </div>
            </template>
            <!-- 公告列表 -->
            <template v-else>
              <div
                v-for="notice in latestNotices"
                :key="notice.id"
                class="notice-item"
                @click="viewDetail(notice.id)"
              >
                <div class="notice-left">
                  <div class="notice-date">
                    <div class="date-day">{{ formatDateDay(notice.createTime) }}</div>
                    <div class="date-month">{{ formatDateMonth(notice.createTime) }}</div>
                  </div>
                </div>
                <div class="notice-right">
                  <div class="notice-header">
                    <h4 class="notice-title">
                      <el-tag v-if="notice.isTop" type="danger" size="mini" effect="dark">置顶</el-tag>
                      {{ notice.title }}
                    </h4>
                  </div>
                  <p class="notice-summary">{{ notice.content | truncate(80) }}</p>
                  <div class="notice-footer">
                    <span class="notice-category">
                      <i class="el-icon-folder"></i> {{ notice.categoryName }}
                    </span>
                    <span class="notice-publisher">
                      <i class="el-icon-user"></i> {{ notice.publisherName || '管理员' }}
                    </span>
                    <span class="notice-views">
                      <i class="el-icon-view"></i> {{ notice.viewCount || 0 }}
                    </span>
                  </div>
                </div>
              </div>
            </template>
          </div>
        </div>

        <!-- 右侧：热门排行 -->
        <div class="hot-notices">
          <div class="section-header">
            <h3 class="section-title">
              <i class="el-icon-fire"></i> 热门排行
            </h3>
          </div>

          <div class="hot-list">
            <template v-if="loading">
              <div v-for="i in 3" :key="'hot-skeleton-' + i" class="hot-item">
                <div class="skeleton-block skeleton-rank"></div>
                <div class="hot-info">
                  <div class="skeleton-block skeleton-hot-title"></div>
                  <div class="skeleton-block skeleton-hot-meta"></div>
                </div>
              </div>
            </template>
            <template v-else-if="!hotNotices.length">
              <div class="empty-state empty-hot">
                <i class="el-icon-fire"></i>
                <p>暂无热门公告</p>
              </div>
            </template>
            <template v-else>
              <div
                v-for="(notice, index) in hotNotices"
                :key="notice.id"
                class="hot-item"
                @click="viewDetail(notice.id)"
              >
                <div class="hot-rank" :class="'rank-' + (index + 1)">
                  <template v-if="index === 0">
                    <i class="el-icon-fire"></i>
                    <span>1</span>
                  </template>
                  <template v-else>{{ index + 1 }}</template>
                </div>
                <div class="hot-info">
                  <h5 class="hot-title">
                    <el-tag v-if="notice.isTop" type="danger" size="mini" effect="dark">置顶</el-tag>
                    {{ notice.title }}
                  </h5>
                  <div class="hot-meta">
                    <span><i class="el-icon-view"></i> {{ notice.viewCount || 0 }} 阅读</span>
                    <span><i class="el-icon-time"></i> {{ formatShortDate(notice.createTime) }}</span>
                  </div>
                  <div class="hot-bar">
                    <div class="hot-bar-fill" :style="{ width: getHotPercent(notice.viewCount) + '%' }"></div>
                  </div>
                </div>
              </div>
            </template>
          </div>
        </div>
      </div>
    </section>

    <!-- 统计信息 -->
    <section class="stats-section section-animate" ref="statsSection">
      <div class="container stats-grid">
        <div class="stat-item">
          <i class="el-icon-document-checked"></i>
          <div class="stat-number">
            <count-up :end="stats.totalNotices" :duration="2"></count-up>
          </div>
          <div class="stat-label">公告总数</div>
        </div>
        <div class="stat-item">
          <i class="el-icon-success"></i>
          <div class="stat-number">
            <count-up :end="stats.publishedNotices" :duration="2"></count-up>
          </div>
          <div class="stat-label">已发布公告</div>
        </div>
        <div class="stat-item">
          <i class="el-icon-folder-opened"></i>
          <div class="stat-number">
            <count-up :end="stats.categories" :duration="2"></count-up>
          </div>
          <div class="stat-label">分类数量</div>
        </div>
        <div class="stat-item">
          <i class="el-icon-timer"></i>
          <div class="stat-number">
            <count-up :end="stats.todayNotices" :duration="2"></count-up>
          </div>
          <div class="stat-label">今日更新</div>
        </div>
      </div>
    </section>

    <!-- 回到顶部 -->
    <transition name="fade">
      <div
        class="back-to-top"
        v-show="showBackTop"
        @click="scrollToTop"
        title="回到顶部"
      >
        <i class="el-icon-arrow-up"></i>
      </div>
    </transition>
  </div>
</template>

<script>
import { getCategories } from '@/api/category'
import { getNotices } from '@/api/notice'
import { useAuthStore } from '@/stores/auth'

// 数字滚动组件
const CountUp = {
  props: {
    end: { type: Number, default: 0 },
    duration: { type: Number, default: 2 }
  },
  data() {
    return { current: 0, timer: null }
  },
  watch: {
    end: {
      immediate: true,
      handler(val) {
        this.animate(val)
      }
    }
  },
  methods: {
    animate(end) {
      if (this.timer) clearInterval(this.timer)
      this.current = 0
      const steps = Math.max(this.duration * 30, 1)
      const increment = end / steps
      let step = 0
      this.timer = setInterval(() => {
        step++
        this.current = Math.min(Math.round(increment * step), end)
        if (step >= steps) clearInterval(this.timer)
      }, 1000 / 30)
    }
  },
  render(h) {
    return h('span', {}, this.current)
  }
}

export default {
  name: 'HomeIndex',
  components: { CountUp },
  data() {
    return {
      banners: [
        {
          title: '欢迎来到校园公告资讯平台',
          subtitle: '及时获取最新校园资讯，不错过任何重要信息',
          buttonText: '查看全部公告',
          backgroundImage: '/images/01.jpg'
        },
        {
          title: '校园生活精彩无限',
          subtitle: '了解最新活动安排、教学通知和校园动态',
          buttonText: '浏览热门公告',
          backgroundImage: '/images/02.jpg'
        },
        {
          title: '便捷的信息获取方式',
          subtitle: '分类清晰、检索方便，快速找到您需要的信息',
          buttonText: '立即体验',
          backgroundImage: '/images/03.jpg'
        }
      ],
      categories: [],
      latestNotices: [],
      hotNotices: [],
      allNotices: [],
      stats: {
        totalNotices: 0,
        publishedNotices: 0,
        categories: 0,
        todayNotices: 0
      },
      currentUserName: '',
      userRole: '',
      showBackTop: false,
      observer: null,
      loading: true
    }
  },
  computed: {
    isLoggedIn() {
      return !!localStorage.getItem('token')
    }
  },
  filters: {
    truncate(value, length = 100) {
      if (value && value.length > length) {
        return value.substring(0, length) + '...'
      }
      return value
    }
  },
  created() {
    this.loadUserInfo()
    this.fetchData()
  },
  mounted() {
    this.$nextTick(() => {
      this.initScrollObserver()
      this.initBackToTop()
    })
  },
  beforeDestroy() {
    if (this.observer) this.observer.disconnect()
    window.removeEventListener('scroll', this.handleScroll)
  },
  methods: {
    loadUserInfo() {
      const authStore = useAuthStore()
      this.currentUserName = authStore.currentUserName || '用户'
      this.userRole = authStore.userRole || ''
    },
    async fetchData() {
      this.loading = true
      try {
        const [categoriesRes, noticesRes] = await Promise.all([
          getCategories(),
          getNotices({ page: 1, pageSize: 200 })
        ])

        this.categories = categoriesRes.data
        this.allNotices = noticesRes.data.filter(n => n.status === 1)

        // 最新公告（严格按发布时间倒序，取前6条）
        this.latestNotices = [...this.allNotices]
          .sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
          .slice(0, 4)

        // 热门公告（按浏览量排序，取前5条）
        this.hotNotices = [...this.allNotices]
          .sort((a, b) => (b.viewCount || 0) - (a.viewCount || 0))
          .slice(0, 5)

        // 统计数据
        const today = new Date()
        const todayStr = `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`
        const todayNotices = this.allNotices.filter(n =>
          n.createTime && n.createTime.startsWith(todayStr)
        )

        this.stats.totalNotices = this.allNotices.length
        this.stats.publishedNotices = this.allNotices.length
        this.stats.categories = this.categories.length
        this.stats.todayNotices = todayNotices.length
      } catch (error) {
        console.error(error)
      } finally {
        this.loading = false
      }
    },
    getCategoryIcon(id) {
      const icons = {
        1: 'el-icon-bell',
        2: 'el-icon-document',
        3: 'el-icon-camera',
        4: 'el-icon-suitcase',
        5: 'el-icon-warning-outline'
      }
      return icons[id] || 'el-icon-document'
    },
    getCategoryCount(categoryId) {
      if (!this.allNotices.length) return 0
      return this.allNotices.filter(n => n.categoryId === categoryId).length
    },
    getStatusType(status) {
      return status === 1 ? 'success' : 'info'
    },
    getStatusText(status) {
      const statusMap = { 0: '草稿', 1: '已发布', 2: '下架' }
      return statusMap[status] || '未知'
    },
    formatDateDay(dateStr) {
      if (!dateStr) return '--'
      const date = new Date(dateStr)
      return String(date.getDate()).padStart(2, '0')
    },
    formatDateMonth(dateStr) {
      if (!dateStr) return '--'
      const date = new Date(dateStr)
      const months = ['一月', '二月', '三月', '四月', '五月', '六月',
                      '七月', '八月', '九月', '十月', '十一月', '十二月']
      return months[date.getMonth()]
    },
    formatShortDate(dateStr) {
      if (!dateStr) return '--'
      const date = new Date(dateStr)
      return `${date.getMonth() + 1}-${date.getDate()}`
    },
    filterByCategory(categoryId) {
      this.$router.push({ path: '/home/list', query: { categoryId } })
    },
    getHotPercent(viewCount) {
      if (!this.hotNotices.length) return 0
      const maxViews = Math.max(...this.hotNotices.map(n => n.viewCount || 0))
      if (maxViews === 0) return 0
      return Math.max((viewCount || 0) / maxViews * 100, 10)
    },
    viewDetail(id) {
      this.$router.push(`/home/detail/${id}`)
    },
    onCarouselMouseEnter() {
      const carousel = this.$refs.carousel
      if (carousel && carousel.pauseTimer) carousel.pauseTimer()
    },
    onCarouselMouseLeave() {
      const carousel = this.$refs.carousel
      if (carousel && carousel.startTimer) carousel.startTimer()
    },
    // 滚动到顶部
    scrollToTop() {
      window.scrollTo({ top: 0, behavior: 'smooth' })
    },
    handleScroll() {
      this.showBackTop = window.scrollY > 400
    },
    initBackToTop() {
      window.addEventListener('scroll', this.handleScroll)
    },
    // 交叉观察器 — 节滚动入场动画
    initScrollObserver() {
      this.observer = new IntersectionObserver((entries) => {
        entries.forEach(entry => {
          if (entry.isIntersecting) {
            entry.target.classList.add('animate-in')
            this.observer.unobserve(entry.target)
          }
        })
      }, { threshold: 0.15 })

      this.$nextTick(() => {
        document.querySelectorAll('.section-animate').forEach(el => {
          this.observer.observe(el)
        })
      })
    }
  }
}
</script>

<style scoped>
.home-index {
  min-height: calc(100vh - 70px);
  background: var(--at-bg-primary);
}

/* ==================== Banner ==================== */
.banner-section {
  margin-bottom: 0;
  position: relative;
}

.banner-slide {
  height: 420px;
  display: flex;
  align-items: center;
  justify-content: center;
  text-align: center;
  color: white;
  position: relative;
}

.banner-slide::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.15);
  z-index: 1;
  pointer-events: none;
}

.banner-content {
  max-width: 800px;
  padding: 20px;
  position: relative;
  z-index: 2;
}

.banner-title {
  font-size: 44px;
  margin-bottom: 20px;
  font-weight: 700;
  text-shadow: 0 2px 12px rgba(0, 0, 0, 0.25);
  animation: fadeInDown 0.8s ease-out;
  letter-spacing: 2px;
}

.banner-subtitle {
  font-size: 18px;
  margin-bottom: 35px;
  opacity: 0.95;
  line-height: 1.6;
  animation: fadeInUp 0.8s ease-out 0.2s both;
}

.banner-btn {
  height: 46px;
  padding: 0 32px;
  font-size: 16px;
  border-radius: 23px;
  letter-spacing: 1px;
  animation: fadeInUp 0.8s ease-out 0.4s both;
}

/* 波浪分割 */
.wave-divider {
  position: relative;
  height: 60px;
  margin-top: -59px;
  z-index: 10;
  pointer-events: none;
}

.wave-divider svg {
  display: block;
  width: 100%;
  height: 60px;
}

.wave-divider svg path {
  fill: var(--at-bg-secondary) !important;
}

/* ==================== Keyframes ==================== */
@keyframes fadeInDown {
  from { opacity: 0; transform: translateY(-30px); }
  to   { opacity: 1; transform: translateY(0); }
}

@keyframes fadeInUp {
  from { opacity: 0; transform: translateY(30px); }
  to   { opacity: 1; transform: translateY(0); }
}

@keyframes cardIn {
  from { opacity: 0; transform: translateY(40px) scale(0.95); }
  to   { opacity: 1; transform: translateY(0) scale(1); }
}

/* ==================== Quick Actions ==================== */
.quick-actions {
  padding: 30px 20px;
  background: var(--at-bg-secondary);
  margin-bottom: 30px;
}

.action-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  gap: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.action-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 22px 16px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  background: var(--at-gradient-primary);
  color: var(--at-on-primary);
  position: relative;
  overflow: hidden;
}

.action-item::after {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 50%;
  transition: width 0.6s, height 0.6s, top 0.6s, left 0.6s;
}

.action-item:hover::after {
  width: 300px;
  height: 300px;
  top: -100px;
  left: -100px;
}

.action-item:hover {
  transform: translateY(-6px);
  box-shadow: 0 12px 28px rgba(0, 149, 137, 0.45);
}

.action-item i {
  font-size: 34px;
  margin-bottom: 10px;
  transition: transform 0.3s;
  position: relative;
  z-index: 1;
}

.action-item:hover i {
  transform: scale(1.15);
}

.action-item span {
  font-size: 14px;
  font-weight: 500;
  position: relative;
  z-index: 1;
}

/* ==================== Category Section ==================== */
.category-section {
  padding: 40px 20px;
  background: var(--at-bg-secondary);
  margin-bottom: 30px;
  border-radius: 12px;
  border: 1px solid var(--at-bg-elevated);
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  position: relative;
}

.section-header::after {
  content: '';
  position: absolute;
  bottom: -10px;
  left: 0;
  width: 50px;
  height: 3px;
  background: var(--at-gradient-primary);
  border-radius: 2px;
}

.section-title {
  font-size: 24px;
  color: var(--at-text-primary);
  font-weight: 600;
  display: flex;
  align-items: center;
  gap: 10px;
}

.section-title i {
  color: var(--at-primary);
  font-size: 26px;
}

.section-more {
  font-size: 14px;
  transition: all 0.3s;
  color: var(--at-primary) !important;
}

.section-more:hover {
  transform: translateX(3px);
}

.category-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 20px;
}

.category-card {
  background: var(--at-bg-card);
  border-radius: 14px;
  padding: 28px 20px;
  text-align: center;
  cursor: pointer;
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
  border: 1px solid var(--at-bg-elevated);
  position: relative;
  overflow: hidden;
  animation: cardIn 0.5s ease-out both;
}

.category-card::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 4px;
  background: var(--at-gradient-primary);
  transform: scaleX(0);
  transition: transform 0.35s;
}

.category-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 16px 32px rgba(0, 0, 0, 0.5);
  border-color: rgba(0, 149, 137, 0.3);
}

.category-card:hover::before {
  transform: scaleX(1);
}

.category-icon-wrapper {
  width: 70px;
  height: 70px;
  margin: 0 auto 15px;
  background: var(--at-gradient-primary);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(0, 149, 137, 0.3);
  transition: transform 0.3s;
}

.category-card:hover .category-icon-wrapper {
  transform: scale(1.1);
}

.category-icon-wrapper i {
  font-size: 32px;
  color: var(--at-on-primary);
}

.category-card h4 {
  font-size: 18px;
  color: var(--at-text-primary);
  margin-bottom: 8px;
  font-weight: 600;
}

.category-card p {
  color: var(--at-text-tertiary);
  font-size: 13px;
  margin-bottom: 12px;
  line-height: 1.5;
}

.category-count {
  display: inline-block;
  padding: 4px 14px;
  background: var(--at-gradient-primary);
  color: var(--at-on-primary);
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  transition: all 0.3s;
}

.category-card:hover .category-count {
  box-shadow: 0 4px 12px rgba(0, 149, 137, 0.4);
}

/* ==================== Content Section ==================== */
.content-section {
  padding: 40px 20px;
}

.content-grid {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 30px;
  max-width: 1200px;
  margin: 0 auto;
}

.latest-notices,
.hot-notices {
  background: var(--at-bg-secondary);
  border-radius: 14px;
  padding: 25px;
  border: 1px solid var(--at-bg-elevated);
}

.notice-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.notice-item {
  display: flex;
  gap: 18px;
  padding: 18px;
  border-radius: 12px;
  background: var(--at-bg-card);
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  border-left: 4px solid transparent;
}

.notice-item:hover {
  background: var(--at-bg-elevated);
  border-left-color: var(--at-primary);
  box-shadow: 0 6px 20px rgba(0, 0, 0, 0.4);
  transform: translateX(4px);
}

.notice-left {
  flex-shrink: 0;
}

.notice-date {
  width: 60px;
  height: 60px;
  background: var(--at-gradient-primary);
  border-radius: 10px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: var(--at-on-primary);
}

.notice-item:hover .notice-date {
  box-shadow: 0 4px 12px rgba(0, 149, 137, 0.35);
}

.date-day {
  font-size: 24px;
  font-weight: bold;
  line-height: 1;
}

.date-month {
  font-size: 12px;
  opacity: 0.9;
  margin-top: 4px;
}

.notice-right {
  flex: 1;
  min-width: 0;
}

.notice-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 8px;
  gap: 10px;
}

.notice-title {
  font-size: 16px;
  color: var(--at-text-primary);
  font-weight: 600;
  flex: 1;
  display: flex;
  align-items: center;
  gap: 8px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.notice-summary {
  color: var(--at-text-tertiary);
  font-size: 13px;
  line-height: 1.6;
  margin-bottom: 10px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.notice-footer {
  display: flex;
  justify-content: space-between;
  color: var(--at-text-tertiary);
  font-size: 12px;
}

.notice-category i,
.notice-views i,
.notice-publisher i {
  margin-right: 4px;
  color: var(--at-primary);
}

.notice-publisher {
  color: var(--at-text-tertiary);
  font-size: 12px;
}

/* ==================== Hot Notices ==================== */
.hot-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.hot-item {
  display: flex;
  gap: 14px;
  padding: 14px;
  border-radius: 10px;
  background: var(--at-bg-card);
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.hot-item:hover {
  background: var(--at-bg-elevated);
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.3);
  transform: translateX(4px);
}

/* ==================== Skeleton Loading ==================== */
.notice-skeleton {
  cursor: default !important;
  pointer-events: none;
}

.notice-skeleton:hover {
  background: var(--at-bg-card) !important;
  border-left-color: transparent !important;
  box-shadow: none !important;
  transform: none !important;
}

.skeleton-block {
  background: linear-gradient(90deg, var(--at-bg-elevated) 25%, var(--at-bg-hover) 50%, var(--at-bg-elevated) 75%);
  background-size: 200% 100%;
  animation: skeleton-shimmer 1.5s infinite;
  border-radius: 6px;
}

.skeleton-date {
  width: 60px;
  height: 60px;
  border-radius: 10px;
}

.skeleton-title {
  width: 70%;
  height: 18px;
  margin-bottom: 10px;
}

.skeleton-text {
  width: 100%;
  height: 14px;
  margin-bottom: 8px;
}

.skeleton-meta {
  width: 40%;
  height: 12px;
}

.skeleton-rank {
  width: 34px;
  height: 34px;
  border-radius: 8px;
  flex-shrink: 0;
}

.skeleton-hot-title {
  width: 80%;
  height: 16px;
  margin-bottom: 8px;
}

.skeleton-hot-meta {
  width: 50%;
  height: 12px;
}

@keyframes skeleton-shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

/* ==================== Empty State ==================== */
.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: var(--at-text-muted);
}

.empty-state i {
  font-size: 48px;
  margin-bottom: 12px;
  display: block;
}

.empty-state p {
  font-size: 15px;
  color: var(--at-text-tertiary);
  margin-bottom: 6px;
}

.empty-state span {
  font-size: 13px;
  color: var(--at-text-muted);
}

.empty-hot {
  padding: 30px 20px;
}

.empty-hot i {
  font-size: 36px;
}

.hot-rank {
  width: 34px;
  height: 34px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 15px;
  flex-shrink: 0;
  background: var(--at-bg-hover);
  color: var(--at-text-tertiary);
  transition: all 0.3s;
}

.hot-item:hover .hot-rank {
  transform: scale(1.15);
}

.rank-1 {
  width: 42px;
  height: 42px;
  flex-direction: column;
  gap: 1px;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
  box-shadow: 0 3px 10px rgba(245, 87, 108, 0.3);
  animation: rank-1-fire 2s ease-in-out infinite;
}

.rank-1 i {
  font-size: 14px;
  animation: fire-burn 1s ease-in-out infinite alternate;
}

.rank-1 span {
  font-size: 11px;
  line-height: 1;
}

@keyframes rank-1-fire {
  0%, 100% { box-shadow: 0 3px 10px rgba(245, 87, 108, 0.3); }
  50% { box-shadow: 0 3px 20px rgba(245, 87, 108, 0.6), 0 0 30px rgba(245, 87, 108, 0.2); }
}

@keyframes fire-burn {
  0% { transform: scale(1) rotate(0deg); }
  50% { transform: scale(1.15) rotate(-5deg); }
  100% { transform: scale(1.1) rotate(5deg); }
}

.rank-2 {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
  color: white;
  box-shadow: 0 3px 10px rgba(79, 172, 254, 0.3);
}

.rank-3 {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
  color: white;
  box-shadow: 0 3px 10px rgba(67, 233, 123, 0.3);
}

.rank-4 {
  background: linear-gradient(135deg, #f6d365 0%, #fda085 100%);
  color: white;
  box-shadow: 0 3px 10px rgba(253, 160, 133, 0.3);
}

.rank-5 {
  background: linear-gradient(135deg, #a8c0ff 0%, #3f2b96 100%);
  color: white;
  box-shadow: 0 3px 10px rgba(63, 43, 150, 0.3);
}

/* 热度条 */
.hot-bar {
  height: 3px;
  background: var(--at-bg-hover);
  border-radius: 2px;
  margin-top: 8px;
  overflow: hidden;
}

.hot-bar-fill {
  height: 100%;
  border-radius: 2px;
  background: var(--at-gradient-horizontal);
  transition: width 0.8s cubic-bezier(0.4, 0, 0.2, 1);
}

.hot-item:hover .hot-bar-fill {
  background: linear-gradient(90deg, var(--at-primary-hover), var(--at-primary));
}

.hot-info {
  flex: 1;
  min-width: 0;
}

.hot-title {
  font-size: 14px;
  color: var(--at-text-primary);
  margin-bottom: 6px;
  font-weight: 500;
  line-height: 1.4;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.hot-meta {
  display: flex;
  gap: 12px;
  color: var(--at-text-tertiary);
  font-size: 12px;
}

.hot-meta i {
  margin-right: 3px;
}

/* ==================== Stats Section ==================== */
.stats-section {
  background: var(--at-gradient-primary);
  padding: 60px 20px;
  color: var(--at-on-primary);
  margin-top: 40px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 30px;
  text-align: center;
}

.stat-item {
  padding: 20px;
  transition: all 0.3s;
}

.stat-item:hover {
  transform: translateY(-4px);
}

.stat-item i {
  font-size: 48px;
  margin-bottom: 15px;
  opacity: 0.9;
}

.stat-number {
  font-size: 48px;
  font-weight: bold;
  margin-bottom: 10px;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
}

.stat-label {
  font-size: 16px;
  opacity: 0.9;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
}

/* ==================== Back to Top ==================== */
.back-to-top {
  position: fixed;
  bottom: 40px;
  right: 30px;
  width: 44px;
  height: 44px;
  background: var(--at-gradient-primary);
  color: var(--at-on-primary);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  z-index: 999;
  box-shadow: 0 4px 16px rgba(0, 149, 137, 0.3);
  transition: all 0.3s;
}

.back-to-top:hover {
  transform: translateY(-3px);
  box-shadow: 0 6px 20px rgba(0, 149, 137, 0.4);
}

.back-to-top i {
  font-size: 20px;
}

/* ==================== Section Scroll Animations ==================== */
.section-animate {
  opacity: 0;
  transform: translateY(30px);
  transition: all 0.7s cubic-bezier(0.4, 0, 0.2, 1);
}

.section-animate.animate-in {
  opacity: 1;
  transform: translateY(0);
}

/* Fade transition for back-to-top */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s;
}
.fade-enter,
.fade-leave-to {
  opacity: 0;
}

/* ==================== Responsive ==================== */
@media (max-width: 992px) {
  .content-grid {
    grid-template-columns: 1fr;
  }
  .banner-btn {
    height: 40px;
    padding: 0 24px;
    font-size: 14px;
  }
}

@media (max-width: 768px) {
  .banner-slide {
    height: 300px;
  }
  .banner-title {
    font-size: 28px;
  }
  .banner-subtitle {
    font-size: 14px;
  }
  .banner-content {
    max-width: 100%;
  }
  .category-grid {
    grid-template-columns: repeat(auto-fit, minmax(150px, 1fr));
  }
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .stat-number {
    font-size: 36px;
  }
  .stat-item i {
    font-size: 36px;
  }
  .stats-section {
    padding: 40px 16px;
  }
  .content-section {
    padding: 24px 12px;
  }
  .category-section {
    padding: 24px 12px;
  }
  .section-title {
    font-size: 20px;
  }
  .notice-item {
    flex-direction: column;
    gap: 10px;
  }
  .notice-left {
    display: flex;
    justify-content: flex-start;
  }
  .notice-date {
    width: 50px;
    height: 50px;
  }
  .date-day {
    font-size: 20px;
  }
  .notice-footer {
    flex-wrap: wrap;
    gap: 8px;
  }
  .back-to-top {
    bottom: 24px;
    right: 16px;
    width: 38px;
    height: 38px;
  }
}

@media (max-width: 576px) {
  .banner-slide {
    height: 240px;
  }
  .banner-title {
    font-size: 22px;
    margin-bottom: 12px;
  }
  .banner-subtitle {
    font-size: 12px;
    margin-bottom: 20px;
  }
  .banner-btn {
    height: 36px;
    padding: 0 18px;
    font-size: 13px;
  }
  .action-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }
  .action-item {
    padding: 16px 12px;
  }
  .action-item i {
    font-size: 26px;
  }
  .category-grid {
    display: flex;
    overflow-x: auto;
    -webkit-overflow-scrolling: touch;
    gap: 12px;
    padding-bottom: 8px;
    scroll-snap-type: x mandatory;
  }
  .category-grid::-webkit-scrollbar {
    height: 3px;
  }
  .category-grid::-webkit-scrollbar-thumb {
    background: var(--at-border);
    border-radius: 2px;
  }
  .category-card {
    flex: 0 0 160px;
    scroll-snap-align: start;
    padding: 20px 14px;
  }
  .category-icon-wrapper {
    width: 56px;
    height: 56px;
  }
  .category-icon-wrapper i {
    font-size: 24px;
  }
  .category-card h4 {
    font-size: 15px;
  }
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
  }
  .stat-item {
    padding: 12px;
  }
  .stat-number {
    font-size: 28px;
  }
  .stat-label {
    font-size: 13px;
  }
  .stat-item i {
    font-size: 30px;
    margin-bottom: 10px;
  }
  .section-title {
    font-size: 18px;
  }
  .section-header {
    margin-bottom: 20px;
  }
}
</style>
