import Vue from 'vue'
import VueRouter from 'vue-router'

Vue.use(VueRouter)

const routes = [
  // 默认路由 - 前台首页（任何人可访问）
  {
    path: '/',
    component: () => import('@/views/home/HomeLayout.vue'),
    redirect: '/home/index',
    children: [
      {
        path: 'home/index',
        name: 'HomeIndex',
        component: () => import('@/views/home/HomeIndex.vue'),
        meta: { title: '首页', requiresAuth: false }
      },
      {
        path: 'home/list',
        name: 'NoticeList',
        component: () => import('@/views/home/NoticeList.vue'),
        meta: { title: '公告列表', requiresAuth: false }
      },
      {
        path: 'home/detail/:id',
        name: 'NoticeDetail',
        component: () => import('@/views/home/NoticeDetail.vue'),
        meta: { title: '公告详情', requiresAuth: false }
      }
    ]
  },
  // 需要登录的路由（学生及以上权限）
  {
    path: '/user',
    component: () => import('@/views/home/HomeLayout.vue'),
    children: [
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: { title: '个人中心', requiresAuth: true, minRole: 'student' }
      },
      {
        path: 'favorites',
        name: 'Favorites',
        component: () => import('@/views/home/Favorites.vue'),
        meta: { title: '我的收藏', requiresAuth: true, minRole: 'student' }
      },
      {
        path: 'comments',
        name: 'MyComments',
        component: () => import('@/views/home/MyComments.vue'),
        meta: { title: '我的评论', requiresAuth: true, minRole: 'student' }
      },
      {
        path: 'notifications',
        name: 'Notifications',
        component: () => import('@/views/home/Notifications.vue'),
        meta: { title: '消息通知', requiresAuth: true, minRole: 'student' }
      },
      {
        path: 'history',
        name: 'ReadingHistory',
        component: () => import('@/views/home/ReadingHistory.vue'),
        meta: { title: '阅读历史', requiresAuth: true, minRole: 'student' }
      },
      {
        path: 'subscriptions',
        name: 'Subscriptions',
        component: () => import('@/views/home/Subscriptions.vue'),
        meta: { title: '公告订阅', requiresAuth: true, minRole: 'student' }
      },
      {
        path: 'feedback',
        name: 'Feedback',
        component: () => import('@/views/home/Feedback.vue'),
        meta: { title: '意见反馈', requiresAuth: true, minRole: 'student' }
      },
      {
        path: 'help',
        name: 'HelpCenter',
        component: () => import('@/views/home/HelpCenter.vue'),
        meta: { title: '帮助中心', requiresAuth: false }
      }
    ]
  },
  // 管理员路由（仅管理员可访问）
  {
    path: '/admin',
    component: () => import('@/layout/Index.vue'),
    redirect: '/admin/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '首页', requiresAuth: true, minRole: 'admin' }
      },
      {
        path: 'notices',
        name: 'Notices',
        component: () => import('@/views/NoticeManage.vue'),
        meta: { title: '公告管理', requiresAuth: true, minRole: 'admin' }
      },
      {
        path: 'notices/create',
        name: 'NoticeCreate',
        component: () => import('@/views/NoticeCreate.vue'),
        meta: { title: '新建公告', requiresAuth: true, minRole: 'admin' }
      },
      {
        path: 'categories',
        name: 'Categories',
        component: () => import('@/views/CategoryManage.vue'),
        meta: { title: '分类管理', requiresAuth: true, minRole: 'admin' }
      },
      {
        path: 'categories/create',
        name: 'CategoryCreate',
        component: () => import('@/views/CategoryCreate.vue'),
        meta: { title: '新建分类', requiresAuth: true, minRole: 'admin' }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/views/UserManage.vue'),
        meta: { title: '用户管理', requiresAuth: true, minRole: 'admin' }
      },
      {
        path: 'users/create',
        name: 'UserCreate',
        component: () => import('@/views/UserCreate.vue'),
        meta: { title: '新建用户', requiresAuth: true, minRole: 'admin' }
      },
      {
        path: 'comments',
        name: 'Comments',
        component: () => import('@/views/CommentManage.vue'),
        meta: { title: '评论管理', requiresAuth: true, minRole: 'admin' }
      },
      {
        path: 'profile',
        name: 'AdminProfile',
        component: () => import('@/views/Profile.vue'),
        meta: { title: '个人中心', requiresAuth: true, minRole: 'admin' }
      }
    ]
  },
  // 登录注册页面
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册', requiresAuth: false }
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

// 路由守卫 - 权限控制
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  const userRole = localStorage.getItem('userRole')
  
  // 获取路由的meta信息
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth)
  const minRole = to.matched.reduce((min, record) => {
    if (record.meta.minRole) {
      return record.meta.minRole === 'admin' ? 'admin' : min
    }
    return min
  }, 'student')
  
  // 如果需要登录但未登录，跳转到登录页
  if (requiresAuth && !token) {
    next({
      path: '/login',
      query: { redirect: to.fullPath }
    })
    return
  }
  
  // 如果设置了最低权限要求
  if (requiresAuth && minRole) {
    // 管理员页面只允许管理员访问
    if (minRole === 'admin' && userRole !== 'admin') {
      next('/home/index')
      return
    }
    
    // 学生功能需要至少学生权限
    if (minRole === 'student' && !userRole) {
      next('/login')
      return
    }
  }
  
  // 已登录用户访问登录/注册页面，重定向到首页
  if ((to.path === '/login' || to.path === '/register') && token) {
    if (userRole === 'admin') {
      next('/admin/dashboard')
    } else {
      next('/home/index')
    }
    return
  }
  
  next()
})

export default router
