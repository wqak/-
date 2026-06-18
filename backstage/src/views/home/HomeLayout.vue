<template>
  <div class="home-layout">
    <!-- 顶部导航 -->
    <header class="layout-header">
      <div class="header-content">
        <div class="logo-section" @click="goHome">
          <img src="/images/logo.png" alt="校园公告" class="logo-img">
          <div class="logo-text-group">
            <span class="logo-title">柳橙汁校讯</span>
            <span class="logo-subtitle">Campus Notice System</span>
          </div>
        </div>

        <nav class="nav-menu">
          <router-link to="/home/index" class="nav-item" active-class="active">
            <i class="el-icon-s-home"></i> 首页
          </router-link>
          <router-link to="/home/list" class="nav-item" active-class="active">
            <i class="el-icon-document"></i> 公告列表
          </router-link>

          <!-- 未登录显示 -->
          <template v-if="!isLoggedIn">
            <el-button type="primary" size="small" round @click="$router.push('/login')">
              <i class="el-icon-user"></i> 登录
            </el-button>
            <el-button type="success" size="small" round @click="$router.push('/register')">
              <i class="el-icon-edit"></i> 注册
            </el-button>
          </template>

          <!-- 已登录显示 -->
          <el-dropdown v-else @command="handleUserCommand" trigger="click">
            <span class="user-info">
              <el-avatar :size="32" :src="userAvatar || defaultAvatar" icon="el-icon-user-solid"></el-avatar>
              <span class="user-name">{{ currentUserName }}</span>
              <el-tag :type="isAdmin ? 'danger' : 'success'" size="mini" effect="dark">
                {{ isAdmin ? '管理员' : '学生' }}
              </el-tag>
              <i class="el-icon-arrow-down el-icon--right"></i>
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item command="profile">
                <i class="el-icon-user"></i> 个人中心
              </el-dropdown-item>
              <el-dropdown-item command="favorites">
                <i class="el-icon-star-on"></i> 我的收藏
              </el-dropdown-item>
              <el-dropdown-item command="comments">
                <i class="el-icon-chat-dot-round"></i> 我的评论
              </el-dropdown-item>
              <el-dropdown-item command="history">
                <i class="el-icon-time"></i> 阅读历史
              </el-dropdown-item>
              <el-dropdown-item command="subscriptions">
                <i class="el-icon-bell"></i> 公告订阅
              </el-dropdown-item>
              <el-dropdown-item command="notifications">
                <i class="el-icon-bell"></i> 消息通知
                <el-badge v-if="unreadCount > 0" :value="unreadCount" class="badge"></el-badge>
              </el-dropdown-item>
              <el-dropdown-item command="feedback">
                <i class="el-icon-edit-outline"></i> 意见反馈
              </el-dropdown-item>
              <el-dropdown-item command="help">
                <i class="el-icon-info"></i> 帮助中心
              </el-dropdown-item>
              <el-dropdown-item v-if="isAdmin" command="admin" divided>
                <i class="el-icon-s-management"></i> 后台管理
              </el-dropdown-item>
              <el-dropdown-item command="logout" divided>
                <i class="el-icon-switch-button"></i> 退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
          <!-- 移动端汉堡菜单按钮 -->
          <div class="hamburger-btn" @click="toggleMobileMenu">
            <i :class="mobileMenuOpen ? 'el-icon-close' : 'el-icon-s-fold'"></i>
          </div>
        </nav>
      </div>
    </header>

    <!-- 移动端侧边抽屉 -->
    <transition name="slide-drawer">
      <div v-if="mobileMenuOpen" class="mobile-drawer-overlay" @click="closeMobileMenu"></div>
    </transition>
    <transition name="slide-drawer">
      <div v-if="mobileMenuOpen" class="mobile-drawer">
        <div class="drawer-header">
          <img src="/images/logo.png" alt="校园公告" class="drawer-logo">
          <span class="drawer-title">柳橙汁校讯</span>
        </div>
        <div class="drawer-nav">
          <div class="drawer-nav-item" :class="{ active: $route.path === '/home/index' }" @click="handleMobileNav('/home/index')">
            <i class="el-icon-s-home"></i> 首页
          </div>
          <div class="drawer-nav-item" :class="{ active: $route.path === '/home/list' }" @click="handleMobileNav('/home/list')">
            <i class="el-icon-document"></i> 公告列表
          </div>
          <div class="drawer-divider"></div>
          <template v-if="!isLoggedIn">
            <div class="drawer-nav-item" @click="handleMobileNav('/login')">
              <i class="el-icon-user"></i> 登录
            </div>
            <div class="drawer-nav-item" @click="handleMobileNav('/register')">
              <i class="el-icon-edit"></i> 注册
            </div>
          </template>
          <template v-else>
            <div class="drawer-user-info">
              <el-avatar :size="40" :src="userAvatar || defaultAvatar" icon="el-icon-user-solid"></el-avatar>
              <div class="drawer-user-detail">
                <span class="drawer-user-name">{{ currentUserName }}</span>
                <el-tag :type="isAdmin ? 'danger' : 'success'" size="mini" effect="dark">
                  {{ isAdmin ? '管理员' : '学生' }}
                </el-tag>
              </div>
            </div>
            <div class="drawer-nav-item" @click="handleMobileNav(isAdmin ? '/admin/profile' : '/user/profile')">
              <i class="el-icon-user"></i> 个人中心
            </div>
            <div class="drawer-nav-item" @click="handleMobileNav('/user/favorites')">
              <i class="el-icon-star-on"></i> 我的收藏
            </div>
            <div class="drawer-nav-item" @click="handleMobileNav('/user/comments')">
              <i class="el-icon-chat-dot-round"></i> 我的评论
            </div>
            <div class="drawer-nav-item" @click="handleMobileNav('/user/history')">
              <i class="el-icon-time"></i> 阅读历史
            </div>
            <div class="drawer-nav-item" @click="handleMobileNav('/user/notifications')">
              <i class="el-icon-bell"></i> 消息通知
              <el-badge v-if="unreadCount > 0" :value="unreadCount" class="badge"></el-badge>
            </div>
            <div class="drawer-divider"></div>
            <div class="drawer-nav-item" @click="handleMobileNav('/user/help')">
              <i class="el-icon-info"></i> 帮助中心
            </div>
            <div class="drawer-nav-item" @click="handleMobileNav('/user/feedback')">
              <i class="el-icon-edit-outline"></i> 意见反馈
            </div>
            <div v-if="isAdmin" class="drawer-nav-item" @click="handleMobileNav('/admin/dashboard')">
              <i class="el-icon-s-management"></i> 后台管理
            </div>
            <div class="drawer-divider"></div>
            <div class="drawer-nav-item logout" @click="handleLogout">
              <i class="el-icon-switch-button"></i> 退出登录
            </div>
          </template>
        </div>
      </div>
    </transition>

    <!-- 主内容区 -->
    <main class="main-content">
      <router-view />
    </main>

    <!-- 底部 -->
    <footer class="layout-footer">
      <div class="footer-content">
        <div class="footer-links">
          <div class="footer-col">
            <h4>关于我们</h4>
            <p>校园公告资讯管理系统致力于为师生提供便捷的信息获取平台。</p>
          </div>
          <div class="footer-col">
            <h4>快速链接</h4>
            <a @click="$router.push('/home/list')">公告列表</a>
            <a @click="$router.push('/home/list?top=true')">置顶公告</a>
            <a @click="$router.push('/user/help')">帮助中心</a>
          </div>
          <div class="footer-col">
            <h4>联系方式</h4>
            <p><i class="el-icon-place"></i> 校园行政楼A栋</p>
            <p><i class="el-icon-phone"></i> 010-88888888</p>
            <p><i class="el-icon-message"></i> notice@campus.edu</p>
          </div>
        </div>
        <div class="footer-bottom">
          <p>© 2026 校园公告资讯管理系统 - All Rights Reserved</p>
        </div>
      </div>
    </footer>
  </div>
