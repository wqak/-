<template>
  <div class="admin-layout">
    <el-container>
      <!-- 移动端遮罩层 -->
      <transition name="fade-mask">
        <div v-if="drawerVisible" class="sidebar-overlay" @click="closeDrawer"></div>
      </transition>

      <!-- 侧边栏 -->
      <el-aside
        :width="sidebarWidth"
        :class="{
          collapsed: isCollapsed,
          'drawer-mode': isDrawerMode,
          visible: drawerVisible
        }"
      >
        <div class="logo-container" style="cursor:pointer" @click="$router.push('/home/index')">
          <img src="/images/logo.png" alt="校园公告" class="logo-img">
          <span class="logo-text" v-show="!isCollapsed">柳橙汁校讯</span>
        </div>
        <el-menu
          :default-active="$route.path"
          router
          :collapse="isCollapsed"
          background-color="transparent"
          text-color="var(--at-text-secondary)"
          active-text-color="#009589"
        >
          <el-menu-item index="/admin/dashboard">
            <i class="el-icon-menu"></i>
            <span slot="title">首页</span>
          </el-menu-item>
          <el-menu-item index="/admin/notices">
            <i class="el-icon-bell"></i>
            <span slot="title">公告管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/categories">
            <i class="el-icon-collection"></i>
            <span slot="title">分类管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/comments">
            <i class="el-icon-chat-dot-round"></i>
            <span slot="title">评论管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/users">
            <i class="el-icon-user"></i>
            <span slot="title">用户管理</span>
          </el-menu-item>
        </el-menu>
      </el-aside>

      <!-- 主体内容 -->
      <el-container>
        <!-- 顶部导航栏 -->
        <el-header>
          <div class="header-content">
            <div class="header-left">
              <div class="hamburger-btn" @click="toggleSidebar">
                <i :class="isCollapsed ? 'el-icon-s-unfold' : 'el-icon-s-fold'"></i>
              </div>
              <breadcrumb />
            </div>
            <div class="user-info">
              <el-dropdown @command="handleCommand">
                <span class="user-name">
                  <el-avatar :size="32" :src="userAvatar || defaultAvatar" icon="el-icon-user"></el-avatar>
                  {{ userInfo ? userInfo.name : '管理员' }}
                  <i class="el-icon-arrow-down el-icon--right"></i>
                </span>
                <el-dropdown-menu slot="dropdown">
                  <el-dropdown-item command="profile">
                    <i class="el-icon-user"></i>
                    个人中心
                  </el-dropdown-item>
                  <el-dropdown-item command="home">
                    <i class="el-icon-menu"></i>
                    查看前台
                  </el-dropdown-item>
                  <el-dropdown-item command="logout">
                    <i class="el-icon-switch-button"></i>
                    退出登录
                  </el-dropdown-item>
                </el-dropdown-menu>
              </el-dropdown>
            </div>
          </div>
        </el-header>

        <!-- 主内容区 -->
        <el-main>
          <transition name="fade-transform" mode="out-in">
            <router-view />
          </transition>
        </el-main>
      </el-container>
    </el-container>
  </div>
</template>

<script>
import Breadcrumb from '@/components/Breadcrumb.vue'
import { getUserInfo, logout as logoutApi } from '@/api/user'
import { useAuthStore } from '@/stores/auth'
import { useAppStore } from '@/stores/app'

export default {
  name: "Layout",
  components: {
    Breadcrumb
  },
  data() {
    return {
      defaultAvatar: '',
      windowWidth: window.innerWidth,
      drawerVisible: false
    }
  },
  watch: {
    $route: 'closeDrawer'
  },
  created() {
    this.generateDefaultAvatar()
    this.getUserInfo()
    this.initBreakpoint()
    window.addEventListener('resize', this.handleResize)
  },
  beforeDestroy() {
    window.removeEventListener('resize', this.handleResize)
  },
  computed: {
    authStore() {
      return useAuthStore()
    },
    appStore() {
      return useAppStore()
    },
    isCollapsed() {
      return this.appStore.sidebarCollapsed
    },
    isDrawerMode() {
      return this.windowWidth < 768
    },
    sidebarWidth() {
      if (this.isDrawerMode) return '200px'
      return this.isCollapsed ? '84px' : '200px'
    },
    userInfo() {
      const store = useAuthStore()
      if (!store.currentUser) return null
      return {
        name: store.currentUserName || store.currentUser,
        role: store.userRole || 'admin'
      }
    },
    userAvatar() {
      return useAuthStore().userAvatar || this.defaultAvatar
    }
  },
  methods: {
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

    async getUserInfo() {
      const store = useAuthStore()

      try {
        const res = await getUserInfo()
        if (res.data) {
          store.updateUserInfo({
            avatar: res.data.avatar || undefined,
            name: res.data.name || undefined
          })
        }
      } catch (e) {
        // 静默忽略
      }
    },

    toggleSidebar() {
      if (this.isDrawerMode) {
        this.drawerVisible = !this.drawerVisible
      } else {
        this.appStore.toggleSidebar()
      }
    },

    closeDrawer() {
      this.drawerVisible = false
    },

    handleResize() {
      this.windowWidth = window.innerWidth
      if (!this.isDrawerMode) {
        this.drawerVisible = false
      }
    },

    initBreakpoint() {
      // 992-1199px: 默认折叠
      if (this.windowWidth >= 992 && this.windowWidth < 1200) {
        this.appStore.sidebarCollapsed = true
      }
    },

    handleCommand(command) {
      if (command === "logout") {
        this.$confirm("确定要退出登录吗？", "提示", {
          confirmButtonText: "确定",
          cancelButtonText: "取消",
          type: "warning",
        }).then(() => {
          logoutApi().catch(() => {})

          const authStore = useAuthStore()
          authStore.logout()

          this.$message.success("退出成功");

          this.$router.push("/login");
        }).catch(() => {
          // 用户取消退出
        });
      } else if (command === "home") {
        this.$router.push("/home/index");
      } else if (command === "profile") {
        if (this.$route.path !== "/admin/profile") {
          this.$router.push("/admin/profile");
        }
      }
    },
  },
};
</script>

