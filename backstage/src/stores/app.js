import { defineStore } from 'pinia'

/**
 * 应用全局状态管理
 */
export const useAppStore = defineStore('app', {
  state: () => ({
    sidebarCollapsed: false,
    theme: 'default'
  }),

  getters: {
    isSidebarCollapsed: (state) => state.sidebarCollapsed
  },

  actions: {
    toggleSidebar() {
      this.sidebarCollapsed = !this.sidebarCollapsed
    },
    setTheme(theme) {
      this.theme = theme
    }
  }
})