</template>

<script>
import { getUserInfo, logout as logoutApi } from '@/api/user'
import { getUnreadCount } from '@/api/notification'
import { useAuthStore } from '@/stores/auth'

export default {
  name: 'HomeLayout',
  data() {
    return {
      defaultAvatar: '',
      notificationUnread: 0,
      unreadTimer: null,
      mobileMenuOpen: false
    }
  },
  watch: {
    $route() {
      this.mobileMenuOpen = false
    }
  },
  computed: {
    authStore() {
      return useAuthStore()
    },
    isLoggedIn() {
      return useAuthStore().isLoggedIn
    },
    isAdmin() {
      return useAuthStore().isAdmin
    },
    currentUserName() {
      const store = useAuthStore()
      return store.currentUserName || '用户'
    },
    userRole() {
      return useAuthStore().userRole
    },
    userAvatar() {
      return useAuthStore().userAvatar
    },
    unreadCount() {
      return this.notificationUnread
    }
  },
  created() {
    this.generateDefaultAvatar()
    this.loadUserInfo()
    this.loadUnreadCount()
    // 每30秒刷新未读数
    this.unreadTimer = setInterval(() => this.loadUnreadCount(), 30000)
  },
  beforeDestroy() {
    if (this.unreadTimer) clearInterval(this.unreadTimer)
  },
  methods: {
    goHome() {
      if (this.$route.path !== '/home/index') {
        this.$router.push('/home/index')
      }
    },

    generateDefaultAvatar() {
      const canvas = document.createElement('canvas')
      const ctx = canvas.getContext('2d')
      canvas.width = 100
      canvas.height = 100

      const gradient = ctx.createLinearGradient(0, 0, 100, 100)
      gradient.addColorStop(0, '#667eea')
      gradient.addColorStop(1, '#764ba2')
      ctx.fillStyle = gradient
      ctx.fillRect(0, 0, 100, 100)

      ctx.fillStyle = 'white'
      ctx.font = 'bold 40px Arial'
      ctx.textAlign = 'center'
      ctx.textBaseline = 'middle'
      ctx.fillText('U', 50, 50)

      this.defaultAvatar = canvas.toDataURL('image/png')
    },
    async loadUserInfo() {
      // 已登录则从后端加载数据
      if (this.isLoggedIn) {
        try {
          const res = await getUserInfo()
          if (res.data) {
            useAuthStore().updateUserInfo({
              avatar: res.data.avatar || undefined,
              name: res.data.name || undefined
            })
          }
        } catch (e) {
          // 忽略错误
        }
      }
    },
    async loadUnreadCount() {
      if (!localStorage.getItem('token')) return
      try {
        const res = await getUnreadCount()
        this.notificationUnread = res.data?.count || 0
      } catch (e) {
        // 忽略错误
      }
    },
    handleUserCommand(command) {
      if (command === 'profile') {
        // 访问个人中心需要登录
        if (!this.isLoggedIn) {
          this.$message.warning('请先登录')
          this.$router.push('/login')
          return
        }
        // 管理员跳转到后台个人中心，学生跳转到前台个人中心
        const targetPath = this.isAdmin ? '/admin/profile' : '/user/profile'
        // 避免重复导航到当前页面
        if (this.$route.path !== targetPath) {
          this.$router.push(targetPath)
        }
      } else if (command === 'favorites') {
        // 我的收藏
        if (!this.isLoggedIn) {
          this.$message.warning('请先登录')
          this.$router.push('/login')
          return
        }
        if (this.$route.path !== '/user/favorites') {
          this.$router.push('/user/favorites')
        }
      } else if (command === 'comments') {
        // 我的评论
        if (!this.isLoggedIn) {
          this.$message.warning('请先登录')
          this.$router.push('/login')
          return
        }
        if (this.$route.path !== '/user/comments') {
          this.$router.push('/user/comments')
        }
      } else if (command === 'history') {
        // 阅读历史
        if (!this.isLoggedIn) {
          this.$message.warning('请先登录')
          this.$router.push('/login')
          return
        }
        if (this.$route.path !== '/user/history') {
          this.$router.push('/user/history')
        }
      } else if (command === 'subscriptions') {
        // 公告订阅
        if (!this.isLoggedIn) {
          this.$message.warning('请先登录')
          this.$router.push('/login')
          return
        }
        if (this.$route.path !== '/user/subscriptions') {
          this.$router.push('/user/subscriptions')
        }
      } else if (command === 'notifications') {
        // 消息通知
        if (!this.isLoggedIn) {
          this.$message.warning('请先登录')
          this.$router.push('/login')
          return
        }
        if (this.$route.path !== '/user/notifications') {
          this.$router.push('/user/notifications')
        }
      } else if (command === 'feedback') {
        // 意见反馈
        if (!this.isLoggedIn) {
          this.$message.warning('请先登录')
          this.$router.push('/login')
          return
        }
        if (this.$route.path !== '/user/feedback') {
          this.$router.push('/user/feedback')
        }
      } else if (command === 'help') {
        // 帮助中心（无需登录）
        if (this.$route.path !== '/user/help') {
          this.$router.push('/user/help')
        }
      } else if (command === 'admin') {
        // 访问后台管理需要管理员权限
        if (!this.isAdmin) {
          this.$message.error('您没有权限访问后台管理，需要管理员权限')
          return
        }
        // 避免重复导航到当前页面
        if (this.$route.path !== '/admin/dashboard') {
          this.$router.push('/admin/dashboard')
        }
      } else if (command === 'logout') {
        this.handleLogout()
      }
    },
    toggleMobileMenu() {
      this.mobileMenuOpen = !this.mobileMenuOpen
    },
    closeMobileMenu() {
      this.mobileMenuOpen = false
    },
    handleMobileNav(path) {
      this.mobileMenuOpen = false
      this.$router.push(path)
    },
    handleLogout() {
      this.$confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        if (this.unreadTimer) clearInterval(this.unreadTimer)
        // 调用后端登出API（将token加入黑名单）
        logoutApi().catch(() => { })
        // 清除所有用户相关信息
        useAuthStore().logout()

        this.$message.success('退出成功')

        // 跳转到登录页
        this.$router.push('/login')
      }).catch(() => {
        // 用户取消退出
      })
    }
  }
}
</script>

