import { defineStore } from 'pinia'

/**
 * 认证状态管理
 * 替代直接读写 localStorage
 */
export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userRole: localStorage.getItem('userRole') || '',
    currentUser: localStorage.getItem('currentUser') || '',
    currentUserName: localStorage.getItem('currentUserName') || '',
    userId: localStorage.getItem('userId') || '',
    userAvatar: localStorage.getItem('userAvatar') || '',
    lastLoginTime: localStorage.getItem('lastLoginTime') || ''
  }),

  getters: {
    isLoggedIn: (state) => !!state.token,
    isAdmin: (state) => state.userRole === 'admin',
    isStudent: (state) => state.userRole === 'student',
    userInfo: (state) => ({
      id: state.userId,
      stuNo: state.currentUser,
      name: state.currentUserName,
      role: state.userRole,
      avatar: state.userAvatar
    })
  },

  actions: {
    /**
     * 登录成功后保存用户信息
     */
    login(token, user) {
      this.token = token
      this.userRole = user.role === 1 ? 'admin' : 'student'
      this.currentUser = user.stuNo
      this.currentUserName = user.name
      this.userId = String(user.id)
      this.userAvatar = user.avatar || ''
      this.lastLoginTime = new Date().toLocaleString('zh-CN')
      this._persist()
    },

    /**
     * 更新用户信息（如头像）
     */
    updateUserInfo(info) {
      if (info.avatar !== undefined) this.userAvatar = info.avatar
      if (info.name !== undefined) this.currentUserName = info.name
      this._persist()
    },

    /**
     * 退出登录，清除所有状态
     * 广播 logout-event 到其他标签页实现多窗口同步登出
     */
    logout() {
      // 先广播登出事件到其他标签页（在清空数据之前写入）
      localStorage.setItem('logout-event', Date.now().toString())

      this.token = ''
      this.userRole = ''
      this.currentUser = ''
      this.currentUserName = ''
      this.userId = ''
      this.userAvatar = ''
      this.lastLoginTime = ''
      this._persist()
    },

    /**
     * 持久化到 localStorage
     */
    _persist() {
      localStorage.setItem('token', this.token)
      localStorage.setItem('userRole', this.userRole)
      localStorage.setItem('currentUser', this.currentUser)
      localStorage.setItem('currentUserName', this.currentUserName)
      localStorage.setItem('userId', this.userId)
      localStorage.setItem('userAvatar', this.userAvatar)
      localStorage.setItem('lastLoginTime', this.lastLoginTime)
    }
  }
})