<style scoped>
.admin-layout {
  height: 100vh;
  overflow: hidden;
  background: var(--at-bg-primary);
}

.admin-layout > .el-container {
  height: 100vh;
}

.sidebar-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: rgba(0, 0, 0, 0.45);
  z-index: 99;
}

.fade-mask-enter-active,
.fade-mask-leave-active {
  transition: opacity 0.3s ease;
}
.fade-mask-enter,
.fade-mask-leave-to {
  opacity: 0;
}

.el-aside {
  height: 100vh;
  position: sticky;
  top: 0;
  flex-shrink: 0;
  background: var(--at-bg-secondary);
  box-shadow: var(--at-shadow);
  z-index: 10;
  overflow-y: auto;
  border-right: 1px solid var(--at-border-subtle);
  transition: width 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}

.el-aside.collapsed:not(.drawer-mode) .el-menu--collapse {
  width: 100% !important;
}
.el-aside.collapsed:not(.drawer-mode) .el-menu-item {
  margin: 4px 12px;
}
.el-aside.collapsed:not(.drawer-mode) .el-menu-item span {
  display: none;
}
.el-aside.collapsed:not(.drawer-mode) .el-menu-item i {
  margin: 0 !important;
}

.el-aside.drawer-mode {
  position: fixed;
  top: 0;
  left: 0;
  z-index: 100;
  transform: translateX(-100%);
  transition: transform 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  box-shadow: var(--at-shadow-lg);
}

.el-aside.drawer-mode.visible {
  transform: translateX(0);
}

.el-aside::-webkit-scrollbar {
  width: 4px;
}

.el-aside::-webkit-scrollbar-thumb {
  background: var(--at-bg-hover);
  border-radius: 2px;
}

.el-aside + .el-container {
  height: 100vh;
  overflow-y: auto;
}

.logo-container {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  background: var(--at-bg-secondary);
  border-bottom: 1px solid var(--at-border-subtle);
  transition: gap 0.3s;
}

.logo-img {
  height: 32px;
  width: auto;
  flex-shrink: 0;
}

.logo-text {
  font-size: 18px;
  font-weight: 700;
  color: var(--at-text-primary);
  letter-spacing: 1px;
  white-space: nowrap;
}

.el-menu {
  border-right: none;
  background: transparent !important;
}

.el-menu-item {
  transition: color 0.3s ease, background-color 0.3s ease !important;
  margin: 4px 12px;
  border-radius: 8px;
  color: var(--at-text-tertiary) !important;
  font-size: 14px;
}

.el-menu-item i {
  color: var(--at-text-muted) !important;
  transition: color 0.3s;
}

.el-menu-item:hover {
  background: var(--at-bg-elevated) !important;
  color: var(--at-text-primary) !important;
}

.el-menu-item:hover i {
  color: var(--at-primary) !important;
}

.el-menu-item.is-active {
  background: var(--at-primary-bg) !important;
  color: var(--at-primary) !important;
}

.el-menu-item.is-active i {
  color: var(--at-primary) !important;
}

.el-header {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border-bottom: 1px solid var(--at-border-subtle);
  height: 60px !important;
  padding: 0 24px !important;
}

.header-content {
  display: flex;
  justify-content: space-between;
  align-items: center;
  height: 60px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.hamburger-btn {
  font-size: 20px;
  color: var(--at-text-secondary);
  cursor: pointer;
  padding: 6px;
  border-radius: 6px;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
}

.hamburger-btn:hover {
  background: var(--at-bg-elevated);
  color: var(--at-primary);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 15px;
}

.user-info .el-avatar {
  border: 2px solid var(--at-border-subtle);
  transition: all 0.3s;
}

.user-info .el-avatar:hover {
  border-color: var(--at-primary);
}

.user-name {
  cursor: pointer;
  color: var(--at-text-secondary);
  font-size: 14px;
  transition: color 0.3s;
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-name:hover {
  color: var(--at-primary);
}

.el-main {
  background: var(--at-bg-secondary);
  padding: 24px;
  min-height: calc(100vh - 60px);
}

.fade-transform-enter-active,
.fade-transform-leave-active {
  transition: all 0.3s ease;
}

.fade-transform-enter {
  opacity: 0;
  transform: translateX(-20px);
}

.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(20px);
}

@media (max-width: 768px) {
  .el-header {
    padding: 0 12px !important;
  }
  .el-main {
    padding: 12px;
  }
  .user-name span,
  .user-name i.el-icon-arrow-down {
    display: none;
  }
}
</style>