<style scoped>
.home-layout {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}
.layout-header {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  box-shadow: 0 2px 24px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  left: 0;
  right: 0;
  z-index: 1000;
  border-bottom: 1px solid var(--at-border-subtle);
}
.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 12px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.logo-section {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  transition: all 0.3s;
}
.logo-section:hover {
  opacity: 0.9;
}
.logo-img {
  height: 40px;
  width: auto;
}
.logo-text-group {
  display: flex;
  flex-direction: column;
}
.logo-title {
  font-size: 20px;
  font-weight: 700;
  color: var(--at-text-primary);
  letter-spacing: 1px;
  line-height: 1.2;
}
.logo-subtitle {
  font-size: 10px;
  color: var(--at-text-tertiary);
  letter-spacing: 1.5px;
  line-height: 1.2;
}
.nav-menu {
  display: flex;
  align-items: center;
  gap: 12px;
}
.nav-item {
  color: var(--at-text-body);
  text-decoration: none;
  padding: 8px 16px;
  border-radius: 8px;
  transition: all 0.3s;
  font-size: 14px;
  display: flex;
  align-items: center;
  gap: 6px;
}
.nav-item:hover {
  background: rgba(0, 0, 0, 0.06);
  color: var(--at-text-primary);
}
.nav-item.active {
  background: var(--at-primary-bg);
  color: var(--at-primary);
  font-weight: 500;
}
.user-info {
  color: var(--at-text-body);
  cursor: pointer;
  padding: 6px 14px;
  border-radius: 20px;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  gap: 8px;
  background: var(--at-glass-bg);
  border: 1px solid var(--at-glass-border);
}
.user-info:hover {
  background: var(--at-glass-hover);
  border-color: rgba(0, 0, 0, 0.12);
}
.user-name {
  font-weight: 500;
  font-size: 14px;
  color: var(--at-text-primary);
}
.badge {
  margin-left: 5px;
}
.main-content {
  flex: 1;
  background: var(--at-bg-primary);
}
.hamburger-btn {
  display: none;
  font-size: 22px;
  color: var(--at-text-secondary);
  cursor: pointer;
  padding: 6px;
  border-radius: 6px;
  transition: all 0.3s;
}
.hamburger-btn:hover {
  background: var(--at-bg-elevated);
  color: var(--at-primary);
}
.mobile-drawer-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.45);
  z-index: 2000;
}
.mobile-drawer {
  position: fixed;
  top: 0;
  left: 0;
  width: 280px;
  height: 100%;
  background: var(--at-bg-primary);
  z-index: 2001;
  overflow-y: auto;
  box-shadow: var(--at-shadow-lg);
}
.drawer-header {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 20px;
  border-bottom: 1px solid var(--at-border-subtle);
}
.drawer-logo {
  height: 32px;
  width: auto;
}
.drawer-title {
  font-size: 18px;
  font-weight: 700;
  color: var(--at-text-primary);
}
.drawer-nav {
  padding: 12px 0;
}
.drawer-nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 20px;
  color: var(--at-text-body);
  font-size: 15px;
  cursor: pointer;
  transition: all 0.2s;
}
.drawer-nav-item i {
  font-size: 18px;
  color: var(--at-text-muted);
  width: 22px;
  text-align: center;
}
.drawer-nav-item:hover {
  background: var(--at-bg-elevated);
  color: var(--at-primary);
}
.drawer-nav-item:hover i {
  color: var(--at-primary);
}
.drawer-nav-item.active {
  background: var(--at-primary-bg);
  color: var(--at-primary);
  font-weight: 500;
}
.drawer-nav-item.active i {
  color: var(--at-primary);
}
.drawer-nav-item.logout {
  color: var(--at-danger);
}
.drawer-nav-item.logout i {
  color: var(--at-danger);
}
.drawer-divider {
  height: 1px;
  background: var(--at-border-subtle);
  margin: 8px 16px;
}
.drawer-user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  border-bottom: 1px solid var(--at-border-subtle);
  margin-bottom: 8px;
}
.drawer-user-detail {
  display: flex;
  flex-direction: column;
  gap: 4px;
}
.drawer-user-name {
  font-size: 15px;
  font-weight: 600;
  color: var(--at-text-primary);
}
.slide-drawer-enter-active,
.slide-drawer-leave-active {
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}
.slide-drawer-enter,
.slide-drawer-leave-to {
  opacity: 0;
}
.slide-drawer-enter .mobile-drawer,
.slide-drawer-leave-to .mobile-drawer {
  transform: translateX(-100%);
}
.slide-drawer-enter .mobile-drawer-overlay,
.slide-drawer-leave-to .mobile-drawer-overlay {
  opacity: 0;
}
.layout-footer {
  background: var(--at-bg-secondary);
  color: var(--at-text-secondary);
  padding: 40px 20px 0;
  border-top: 1px solid var(--at-border-subtle);
}
.footer-content {
  max-width: 1200px;
  margin: 0 auto;
}
.footer-links {
  display: grid;
  grid-template-columns: 2fr 1fr 1fr;
  gap: 40px;
  text-align: left;
  padding-bottom: 30px;
  border-bottom: 1px solid var(--at-border-subtle);
}
.footer-col h4 {
  color: var(--at-text-primary);
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 15px;
  position: relative;
  padding-bottom: 10px;
}
.footer-col h4::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  width: 30px;
  height: 2px;
  background: var(--at-gradient-primary);
  border-radius: 2px;
}
.footer-col p {
  margin: 0 0 8px 0;
  font-size: 13px;
  line-height: 1.6;
  color: var(--at-text-tertiary);
}
.footer-col a {
  display: block;
  color: var(--at-text-tertiary);
  font-size: 13px;
  cursor: pointer;
  margin-bottom: 8px;
  transition: all 0.3s;
  text-decoration: none;
}
.footer-col a:hover {
  color: var(--at-primary);
  padding-left: 4px;
}
.footer-col p i {
  margin-right: 6px;
  color: var(--at-primary);
}
.footer-bottom {
  padding: 20px 0;
  text-align: center;
}
.footer-bottom p {
  margin: 0;
  font-size: 13px;
  color: var(--at-text-muted);
}
@media (max-width: 992px) {
  .nav-menu .nav-item {
    display: none;
  }
  .nav-menu .el-button {
    display: none;
  }
  .nav-menu .el-dropdown {
    display: none;
  }
  .hamburger-btn {
    display: flex;
  }
}
@media (max-width: 768px) {
  .header-content {
    padding: 10px 12px;
  }
  .logo-img {
    height: 32px;
  }
  .logo-title {
    font-size: 17px;
  }
  .logo-subtitle {
    display: none;
  }
  .footer-links {
    grid-template-columns: 1fr;
    gap: 30px;
  }
  .layout-footer {
    padding: 30px 16px 0;
  }
}
@media (max-width: 576px) {
  .footer-links {
    gap: 24px;
  }
  .footer-col h4 {
    font-size: 14px;
  }
  .footer-col p,
  .footer-col a {
    font-size: 12px;
  }
  .footer-bottom p {
    font-size: 11px;
  }
}
</style>
